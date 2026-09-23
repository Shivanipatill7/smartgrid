package com.example.demo.service;

import com.example.demo.dto.AlertRequest;
import com.example.demo.model.Alert;
import com.example.demo.repository.AlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public Alert createAlert(AlertRequest request) {
        Alert alert = new Alert(
                request.getMeterId(),
                request.getThreshold(),
                request.getActualConsumption(),
                request.getMessage(),
                request.getStatus()
        );
        return alertRepository.save(alert);
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    public Alert getAlertById(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with id: " + id));
    }

    public List<Alert> getAlertsByMeterId(String meterId) {
        return alertRepository.findByMeterIdOrderByCreatedAtDesc(meterId);
    }

    public List<Alert> getAlertsByStatus(String status) {
        return alertRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public Alert resolveAlert(Long id) {
        Alert alert = getAlertById(id);
        alert.setStatus("RESOLVED");
        return alertRepository.save(alert);
    }
}
