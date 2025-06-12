package com.inttra.mercury.booking.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpotRateConfigTest {

    @Test
    void validationFailsWhenRequiredFieldsAreNull() {
        SpotRateConfig config = new SpotRateConfig();
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<SpotRateConfig>> violations = validator.validate(config);
        assertFalse(violations.isEmpty());
    }

    @Test
    void validationFailsWhenSpotRatesEnabledIsInvalidBoolean() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("invalid");
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<SpotRateConfig>> violations = validator.validate(config);
        assertFalse(violations.isEmpty());
        assertFalse(config.isSpotRatesEnabled());
    }

    @Test
    void validationSucceedsWhenAllRequiredFieldsAreValid() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("true");
        config.setCarrierScacWithIntegration(Map.of("carrier1", "integration1"));
        config.setConnectTimeout(5000);
        config.setReadTimeout(5000);
        SpotRateCarrierConfig spotRateCarrierConfig = new SpotRateCarrierConfig();
        spotRateCarrierConfig.setAuthToken("authToken");
        spotRateCarrierConfig.setContainerTypesURL("http://example.com/containerTypes");
        spotRateCarrierConfig.setSpotRatesURL("http://example.com/spotRates");
        spotRateCarrierConfig.setTermsAndConditionsUrl("http://example.com/terms");
        config.setIntegrationConfig(Map.of("carrier1", spotRateCarrierConfig));

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<SpotRateConfig>> violations = validator.validate(config);
        assertTrue(violations.isEmpty());
    }

    @Test
    void isSpotRatesEnabledReturnsTrueForValidBooleanString() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("true");
        assertTrue(config.isSpotRatesEnabled());
    }

    @Test
    void isSpotRatesEnabledReturnsFalseForInvalidBooleanString() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("invalid");
        assertFalse(config.isSpotRatesEnabled());
    }

    @Test
    void isSpotRatesEnabledReturnsFalseForNullValue() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled(null);
        assertFalse(config.isSpotRatesEnabled());
    }

    @Test
    void gettersAndSettersWorkCorrectly() {
        SpotRateConfig config = new SpotRateConfig();

        config.setSpotRatesEnabled("true");
        config.setCarrierScacWithIntegration(Map.of("carrier1", "integration1"));
        config.setConnectTimeout(3000);
        config.setReadTimeout(4000);
        config.setIntegrationConfig(Map.of("carrier1", new SpotRateCarrierConfig()));

        assertEquals("true", config.getSpotRatesEnabled());
        assertEquals(Map.of("carrier1", "integration1"), config.getCarrierScacWithIntegration());
        assertEquals(3000, config.getConnectTimeout());
        assertEquals(4000, config.getReadTimeout());
        assertEquals(Map.of("carrier1", new SpotRateCarrierConfig()), config.getIntegrationConfig());
    }

    @Test
    void toStringReturnsNonNullString() {
        SpotRateConfig config = new SpotRateConfig();
        config.setSpotRatesEnabled("true");
        config.setCarrierScacWithIntegration(Map.of("carrier1", "integration1"));

        assertNotNull(config.toString());
    }
}