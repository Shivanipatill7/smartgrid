package com.example.demo.controller;

import com.example.demo.dto.UsageResponse;
import com.example.demo.service.UsageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usage")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping("/{meterId}/daily")
    public ResponseEntity<UsageResponse> getDailyUsage(@PathVariable String meterId) {
        return ResponseEntity.ok(usageService.getDailyUsage(meterId));
    }

    @GetMapping("/{meterId}/weekly")
    public ResponseEntity<UsageResponse> getWeeklyUsage(@PathVariable String meterId) {
        return ResponseEntity.ok(usageService.getWeeklyUsage(meterId));
    }

    @GetMapping("/{meterId}/monthly")
    public ResponseEntity<UsageResponse> getMonthlyUsage(@PathVariable String meterId) {
        return ResponseEntity.ok(usageService.getMonthlyUsage(meterId));
    }

    @GetMapping("/{meterId}/summary")
    public ResponseEntity<UsageResponse> getSummary(@PathVariable String meterId) {
        return ResponseEntity.ok(usageService.getSummary(meterId));
    }
}
