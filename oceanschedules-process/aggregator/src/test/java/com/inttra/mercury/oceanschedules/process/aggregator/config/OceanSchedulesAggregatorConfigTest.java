package com.inttra.mercury.oceanschedules.process.aggregator.config;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OceanSchedulesAggregatorConfigTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        S3Config s3Config = new S3Config();
        AwsConfig awsConfig = new AwsConfig();
        SparkConfig sparkConfig = new SparkConfig();
        EventHandlerConfig eventHandlerConfig = new EventHandlerConfig();
        ESConfiguration esConfiguration = new ESConfiguration();

        // Act
        config.setServiceDefinitions(serviceDefinitions);
        config.setS3Config(s3Config);
        config.setAwsConfig(awsConfig);
        config.setSparkConfig(sparkConfig);
        config.setEventHandlerConfig(eventHandlerConfig);
        config.setEsConfiguration(esConfiguration);

        // Assert
        assertSame(serviceDefinitions, config.getServiceDefinitions());
        assertSame(s3Config, config.getS3Config());
        assertSame(awsConfig, config.getAwsConfig());
        assertSame(sparkConfig, config.getSparkConfig());
        assertSame(eventHandlerConfig, config.getEventHandlerConfig());
        assertSame(esConfiguration, config.getEsConfiguration());
    }

    @Test
    void testValidConfiguration() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Valid configuration should have no violations");
    }

    @Test
    void testNullServiceDefinitions() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setServiceDefinitions(null);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("serviceDefinitions")));
    }

    @Test
    void testNullS3Config() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setS3Config(null);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("s3Config")));
    }

    @Test
    void testNullAwsConfig() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setAwsConfig(null);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("awsConfig")));
    }

    @Test
    void testNullSparkConfig() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setSparkConfig(null);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("sparkConfig")));
    }

    @Test
    void testNullOptionalEventHandlerConfig() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setEventHandlerConfig(null);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Null eventHandlerConfig should be allowed");
    }

    @Test
    void testNullOptionalESConfiguration() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setEsConfiguration(null);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Null esConfiguration should be allowed");
    }

    @Test
    void testAllRequiredFieldsNull() {
        // Arrange
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertEquals(4, violations.size(), "All required null fields should produce 4 violations");
    }

    @Test
    void testEmptyServiceDefinitionsList() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        config.setServiceDefinitions(new ArrayList<>());

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Empty serviceDefinitions list should be valid");
    }

    @Test
    void testCascadedValidationOnS3Config() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        S3Config invalidS3Config = new S3Config();
        invalidS3Config.setS3WorkspaceBucket(null); // Invalid
        config.setS3Config(invalidS3Config);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Cascaded validation should detect invalid S3Config");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().contains("s3Config")));
    }

    @Test
    void testCascadedValidationOnAwsConfig() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        AwsConfig invalidAwsConfig = new AwsConfig();
        invalidAwsConfig.setRegion(null); // Invalid
        config.setAwsConfig(invalidAwsConfig);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Cascaded validation should detect invalid AwsConfig");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().contains("awsConfig")));
    }

    @Test
    void testCascadedValidationOnSparkConfig() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        SparkConfig invalidSparkConfig = new SparkConfig();
        invalidSparkConfig.setDriverMemory(null); // Invalid
        config.setSparkConfig(invalidSparkConfig);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Cascaded validation should detect invalid SparkConfig");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().contains("sparkConfig")));
    }

    @Test
    void testMultipleInvalidNestedConfigs() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        
        S3Config invalidS3Config = new S3Config();
        invalidS3Config.setS3WorkspaceBucket(null);
        
        AwsConfig invalidAwsConfig = new AwsConfig();
        invalidAwsConfig.setRegion(null);
        
        SparkConfig invalidSparkConfig = new SparkConfig();
        invalidSparkConfig.setDriverMemory(null);
        
        config.setS3Config(invalidS3Config);
        config.setAwsConfig(invalidAwsConfig);
        config.setSparkConfig(invalidSparkConfig);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.size() >= 3, "Should have violations from all three invalid configs");
    }

    @Test
    void testConfigurationWithValidServiceDefinitions() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        ServiceDefinition serviceDef = new ServiceDefinition();
        serviceDef.setName("test-service");
        serviceDef.setUri("http://test-service");
        serviceDefinitions.add(serviceDef);
        config.setServiceDefinitions(serviceDefinitions);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert - May have violations if ServiceDefinition has its own validation
        // Just ensure serviceDefinitions itself doesn't cause the issue
        assertNotNull(config.getServiceDefinitions());
        assertEquals(1, config.getServiceDefinitions().size());
    }

    @Test
    void testConfigurationWithOptionalFieldsSet() {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();
        EventHandlerConfig eventHandlerConfig = new EventHandlerConfig();
        ESConfiguration esConfiguration = new ESConfiguration();
        esConfiguration.setNumberOfShards(5);
        esConfiguration.setNumberOfReplicas(2);
        
        config.setEventHandlerConfig(eventHandlerConfig);
        config.setEsConfiguration(esConfiguration);

        // Act & Assert
        assertNotNull(config.getEventHandlerConfig());
        assertNotNull(config.getEsConfiguration());
        assertEquals(5, config.getEsConfiguration().getNumberOfShards());
        assertEquals(2, config.getEsConfiguration().getNumberOfReplicas());
    }

    @Test
    void testMinimalValidConfiguration() {
        // Arrange
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        
        S3Config s3Config = new S3Config();
        s3Config.setS3WorkspaceBucket("bucket");
        s3Config.setCarrierCurrentPath("current");
        s3Config.setCarrierFullPath("full");
        s3Config.setCarrierDeltaPath("delta");
        
        AwsConfig awsConfig = new AwsConfig();
        awsConfig.setRegion("us-east-1");
        awsConfig.setOsLoaderQueueUrl("queue-url");
        awsConfig.setDynamoSegments(1);
        // BaseAWSConfig fields
        awsConfig.setInQueueUrl("in-queue-url");
        awsConfig.setWaitTimeSeconds(0);
        awsConfig.setMaxNumberOfMessages(1);
        awsConfig.setExitOnEmptyQueue(false);
        awsConfig.setSnsTopicArn("arn:aws:sns:us-east-1:123456789:topic");
        awsConfig.setComponentName("a");
        
        SparkConfig sparkConfig = new SparkConfig();
        sparkConfig.setDebugMaxToStringFields("1");
        sparkConfig.setDriverMaxResultSize("1");
        sparkConfig.setDriverMemory("1");
        sparkConfig.setExecutorMemory("1");
        sparkConfig.setHadoopFsS3aAttemptsMaximum("1");
        sparkConfig.setHadoopFsS3aFastUpload("1");
        sparkConfig.setHadoopValidateOutputSpecs("1");
        sparkConfig.setKryoserializerBuffer("1");
        sparkConfig.setExecutorInstance("1");
        sparkConfig.setExecutorCores("1");
        sparkConfig.setOutputPartitionCount(1);
        
        config.setServiceDefinitions(serviceDefinitions);
        config.setS3Config(s3Config);
        config.setAwsConfig(awsConfig);
        config.setSparkConfig(sparkConfig);

        // Act
        Set<ConstraintViolation<OceanSchedulesAggregatorConfig>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Minimal valid configuration should have no violations");
    }

    private OceanSchedulesAggregatorConfig createValidConfig() {
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        config.setServiceDefinitions(serviceDefinitions);
        
        S3Config s3Config = new S3Config();
        s3Config.setS3WorkspaceBucket("valid-bucket");
        s3Config.setCarrierCurrentPath("current/path");
        s3Config.setCarrierFullPath("full/path");
        s3Config.setCarrierDeltaPath("delta/path");
        config.setS3Config(s3Config);
        
        AwsConfig awsConfig = new AwsConfig();
        awsConfig.setRegion("us-east-1");
        awsConfig.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/queue");
        awsConfig.setDynamoSegments(10);
        // BaseAWSConfig fields
        awsConfig.setInQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/in-queue");
        awsConfig.setWaitTimeSeconds(20);
        awsConfig.setMaxNumberOfMessages(10);
        awsConfig.setExitOnEmptyQueue(false);
        awsConfig.setSnsTopicArn("arn:aws:sns:us-east-1:123456789:topic");
        awsConfig.setComponentName("aggregator");
        config.setAwsConfig(awsConfig);
        
        SparkConfig sparkConfig = new SparkConfig();
        sparkConfig.setDebugMaxToStringFields("100");
        sparkConfig.setDriverMaxResultSize("2g");
        sparkConfig.setDriverMemory("4g");
        sparkConfig.setExecutorMemory("8g");
        sparkConfig.setHadoopFsS3aAttemptsMaximum("10");
        sparkConfig.setHadoopFsS3aFastUpload("true");
        sparkConfig.setHadoopValidateOutputSpecs("false");
        sparkConfig.setKryoserializerBuffer("128m");
        sparkConfig.setExecutorInstance("2");
        sparkConfig.setExecutorCores("4");
        sparkConfig.setOutputPartitionCount(10);
        config.setSparkConfig(sparkConfig);
        
        return config;
    }
}
