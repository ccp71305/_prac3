package com.inttra.mercury.oceanschedules.process.aggregator.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AwsConfigTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        AwsConfig config = new AwsConfig();

        // Act
        config.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/queue");
        config.setRegion("us-east-1");
        config.setDynamoSegments(10);

        // Assert
        assertEquals("https://sqs.us-east-1.amazonaws.com/123456789/queue", config.getOsLoaderQueueUrl());
        assertEquals("us-east-1", config.getRegion());
        assertEquals(10, config.getDynamoSegments());
    }

    @Test
    void testValidConfiguration() {
        // Arrange
        AwsConfig config = createValidConfig();

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Valid configuration should have no violations");
    }

    @Test
    void testNullOsLoaderQueueUrl() {
        // Arrange
        AwsConfig config = new AwsConfig();
        config.setOsLoaderQueueUrl(null);
        config.setRegion("us-east-1");
        config.setDynamoSegments(5);

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null osLoaderQueueUrl should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("osLoaderQueueUrl")));
    }

    @Test
    void testEmptyOsLoaderQueueUrl() {
        // Arrange
        AwsConfig config = new AwsConfig();
        config.setOsLoaderQueueUrl("");
        config.setRegion("us-east-1");
        config.setDynamoSegments(5);

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty osLoaderQueueUrl should violate @Size(min = 1)");
    }

    @Test
    void testNullRegion() {
        // Arrange
        AwsConfig config = new AwsConfig();
        config.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/queue");
        config.setRegion(null);
        config.setDynamoSegments(5);

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null region should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("region")));
    }

    @Test
    void testEmptyRegion() {
        // Arrange
        AwsConfig config = new AwsConfig();
        config.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/queue");
        config.setRegion("");
        config.setDynamoSegments(5);

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty region should violate @NotEmpty");
    }

    @Test
    void testNullDynamoSegments() {
        // Arrange
        AwsConfig config = new AwsConfig();
        config.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/queue");
        config.setRegion("us-east-1");
        config.setDynamoSegments(null);

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null dynamoSegments should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("dynamoSegments")));
    }

    @Test
    void testVariousRegions() {
        // Arrange & Act & Assert
        String[] regions = {"us-east-1", "us-west-2", "eu-west-1", "ap-southeast-1"};
        for (String region : regions) {
            AwsConfig config = createValidConfig();
            config.setOsLoaderQueueUrl("https://sqs." + region + ".amazonaws.com/queue");
            config.setRegion(region);

            Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "Region " + region + " should be valid");
        }
    }

    @Test
    void testDynamoSegmentsRange() {
        // Arrange & Act & Assert
        Integer[] validSegments = {1, 5, 10, 100, 1000};
        for (Integer segments : validSegments) {
            AwsConfig config = createValidConfig();
            config.setDynamoSegments(segments);

            Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "DynamoSegments " + segments + " should be valid");
        }
    }

    @Test
    void testMinimalValidConfiguration() {
        // Arrange
        AwsConfig config = new AwsConfig();
        config.setOsLoaderQueueUrl("a");
        config.setRegion("a");
        config.setDynamoSegments(1);
        // BaseAWSConfig minimal fields
        config.setInQueueUrl("a");
        config.setWaitTimeSeconds(0);
        config.setMaxNumberOfMessages(1);
        config.setExitOnEmptyQueue(false);
        config.setSnsTopicArn("a");
        config.setComponentName("a");

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Minimal valid configuration should have no violations");
    }

    @Test
    void testAllFieldsNull() {
        // Arrange
        AwsConfig config = new AwsConfig();

        // Act
        Set<ConstraintViolation<AwsConfig>> violations = validator.validate(config);

        // Assert
        assertEquals(9, violations.size(), "All null fields should produce 9 violations (3 from AwsConfig + 6 from BaseAWSConfig)");
    }

    @Test
    void testInheritanceFromBaseAWSConfig() {
        // Arrange
        AwsConfig config = new AwsConfig();

        // Assert
        assertTrue(config instanceof com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig,
                "AwsConfig should extend BaseAWSConfig");
    }

    private AwsConfig createValidConfig() {
        AwsConfig config = new AwsConfig();
        config.setRegion("us-east-1");
        config.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/queue");
        config.setDynamoSegments(10);
        // BaseAWSConfig fields
        config.setInQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/in-queue");
        config.setWaitTimeSeconds(20);
        config.setMaxNumberOfMessages(10);
        config.setExitOnEmptyQueue(false);
        config.setSnsTopicArn("arn:aws:sns:us-east-1:123456789:topic");
        config.setComponentName("aggregator");
        return config;
    }
}
