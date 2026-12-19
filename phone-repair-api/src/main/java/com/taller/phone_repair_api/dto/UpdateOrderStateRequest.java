package com.taller.phone_repair_api.dto;

import com.taller.phone_repair_api.entity.OrderState;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStateRequest(
        @NotNull(message = "El nuevo estado es obligatorio")
        OrderState state
) {}