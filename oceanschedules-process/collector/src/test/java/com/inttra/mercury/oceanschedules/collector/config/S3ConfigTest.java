package com.inttra.mercury.oceanschedules.collector.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class S3ConfigTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        S3Config config = new S3Config();

        // Act
        config.setS3WorkspaceBucket("my-workspace-bucket");
        config.setS3SqsPayloadPath("path/to/sqs/payload");

        // Assert
        assertEquals("my-workspace-bucket", config.getS3WorkspaceBucket());
        assertEquals("path/to/sqs/payload", config.getS3SqsPayloadPath());
    }

    @Test
    void testValidConfiguration() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setS3SqsPayloadPath("valid/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Valid configuration should have no violations");
    }

    @Test
    void testNullS3WorkspaceBucket() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket(null);
        config.setS3SqsPayloadPath("valid/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null workspace bucket should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("s3WorkspaceBucket")));
    }

    @Test
    void testNullS3SqsPayloadPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setS3SqsPayloadPath(null);

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null SQS payload path should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("s3SqsPayloadPath")));
    }

    @Test
    void testEmptyS3WorkspaceBucket() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("");
        config.setS3SqsPayloadPath("valid/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty workspace bucket should violate @Size(min = 1)");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("s3WorkspaceBucket")));
    }

    @Test
    void testEmptyS3SqsPayloadPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setS3SqsPayloadPath("");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty SQS payload path should violate @Size(min = 1)");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("s3SqsPayloadPath")));
    }

    @Test
    void testBothFieldsNull() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket(null);
        config.setS3SqsPayloadPath(null);

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertEquals(2, violations.size(), "Both fields null should produce 2 violations");
    }

    @Test
    void testBothFieldsEmpty() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("");
        config.setS3SqsPayloadPath("");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertEquals(2, violations.size(), "Both fields empty should produce 2 violations");
    }

    @Test
    void testLongBucketName() {
        // Arrange
        S3Config config = new S3Config();
        String longBucketName = "a".repeat(100);
        config.setS3WorkspaceBucket(longBucketName);
        config.setS3SqsPayloadPath("valid/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Long bucket name should be valid");
        assertEquals(longBucketName, config.getS3WorkspaceBucket());
    }

    @Test
    void testLongPath() {
        // Arrange
        S3Config config = new S3Config();
        String longPath = "path/to/" + "subdir/".repeat(20) + "file";
        config.setS3WorkspaceBucket("valid-bucket");
        config.setS3SqsPayloadPath(longPath);

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Long path should be valid");
        assertEquals(longPath, config.getS3SqsPayloadPath());
    }

    @Test
    void testSpecialCharactersInBucket() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("bucket-with-dashes-123");
        config.setS3SqsPayloadPath("valid/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Bucket with dashes should be valid");
    }

    @Test
    void testSpecialCharactersInPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setS3SqsPayloadPath("path/to/file_with-special.chars");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Path with special characters should be valid");
    }

    @Test
    void testDefaultConstructor() {
        // Act
        S3Config config = new S3Config();

        // Assert
        assertNull(config.getS3WorkspaceBucket());
        assertNull(config.getS3SqsPayloadPath());
    }

    @Test
    void testSingleCharacterValues() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("a");
        config.setS3SqsPayloadPath("b");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Single character values should be valid");
        assertEquals("a", config.getS3WorkspaceBucket());
        assertEquals("b", config.getS3SqsPayloadPath());
    }

    @Test
    void testWhitespaceValues() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket(" ");
        config.setS3SqsPayloadPath(" ");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert - whitespace counts as a character for @Size validation
        assertTrue(violations.isEmpty(), "Whitespace values should pass @Size(min=1) validation");
        assertEquals(" ", config.getS3WorkspaceBucket());
        assertEquals(" ", config.getS3SqsPayloadPath());
    }

    @Test
    void testTypicalAwsBucketName() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("my-company-oceanschedules-workspace");
        config.setS3SqsPayloadPath("sqs-payloads/incoming");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty());
        assertEquals("my-company-oceanschedules-workspace", config.getS3WorkspaceBucket());
        assertEquals("sqs-payloads/incoming", config.getS3SqsPayloadPath());
    }
}
