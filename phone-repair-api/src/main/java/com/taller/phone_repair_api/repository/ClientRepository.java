package com.taller.phone_repair_api.repository;

import com.taller.phone_repair_api.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Integer> {
    Optional<Client> findByTelephone(String telephone);
}