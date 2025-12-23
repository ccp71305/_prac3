package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test for Country class.
 * Covers constructor, builder, field validation, equals/hashCode, and edge cases.
 */
public class CountryTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private Country createValidCountry() {
        return Country.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("US")
                .countryName("United States")
                .build();
    }

    @Test
    @DisplayName("Test all-args constructor and getters")
    void testAllArgsConstructorAndGetters() {
        Country country = new Country(CountryCodeType.ISO, "CA", "Canada");
        assertEquals(CountryCodeType.ISO, country.getCountryCodeType());
        assertEquals("CA", country.getCountryCodeValue());
        assertEquals("Canada", country.getCountryName());
    }

    @Test
    @DisplayName("Test no-args constructor and setters")
    void testNoArgsConstructorAndSetters() {
        Country country = new Country();
        country.setCountryCodeType(CountryCodeType.ISO);
        country.setCountryCodeValue("MX");
        country.setCountryName("Mexico");
        assertEquals(CountryCodeType.ISO, country.getCountryCodeType());
        assertEquals("MX", country.getCountryCodeValue());
        assertEquals("Mexico", country.getCountryName());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilderPattern() {
        Country country = Country.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("FR")
                .countryName("France")
                .build();
        assertEquals(CountryCodeType.ISO, country.getCountryCodeType());
        assertEquals("FR", country.getCountryCodeValue());
        assertEquals("France", country.getCountryName());
    }

    @ParameterizedTest
    @EnumSource(CountryCodeType.class)
    @DisplayName("Test all CountryCodeType enum values")
    void testAllCountryCodeTypeEnumValues(CountryCodeType type) {
        Country country = createValidCountry();
        country.setCountryCodeType(type);
        assertEquals(type, country.getCountryCodeType());
    }

    @Test
    @DisplayName("Test countryName max length validation")
    void testCountryNameMaxLength() {
        String longName = "A".repeat(71);
        Country country = createValidCountry();
        country.setCountryName(longName);
        Set<ConstraintViolation<Country>> violations = validator.validate(country);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("countryName")));
    }

    @Test
    @DisplayName("Test valid country passes validation")
    void testValidCountryPassesValidation() {
        Country country = createValidCountry();
        Set<ConstraintViolation<Country>> violations = validator.validate(country);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test null fields allowed except countryName")
    void testNullFieldsAllowed() {
        Country country = new Country(null, null, null);
        Set<ConstraintViolation<Country>> violations = validator.validate(country);
        // Only countryName has @Size constraint, but null is allowed
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test equals, hashCode, toString")
    void testObjectMethods() {
        Country c1 = createValidCountry();
        Country c2 = createValidCountry();
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertTrue(c1.toString().contains("United States"));
    }

    @Test
    @DisplayName("Test countryName edge cases: empty, whitespace, unicode")
    void testCountryNameEdgeCases() {
        Country country = createValidCountry();
        country.setCountryName("");
        Set<ConstraintViolation<Country>> violations = validator.validate(country);
        assertTrue(violations.isEmpty());

        country.setCountryName(" ");
        violations = validator.validate(country);
        assertTrue(violations.isEmpty());

        country.setCountryName("信息中文");
        violations = validator.validate(country);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "1", "@", "#", " Test ", "\tTest\t", "Test\n", "Información español", "Information français", "情報日本語", "信息中文", "Informação português", "Bilgi türkçe"})
    @DisplayName("Test countryName with special/edge characters and languages")
    void testCountryNameSpecialCharacters(String name) {
        Country country = createValidCountry();
        country.setCountryName(name);
        Set<ConstraintViolation<Country>> violations = validator.validate(country);
        assertTrue(violations.isEmpty());
    }
}
