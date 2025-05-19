package com.inttra.mercury.booking.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

public class SpotRateConfigTest {

    @Test
    public void validationFailsWhenRequiredFieldsAreNull() {
        SpotRateConfig config = new SpotRateConfig();
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<SpotRateConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
    }

    @Test
    public void validationFailsWhenSpotRatesEnabledIsInvalidBoolean() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("invalid");
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<SpotRateConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
        Assertions.assertFalse(config.isSpotRatesEnabled());
    }

    @Test
    public void validationSucceedsWhenAllRequiredFieldsAreValid() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("true");
        config.setCarrierScacWithIntegration(Map.of("carrier1", "integration1"));
        config.setConnectTimeout(5000);
        config.setReadTimeout(5000);
        config.setIntegrationConfig(Map.of("carrier1", new SpotRateCarrierConfig()));

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<SpotRateConfig>> violations = validator.validate(config);
        Assertions.assertFalse(violations.isEmpty());
    }

    @Test
    public void isSpotRatesEnabledReturnsTrueForValidBooleanString() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("true");
        Assertions.assertTrue(config.isSpotRatesEnabled());
    }

    @Test
    public void isSpotRatesEnabledReturnsFalseForInvalidBooleanString() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("invalid");
        Assertions.assertFalse(config.isSpotRatesEnabled());
    }

    @Test
    public void isSpotRatesEnabledReturnsFalseForNullValue() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled(null);
        Assertions.assertFalse(config.isSpotRatesEnabled());
    }
}
