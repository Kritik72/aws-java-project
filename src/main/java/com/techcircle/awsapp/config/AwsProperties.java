package com.techcircle.awsapp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the "aws.*" properties from application.yml.
 */
@ConfigurationProperties(prefix = "aws")
public class AwsProperties {

    private String region;
    private final Sqs sqs = new Sqs();
    private final Sns sns = new Sns();
    private final Dynamodb dynamodb = new Dynamodb();

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Sqs getSqs() {
        return sqs;
    }

    public Sns getSns() {
        return sns;
    }

    public Dynamodb getDynamodb() {
        return dynamodb;
    }

    public static class Sqs {
        private String queueUrl;
        private String endpointOverride;

        public String getQueueUrl() {
            return queueUrl;
        }

        public void setQueueUrl(String queueUrl) {
            this.queueUrl = queueUrl;
        }

        public String getEndpointOverride() {
            return endpointOverride;
        }

        public void setEndpointOverride(String endpointOverride) {
            this.endpointOverride = endpointOverride;
        }
    }

    public static class Sns {
        private String topicArn;
        private String endpointOverride;

        public String getTopicArn() {
            return topicArn;
        }

        public void setTopicArn(String topicArn) {
            this.topicArn = topicArn;
        }

        public String getEndpointOverride() {
            return endpointOverride;
        }

        public void setEndpointOverride(String endpointOverride) {
            this.endpointOverride = endpointOverride;
        }
    }

    public static class Dynamodb {
        private String tableName;
        private String endpointOverride;

        public String getTableName() {
            return tableName;
        }

        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        public String getEndpointOverride() {
            return endpointOverride;
        }

        public void setEndpointOverride(String endpointOverride) {
            this.endpointOverride = endpointOverride;
        }
    }
}
