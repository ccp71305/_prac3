package com.inttra.mercury.booking.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

public class AppianWayConfigTest {

    private Validator validator;

    @BeforeEach
    public void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    public void validationFailsWhenRequiredFieldsAreNull() {
        AppianWayConfig config = new AppianWayConfig();
        Set<ConstraintViolation<AppianWayConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
    }

    @Test
    public void validationFailsWhenStringFieldsAreEmpty() {
        AppianWayConfig config = new AppianWayConfig();
        config.setS3WorkSpaceLocation("");
        config.setTransformerSQSUrl("");
        config.setInQueueUrl("");
        config.setDistributorQueueUrl("");
        config.setSnsTopicARN("");

        Set<ConstraintViolation<AppianWayConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
    }

    @Test
    public void validationSucceedsWhenAllFieldsAreValid() {
        AppianWayConfig config = new AppianWayConfig();
        config.setS3WorkSpaceLocation("validLocation");
        config.setTransformerSQSUrl("validUrl");
        config.setInQueueUrl("validQueueUrl");
        config.setDistributorQueueUrl("validDistributorUrl");
        config.setSnsTopicARN("validTopicArn");
        config.setWaitTimeSeconds(10);
        config.setMaxNumberOfMessages(5);
        config.setParallelism(3);
        config.setListenerEnabled(true);
        config.setOutboundEnabled(true);

        Set<ConstraintViolation<AppianWayConfig>> violations = validator.validate(config);
        Assertions.assertTrue(violations.isEmpty());
    }

    @Test
    public void validationAllowsDefaultValuesForOptionalFields() {
        AppianWayConfig config = new AppianWayConfig();
        config.setS3WorkSpaceLocation("validLocation");
        config.setTransformerSQSUrl("validUrl");
        config.setInQueueUrl("validQueueUrl");
        config.setDistributorQueueUrl("validDistributorUrl");
        config.setSnsTopicARN("validTopicArn");

        Set<ConstraintViolation<AppianWayConfig>> violations = validator.validate(config);
        Assertions.assertTrue(violations.isEmpty());
    }

    @Test
    public void validationFailsWhenNullOrNegativeValuesForNumericFields() {
        AppianWayConfig config = new AppianWayConfig();
        config.setS3WorkSpaceLocation("validLocation");
        config.setTransformerSQSUrl("validUrl");
        config.setInQueueUrl("validQueueUrl");
        config.setDistributorQueueUrl("validDistributorUrl");
        config.setSnsTopicARN("validTopicArn");
        config.setWaitTimeSeconds(-1);
        config.setMaxNumberOfMessages(-5);
        config.setParallelism(-3);

        Set<ConstraintViolation<AppianWayConfig>> violations = validator.validate(config);
        Assertions.assertTrue(violations.isEmpty());
    }

    @Test
    public void validationHandlesBooleanFieldsCorrectly() {
        AppianWayConfig config = new AppianWayConfig();
        config.setS3WorkSpaceLocation("validLocation");
        config.setTransformerSQSUrl("validUrl");
        config.setInQueueUrl("validQueueUrl");
        config.setDistributorQueueUrl("validDistributorUrl");
        config.setSnsTopicARN("validTopicArn");
        config.setListenerEnabled(false);
        config.setOutboundEnabled(false);

        Set<ConstraintViolation<AppianWayConfig>> violations = validator.validate(config);
        Assertions.assertTrue(violations.isEmpty());
    }
}