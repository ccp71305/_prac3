package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CBKCustomerEquipmentBuilder reefer details methods.
 * Tests populateReeferDetails and all associated private methods via protected method.
 */
class CBKCustomerEquipBldrReeferTest {

    private TestCBKCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
        piBREquipmentType = new PIBREquipmentType();
        equipmentType = new EquipmentType();
    }

    // ==================== Tests for populateReeferDetails - Null/Empty Scenarios ====================

    @Test
    void testPopulateReeferDetails_WithNullReeferDetails_ShouldNotPopulate() {
        equipmentType.setReeferDetails(null);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyReeferDetails_ShouldNotPopulate() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    // ==================== Tests for getTemperature - Temperature Scenarios ====================

    @Test
    void testPopulateReeferDetails_WithCelsiusTemperature_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertEquals(new BigDecimal("5.0"), piBREquipmentType.getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithFahrenheitTemperature_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("FAH");
        temperature.setValue("41.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.FAH, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertEquals(new BigDecimal("41.0"), piBREquipmentType.getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithNegativeTemperature_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("-18.5");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(new BigDecimal("-18.5"), piBREquipmentType.getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithNullTemperature_ShouldNotPopulateTemperature() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setTemperature(null);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyTemperatureUOM_ShouldNotPopulateTemperature() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    @Test
    void testPopulateReeferDetails_WithNullTemperatureUOM_ShouldNotPopulateTemperature() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM(null);
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyTemperatureValue_ShouldNotPopulateTemperature() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    @Test
    void testPopulateReeferDetails_WithNullTemperatureValue_ShouldNotPopulateTemperature() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue(null);
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    @Test
    void testPopulateReeferDetails_WithInvalidTemperatureValue_ShouldHandleException() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("invalid");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // Should create reefer details with temperature UOM but no value due to exception
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertNull(piBREquipmentType.getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithUnknownTemperatureUOM_ShouldPopulateWithoutUOM() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("KEL"); // Unknown UOM
        temperature.setValue("273.15");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // Should create temperature with value but no UOM mapping
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertNull(piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertEquals(new BigDecimal("273.15"), piBREquipmentType.getReeferDetails().getTemperature().getValue());
    }

    // ==================== Tests for getAirFlow - AirFlow Scenarios ====================

    @Test
    void testPopulateReeferDetails_WithCBFAirFlow_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CFT");
        airFlow.setValue("150");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBF, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertEquals(new BigDecimal("150"), piBREquipmentType.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithCBMAirFlow_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CBM");
        airFlow.setValue("100");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBM, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertEquals(new BigDecimal("100"), piBREquipmentType.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithNullAirFlow_ShouldNotPopulateAirFlow() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        reeferDetails.setAirFlow(null);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getAirFlow());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyAirFlowUOM_ShouldNotSetUOM() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("");
        airFlow.setValue("150");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // Should create air flow but without UOM
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertNull(piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyAirFlowValue_ShouldNotSetValue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CFT");
        airFlow.setValue("");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // When value is empty, neither UOM nor value is set (both must be present)
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertNull(piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertNull(piBREquipmentType.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithInvalidAirFlowValue_ShouldHandleException() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CFT");
        airFlow.setValue("invalid");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // Should create air flow with UOM but no value due to exception
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBF, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertNull(piBREquipmentType.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    void testPopulateReeferDetails_WithUnknownAirFlowUOM_ShouldNotSetUOM() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("UNKNOWN");
        airFlow.setValue("150");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // Should create air flow with value but no UOM mapping
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertNull(piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertEquals(new BigDecimal("150"), piBREquipmentType.getReeferDetails().getAirFlow().getValue());
    }

    // ==================== Tests for getTemperatureControlInstructions ====================

    @Test
    void testPopulateReeferDetails_WithSingleInstruction_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<String> instructions = new ArrayList<>();
        instructions.add("Keep temperature stable");
        reeferDetails.getTemperatureControlInstructions().addAll(instructions);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals("Keep temperature stable", piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
    }

    @Test
    void testPopulateReeferDetails_WithMultipleInstructions_ShouldConcatenateWithSpace() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<String> instructions = new ArrayList<>();
        instructions.add("Keep temperature stable");
        instructions.add("Monitor regularly");
        instructions.add("Contact if issues");
        reeferDetails.getTemperatureControlInstructions().addAll(instructions);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals("Keep temperature stable Monitor regularly Contact if issues", 
                piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyInstructionsList_ShouldNotPopulateInstructions() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        // Empty list
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
    }

    @Test
    void testPopulateReeferDetails_WithNullInstructionsList_ShouldNotPopulateInstructions() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        // Default list is empty, not null
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
    }

    // ==================== Tests for Combined Temperature and AirFlow ====================

    @Test
    void testPopulateReeferDetails_WithBothTemperatureAndAirFlow_ShouldPopulateBoth() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CFT");
        airFlow.setValue("150");
        reeferDetails.setAirFlow(airFlow);
        
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertEquals(TemperatureUOMTypeValues.CEL, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertEquals(AirFlowUOMTypeValues.CBF, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
    }

    @Test
    void testPopulateReeferDetails_WithAllFields_ShouldPopulateAll() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("FAH");
        temperature.setValue("32.0");
        reeferDetails.setTemperature(temperature);
        
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CBM");
        airFlow.setValue("200");
        reeferDetails.setAirFlow(airFlow);
        
        List<String> instructions = new ArrayList<>();
        instructions.add("Handle with care");
        instructions.add("Maintain cold chain");
        reeferDetails.getTemperatureControlInstructions().addAll(instructions);
        
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
        assertEquals(TemperatureUOMTypeValues.FAH, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertEquals(AirFlowUOMTypeValues.CBM, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertEquals("Handle with care Maintain cold chain", 
                piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
    }

    // Test implementation will be continued in next part due to size...

    /**
     * Concrete implementation of CBKCustomerEquipmentBuilder for testing purposes
     */
    private static class TestCBKCustomerEquipmentBuilder extends CBKCustomerEquipmentBuilder {
        @Override
        protected PIBREquipmentsType getEquipment(List<EquipmentType> bkHarmEquipmentTypeList) {
            PIBREquipmentsType result = new PIBREquipmentsType();
            if (bkHarmEquipmentTypeList != null && !bkHarmEquipmentTypeList.isEmpty()) {
                for (EquipmentType equipmentType : bkHarmEquipmentTypeList) {
                    PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
                    result.getEquipment().add(piBREquipmentType);
                }
            }
            return result;
        }
    }
}
