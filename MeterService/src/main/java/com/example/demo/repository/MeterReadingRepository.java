package com.example.demo.repository;

import com.example.demo.model.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {
    List<MeterReading> findByMeterIdOrderByTimestampDesc(String meterId);
    List<MeterReading> findByMeterId(String meterId);
}
