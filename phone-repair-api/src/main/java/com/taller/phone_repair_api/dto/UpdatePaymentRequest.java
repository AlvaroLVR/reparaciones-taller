package com.taller.phone_repair_api.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record UpdatePaymentRequest(
        @DecimalMin(value = "0.00", message = "El presupuesto no puede ser negativo")
        BigDecimal budget,

        @DecimalMin(value = "0.00", message = "El abono adicional no puede ser negativo")
        BigDecimal additionalPayment,

        @DecimalMin(value = "0.00", message = "El total abonado no puede ser negativo")
        BigDecimal amountPaid
) {}