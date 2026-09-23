package com.example.demo.client;

import com.example.demo.dto.MeterReadingDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "METER-SERVICE")
public interface MeterClient {

    @GetMapping("/meters/{meterId}/readings")
    List<MeterReadingDto> getReadingsForMeter(@PathVariable("meterId") String meterId);
}
