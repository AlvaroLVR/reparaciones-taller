package com.taller.phone_repair_api.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderStateConverter implements AttributeConverter<OrderState, String> {

    @Override
    public String convertToDatabaseColumn(OrderState attribute) {
        return attribute == null ? null : attribute.getDbValue();
    }

    @Override
    public OrderState convertToEntityAttribute(String dbData) {
        return dbData == null ? null : OrderState.fromValue(dbData);
    }
}