package com.nanoguard.web;

import com.nanoguard.service.ChaosService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AppController {

    private final JdbcTemplate jdbcTemplate;
    private final ChaosService chaosService;

    public AppController(JdbcTemplate jdbcTemplate, ChaosService chaosService) {
        this.jdbcTemplate = jdbcTemplate;
        this.chaosService = chaosService;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        long dbDelayMs = chaosService.getDbDelayMs();
        if (dbDelayMs > 0) {
            jdbcTemplate.queryForObject("SELECT SLEEP(?)", Double.class, dbDelayMs / 1000.0);
        }

        Integer dbOk = jdbcTemplate.queryForObject("SELECT 1", Integer.class);

        return Map.of(
                "status", "ok",
                "db", dbOk != null && dbOk == 1 ? "ok" : "unknown",
                "chaos", Map.of(
                        "latencyMs", chaosService.getLatencyMs(),
                        "errorRate", chaosService.getErrorRate(),
                        "dbDelayMs", chaosService.getDbDelayMs(),
                        "memoryMb", chaosService.getMemoryMb()
                )
        );
    }
}
