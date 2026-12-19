package com.taller.phone_repair_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 45, message = "El nombre no puede superar los 45 caracteres")
        String clientName,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 45, message = "El teléfono no puede superar los 45 caracteres")
        String telephone,

        Integer idDevice,

        @Size(max = 45)
        String brand,

        @Size(max = 45)
        String model,

        @Size(max = 45)
        String imei,

        @NotBlank(message = "La descripción de la falla es obligatoria")
        @Size(max = 400, message = "La descripción no puede superar los 400 caracteres")
        String description,

        @DecimalMin(value = "0.00", message = "El presupuesto no puede ser negativo")
        BigDecimal budget,

        @DecimalMin(value = "0.00", message = "El monto abonado no puede ser negativo")
        BigDecimal amountPaid
) {}