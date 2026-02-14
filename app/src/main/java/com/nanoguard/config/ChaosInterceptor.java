package com.nanoguard.config;

import com.nanoguard.service.ChaosService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class ChaosInterceptor implements HandlerInterceptor {

    private final ChaosService chaosService;

    public ChaosInterceptor(ChaosService chaosService) {
        this.chaosService = chaosService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        long delay = chaosService.getLatencyMs();
        if (delay > 0) {
            Thread.sleep(delay);
        }

        double errorRate = chaosService.getErrorRate();
        if (errorRate > 0 && ThreadLocalRandom.current().nextDouble() < errorRate) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Injected failure");
            return false;
        }

        return true;
    }
}
