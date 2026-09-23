package com.example.demo.controller;

import com.example.demo.dto.MeterReadingRequest;
import com.example.demo.dto.MeterRequest;
import com.example.demo.model.Meter;
import com.example.demo.model.MeterReading;
import com.example.demo.service.MeterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/meters")
public class MeterController {

    private final MeterService meterService;

    public MeterController(MeterService meterService) {
        this.meterService = meterService;
    }

    @PostMapping
    public ResponseEntity<?> registerMeter(@Valid @RequestBody MeterRequest request) {
        try {
            Meter meter = meterService.registerMeter(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(meter);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<Meter>> getAllMeters() {
        return ResponseEntity.ok(meterService.getAllMeters());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMeterById(@PathVariable Long id) {
        try {
            Meter meter = meterService.getMeterById(id);
            return ResponseEntity.ok(meter);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/number/{meterNumber}")
    public ResponseEntity<?> getMeterByNumber(@PathVariable String meterNumber) {
        try {
            Meter meter = meterService.getMeterByNumber(meterNumber);
            return ResponseEntity.ok(meter);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMeter(@PathVariable Long id, @RequestBody MeterRequest request) {
        try {
            Meter updated = meterService.updateMeter(id, request);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeter(@PathVariable Long id) {
        try {
            meterService.deleteMeter(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Meter deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PostMapping("/{meterId}/readings")
    public ResponseEntity<?> addReading(
            @PathVariable String meterId,
            @Valid @RequestBody MeterReadingRequest request) {
        try {
            MeterReading reading = meterService.recordReading(meterId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(reading);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/{meterId}/readings")
    public ResponseEntity<List<MeterReading>> getReadingsForMeter(@PathVariable String meterId) {
        return ResponseEntity.ok(meterService.getReadingsForMeter(meterId));
    }

    @GetMapping("/readings")
    public ResponseEntity<List<MeterReading>> getAllReadings() {
        return ResponseEntity.ok(meterService.getAllReadings());
    }
}
