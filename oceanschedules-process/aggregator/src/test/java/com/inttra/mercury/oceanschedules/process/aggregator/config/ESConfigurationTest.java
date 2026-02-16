package com.inttra.mercury.oceanschedules.process.aggregator.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ESConfigurationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        ESConfiguration config = new ESConfiguration();

        // Act
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");
        config.setRegion("us-east-1");
        config.setService("es");
        config.setUsername("admin");
        config.setPassword("password");
        config.setNumberOfShards(5);
        config.setNumberOfReplicas(2);
        config.setIndexingEnabled(true);
        config.setConnTimeoutMillis(5000);
        config.setReadTimeoutMillis(10000);
        config.setMaxRetries(5);

        // Assert
        assertEquals("https://search-domain.us-east-1.es.amazonaws.com", config.getEndpointUrl());
        assertEquals("us-east-1", config.getRegion());
        assertEquals("es", config.getService());
        assertEquals("admin", config.getUsername());
        assertEquals("password", config.getPassword());
        assertEquals(5, config.getNumberOfShards());
        assertEquals(2, config.getNumberOfReplicas());
        assertTrue(config.isIndexingEnabled());
        assertEquals(5000, config.getConnTimeoutMillis());
        assertEquals(10000, config.getReadTimeoutMillis());
        assertEquals(5, config.getMaxRetries());
    }

    @Test
    void testDefaultValues() {
        // Arrange
        ESConfiguration config = new ESConfiguration();

        // Assert - test default values
        assertEquals(3, config.getNumberOfShards());
        assertEquals(1, config.getNumberOfReplicas());
        assertFalse(config.isIndexingEnabled());
        assertEquals(3000, config.getConnTimeoutMillis());
        assertEquals(3000, config.getReadTimeoutMillis());
        assertEquals(3, config.getMaxRetries());
    }

    @Test
    void testValidConfiguration() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");
        config.setRegion("us-east-1");
        config.setService("es");

        // Act
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Valid configuration should have no violations");
    }

    @Test
    void testNullEndpointUrl() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl(null);
        config.setRegion("us-east-1");

        // Act
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Null endpointUrl should violate @NotNull");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("endpointUrl")));
    }

    @Test
    void testEmptyEndpointUrl() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("");
        config.setRegion("us-east-1");

        // Act
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(config);

        // Assert
        assertFalse(violations.isEmpty(), "Empty endpointUrl should violate @NotEmpty");
    }

    @Test
    void testNullableFields() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");
        config.setRegion(null);
        config.setService(null);
        config.setUsername(null);
        config.setPassword(null);

        // Act
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty(), "Nullable fields should not cause violations");
    }

    @Test
    void testConfigurationWithAuth() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");
        config.setRegion("us-east-1");
        config.setUsername("elasticuser");
        config.setPassword("securepassword");

        // Act
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(config);

        // Assert
        assertTrue(violations.isEmpty());
        assertEquals("elasticuser", config.getUsername());
        assertEquals("securepassword", config.getPassword());
    }

    @Test
    void testConfigurationWithoutAuth() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");
        config.setRegion("us-east-1");

        // Assert
        assertNull(config.getUsername());
        assertNull(config.getPassword());
    }

    @Test
    void testIndexingEnabledToggle() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");

        // Act & Assert
        assertFalse(config.isIndexingEnabled(), "Default should be false");

        config.setIndexingEnabled(true);
        assertTrue(config.isIndexingEnabled());

        config.setIndexingEnabled(false);
        assertFalse(config.isIndexingEnabled());
    }

    @Test
    void testTimeoutConfigurations() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");

        // Test various timeout values
        config.setConnTimeoutMillis(1000);
        config.setReadTimeoutMillis(2000);

        // Assert
        assertEquals(1000, config.getConnTimeoutMillis());
        assertEquals(2000, config.getReadTimeoutMillis());
    }

    @Test
    void testShardAndReplicaConfiguration() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");

        // Test various shard/replica combinations
        config.setNumberOfShards(10);
        config.setNumberOfReplicas(5);

        // Assert
        assertEquals(10, config.getNumberOfShards());
        assertEquals(5, config.getNumberOfReplicas());
    }

    @Test
    void testMaxRetriesConfiguration() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");

        // Test different retry values
        config.setMaxRetries(10);
        assertEquals(10, config.getMaxRetries());

        config.setMaxRetries(1);
        assertEquals(1, config.getMaxRetries());

        config.setMaxRetries(0);
        assertEquals(0, config.getMaxRetries());
    }

    @Test
    void testImplementsElasticSearchServiceConfig() {
        // Arrange
        ESConfiguration config = new ESConfiguration();

        // Assert
        assertTrue(config instanceof com.inttra.mercury.config.ElasticSearchServiceConfig,
                "ESConfiguration should implement ElasticSearchServiceConfig");
    }

    @Test
    void testVariousEndpointUrlFormats() {
        // Arrange & Act & Assert
        String[] validUrls = {
            "https://search-domain.us-east-1.es.amazonaws.com",
            "https://localhost:9200",
            "http://elasticsearch:9200",
            "https://vpc-domain-random.us-west-2.es.amazonaws.com"
        };

        for (String url : validUrls) {
            ESConfiguration config = new ESConfiguration();
            config.setEndpointUrl(url);

            Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(config);
            assertTrue(violations.isEmpty(), "URL " + url + " should be valid");
        }
    }

    @Test
    void testRegionConfiguration() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");

        // Test various AWS regions
        String[] regions = {"us-east-1", "us-west-2", "eu-west-1", "ap-southeast-1"};
        for (String region : regions) {
            config.setRegion(region);
            assertEquals(region, config.getRegion());
        }
    }

    @Test
    void testServiceConfiguration() {
        // Arrange
        ESConfiguration config = new ESConfiguration();
        config.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");

        // Test different service names
        config.setService("es");
        assertEquals("es", config.getService());

        config.setService("elasticsearch");
        assertEquals("elasticsearch", config.getService());
    }
}
