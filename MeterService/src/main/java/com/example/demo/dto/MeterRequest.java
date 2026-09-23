package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;

public class MeterRequest {

    @NotBlank(message = "Meter number cannot be blank")
    private String meterNumber;

    @NotBlank(message = "Location cannot be blank")
    private String location;

    @NotBlank(message = "Owner cannot be blank")
    private String owner;

    private String status; // Optional; defaults to ACTIVE

    public MeterRequest() {
    }

    public MeterRequest(String meterNumber, String location, String owner, String status) {
        this.meterNumber = meterNumber;
        this.location = location;
        this.owner = owner;
        this.status = status;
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
