package com.taller.phone_repair_api.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderState {
    RECIBIDO("Recibido"),
    EN_REPARACION("En reparación"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String dbValue;

    OrderState(String dbValue) {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static OrderState fromValue(String value) {
        if (value == null) return null;
        for (OrderState state : values()) {
            if (state.dbValue.equalsIgnoreCase(value) || state.name().equalsIgnoreCase(value)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Estado de orden inválido: " + value);
    }
}