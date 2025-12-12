package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CBKCustomerEquipmentBuilder haulage point methods.
 * Tests populateEquipmentHaulage, populateHaulagePoint, and all associated private methods.
 */
class CBKCustomerEquipBldrHaulageTest {

    private TestCBKCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
        piBREquipmentType = new PIBREquipmentType();
        equipmentType = new EquipmentType();
    }

    // ==================== Tests for populateEquipmentHaulage - Null/Empty Scenarios ====================

    @Test
    void testPopulateEquipmentHaulage_WithNullEquipmentHaulage_ShouldNotPopulate() {
        equipmentType.setEquipmentHaulage(null);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage());
    }

    @Test
    void testPopulateEquipmentHaulage_WithEmptyHaulagePoint_ShouldPopulateHaulageArrangementOnly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("CarrierCarrier");
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentHaulage());
        assertEquals(HaulageTypeValues.CARRIER_CARRIER, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    // ==================== Tests for HaulageArrangement Mapping ====================

    @Test
    void testPopulateHaulageArrangement_WithCarrierCarrier_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("CarrierCarrier");
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.CARRIER_CARRIER, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    void testPopulateHaulageArrangement_WithCarrierMerchant_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("CarrierMerchant");
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.CARRIER_MERCHANT, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    void testPopulateHaulageArrangement_WithMerchantCarrier_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("MerchantCarrier");
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.MERCHANT_CARRIER, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    void testPopulateHaulageArrangement_WithMerchantMerchant_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("MerchantMerchant");
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.MERCHANT_MERCHANT, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    void testPopulateHaulageArrangement_WithUnknownValue_ShouldNotMapHaulageArrangement() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("UnknownType");
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    void testPopulateHaulageArrangement_WithNullValue_ShouldNotMapHaulageArrangement() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement(null);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    // ==================== Tests for HaulagePoint - Null/Empty Scenarios ====================

    @Test
    void testPopulateHaulagePoint_WithNullHaulagePointList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        // Don't add any haulage points
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    @Test
    void testPopulateHaulagePoint_WithEmptyHaulagePointList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.getHaulagePoint(); // Initialize empty list
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    @Test
    void testPopulateHaulagePoint_WithNullHaulageAddress_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        haulagePoint.setHaulageAddress(null);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    // ==================== Tests for HaulageAddress Role Mapping ====================

    @Test
    void testGetHaulageAddressRole_WithShipFromDoor_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(1, piBREquipmentType.getEquipmentHaulage().getHaulagePoint().size());
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    void testGetHaulageAddressRole_WithShipToDoor_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    void testGetHaulageAddressRole_WithIntermediateStopOff_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("IntermediateStopOff");
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    void testGetHaulageAddressRole_WithEmptyPickUp_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("EmptyPickUp");
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(PIBRHaulagePartyTypeValues.EMPTY_PICK_UP, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    void testGetHaulageAddressRole_WithFullDropOff_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("FullDropOFF");
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(PIBRHaulagePartyTypeValues.FULL_DROP_OFF, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    void testGetHaulageAddressRole_WithUnknownRole_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("UnknownRole");
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        // Unknown role means getHaulageAddressRole returns null, so haulagePoint is not added
        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    @Test
    void testGetHaulageAddressRole_WithNullRole_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole(null);
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    // ==================== Tests for Multiple HaulagePoints ====================

    @Test
    void testPopulateHaulagePoint_WithMultipleValidHaulagePoints_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        
        // First haulage point - ShipFromDoor
        HaulagePointType haulagePoint1 = new HaulagePointType();
        PartyType party1 = new PartyType();
        party1.setRole("ShipFromDoor");
        haulagePoint1.setHaulageAddress(party1);
        equipmentHaulage.getHaulagePoint().add(haulagePoint1);
        
        // Second haulage point - ShipToDoor
        HaulagePointType haulagePoint2 = new HaulagePointType();
        PartyType party2 = new PartyType();
        party2.setRole("ShipToDoor");
        haulagePoint2.setHaulageAddress(party2);
        equipmentHaulage.getHaulagePoint().add(haulagePoint2);
        
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(2, piBREquipmentType.getEquipmentHaulage().getHaulagePoint().size());
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(1).getHaulageAddress().getRole());
    }

    @Test
    void testPopulateHaulagePoint_WithMixedValidAndInvalidPoints_ShouldPopulateOnlyValid() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        
        // Valid haulage point
        HaulagePointType haulagePoint1 = new HaulagePointType();
        PartyType party1 = new PartyType();
        party1.setRole("ShipFromDoor");
        haulagePoint1.setHaulageAddress(party1);
        equipmentHaulage.getHaulagePoint().add(haulagePoint1);
        
        // Invalid haulage point (null address)
        HaulagePointType haulagePoint2 = new HaulagePointType();
        haulagePoint2.setHaulageAddress(null);
        equipmentHaulage.getHaulagePoint().add(haulagePoint2);
        
        // Invalid haulage point (unknown role)
        HaulagePointType haulagePoint3 = new HaulagePointType();
        PartyType party3 = new PartyType();
        party3.setRole("UnknownRole");
        haulagePoint3.setHaulageAddress(party3);
        equipmentHaulage.getHaulagePoint().add(haulagePoint3);
        
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(1, piBREquipmentType.getEquipmentHaulage().getHaulagePoint().size());
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    /**
     * Concrete test implementation of abstract CBKCustomerEquipmentBuilder
     */
    static class TestCBKCustomerEquipmentBuilder extends CBKCustomerEquipmentBuilder {
        @Override
        protected PIBREquipmentsType getEquipment(java.util.List<EquipmentType> bkHarmEquipmentTypeList) {
            return new PIBREquipmentsType();
        }
    }
}
