package com.techcircle.awsapp.health;

import com.techcircle.awsapp.service.SqsService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Registers a custom health check under Spring Boot Actuator.
 * Shows up at GET /actuator/health as the "sqs" component.
 *
 * If the queue is unreachable (bad credentials, wrong region, queue
 * doesn't exist, etc.) this reports DOWN and drags overall app health
 * down with it, which is usually what you want for a dependency this
 * central — adjust if that's too strict for your use case.
 */
@Component("sqs")
public class SqsHealthIndicator implements HealthIndicator {

    private final SqsService sqsService;

    public SqsHealthIndicator(SqsService sqsService) {
        this.sqsService = sqsService;
    }

    @Override
    public Health health() {
        try {
            long approxMessages = sqsService.checkConnectivityAndGetApproximateMessageCount();
            return Health.up()
                    .withDetail("approximateNumberOfMessages", approxMessages)
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
