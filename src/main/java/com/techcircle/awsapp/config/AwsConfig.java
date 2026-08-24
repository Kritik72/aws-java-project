package com.techcircle.awsapp.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.SnsClientBuilder;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.SqsClientBuilder;

import java.net.URI;

/**
 * Wires up the AWS SQS, SNS, and DynamoDB clients. Credentials come from the
 * default AWS credential chain (env vars, ~/.aws/credentials, instance/task
 * role, etc.) — nothing is hardcoded here.
 *
 * Add more @Bean methods here as you bring in other AWS services
 * (S3Client, ...).
 */
@Configuration
@EnableConfigurationProperties(AwsProperties.class)
public class AwsConfig {

    @Bean
    public SqsClient sqsClient(AwsProperties awsProperties) {
        SqsClientBuilder builder = SqsClient.builder()
                .region(Region.of(awsProperties.getRegion()))
                .credentialsProvider(DefaultCredentialsProvider.create());

        String endpointOverride = awsProperties.getSqs().getEndpointOverride();
        if (endpointOverride != null && !endpointOverride.isBlank()) {
            // Useful for pointing at LocalStack or another local SQS-compatible endpoint
            builder.endpointOverride(URI.create(endpointOverride));
        }

        return builder.build();
    }

    @Bean
    public SnsClient snsClient(AwsProperties awsProperties) {
        SnsClientBuilder builder = SnsClient.builder()
                .region(Region.of(awsProperties.getRegion()))
                .credentialsProvider(DefaultCredentialsProvider.create());

        String endpointOverride = awsProperties.getSns().getEndpointOverride();
        if (endpointOverride != null && !endpointOverride.isBlank()) {
            builder.endpointOverride(URI.create(endpointOverride));
        }

        return builder.build();
    }

    @Bean
    public DynamoDbClient dynamoDbClient(AwsProperties awsProperties) {
        DynamoDbClientBuilder builder = DynamoDbClient.builder()
                .region(Region.of(awsProperties.getRegion()))
                .credentialsProvider(DefaultCredentialsProvider.create());

        String endpointOverride = awsProperties.getDynamodb().getEndpointOverride();
        if (endpointOverride != null && !endpointOverride.isBlank()) {
            builder.endpointOverride(URI.create(endpointOverride));
        }

        return builder.build();
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        // Enhanced client makes it easy to map Java objects to DynamoDB tables
        // as you add real domain classes later (@DynamoDbBean).
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }
}
