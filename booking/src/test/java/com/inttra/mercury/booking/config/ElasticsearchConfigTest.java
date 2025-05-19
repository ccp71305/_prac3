package com.inttra.mercury.booking.config;

import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Set;

public class ElasticsearchConfigTest {
    @Test
    public void validationFailsWhenEndpointUrlIsNull() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl(null);

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<ElasticsearchConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
    }

    @Test
    public void validationFailsWhenEndpointUrlIsEmpty() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl("");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<ElasticsearchConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
    }

    @Test
    public void validationSucceedsWhenAllRequiredFieldsAreValid() {
        ElasticsearchConfig config = new ElasticsearchConfig();
        config.setEndpointUrl("http://valid-url.com");
        config.setRegion("us-east-1");
        config.setUsername("user");
        config.setPassword("password");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<ElasticsearchConfig>> violations = validator.validate(config);
        Assertions.assertTrue(violations.isEmpty());
    }

    @Test
    public void defaultValuesAreSetCorrectly() {
        ElasticsearchConfig config = new ElasticsearchConfig();

        Assertions.assertEquals(3, config.getNumberOfShards());
        Assertions.assertEquals(1, config.getNumberOfReplicas());
        Assertions.assertFalse(config.isIndexingEnabled());
        Assertions.assertEquals(3000, config.getConnTimeoutMillis());
        Assertions.assertEquals(3000, config.getReadTimeoutMillis());
        Assertions.assertEquals(3, config.getMaxRetries());
        Assertions.assertEquals(ElasticsearchSupport.AWS_SERVICE_NAME, config.getService());
    }
    
}
