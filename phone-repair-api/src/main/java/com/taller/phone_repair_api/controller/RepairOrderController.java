package com.taller.phone_repair_api.controller;

import com.taller.phone_repair_api.dto.*;
import com.taller.phone_repair_api.service.RepairOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class RepairOrderController {

    private final RepairOrderService repairOrderService;

    public RepairOrderController(RepairOrderService repairOrderService) {
        this.repairOrderService = repairOrderService;
    }

    @GetMapping
    public List<OrderResponse> listOrders(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String q) {
        return repairOrderService.searchOrders(state, q);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Integer id) {
        return repairOrderService.getOrderById(id);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = repairOrderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/state")
    public OrderResponse updateOrderState(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateOrderStateRequest request) {
        return repairOrderService.updateState(id, request);
    }

    @PatchMapping("/{id}/payment")
    public OrderResponse updateOrderPayment(
            @PathVariable Integer id,
            @Valid @RequestBody UpdatePaymentRequest request) {
        return repairOrderService.updatePayment(id, request);
    }
}