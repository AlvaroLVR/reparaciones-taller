package com.taller.phone_repair_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "DEVICE")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_DEVICE")
    private Integer idDevice;

    @Column(name = "IMEI", unique = true, length = 45)
    private String imei;

    @Column(name = "MODEL", nullable = false, length = 45)
    private String model;

    @Column(name = "BRAND", nullable = false, length = 45)
    private String brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CLIENT_id_CLIENT", nullable = false)
    private Client client;

    public Device() {}

    public Integer getIdDevice() { return idDevice; }
    public void setIdDevice(Integer idDevice) { this.idDevice = idDevice; }

    public String getImei() { return imei; }
    public void setImei(String imei) { this.imei = imei; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
}