package com.inttra.mercury.shippinginstruction.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link CloudFormationConfig} focusing on validation and mutation.
 */
class CloudFormationConfigTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Missing required fields should yield violations")
    void testMissingRequiredFields() {
        CloudFormationConfig cfg = new CloudFormationConfig();
        Set<ConstraintViolation<CloudFormationConfig>> violations = validator.validate(cfg);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("stackName")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("templateFileResource")));
    }

    @Test
    @DisplayName("Valid config should produce no violations")
    void testValidConfig() {
        CloudFormationConfig cfg = new CloudFormationConfig();
        cfg.setStackName("si-draft-stack");
        cfg.setTemplateFileResource("templates/si-draft.yaml");
        Map<String, String> params = new HashMap<>();
        params.put("BucketName", "si-draft-bucket");
        cfg.setParameters(params);
        Set<ConstraintViolation<CloudFormationConfig>> violations = validator.validate(cfg);
        assertTrue(violations.isEmpty());
        assertEquals("si-draft-stack", cfg.getStackName());
        assertEquals("templates/si-draft.yaml", cfg.getTemplateFileResource());
        assertEquals("si-draft-bucket", cfg.getParameters().get("BucketName"));
    }

    @Test
    @DisplayName("Null parameters map should remain null")
    void testNullParameters() {
        CloudFormationConfig cfg = new CloudFormationConfig();
        cfg.setStackName("stack");
        cfg.setTemplateFileResource("template.yaml");
        cfg.setParameters(null);
        assertNull(cfg.getParameters());
    }
}
