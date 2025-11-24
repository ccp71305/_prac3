package com.inttra.mercury.shippinginstruction.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ESConfiguration} covering:
 * 1. Default values for numeric and boolean fields
 * 2. Validation constraints for required endpoint field (@NotNull + @NotEmpty)
 * 3. Mutation of optional properties
 * 4. Boundary / edge style validation for empty string vs null
 */
class ESConfigurationTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Default values should match expected initial state")
    void testDefaultValues() {
        ESConfiguration cfg = new ESConfiguration();
        // endpointUrl must be provided, leaving null should produce violations later
        assertEquals(3, cfg.getNumberOfShards(), "Default shard count should be 3");
        assertEquals(1, cfg.getNumberOfReplicas(), "Default replica count should be 1");
        assertFalse(cfg.isIndexingEnabled(), "Indexing should be disabled by default");
        assertEquals(3000, cfg.getConnTimeoutMillis(), "Default connection timeout should be 3000ms");
        assertEquals(3000, cfg.getReadTimeoutMillis(), "Default read timeout should be 3000ms");
        assertEquals(3, cfg.getMaxRetries(), "Default max retries should be 3");
    }

    @Test
    @DisplayName("Validation should flag null endpointUrl")
    void testValidationNullEndpoint() {
        ESConfiguration cfg = new ESConfiguration();
        cfg.setEndpointUrl(null); // explicit for clarity
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(cfg);
        assertFalse(violations.isEmpty(), "Violations expected when endpointUrl is null");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("endpointUrl")),
                "endpointUrl should be referenced in violations");
    }

    @Test
    @DisplayName("Validation should flag empty endpointUrl string")
    void testValidationEmptyEndpoint() {
        ESConfiguration cfg = new ESConfiguration();
        cfg.setEndpointUrl("");
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(cfg);
        assertFalse(violations.isEmpty(), "Violations expected when endpointUrl is empty");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("endpointUrl")),
                "endpointUrl should be referenced in violations");
    }

    @Test
    @DisplayName("Mutating optional properties should store values")
    void testMutationOfOptionalProperties() {
        ESConfiguration cfg = new ESConfiguration();
        cfg.setEndpointUrl("https://example-es.local");
        cfg.setRegion("us-east-1");
        cfg.setService("es-service");
        cfg.setUsername("user");
        cfg.setPassword("pass");
        cfg.setIndexingEnabled(true);
        cfg.setConnTimeoutMillis(1500);
        cfg.setReadTimeoutMillis(2500);
        cfg.setMaxRetries(5);
        assertEquals("https://example-es.local", cfg.getEndpointUrl());
        assertEquals("us-east-1", cfg.getRegion());
        assertEquals("es-service", cfg.getService());
        assertEquals("user", cfg.getUsername());
        assertEquals("pass", cfg.getPassword());
        assertTrue(cfg.isIndexingEnabled());
        assertEquals(1500, cfg.getConnTimeoutMillis());
        assertEquals(2500, cfg.getReadTimeoutMillis());
        assertEquals(5, cfg.getMaxRetries());
    }

    @Test
    @DisplayName("Valid configuration should produce no violations")
    void testValidConfiguration() {
        ESConfiguration cfg = new ESConfiguration();
        cfg.setEndpointUrl("https://valid-endpoint");
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(cfg);
        assertTrue(violations.isEmpty(), "No violations expected for valid endpointUrl");
    }

    @Test
    @DisplayName("Whitespace endpointUrl should pass NotEmpty but remain stored")
    void testWhitespaceEndpoint() {
        ESConfiguration cfg = new ESConfiguration();
        cfg.setEndpointUrl("   ");
        Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(cfg);
        assertTrue(violations.isEmpty(), "Whitespace is technically not empty so passes NotEmpty");
        assertEquals("   ", cfg.getEndpointUrl());
    }

    @Test
    @DisplayName("Equals, hashCode, toString should behave consistently")
    void testObjectMethods() {
        ESConfiguration a = new ESConfiguration();
        ESConfiguration b = new ESConfiguration();
        a.setEndpointUrl("https://same");
        b.setEndpointUrl("https://same");
        assertEquals(a, b, "Objects with same field values should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Hash codes should match for equal objects");
        String ts = a.toString();
        assertTrue(ts.contains("same"), "toString should include endpointUrl value");
    }

    @Test
    @DisplayName("Simple performance test: multiple validations remain fast")
    void testPerformanceValidation() {
        long start = System.currentTimeMillis();
        for (int i = 0; i < 500; i++) {
            ESConfiguration cfg = new ESConfiguration();
            cfg.setEndpointUrl("https://endpoint-" + i);
            Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(cfg);
            assertTrue(violations.isEmpty());
        }
        long duration = System.currentTimeMillis() - start;
        assertTrue(duration < 1500, "Validation loop should complete quickly");
    }

    @Test
    @DisplayName("Thread safety: parallel object creation does not throw")
    void testThreadSafety() throws InterruptedException {
        int threads = 10;
        Thread[] arr = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            final int idx = i;
            arr[i] = new Thread(() -> {
                ESConfiguration cfg = new ESConfiguration();
                cfg.setEndpointUrl("https://parallel-" + idx);
                Set<ConstraintViolation<ESConfiguration>> violations = validator.validate(cfg);
                assertTrue(violations.isEmpty());
            });
            arr[i].start();
        }
        for (Thread t : arr) {
            t.join();
        }
    }
}
