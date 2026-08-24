package com.techcircle.awsapp.service;

import com.techcircle.awsapp.config.AwsProperties;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.GetTopicAttributesRequest;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

/**
 * Thin wrapper around SnsClient. Expand as you add real functionality
 * (message attributes, FIFO topics, subscription management, etc.).
 */
@Service
public class SnsService {

    private final SnsClient snsClient;
    private final AwsProperties awsProperties;

    public SnsService(SnsClient snsClient, AwsProperties awsProperties) {
        this.snsClient = snsClient;
        this.awsProperties = awsProperties;
    }

    public String publish(String message) {
        String topicArn = requireTopicArn();
        PublishResponse response = snsClient.publish(
                PublishRequest.builder()
                        .topicArn(topicArn)
                        .message(message)
                        .build());
        return response.messageId();
    }

    /**
     * Cheap connectivity check used by the health indicator: fetches the
     * topic's attributes. Throws if the topic is unreachable or misconfigured.
     */
    public void checkConnectivity() {
        String topicArn = requireTopicArn();
        snsClient.getTopicAttributes(
                GetTopicAttributesRequest.builder()
                        .topicArn(topicArn)
                        .build());
    }

    private String requireTopicArn() {
        String topicArn = awsProperties.getSns().getTopicArn();
        if (topicArn == null || topicArn.isBlank()) {
            throw new IllegalStateException(
                    "aws.sns.topic-arn is not configured. Set AWS_SNS_TOPIC_ARN or update application.yml.");
        }
        return topicArn;
    }
}
