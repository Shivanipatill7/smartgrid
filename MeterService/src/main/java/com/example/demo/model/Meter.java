package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "meters")
public class Meter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String meterNumber;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String owner;

    @Column(nullable = false)
    private String status = "ACTIVE";

    public Meter() {
    }

    public Meter(String meterNumber, String location, String owner, String status) {
        this.meterNumber = meterNumber;
        this.location = location;
        this.owner = owner;
        this.status = (status != null && !status.isBlank()) ? status : "ACTIVE";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public void setMeterNumber(String meterNumber) {
        this.meterNumber = meterNumber;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
