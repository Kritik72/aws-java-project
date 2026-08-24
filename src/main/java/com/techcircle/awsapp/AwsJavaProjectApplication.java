package com.techcircle.awsapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Add more @Configuration / @Service / @RestController classes
 * as you build out functionality — this scaffold just wires up AWS SQS
 * connectivity and health checks so you have a solid base to extend.
 */
@SpringBootApplication
public class AwsJavaProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(AwsJavaProjectApplication.class, args);
    }
}
