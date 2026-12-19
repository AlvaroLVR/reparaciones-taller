package com.taller.phone_repair_api.dto;

import com.taller.phone_repair_api.entity.RepairOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Integer idOrder,
        String state,
        LocalDateTime dateEntry,
        LocalDateTime dateDelivery,
        BigDecimal budget,
        BigDecimal amountPaid,
        BigDecimal balanceDue,
        String description,
        Integer idDevice,
        String brand,
        String model,
        String imei,
        Integer idClient,
        String clientName,
        String telephone
) {
    public static OrderResponse fromEntity(RepairOrder o) {
        var device = o.getDevice();
        var client = device.getClient();
        return new OrderResponse(
                o.getIdOrder(),
                o.getState().getDbValue(),
                o.getDateEntry(),
                o.getDateDelivery(),
                o.getBudget(),
                o.getAmountPaid(),
                o.getBalanceDue(),
                o.getDescription(),
                device.getIdDevice(),
                device.getBrand(),
                device.getModel(),
                device.getImei(),
                client.getIdClient(),
                client.getName(),
                client.getTelephone()
        );
    }
}