package com.techcircle.awsapp.health;

import com.techcircle.awsapp.service.SnsService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom Actuator health check for SNS connectivity.
 * Shows up at GET /actuator/health as the "sns" component.
 */
@Component("sns")
public class SnsHealthIndicator implements HealthIndicator {

    private final SnsService snsService;

    public SnsHealthIndicator(SnsService snsService) {
        this.snsService = snsService;
    }

    @Override
    public Health health() {
        try {
            snsService.checkConnectivity();
            return Health.up().build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
