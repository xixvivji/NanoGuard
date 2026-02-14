package com.nanoguard.web;

import com.nanoguard.service.ChaosService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/chaos")
public class ChaosController {

    private final ChaosService chaosService;

    public ChaosController(ChaosService chaosService) {
        this.chaosService = chaosService;
    }

    @PostMapping("/latency")
    public Map<String, Object> setLatency(@RequestParam(defaultValue = "0") @Min(0) long ms) {
        chaosService.setLatencyMs(ms);
        return Map.of("latencyMs", chaosService.getLatencyMs());
    }

    @PostMapping("/error-rate")
    public Map<String, Object> setErrorRate(
            @RequestParam(defaultValue = "0")
            @DecimalMin("0.0")
            @DecimalMax("1.0")
            double value
    ) {
        chaosService.setErrorRate(value);
        return Map.of("errorRate", chaosService.getErrorRate());
    }

    @PostMapping("/db-delay")
    public Map<String, Object> setDbDelay(@RequestParam(defaultValue = "0") @Min(0) long ms) {
        chaosService.setDbDelayMs(ms);
        return Map.of("dbDelayMs", chaosService.getDbDelayMs());
    }

    @PostMapping("/memory")
    public Map<String, Object> setMemory(@RequestParam(defaultValue = "0") @Min(0) int mb) {
        int applied = chaosService.applyMemoryLoad(mb);
        return Map.of("memoryMb", applied);
    }

    @PostMapping("/reset")
    public Map<String, Object> reset() {
        chaosService.reset();
        return Map.of(
                "latencyMs", chaosService.getLatencyMs(),
                "errorRate", chaosService.getErrorRate(),
                "dbDelayMs", chaosService.getDbDelayMs(),
                "memoryMb", chaosService.getMemoryMb()
        );
    }
}
