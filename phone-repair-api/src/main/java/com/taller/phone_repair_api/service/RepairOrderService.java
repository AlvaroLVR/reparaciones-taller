package com.taller.phone_repair_api.service;

import com.taller.phone_repair_api.dto.*;
import com.taller.phone_repair_api.entity.Client;
import com.taller.phone_repair_api.entity.Device;
import com.taller.phone_repair_api.entity.OrderState;
import com.taller.phone_repair_api.entity.RepairOrder;
import com.taller.phone_repair_api.exception.BadRequestException;
import com.taller.phone_repair_api.exception.ResourceNotFoundException;
import com.taller.phone_repair_api.repository.ClientRepository;
import com.taller.phone_repair_api.repository.DeviceRepository;
import com.taller.phone_repair_api.repository.RepairOrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairOrderService {

    private final ClientRepository clientRepository;
    private final DeviceRepository deviceRepository;
    private final RepairOrderRepository repairOrderRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public RepairOrderService(ClientRepository clientRepository,
                              DeviceRepository deviceRepository,
                              RepairOrderRepository repairOrderRepository) {
        this.clientRepository = clientRepository;
        this.deviceRepository = deviceRepository;
        this.repairOrderRepository = repairOrderRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> searchOrders(String stateParam, String query) {
        OrderState state = (stateParam == null || stateParam.isBlank())
                ? null
                : OrderState.fromValue(stateParam.trim());
        String cleanQuery = (query == null) ? null : query.trim();

        return repairOrderRepository.searchOrders(state, cleanQuery)
                .stream()
                .map(OrderResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Integer id) {
        RepairOrder order = findOrderOrThrow(id);
        return OrderResponse.fromEntity(order);
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req) {
        String cleanPhone = req.telephone().trim();
        String cleanName = req.clientName().trim();

        // 1. Reutilizar cliente existente o crear uno nuevo
        Client client = clientRepository.findByTelephone(cleanPhone)
                .map(existing -> {
                    existing.setName(cleanName);
                    return clientRepository.save(existing);
                })
                .orElseGet(() -> {
                    Client newClient = new Client();
                    newClient.setTelephone(cleanPhone);
                    newClient.setName(cleanName);
                    return clientRepository.save(newClient);
                });

        // 2. Reutilizar equipo seleccionado/IMEI existente o registrar equipo nuevo
        Device device = resolveDevice(req, client);

        // 3. Validar montos antes de insertar
        BigDecimal paid = req.amountPaid() != null ? req.amountPaid() : BigDecimal.ZERO;
        BigDecimal budget = req.budget();
        validatePaymentAmounts(budget, paid);

        // 4. Crear orden y refrescar para obtener BALANCE_DUE calculado por MySQL
        RepairOrder order = new RepairOrder();
        order.setDevice(device);
        order.setDescription(req.description().trim());
        order.setBudget(budget);
        order.setAmountPaid(paid);
        order.setState(OrderState.RECIBIDO);

        RepairOrder saved = repairOrderRepository.saveAndFlush(order);
        entityManager.refresh(saved);

        return OrderResponse.fromEntity(saved);
    }

    @Transactional
    public OrderResponse updateState(Integer id, UpdateOrderStateRequest req) {
        RepairOrder order = findOrderOrThrow(id);
        OrderState newState = req.state();

        if (newState == OrderState.ENTREGADO) {
            if (order.getBudget() == null) {
                throw new BadRequestException("No se puede marcar como Entregado sin haber definido un presupuesto.");
            }
            if (order.getAmountPaid().compareTo(order.getBudget()) < 0) {
                BigDecimal pending = order.getBudget().subtract(order.getAmountPaid());
                throw new BadRequestException("No se puede entregar el equipo con saldo pendiente (faltan " + pending + ").");
            }
            order.setDateDelivery(LocalDateTime.now());
        } else {
            order.setDateDelivery(null);
        }

        order.setState(newState);
        RepairOrder saved = repairOrderRepository.saveAndFlush(order);
        entityManager.refresh(saved);

        return OrderResponse.fromEntity(saved);
    }

    @Transactional
    public OrderResponse updatePayment(Integer id, UpdatePaymentRequest req) {
        RepairOrder order = findOrderOrThrow(id);

        BigDecimal updatedBudget = (req.budget() != null) ? req.budget() : order.getBudget();
        BigDecimal updatedPaid = order.getAmountPaid();

        if (req.amountPaid() != null) {
            updatedPaid = req.amountPaid();
        } else if (req.additionalPayment() != null) {
            updatedPaid = updatedPaid.add(req.additionalPayment());
        }

        validatePaymentAmounts(updatedBudget, updatedPaid);

        order.setBudget(updatedBudget);
        order.setAmountPaid(updatedPaid);

        RepairOrder saved = repairOrderRepository.saveAndFlush(order);
        entityManager.refresh(saved);

        return OrderResponse.fromEntity(saved);
    }

    private Device resolveDevice(CreateOrderRequest req, Client client) {
        if (req.idDevice() != null) {
            Device existing = deviceRepository.findById(req.idDevice())
                    .orElseThrow(() -> new ResourceNotFoundException("El equipo seleccionado no existe (ID: " + req.idDevice() + ")"));
            if (!existing.getClient().getIdClient().equals(client.getIdClient())) {
                throw new BadRequestException("El equipo seleccionado pertenece a otro cliente.");
            }
            return existing;
        }

        String cleanImei = (req.imei() == null || req.imei().isBlank()) ? null : req.imei().trim();
        if (cleanImei != null) {
            var byImei = deviceRepository.findByImei(cleanImei);
            if (byImei.isPresent()) {
                Device existing = byImei.get();
                if (!existing.getClient().getIdClient().equals(client.getIdClient())) {
                    throw new BadRequestException("Ese IMEI ya está registrado a nombre de otro cliente.");
                }
                return existing;
            }
        }

        if (req.brand() == null || req.brand().isBlank() || req.model() == null || req.model().isBlank()) {
            throw new BadRequestException("La marca y el modelo del equipo son obligatorios.");
        }

        Device newDevice = new Device();
        newDevice.setBrand(req.brand().trim());
        newDevice.setModel(req.model().trim());
        newDevice.setImei(cleanImei);
        newDevice.setClient(client);
        return deviceRepository.save(newDevice);
    }

    private void validatePaymentAmounts(BigDecimal budget, BigDecimal paid) {
        if (paid.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("El monto abonado no puede ser negativo.");
        }
        if (budget != null && paid.compareTo(budget) > 0) {
            throw new BadRequestException("El monto abonado (" + paid + ") no puede superar el presupuesto (" + budget + ").");
        }
    }

    private RepairOrder findOrderOrThrow(Integer id) {
        return repairOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden de reparación no encontrada (ID: " + id + ")"));
    }
}