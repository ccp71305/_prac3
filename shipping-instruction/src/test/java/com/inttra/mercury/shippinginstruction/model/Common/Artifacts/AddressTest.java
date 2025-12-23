package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive tests for {@link Address}.
 */
class AddressTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private Address.AddressBuilder minimalBuilder() {
        return Address.builder()
                .unstructuredAddress01("A")
                .unstructuredAddress02("B")
                .unstructuredAddress03("C")
                .unstructuredAddress04("D")
                .street01("Street1")
                .street02("Street2")
                .city("City")
                .state("State")
                .postalCode("12345")
                .country(Country.builder()
                        .countryCodeType(null)
                        .countryCodeValue("US")
                        .countryName("United States")
                        .build());
    }

    @Test
    @DisplayName("Test valid Address has no violations")
    void testValidAddress() {
        Address address = minimalBuilder().build();
        Set<ConstraintViolation<Address>> violations = validator.validate(address);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "12345678901234567890123456789012345"})
    @DisplayName("Test unstructuredAddress01 boundary values")
    void testUnstructuredAddress01Boundary(String value) {
        Address address = minimalBuilder().unstructuredAddress01(value).build();
        Set<ConstraintViolation<Address>> violations = validator.validate(address);
        assertTrue(value.length() <= 35 ? violations.isEmpty() : violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("unstructuredAddress01")));
    }

    @Test
    @DisplayName("Test unstructuredAddress01 exceeds max size")
    void testUnstructuredAddress01ExceedsMax() {
        Address address = minimalBuilder().unstructuredAddress01("A".repeat(36)).build();
        Set<ConstraintViolation<Address>> violations = validator.validate(address);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("unstructuredAddress01")));
    }

    @Test
    @DisplayName("Test all fields at max size")
    void testAllFieldsAtMaxSize() {
        Address address = Address.builder()
            .unstructuredAddress01("A".repeat(35))
            .unstructuredAddress02("B".repeat(35))
            .unstructuredAddress03("C".repeat(35))
            .unstructuredAddress04("D".repeat(35))
            .street01("E".repeat(35))
            .street02("F".repeat(35))
            .city("G".repeat(35))
            .state("H".repeat(35))
            .postalCode("1".repeat(17))
            .country(Country.builder()
                .countryCodeType(null)
                .countryCodeValue("US")
                .countryName("United States")
                .build())
            .build();
        Set<ConstraintViolation<Address>> violations = validator.validate(address);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test postalCode exceeds max size")
    void testPostalCodeExceedsMax() {
        Address address = minimalBuilder().postalCode("1".repeat(18)).build();
        Set<ConstraintViolation<Address>> violations = validator.validate(address);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("postalCode")));
    }

    @Test
    @DisplayName("Test null country is allowed")
    void testNullCountryAllowed() {
        Address address = minimalBuilder().country(null).build();
        Set<ConstraintViolation<Address>> violations = validator.validate(address);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test builder and toString/equals/hashCode")
    void testBuilderAndObjectMethods() {
        Address a1 = minimalBuilder().build();
        Address a2 = minimalBuilder().build();
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertTrue(a1.toString().contains("unstructuredAddress01"));
    }
}
