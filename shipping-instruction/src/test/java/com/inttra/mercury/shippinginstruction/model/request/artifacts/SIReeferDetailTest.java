package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.AirFlowUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TemperatureUomType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test for SIReeferDetail class.
 * Covers constructors, builder, field validation, and edge cases.
 */
public class SIReeferDetailTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private Measurement<TemperatureUomType> createTemperatureMeasurement() {
        // Dummy implementation, replace with real test data as needed
        return new Measurement<>();
    }

    private Measurement<AirFlowUomType> createAirFlowMeasurement() {
        // Dummy implementation, replace with real test data as needed
        return new Measurement<>();
    }

    private SIReeferDetail createValidReeferDetail() {
        return SIReeferDetail.builder()
                .inactive(false)
                .temperature(createTemperatureMeasurement())
                .airFlow(createAirFlowMeasurement())
                .temperatureControlInstructions(List.of("Keep below 5C"))
                .build();
    }

    @Test
    @DisplayName("Test all-args constructor and getters")
    void testAllArgsConstructorAndGetters() {
        Measurement<TemperatureUomType> temp = createTemperatureMeasurement();
        Measurement<AirFlowUomType> air = createAirFlowMeasurement();
        List<String> instructions = List.of("Instruction1");
        SIReeferDetail detail = new SIReeferDetail(false, temp, air, instructions);
        assertFalse(detail.getInactive());
        assertEquals(temp, detail.getTemperature());
        assertEquals(air, detail.getAirFlow());
        assertEquals(instructions, detail.getTemperatureControlInstructions());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilderPattern() {
        SIReeferDetail detail = createValidReeferDetail();
        assertNotNull(detail);
        assertFalse(detail.getInactive());
        assertNotNull(detail.getTemperature());
        assertNotNull(detail.getAirFlow());
        assertNotNull(detail.getTemperatureControlInstructions());
    }

    @Test
    @DisplayName("Test null fields allowed")
    void testNullFieldsAllowed() {
        SIReeferDetail detail = new SIReeferDetail();
        detail.setInactive(null);
        detail.setTemperature(null);
        detail.setAirFlow(null);
        detail.setTemperatureControlInstructions(null);
        Set<ConstraintViolation<SIReeferDetail>> violations = validator.validate(detail);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "1", "@", "#", " Test ", "\tTest\t", "Test\n", "Información español", "Information français", "情報日本語", "信息中文", "Informação português", "Bilgi türkçe"})
    @DisplayName("Test temperatureControlInstructions with special/edge characters and languages")
    void testTemperatureControlInstructionsSpecialCharacters(String value) {
        SIReeferDetail detail = createValidReeferDetail();
        detail.setTemperatureControlInstructions(List.of(value));
        Set<ConstraintViolation<SIReeferDetail>> violations = validator.validate(detail);
        assertTrue(violations.isEmpty());
    }
}
