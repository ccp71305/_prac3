package com.inttra.mercury.oceanschedules.process.aggregator.config;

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
        config.setCarrierCurrentPath("carrier/current");
        config.setCarrierFullPath("carrier/full");
        config.setCarrierDeltaPath("carrier/delta");
        config.setMergedSchedulesPath("merged/schedules");

        // Assert
        assertEquals("my-workspace-bucket", config.getS3WorkspaceBucket());
        assertEquals("carrier/current", config.getCarrierCurrentPath());
        assertEquals("carrier/full", config.getCarrierFullPath());
        assertEquals("carrier/delta", config.getCarrierDeltaPath());
        assertEquals("merged/schedules", config.getMergedSchedulesPath());
    }

    @Test
    void testValidConfiguration() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");
        config.setMergedSchedulesPath("merged/path");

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
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null workspace bucket should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("s3WorkspaceBucket")));
    }

    @Test
    void testEmptyS3WorkspaceBucket() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty workspace bucket should violate @Size(min = 1)");
    }

    @Test
    void testNullCarrierCurrentPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath(null);
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null carrierCurrentPath should violate @NotNull");
    }

    @Test
    void testEmptyCarrierCurrentPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty carrierCurrentPath should violate @Size(min = 1)");
    }

    @Test
    void testNullCarrierFullPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath(null);
        config.setCarrierDeltaPath("delta/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null carrierFullPath should violate @NotNull");
    }

    @Test
    void testEmptyCarrierFullPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("");
        config.setCarrierDeltaPath("delta/path");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty carrierFullPath should violate @Size(min = 1)");
    }

    @Test
    void testNullCarrierDeltaPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath(null);

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null carrierDeltaPath should violate @NotNull");
    }

    @Test
    void testEmptyCarrierDeltaPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty carrierDeltaPath should violate @Size(min = 1)");
    }

    @Test
    void testNullMergedSchedulesPath() {
        // Arrange - mergedSchedulesPath is nullable
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");
        config.setMergedSchedulesPath(null);

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Null mergedSchedulesPath should be allowed");
    }

    @Test
    void testEmptyMergedSchedulesPath() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("current/path");
        config.setCarrierFullPath("full/path");
        config.setCarrierDeltaPath("delta/path");
        config.setMergedSchedulesPath("");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty mergedSchedulesPath should violate @Size(min = 1)");
    }

    @Test
    void testAllRequiredFieldsNull() {
        // Arrange
        S3Config config = new S3Config();

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertEquals(4, violations.size(), "All required null fields should produce 4 violations");
    }

    @Test
    void testMinimalValidConfiguration() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("a");
        config.setCarrierCurrentPath("b");
        config.setCarrierFullPath("c");
        config.setCarrierDeltaPath("d");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Minimal valid configuration should have no violations");
    }

    @Test
    void testPathsWithSlashes() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("oceanschedules-workspace");
        config.setCarrierCurrentPath("carrier/schedules/current/");
        config.setCarrierFullPath("carrier/schedules/full/");
        config.setCarrierDeltaPath("carrier/schedules/delta/");
        config.setMergedSchedulesPath("merged/schedules/output/");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testPathsWithoutTrailingSlashes() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("oceanschedules-workspace");
        config.setCarrierCurrentPath("carrier/schedules/current");
        config.setCarrierFullPath("carrier/schedules/full");
        config.setCarrierDeltaPath("carrier/schedules/delta");
        config.setMergedSchedulesPath("merged/schedules/output");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testBucketNamingConventions() {
        // Arrange
        S3Config config = new S3Config();
        config.setCarrierCurrentPath("current");
        config.setCarrierFullPath("full");
        config.setCarrierDeltaPath("delta");

        // Test various valid bucket names
        String[] validBuckets = {
            "my-bucket",
            "my.bucket",
            "my-bucket-123",
            "oceanschedules-workspace-prod"
        };

        for (String bucket : validBuckets) {
            config.setS3WorkspaceBucket(bucket);
            Set<ConstraintViolation<S3Config>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "Bucket name " + bucket + " should be valid");
        }
    }

    @Test
    void testSpecialCharactersInPaths() {
        // Arrange
        S3Config config = new S3Config();
        config.setS3WorkspaceBucket("valid-bucket");
        config.setCarrierCurrentPath("carrier_schedules/current-2024");
        config.setCarrierFullPath("carrier_schedules/full-2024");
        config.setCarrierDeltaPath("carrier_schedules/delta-2024");
        config.setMergedSchedulesPath("merged_schedules/output-2024");

        // Act
        Set<ConstraintViolation<S3Config>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty());
    }
}
