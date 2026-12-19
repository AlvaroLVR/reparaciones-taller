package com.taller.phone_repair_api.service;

import com.taller.phone_repair_api.dto.ClientWithDevicesResponse;
import com.taller.phone_repair_api.dto.DeviceSummaryDto;
import com.taller.phone_repair_api.entity.Client;
import com.taller.phone_repair_api.exception.ResourceNotFoundException;
import com.taller.phone_repair_api.repository.ClientRepository;
import com.taller.phone_repair_api.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final DeviceRepository deviceRepository;

    public ClientService(ClientRepository clientRepository, DeviceRepository deviceRepository) {
        this.clientRepository = clientRepository;
        this.deviceRepository = deviceRepository;
    }

    @Transactional(readOnly = true)
    public ClientWithDevicesResponse findByTelephone(String telephone) {
        Client client = clientRepository.findByTelephone(telephone.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún cliente con el teléfono: " + telephone));

        List<DeviceSummaryDto> devices = deviceRepository.findByClientIdClient(client.getIdClient())
                .stream()
                .map(DeviceSummaryDto::fromEntity)
                .toList();

        return ClientWithDevicesResponse.fromEntity(client, devices);
    }
}