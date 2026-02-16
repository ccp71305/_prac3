package com.inttra.mercury.oceanschedules.process.aggregator.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SparkConfigTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        SparkConfig config = new SparkConfig();

        // Act
        config.setDebugMaxToStringFields("100");
        config.setDriverMaxResultSize("2g");
        config.setDriverMemory("4g");
        config.setExecutorMemory("8g");
        config.setHadoopFsS3aAttemptsMaximum("10");
        config.setHadoopFsS3aFastUpload("true");
        config.setHadoopValidateOutputSpecs("false");
        config.setKryoserializerBuffer("128m");
        config.setExecutorInstance("2");
        config.setExecutorCores("4");
        config.setOutputPartitionCount(10);
        config.setTempDir("/tmp/spark");
        config.setApiSchedulesTable("ocean_schedules");

        // Assert
        assertEquals("100", config.getDebugMaxToStringFields());
        assertEquals("2g", config.getDriverMaxResultSize());
        assertEquals("4g", config.getDriverMemory());
        assertEquals("8g", config.getExecutorMemory());
        assertEquals("10", config.getHadoopFsS3aAttemptsMaximum());
        assertEquals("true", config.getHadoopFsS3aFastUpload());
        assertEquals("false", config.getHadoopValidateOutputSpecs());
        assertEquals("128m", config.getKryoserializerBuffer());
        assertEquals("2", config.getExecutorInstance());
        assertEquals("4", config.getExecutorCores());
        assertEquals(10, config.getOutputPartitionCount());
        assertEquals("/tmp/spark", config.getTempDir());
        assertEquals("ocean_schedules", config.getApiSchedulesTable());
    }

    @Test
    void testValidConfiguration() {
        // Arrange
        SparkConfig config = createValidConfig();

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Valid configuration should have no violations");
    }

    @Test
    void testNullDebugMaxToStringFields() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setDebugMaxToStringFields(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("debugMaxToStringFields")));
    }

    @Test
    void testEmptyDebugMaxToStringFields() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setDebugMaxToStringFields("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullDriverMaxResultSize() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setDriverMaxResultSize(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("driverMaxResultSize")));
    }

    @Test
    void testEmptyDriverMaxResultSize() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setDriverMaxResultSize("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullDriverMemory() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setDriverMemory(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("driverMemory")));
    }

    @Test
    void testEmptyDriverMemory() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setDriverMemory("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullExecutorMemory() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setExecutorMemory(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("executorMemory")));
    }

    @Test
    void testEmptyExecutorMemory() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setExecutorMemory("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullHadoopFsS3aAttemptsMaximum() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setHadoopFsS3aAttemptsMaximum(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("hadoopFsS3aAttemptsMaximum")));
    }

    @Test
    void testEmptyHadoopFsS3aAttemptsMaximum() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setHadoopFsS3aAttemptsMaximum("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullHadoopFsS3aFastUpload() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setHadoopFsS3aFastUpload(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("hadoopFsS3aFastUpload")));
    }

    @Test
    void testEmptyHadoopFsS3aFastUpload() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setHadoopFsS3aFastUpload("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullHadoopValidateOutputSpecs() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setHadoopValidateOutputSpecs(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("hadoopValidateOutputSpecs")));
    }

    @Test
    void testEmptyHadoopValidateOutputSpecs() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setHadoopValidateOutputSpecs("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullKryoserializerBuffer() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setKryoserializerBuffer(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("kryoserializerBuffer")));
    }

    @Test
    void testEmptyKryoserializerBuffer() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setKryoserializerBuffer("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullExecutorInstance() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setExecutorInstance(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("executorInstance")));
    }

    @Test
    void testEmptyExecutorInstance() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setExecutorInstance("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullExecutorCores() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setExecutorCores(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("executorCores")));
    }

    @Test
    void testEmptyExecutorCores() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setExecutorCores("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
    }

    @Test
    void testNullOutputPartitionCount() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setOutputPartitionCount(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("outputPartitionCount")));
    }

    @Test
    void testOutputPartitionCountZero() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setOutputPartitionCount(0);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "OutputPartitionCount of 0 should violate @Min(1)");
    }

    @Test
    void testOutputPartitionCountNegative() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setOutputPartitionCount(-1);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Negative OutputPartitionCount should violate @Min(1)");
    }

    @Test
    void testOutputPartitionCountMinimum() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setOutputPartitionCount(1);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "OutputPartitionCount of 1 should be valid");
    }

    @Test
    void testNullOptionalFields() {
        // Arrange - tempDir and apiSchedulesTable are nullable
        SparkConfig config = createValidConfig();
        config.setTempDir(null);
        config.setApiSchedulesTable(null);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Null optional fields should be allowed");
    }

    @Test
    void testEmptyOptionalFields() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setTempDir("");
        config.setApiSchedulesTable("");

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Empty optional fields should be allowed");
    }

    @Test
    void testAllRequiredFieldsNull() {
        // Arrange
        SparkConfig config = new SparkConfig();

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        // 10 @NotNull string fields + 1 @NotNull integer field = 11 violations
        assertEquals(11, violations.size(), "All required null fields should produce 11 violations");
    }

    @Test
    void testMemorySizeFormats() {
        // Arrange
        SparkConfig config = createValidConfig();
        
        // Test various memory formats
        String[] memFormats = {"512m", "1g", "2048m", "4G", "8g"};
        
        for (String format : memFormats) {
            config.setDriverMemory(format);
            config.setExecutorMemory(format);
            Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "Memory format " + format + " should be valid");
        }
    }

    @Test
    void testBooleanStringValues() {
        // Arrange
        SparkConfig config = createValidConfig();
        
        // Test boolean string values
        String[] boolValues = {"true", "false", "TRUE", "FALSE"};
        
        for (String value : boolValues) {
            config.setHadoopFsS3aFastUpload(value);
            config.setHadoopValidateOutputSpecs(value);
            Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "Boolean string " + value + " should be valid");
        }
    }

    @Test
    void testNumericStringValues() {
        // Arrange
        SparkConfig config = createValidConfig();
        
        // Test numeric string values
        String[] numValues = {"1", "2", "5", "10", "100"};
        
        for (String value : numValues) {
            config.setDebugMaxToStringFields(value);
            config.setHadoopFsS3aAttemptsMaximum(value);
            config.setExecutorInstance(value);
            config.setExecutorCores(value);
            Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "Numeric string " + value + " should be valid");
        }
    }

    @Test
    void testLargeOutputPartitionCount() {
        // Arrange
        SparkConfig config = createValidConfig();
        config.setOutputPartitionCount(1000);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Large partition count should be valid");
    }

    @Test
    void testMinimalValidConfiguration() {
        // Arrange
        SparkConfig config = new SparkConfig();
        config.setDebugMaxToStringFields("1");
        config.setDriverMaxResultSize("1");
        config.setDriverMemory("1");
        config.setExecutorMemory("1");
        config.setHadoopFsS3aAttemptsMaximum("1");
        config.setHadoopFsS3aFastUpload("1");
        config.setHadoopValidateOutputSpecs("1");
        config.setKryoserializerBuffer("1");
        config.setExecutorInstance("1");
        config.setExecutorCores("1");
        config.setOutputPartitionCount(1);

        // Act
        Set<ConstraintViolation<SparkConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Minimal valid configuration should have no violations");
    }

    private SparkConfig createValidConfig() {
        SparkConfig config = new SparkConfig();
        config.setDebugMaxToStringFields("100");
        config.setDriverMaxResultSize("2g");
        config.setDriverMemory("4g");
        config.setExecutorMemory("8g");
        config.setHadoopFsS3aAttemptsMaximum("10");
        config.setHadoopFsS3aFastUpload("true");
        config.setHadoopValidateOutputSpecs("false");
        config.setKryoserializerBuffer("128m");
        config.setExecutorInstance("2");
        config.setExecutorCores("4");
        config.setOutputPartitionCount(10);
        config.setTempDir("/tmp/spark");
        config.setApiSchedulesTable("ocean_schedules");
        return config;
    }
}
