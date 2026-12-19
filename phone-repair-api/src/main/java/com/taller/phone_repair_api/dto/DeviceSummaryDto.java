package com.taller.phone_repair_api.dto;

import com.taller.phone_repair_api.entity.Device;

public record DeviceSummaryDto(
        Integer idDevice,
        String brand,
        String model,
        String imei
) {
    public static DeviceSummaryDto fromEntity(Device d) {
        return new DeviceSummaryDto(
                d.getIdDevice(),
                d.getBrand(),
                d.getModel(),
                d.getImei()
        );
    }
}