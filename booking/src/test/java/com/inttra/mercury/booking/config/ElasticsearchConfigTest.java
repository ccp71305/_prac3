package com.inttra.mercury.booking.config;

import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ElasticsearchConfigTest {

    @Test
    void validationFailsWhenEndpointUrlIsNull() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl(null);

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<ElasticsearchConfig>> violations = validator.validate(config);
        assertFalse(violations.isEmpty());
    }

    @Test
    void validationFailsWhenEndpointUrlIsEmpty() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl("");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<ElasticsearchConfig>> violations = validator.validate(config);
        assertFalse(violations.isEmpty());
    }

    @Test
    void validationSucceedsWhenAllRequiredFieldsAreValid() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl("http://valid-url.com");
        config.setRegion("us-east-1");
        config.setUsername("user");
        config.setPassword("password");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<ElasticsearchConfig>> violations = validator.validate(config);
        assertTrue(violations.isEmpty());
    }

    @Test
    void defaultValuesAreSetCorrectly() {
        ElasticsearchConfig config = new ElasticsearchConfig();

        assertEquals(3, config.getNumberOfShards());
        assertEquals(1, config.getNumberOfReplicas());
        assertFalse(config.isIndexingEnabled());
        assertEquals(3000, config.getConnTimeoutMillis());
        assertEquals(3000, config.getReadTimeoutMillis());
        assertEquals(3, config.getMaxRetries());
        assertEquals(ElasticsearchSupport.AWS_SERVICE_NAME, config.getService());
    }

    @Test
    void gettersAndSettersWorkCorrectly() {
        ElasticsearchConfig config = new ElasticsearchConfig();

        config.setEndpointUrl("http://example.com");
        config.setRegion("us-west-2");
        config.setService("custom-service");
        config.setUsername("admin");
        config.setPassword("secret");
        config.setNumberOfShards(5);
        config.setNumberOfReplicas(2);
        config.setIndexingEnabled(true);
        config.setConnTimeoutMillis(5000);
        config.setReadTimeoutMillis(4000);
        config.setMaxRetries(4);

        assertEquals("http://example.com", config.getEndpointUrl());
        assertEquals("us-west-2", config.getRegion());
        assertEquals("custom-service", config.getService());
        assertEquals("admin", config.getUsername());
        assertEquals("secret", config.getPassword());
        assertEquals(5, config.getNumberOfShards());
        assertEquals(2, config.getNumberOfReplicas());
        assertTrue(config.isIndexingEnabled());
        assertEquals(5000, config.getConnTimeoutMillis());
        assertEquals(4000, config.getReadTimeoutMillis());
        assertEquals(4, config.getMaxRetries());
    }

    @Test
    void toStringReturnsNonNullString() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl("http://example.com");
        config.setRegion("us-west-2");

        assertNotNull(config.toString());
    }
}