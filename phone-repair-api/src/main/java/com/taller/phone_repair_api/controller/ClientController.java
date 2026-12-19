package com.taller.phone_repair_api.controller;

import com.taller.phone_repair_api.dto.ClientWithDevicesResponse;
import com.taller.phone_repair_api.service.ClientService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "*")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/by-phone/{telephone}")
    public ClientWithDevicesResponse getClientByTelephone(@PathVariable String telephone) {
        return clientService.findByTelephone(telephone);
    }
}