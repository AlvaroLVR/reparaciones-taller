package com.taller.phone_repair_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "REPAIR_ORDER")
public class RepairOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ORDER")
    private Integer idOrder;

    @Column(name = "STATE", nullable = false, length = 20)
    private OrderState state = OrderState.RECIBIDO;

    @Column(name = "DATE_ENTRY", nullable = false)
    private LocalDateTime dateEntry;

    @Column(name = "BUDGET", precision = 8, scale = 2)
    private BigDecimal budget;

    @Column(name = "DATE_DELIVERY")
    private LocalDateTime dateDelivery;

    @Column(name = "AMOUNT_PAID", nullable = false, precision = 8, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Generated
    @Column(name = "BALANCE_DUE", precision = 8, scale = 2, insertable = false, updatable = false)
    private BigDecimal balanceDue;

    @Column(name = "DESCRIPTION", nullable = false, length = 400)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "DEVICE_id_DEVICE", nullable = false)
    private Device device;

    public RepairOrder() {}

    @PrePersist
    public void prePersist() {
        if (this.dateEntry == null) {
            this.dateEntry = LocalDateTime.now();
        }
        if (this.state == null) {
            this.state = OrderState.RECIBIDO;
        }
        if (this.amountPaid == null) {
            this.amountPaid = BigDecimal.ZERO;
        }
    }

    public Integer getIdOrder() { return idOrder; }
    public void setIdOrder(Integer idOrder) { this.idOrder = idOrder; }

    public OrderState getState() { return state; }
    public void setState(OrderState state) { this.state = state; }

    public LocalDateTime getDateEntry() { return dateEntry; }
    public void setDateEntry(LocalDateTime dateEntry) { this.dateEntry = dateEntry; }

    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }

    public LocalDateTime getDateDelivery() { return dateDelivery; }
    public void setDateDelivery(LocalDateTime dateDelivery) { this.dateDelivery = dateDelivery; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public BigDecimal getBalanceDue() { return balanceDue; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Device getDevice() { return device; }
    public void setDevice(Device device) { this.device = device; }
}