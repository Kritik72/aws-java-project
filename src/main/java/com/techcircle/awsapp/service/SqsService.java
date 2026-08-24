package com.techcircle.awsapp.service;

import com.techcircle.awsapp.config.AwsProperties;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueAttributesRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.util.List;

/**
 * Thin wrapper around SqsClient. Expand this as you add real functionality
 * (batch sends, a background consumer loop, dead-letter handling, etc.).
 */
@Service
public class SqsService {

    private final SqsClient sqsClient;
    private final AwsProperties awsProperties;

    public SqsService(SqsClient sqsClient, AwsProperties awsProperties) {
        this.sqsClient = sqsClient;
        this.awsProperties = awsProperties;
    }

    public String sendMessage(String body) {
        String queueUrl = requireQueueUrl();
        SendMessageResponse response = sqsClient.sendMessage(
                SendMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .messageBody(body)
                        .build());
        return response.messageId();
    }

    /**
     * Polls the queue once (short-poll, up to 5 messages) and deletes each
     * message it receives, returning the bodies it read. Good enough for a
     * demo "receive" button on the web page; for real consumers prefer
     * long-polling with a dedicated background listener instead of an
     * on-demand HTTP call.
     */
    public List<String> receiveAndDeleteMessages() {
        String queueUrl = requireQueueUrl();
        List<Message> messages = sqsClient.receiveMessage(
                ReceiveMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .maxNumberOfMessages(5)
                        .waitTimeSeconds(1)
                        .build()).messages();

        return messages.stream()
                .map(message -> {
                    sqsClient.deleteMessage(
                            DeleteMessageRequest.builder()
                                    .queueUrl(queueUrl)
                                    .receiptHandle(message.receiptHandle())
                                    .build());
                    return message.body();
                })
                .toList();
    }

    /**
     * Cheap connectivity check used by the health indicator: asks SQS for the
     * queue's ApproximateNumberOfMessages attribute. Throws if the queue is
     * unreachable or misconfigured.
     */
    public long checkConnectivityAndGetApproximateMessageCount() {
        String queueUrl = requireQueueUrl();
        var response = sqsClient.getQueueAttributes(
                GetQueueAttributesRequest.builder()
                        .queueUrl(queueUrl)
                        .attributeNames(List.of(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES))
                        .build());
        String value = response.attributes().get(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES);
        return value != null ? Long.parseLong(value) : 0L;
    }

    private String requireQueueUrl() {
        String queueUrl = awsProperties.getSqs().getQueueUrl();
        if (queueUrl == null || queueUrl.isBlank()) {
            throw new IllegalStateException(
                    "aws.sqs.queue-url is not configured. Set AWS_SQS_QUEUE_URL or update application.yml.");
        }
        return queueUrl;
    }
}
