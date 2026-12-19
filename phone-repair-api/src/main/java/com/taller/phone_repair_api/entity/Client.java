package com.taller.phone_repair_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "CLIENT")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_CLIENT")
    private Integer idClient;

    @Column(name = "TELEPHONE", nullable = false, unique = true, length = 45)
    private String telephone;

    @Column(name = "NAME", nullable = false, length = 45)
    private String name;

    public Client() {}

    public Integer getIdClient() { return idClient; }
    public void setIdClient(Integer idClient) { this.idClient = idClient; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}