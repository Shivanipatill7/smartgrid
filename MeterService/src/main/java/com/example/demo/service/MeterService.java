package com.example.demo.service;

import com.example.demo.dto.MeterReadingRequest;
import com.example.demo.dto.MeterRequest;
import com.example.demo.model.Meter;
import com.example.demo.model.MeterReading;
import com.example.demo.repository.MeterReadingRepository;
import com.example.demo.repository.MeterRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MeterService {

    private final MeterRepository meterRepository;
    private final MeterReadingRepository meterReadingRepository;

    public MeterService(MeterRepository meterRepository, MeterReadingRepository meterReadingRepository) {
        this.meterRepository = meterRepository;
        this.meterReadingRepository = meterReadingRepository;
    }

    public Meter registerMeter(MeterRequest request) {
        if (meterRepository.existsByMeterNumber(request.getMeterNumber())) {
            throw new IllegalArgumentException("Meter with number " + request.getMeterNumber() + " already exists");
        }

        Meter meter = new Meter(
                request.getMeterNumber(),
                request.getLocation(),
                request.getOwner(),
                request.getStatus()
        );

        return meterRepository.save(meter);
    }

    public List<Meter> getAllMeters() {
        return meterRepository.findAll();
    }

    public Meter getMeterById(Long id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Meter not found with id: " + id));
    }

    public Meter getMeterByNumber(String meterNumber) {
        return meterRepository.findByMeterNumber(meterNumber)
                .orElseThrow(() -> new IllegalArgumentException("Meter not found with number: " + meterNumber));
    }

    public Meter updateMeter(Long id, MeterRequest request) {
        Meter meter = getMeterById(id);

        if (request.getLocation() != null && !request.getLocation().isBlank()) {
            meter.setLocation(request.getLocation());
        }
        if (request.getOwner() != null && !request.getOwner().isBlank()) {
            meter.setOwner(request.getOwner());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            meter.setStatus(request.getStatus());
        }

        return meterRepository.save(meter);
    }

    public void deleteMeter(Long id) {
        Meter meter = getMeterById(id);
        meterRepository.delete(meter);
    }

    public MeterReading recordReading(String meterId, MeterReadingRequest request) {
        LocalDateTime timestamp = (request.getTimestamp() != null) ? request.getTimestamp() : LocalDateTime.now();

        MeterReading reading = new MeterReading(
                meterId,
                timestamp,
                request.getConsumption()
        );

        return meterReadingRepository.save(reading);
    }

    public List<MeterReading> getReadingsForMeter(String meterId) {
        return meterReadingRepository.findByMeterIdOrderByTimestampDesc(meterId);
    }

    public List<MeterReading> getAllReadings() {
        return meterReadingRepository.findAll();
    }
}
