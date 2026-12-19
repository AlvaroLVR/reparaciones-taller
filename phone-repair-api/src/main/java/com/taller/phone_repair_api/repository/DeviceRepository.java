package com.taller.phone_repair_api.repository;

import com.taller.phone_repair_api.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Integer> {
    List<Device> findByClientIdClient(Integer idClient);
    Optional<Device> findByImei(String imei);
}