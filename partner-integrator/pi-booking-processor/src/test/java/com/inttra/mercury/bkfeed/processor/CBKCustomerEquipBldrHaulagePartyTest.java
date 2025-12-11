package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;

/**
 * Test class for CBKCustomerEquipmentBuilder haulage party identifier and details methods.
 * Tests party identifier, DUNS number, pass through code, party name population.
 */
class CBKCustomerEquipBldrHaulagePartyTest {

    private TestCBKCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
        piBREquipmentType = new PIBREquipmentType();
        equipmentType = new EquipmentType();
    }

    // ==================== Tests for Party Identifier ====================

    @Test
    void testGetHaulageAddressPartyIdentifier_WithIntraCompanyId_ShouldPopulateCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("INTTRACompanyID");
        partyIdentifier.setValue("COMP123");
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier());
        assertEquals(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID, 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier().getType());
        assertEquals("COMP123", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier().getValue());
    }

    @Test
    void testGetHaulageAddressPartyIdentifier_WithNonInttraType_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("OtherType");
        partyIdentifier.setValue("VALUE123");
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier());
    }

    @Test
    void testGetHaulageAddressPartyIdentifier_WithEmptyType_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("");
        partyIdentifier.setValue("VALUE123");
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier());
    }

    @Test
    void testGetHaulageAddressPartyIdentifier_WithEmptyValue_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("InttraCompanyId");
        partyIdentifier.setValue("");
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier());
    }

    @Test
    void testGetHaulageAddressPartyIdentifier_WithEmptyList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        // Empty party identifier list
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier());
    }

    @Test
    void testGetHaulageAddressPartyIdentifier_WithMultipleIdentifiers_ShouldUseFirstInttra() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier1 = new StringAttributeTypeType();
        partyIdentifier1.setType("OtherType");
        partyIdentifier1.setValue("OTHER123");
        party.getPartyIdentifier().add(partyIdentifier1);
        
        StringAttributeTypeType partyIdentifier2 = new StringAttributeTypeType();
        partyIdentifier2.setType("INTTRACompanyID");
        partyIdentifier2.setValue("COMP456");
        party.getPartyIdentifier().add(partyIdentifier2);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals("COMP456", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyIdentifier().getValue());
    }

    // ==================== Tests for DUNS Number and PassThroughCode ====================

    @Test
    void testPopulateHaulageAddressDUNSNumber_WithDUNSNumber_ShouldPopulateCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("DUNSNumber");
        partyIdentifier.setValue("123456789");
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals("123456789", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getDUNSNumber());
        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPassThroughCode());
    }

    @Test
    void testPopulateHaulageAddressPassThroughCode_WithPassThroughCode_ShouldPopulateCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("PassThroughCode");
        partyIdentifier.setValue("PTC123");
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals("PTC123", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPassThroughCode());
        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getDUNSNumber());
    }

    @Test
    void testPopulateHaulageAddressDUNSAndPassThrough_WithEmptyList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        // Empty party identifier list
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getDUNSNumber());
        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPassThroughCode());
    }

    @Test
    void testPopulateHaulageAddressDUNSAndPassThrough_WithNullValue_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        StringAttributeTypeType partyIdentifier = new StringAttributeTypeType();
        partyIdentifier.setType("DUNSNumber");
        partyIdentifier.setValue(null);
        party.getPartyIdentifier().add(partyIdentifier);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getDUNSNumber());
    }

    // ==================== Tests for Party Name ====================

    @Test
    void testPopulateHaulageAddressPartyName_WithSinglePartyName_ShouldPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        party.getPartyName().add("Company Name");
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(1, piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().size());
        assertEquals("Company Name", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().get(0));
    }

    @Test
    void testPopulateHaulageAddressPartyName_WithMultiplePartyNames_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        party.getPartyName().add("Company Name 1");
        party.getPartyName().add("Company Name 2");
        party.getPartyName().add("Company Name 3");
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(3, piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().size());
        assertEquals("Company Name 1", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().get(0));
        assertEquals("Company Name 2", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().get(1));
        assertEquals("Company Name 3", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().get(2));
    }

    @Test
    void testPopulateHaulageAddressPartyName_WithEmptyString_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        party.getPartyName().add("");
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().isEmpty());
    }

    @Test
    void testPopulateHaulageAddressPartyName_WithMixedValidAndEmpty_ShouldPopulateOnlyValid() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        party.getPartyName().add("Valid Name");
        party.getPartyName().add("");
        party.getPartyName().add("Another Valid");
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(2, piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().size());
        assertEquals("Valid Name", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().get(0));
        assertEquals("Another Valid", 
            piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().get(1));
    }

    @Test
    void testPopulateHaulageAddressPartyName_WithEmptyList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        // Empty party name list
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getPartyName().isEmpty());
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
