package com.inttra.mercury.oceanschedules.process.aggregator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.aggregator.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.S3Config;
import com.inttra.mercury.oceanschedules.process.aggregator.config.SparkConfig;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class OSAggregatorApplicationTest {

    @TempDir
    Path tempDir;

    private File validConfigFile;
    private File invalidConfigFile;
    private File nonExistentFile;

    @BeforeEach
    void setUp() throws IOException {
        // Create valid config file
        validConfigFile = tempDir.resolve("valid-config.yaml").toFile();
        String validYaml = createValidYamlConfig();
        Files.writeString(validConfigFile.toPath(), validYaml);

        // Create invalid config file (missing required fields)
        invalidConfigFile = tempDir.resolve("invalid-config.yaml").toFile();
        String invalidYaml = "serviceDefinitions: []\n";
        Files.writeString(invalidConfigFile.toPath(), invalidYaml);

        // Non-existent file reference
        nonExistentFile = tempDir.resolve("non-existent.yaml").toFile();
    }

    @Test
    void testMainWithNullArgs() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> OSAggregatorApplication.main(null));
        assertEquals("Must provide at most one configuration file", exception.getMessage());
    }

    @Test
    void testMainWithEmptyArgs() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> OSAggregatorApplication.main(new String[]{}));
        assertEquals("Must provide at most one configuration file", exception.getMessage());
    }

    @Test
    void testMainWithEmptyStringArg() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> OSAggregatorApplication.main(new String[]{""}));
        assertEquals("Must provide at most one configuration file", exception.getMessage());
    }

    @Test
    void testMainWithNullStringArg() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> OSAggregatorApplication.main(new String[]{null}));
        assertEquals("Must provide at most one configuration file", exception.getMessage());
    }

    @Test
    void testMainWithNonExistentFile() {
        // Act & Assert
        assertThrows(FileNotFoundException.class, 
            () -> OSAggregatorApplication.main(new String[]{nonExistentFile.getAbsolutePath()}));
    }

    @Test
    void testMainWithInvalidConfig() {
        // Act & Assert
        Exception exception = assertThrows(ValidationException.class, 
            () -> OSAggregatorApplication.main(new String[]{invalidConfigFile.getAbsolutePath()}));
        assertTrue(exception.getMessage().contains("has"));
        assertTrue(exception.getMessage().contains("errors"));
    }

    @Test
    void testLoadConfigWithValidFile() throws Exception {
        // Arrange
        OceanSchedulesAggregatorConfig expectedConfig = new OceanSchedulesAggregatorConfig();
        expectedConfig.setServiceDefinitions(new ArrayList<>());
        
        S3Config s3Config = new S3Config();
        s3Config.setS3WorkspaceBucket("test-bucket");
        s3Config.setCarrierCurrentPath("current");
        s3Config.setCarrierFullPath("full");
        s3Config.setCarrierDeltaPath("delta");
        expectedConfig.setS3Config(s3Config);

        // Use reflection to call private loadConfig method
        java.lang.reflect.Method method = OSAggregatorApplication.class.getDeclaredMethod(
            "loadConfig", String.class);
        method.setAccessible(true);

        // Act
        OceanSchedulesAggregatorConfig config = 
            (OceanSchedulesAggregatorConfig) method.invoke(null, validConfigFile.getAbsolutePath());

        // Assert
        assertNotNull(config);
        assertNotNull(config.getServiceDefinitions());
        assertNotNull(config.getS3Config());
        assertNotNull(config.getAwsConfig());
        assertNotNull(config.getSparkConfig());
    }

    @Test
    void testLoadConfigWithNonExistentFile() throws Exception {
        // Use reflection to call private loadConfig method
        java.lang.reflect.Method method = OSAggregatorApplication.class.getDeclaredMethod(
            "loadConfig", String.class);
        method.setAccessible(true);

        // Act & Assert
        assertThrows(java.lang.reflect.InvocationTargetException.class, 
            () -> method.invoke(null, nonExistentFile.getAbsolutePath()));
    }

    @Test
    void testValidateConfigWithValidConfig() throws Exception {
        // Arrange
        OceanSchedulesAggregatorConfig config = createValidConfig();

        // Use reflection to call private validateConfig method
        java.lang.reflect.Method method = OSAggregatorApplication.class.getDeclaredMethod(
            "validateConfig", OceanSchedulesAggregatorConfig.class, String.class);
        method.setAccessible(true);

        // Act & Assert - should not throw exception
        assertDoesNotThrow(() -> method.invoke(null, config, "test-config.yaml"));
    }

    @Test
    void testValidateConfigWithInvalidConfig() throws Exception {
        // Arrange
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        // Missing required fields

        // Use reflection to call private validateConfig method
        java.lang.reflect.Method method = OSAggregatorApplication.class.getDeclaredMethod(
            "validateConfig", OceanSchedulesAggregatorConfig.class, String.class);
        method.setAccessible(true);

        // Act & Assert
        assertThrows(java.lang.reflect.InvocationTargetException.class, 
            () -> method.invoke(null, config, "test-config.yaml"));
    }

    @Test
    void testValidateConfigErrorMessageFormat() throws Exception {
        // Arrange
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        
        // Use reflection to call private validateConfig method
        java.lang.reflect.Method method = OSAggregatorApplication.class.getDeclaredMethod(
            "validateConfig", OceanSchedulesAggregatorConfig.class, String.class);
        method.setAccessible(true);

        // Act & Assert
        try {
            method.invoke(null, config, "test-config.yaml");
            fail("Should have thrown ValidationException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause();
            assertTrue(cause instanceof ValidationException);
            String message = cause.getMessage();
            assertTrue(message.contains("test-config.yaml"));
            assertTrue(message.contains("errors"));
        }
    }

    @Test
    void testYamlConfigParsing() throws IOException {
        // Arrange
        ObjectMapper mapper = new ObjectMapper(new com.fasterxml.jackson.dataformat.yaml.YAMLFactory());

        // Act
        OceanSchedulesAggregatorConfig config = mapper.readValue(validConfigFile, OceanSchedulesAggregatorConfig.class);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getServiceDefinitions());
        assertEquals("test-bucket", config.getS3Config().getS3WorkspaceBucket());
        assertEquals("us-east-1", config.getAwsConfig().getRegion());
    }

    @Test
    void testConfigFileWithAllFields() throws IOException {
        // Arrange
        File fullConfigFile = tempDir.resolve("full-config.yaml").toFile();
        String fullYaml = createFullYamlConfig();
        Files.writeString(fullConfigFile.toPath(), fullYaml);
        
        ObjectMapper mapper = new ObjectMapper(new com.fasterxml.jackson.dataformat.yaml.YAMLFactory());

        // Act
        OceanSchedulesAggregatorConfig config = mapper.readValue(fullConfigFile, OceanSchedulesAggregatorConfig.class);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getEventHandlerConfig());
        assertNotNull(config.getEsConfiguration());
    }

    @Test
    void testDnsCacheTtlSetting() {
        // Act
        String ttlBefore = java.security.Security.getProperty("networkaddress.cache.ttl");
        java.security.Security.setProperty("networkaddress.cache.ttl", "30");
        String ttlAfter = java.security.Security.getProperty("networkaddress.cache.ttl");

        // Assert
        assertEquals("30", ttlAfter);
    }

    private OceanSchedulesAggregatorConfig createValidConfig() {
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        
        config.setServiceDefinitions(new ArrayList<>());
        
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

    private String createValidYamlConfig() {
        return """
            serviceDefinitions: []
            
            s3Config:
              s3WorkspaceBucket: test-bucket
              carrierCurrentPath: current
              carrierFullPath: full
              carrierDeltaPath: delta
            
            awsConfig:
              region: us-east-1
              osLoaderQueueUrl: https://sqs.us-east-1.amazonaws.com/123456789/queue
              dynamoSegments: 10
            
            sparkConfig:
              debugMaxToStringFields: "100"
              driverMaxResultSize: 2g
              driverMemory: 4g
              executorMemory: 8g
              hadoopFsS3aAttemptsMaximum: "10"
              hadoopFsS3aFastUpload: "true"
              hadoopValidateOutputSpecs: "false"
              kryoserializerBuffer: 128m
              executorInstance: "2"
              executorCores: "4"
              outputPartitionCount: 10
            """;
    }

    private String createFullYamlConfig() {
        return """
            serviceDefinitions: []
            
            s3Config:
              s3WorkspaceBucket: test-bucket
              carrierCurrentPath: current
              carrierFullPath: full
              carrierDeltaPath: delta
            
            awsConfig:
              region: us-east-1
              osLoaderQueueUrl: https://sqs.us-east-1.amazonaws.com/123456789/queue
              dynamoSegments: 10
            
            sparkConfig:
              debugMaxToStringFields: "100"
              driverMaxResultSize: 2g
              driverMemory: 4g
              executorMemory: 8g
              hadoopFsS3aAttemptsMaximum: "10"
              hadoopFsS3aFastUpload: "true"
              hadoopValidateOutputSpecs: "false"
              kryoserializerBuffer: 128m
              executorInstance: "2"
              executorCores: "4"
              outputPartitionCount: 10
            
            eventHandlerConfig:
              errorQueueUrl: https://sqs.us-east-1.amazonaws.com/123456789/error-queue
            
            esConfiguration:
              service: es
              region: us-east-1
              endpointUrl: https://search-domain.us-east-1.es.amazonaws.com
            """;
    }
}
