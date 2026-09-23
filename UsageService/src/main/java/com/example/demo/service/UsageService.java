package com.example.demo.service;

import com.example.demo.client.MeterClient;
import com.example.demo.dto.MeterReadingDto;
import com.example.demo.dto.UsageResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsageService {

    private final MeterClient meterClient;

    public UsageService(MeterClient meterClient) {
        this.meterClient = meterClient;
    }

    public UsageResponse getDailyUsage(String meterId) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        List<MeterReadingDto> allReadings = meterClient.getReadingsForMeter(meterId);

        List<MeterReadingDto> filtered = allReadings.stream()
                .filter(r -> r.getTimestamp() != null && r.getTimestamp().isAfter(cutoff))
                .collect(Collectors.toList());

        return buildUsageResponse(meterId, "DAILY (Last 24 Hours)", filtered);
    }

    public UsageResponse getWeeklyUsage(String meterId) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        List<MeterReadingDto> allReadings = meterClient.getReadingsForMeter(meterId);

        List<MeterReadingDto> filtered = allReadings.stream()
                .filter(r -> r.getTimestamp() != null && r.getTimestamp().isAfter(cutoff))
                .collect(Collectors.toList());

        return buildUsageResponse(meterId, "WEEKLY (Last 7 Days)", filtered);
    }

    public UsageResponse getMonthlyUsage(String meterId) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
        List<MeterReadingDto> allReadings = meterClient.getReadingsForMeter(meterId);

        List<MeterReadingDto> filtered = allReadings.stream()
                .filter(r -> r.getTimestamp() != null && r.getTimestamp().isAfter(cutoff))
                .collect(Collectors.toList());

        return buildUsageResponse(meterId, "MONTHLY (Last 30 Days)", filtered);
    }

    public UsageResponse getSummary(String meterId) {
        List<MeterReadingDto> allReadings = meterClient.getReadingsForMeter(meterId);
        return buildUsageResponse(meterId, "SUMMARY (All-Time)", allReadings);
    }

    private UsageResponse buildUsageResponse(String meterId, String period, List<MeterReadingDto> readings) {
        if (readings == null || readings.isEmpty()) {
            return new UsageResponse(meterId, period, 0, 0.0, 0.0, 0.0, 0.0, List.of());
        }

        double total = readings.stream()
                .mapToDouble(r -> (r.getConsumption() != null) ? r.getConsumption() : 0.0)
                .sum();

        double avg = total / readings.size();

        double max = readings.stream()
                .mapToDouble(r -> (r.getConsumption() != null) ? r.getConsumption() : 0.0)
                .max().orElse(0.0);

        double min = readings.stream()
                .mapToDouble(r -> (r.getConsumption() != null) ? r.getConsumption() : 0.0)
                .min().orElse(0.0);

        // Round to 2 decimal places
        total = Math.round(total * 100.0) / 100.0;
        avg = Math.round(avg * 100.0) / 100.0;
        max = Math.round(max * 100.0) / 100.0;
        min = Math.round(min * 100.0) / 100.0;

        return new UsageResponse(
                meterId,
                period,
                readings.size(),
                total,
                avg,
                max,
                min,
                readings
        );
    }
}
