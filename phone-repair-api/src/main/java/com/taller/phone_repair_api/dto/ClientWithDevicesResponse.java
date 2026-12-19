package com.taller.phone_repair_api.dto;

import com.taller.phone_repair_api.entity.Client;

import java.util.List;

public record ClientWithDevicesResponse(
        Integer idClient,
        String name,
        String telephone,
        List<DeviceSummaryDto> devices
) {
    public static ClientWithDevicesResponse fromEntity(Client c, List<DeviceSummaryDto> devices) {
        return new ClientWithDevicesResponse(
                c.getIdClient(),
                c.getName(),
                c.getTelephone(),
                devices
        );
    }
}