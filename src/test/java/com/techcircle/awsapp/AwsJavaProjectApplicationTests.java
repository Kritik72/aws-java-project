package com.techcircle.awsapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * Smoke test: verifies the Spring context loads. All AWS clients are mocked
 * so this doesn't require real AWS credentials to run in CI.
 */
@SpringBootTest
class AwsJavaProjectApplicationTests {

    @MockBean
    private SqsClient sqsClient;

    @MockBean
    private SnsClient snsClient;

    @MockBean
    private DynamoDbClient dynamoDbClient;

    @Test
    void contextLoads() {
    }
}
