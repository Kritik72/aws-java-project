package com.techcircle.awsapp.health;

import com.techcircle.awsapp.service.DynamoDbService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.model.TableStatus;

/**
 * Custom Actuator health check for DynamoDB connectivity.
 * Shows up at GET /actuator/health as the "dynamodb" component.
 * Reports DOWN if the table is unreachable, or if it exists but isn't
 * in ACTIVE state yet.
 */
@Component("dynamodb")
public class DynamoDbHealthIndicator implements HealthIndicator {

    private final DynamoDbService dynamoDbService;

    public DynamoDbHealthIndicator(DynamoDbService dynamoDbService) {
        this.dynamoDbService = dynamoDbService;
    }

    @Override
    public Health health() {
        try {
            TableStatus status = dynamoDbService.checkConnectivityAndGetStatus();
            Health.Builder builder = status == TableStatus.ACTIVE ? Health.up() : Health.down();
            return builder.withDetail("tableStatus", status.toString()).build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
