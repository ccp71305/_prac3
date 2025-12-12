package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CBKCustomerEquipmentBuilder reefer parties functionality.
 * Tests populateReeferDetails with ReeferParties scenarios.
 * Batch 2 of comprehensive reefer details tests.
 */
class CBKCustEquipBldrReeferPartyTest {

    private TestCBKCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
        piBREquipmentType = new PIBREquipmentType();
        equipmentType = new EquipmentType();
    }

    // ==================== Tests for ReeferParties - Basic Scenarios ====================

    @Test
    void testPopulateReeferDetails_WithNullEquipmentHaulage_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        equipmentType.setEquipmentHaulage(null);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    @Test
    void testPopulateReeferDetails_WithNullHaulagePoint_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        // No haulage points added
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyHaulagePointList_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        // Empty list
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    @Test
    void testPopulateReeferDetails_WithNullHaulageAddress_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        haulagePoint.setHaulageAddress(null);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    @Test
    void testPopulateReeferDetails_WithNullRole_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole(null);
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    // ==================== Tests for ReeferParties - SUBCONTRACTOR Role ====================

    @Test
    void testPopulateReeferDetails_WithSubcontractorRole_ShouldPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty());
    }

    @Test
    void testPopulateReeferDetails_WithNonSubcontractorRole_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("SHIPPER");
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyRole_ShouldNotPopulateReeferParties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("");
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties());
    }

    // ==================== Tests for ReeferParties - DUNS Number ====================

    @Test
    void testPopulateReeferDetails_WithDUNSNumber_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("DUNSNumber");
        partyIdentifier.setValue("123456789");
        partyType.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty());
        assertEquals("123456789", piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getPassThroughCode());
    }

    @Test
    void testPopulateReeferDetails_WithPassThroughCode_ShouldPopulateCorrectly() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("PassThroughCode");
        partyIdentifier.setValue("PTC12345");
        partyType.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty());
        assertEquals("PTC12345", piBREquipmentType.getReeferDetails().getReeferParties().getParty().getPassThroughCode());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }

    @Test
    void testPopulateReeferDetails_WithEmptyPartyIdentifierList_ShouldPopulateReeferPartyWithoutIdentifiers() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        // Empty party identifier list
        
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getPassThroughCode());
    }

    @Test
    void testPopulateReeferDetails_WithNullPartyIdentifierValue_ShouldNotPopulateIdentifiers() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("DUNSNumber");
        partyIdentifier.setValue(null);
        partyType.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }

    @Test
    void testPopulateReeferDetails_WithNullFirstPartyIdentifier_ShouldNotPopulateIdentifiers() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        
        partyType.getPartyIdentifier().add(null);
        
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }

    @Test
    void testPopulateReeferDetails_WithUnknownIdentifierType_ShouldNotPopulateIdentifiers() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("UnknownType");
        partyIdentifier.setValue("12345");
        partyType.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
        assertNull(piBREquipmentType.getReeferDetails().getReeferParties().getParty().getPassThroughCode());
    }

    // ==================== Tests for Multiple Haulage Points ====================

    @Test
    void testPopulateReeferDetails_WithMultipleHaulagePoints_OnlySubcontractorProcessed() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        
        // First haulage point - SHIPPER (should be skipped)
        HaulagePointType haulagePoint1 = new HaulagePointType();
        PartyType partyType1 = new PartyType();
        partyType1.setRole("SHIPPER");
        haulagePoint1.setHaulageAddress(partyType1);
        equipmentHaulage.getHaulagePoint().add(haulagePoint1);
        
        // Second haulage point - SUBCONTRACTOR (should be processed)
        HaulagePointType haulagePoint2 = new HaulagePointType();
        PartyType partyType2 = new PartyType();
        partyType2.setRole("Subcontractor");
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("DUNSNumber");
        partyIdentifier.setValue("987654321");
        partyType2.getPartyIdentifier().add(partyIdentifier);
        haulagePoint2.setHaulageAddress(partyType2);
        equipmentHaulage.getHaulagePoint().add(haulagePoint2);
        
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertEquals("987654321", piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }

    @Test
    void testPopulateReeferDetails_WithMultipleSubcontractors_LastOneWins() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        
        // First SUBCONTRACTOR
        HaulagePointType haulagePoint1 = new HaulagePointType();
        PartyType partyType1 = new PartyType();
        partyType1.setRole("Subcontractor");
        StringAttributeTypeType partyIdentifier1 = new StringAttributeTypeType();
        partyIdentifier1.setType("DUNSNumber");
        partyIdentifier1.setValue("111111111");
        partyType1.getPartyIdentifier().add(partyIdentifier1);
        haulagePoint1.setHaulageAddress(partyType1);
        equipmentHaulage.getHaulagePoint().add(haulagePoint1);
        
        // Second SUBCONTRACTOR
        HaulagePointType haulagePoint2 = new HaulagePointType();
        PartyType partyType2 = new PartyType();
        partyType2.setRole("Subcontractor");
        StringAttributeTypeType partyIdentifier2 = new StringAttributeTypeType();
        partyIdentifier2.setType("DUNSNumber");
        partyIdentifier2.setValue("222222222");
        partyType2.getPartyIdentifier().add(partyIdentifier2);
        haulagePoint2.setHaulageAddress(partyType2);
        equipmentHaulage.getHaulagePoint().add(haulagePoint2);
        
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        // Last one should be set
        assertEquals("222222222", piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }

    // ==================== Integration Tests ====================

    @Test
    void testPopulateReeferDetails_CompleteWithTemperatureAirFlowInstructionsAndParty() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        
        // Temperature
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("2.0");
        reeferDetails.setTemperature(temperature);
        
        // AirFlow
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CFT");
        airFlow.setValue("120");
        reeferDetails.setAirFlow(airFlow);
        
        // Instructions
        reeferDetails.getTemperatureControlInstructions().add("Keep cold");
        reeferDetails.getTemperatureControlInstructions().add("Check hourly");
        
        equipmentType.setReeferDetails(reeferDetails);
        
        // Equipment Haulage with SUBCONTRACTOR
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType partyType = new PartyType();
        partyType.setRole("Subcontractor");
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("DUNSNumber");
        partyIdentifier.setValue("555555555");
        partyType.getPartyIdentifier().add(partyIdentifier);
        haulagePoint.setHaulageAddress(partyType);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        // Verify all fields
        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertEquals("Keep cold Check hourly", piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
        assertNotNull(piBREquipmentType.getReeferDetails().getReeferParties());
        assertEquals("555555555", piBREquipmentType.getReeferDetails().getReeferParties().getParty().getDUNSNumber());
    }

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


