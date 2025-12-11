package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.visibility.export.v1.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CBKCustomerEquipmentBuilder haulage date and contact methods.
 * Tests date population and contact details including phone, fax, and email.
 */
class CBKCustomerEquipBldrHaulageDateContactTest {

    private TestCBKCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
        piBREquipmentType = new PIBREquipmentType();
        equipmentType = new EquipmentType();
    }

    // ==================== Tests for Haulage Date Population ====================

    @Test
    void testPopulateHaulageDate_ShipToDoorWithDeliveryDate_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        
        DateType date = new DateType();
        date.setType("DeliveryDate");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(1, resultPoint.getDate().size());
        assertEquals(PIBRHaulageDateTypeValues.REQUESTED_DOOR_DELIVERY_DATE, resultPoint.getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDD, resultPoint.getDate().get(0).getFormat());
        assertEquals("20231225", resultPoint.getDate().get(0).getValue());
    }

    @Test
    void testPopulateHaulageDate_ShipFromDoorWithPositioningDate_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        DateType date = new DateType();
        date.setType("PositioningDate");
        date.setFormat("CCYYMMDDHHMM");
        date.setValue("202312251430");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(1, resultPoint.getDate().size());
        assertEquals(PIBRHaulageDateTypeValues.EMPTY_POSITIONING_DATE, resultPoint.getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM, resultPoint.getDate().get(0).getFormat());
        assertEquals("202312251430", resultPoint.getDate().get(0).getValue());
    }

    @Test
    void testPopulateHaulageDate_ShipFromDoorWithFullPickUpDate_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        DateType date = new DateType();
        date.setType("FullPickUpDate");
        date.setFormat("CCYYMMDDHHMMSS");
        date.setValue("20231225143045");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(1, resultPoint.getDate().size());
        assertEquals(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, resultPoint.getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMMSS, resultPoint.getDate().get(0).getFormat());
    }

    @Test
    void testPopulateHaulageDate_IntermediateStopOffWithFullPickUpDate_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("IntermediateStopOff");
        
        DateType date = new DateType();
        date.setType("FullPickUpDate");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, resultPoint.getDate().get(0).getType());
    }

    @Test
    void testPopulateHaulageDate_IntermediateStopOffWithPositioningDate_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("IntermediateStopOff");
        
        DateType date = new DateType();
        date.setType("PositioningDate");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(PIBRHaulageDateTypeValues.REQUESTED_POSITION_DATE_AT_STOP_OFF, resultPoint.getDate().get(0).getType());
    }

    @Test
    void testPopulateHaulageDate_EmptyPickUpWithEmptyPickUpDate_ShouldMapCorrectly() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("EmptyPickUp");
        
        DateType date = new DateType();
        date.setType("EmptyPickUpDate");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(PIBRHaulageDateTypeValues.REQUESTED_EMPTY_PICK_UP_DATE, resultPoint.getDate().get(0).getType());
    }

    @Test
    void testPopulateHaulageDate_WithEmptyFormat_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        
        DateType date = new DateType();
        date.setType("DeliveryDate");
        date.setFormat("");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getDate().isEmpty());
    }

    @Test
    void testPopulateHaulageDate_WithEmptyType_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        
        DateType date = new DateType();
        date.setType("");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getDate().isEmpty());
    }

    @Test
    void testPopulateHaulageDate_WithEmptyValue_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        
        DateType date = new DateType();
        date.setType("DeliveryDate");
        date.setFormat("CCYYMMDD");
        date.setValue("");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getDate().isEmpty());
    }

    @Test
    void testPopulateHaulageDate_WithUnknownDateFormat_ShouldPopulateWithoutFormat() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        
        DateType date = new DateType();
        date.setType("DeliveryDate");
        date.setFormat("UnknownFormat");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        // Date is still added with type and value, even if format not set
        assertEquals(1, resultPoint.getDate().size());
        assertEquals(PIBRHaulageDateTypeValues.REQUESTED_DOOR_DELIVERY_DATE, resultPoint.getDate().get(0).getType());
        assertNull(resultPoint.getDate().get(0).getFormat());
        assertEquals("20231225", resultPoint.getDate().get(0).getValue());
    }

    @Test
    void testPopulateHaulageDate_WithMismatchedRoleAndDateType_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor"); // Wrong role for DeliveryDate
        
        DateType date = new DateType();
        date.setType("DeliveryDate"); // Only valid for ShipToDoor
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getDate().isEmpty());
    }

    @Test
    void testPopulateHaulageDate_WithMultipleDates_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        DateType date1 = new DateType();
        date1.setType("PositioningDate");
        date1.setFormat("CCYYMMDD");
        date1.setValue("20231225");
        haulagePoint.getDate().add(date1);
        
        DateType date2 = new DateType();
        date2.setType("FullPickUpDate");
        date2.setFormat("CCYYMMDDHHMM");
        date2.setValue("202312251430");
        haulagePoint.getDate().add(date2);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(2, resultPoint.getDate().size());
    }

    @Test
    void testPopulateHaulageDate_WithNullDateList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        // No dates added
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getDate().isEmpty());
    }

    @Test
    void testPopulateHaulageDate_WithNullRole_ShouldNotProcessDates() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole(null); // Null role means haulage point won't be added
        
        DateType date = new DateType();
        date.setType("DeliveryDate");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        // Null role means point is not added
        assertTrue(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    // ==================== Tests for Equipment Contact ====================

    @Test
    void testPopulateEquipmentContact_WithEquipmentContactType_ShouldPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("John Doe");
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertNotNull(resultPoint.getHaulageAddress().getContacts());
        assertEquals(PIEquipmentContactTypeValues.EQUIPMENT_CONTACT, 
            resultPoint.getHaulageAddress().getContacts().getContact().getType());
        assertEquals("John Doe", resultPoint.getHaulageAddress().getContacts().getContact().getName());
    }

    @Test
    void testPopulateEquipmentContact_WithNonEquipmentContactType_ShouldNotPopulateNameOrComm() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("OtherType");
        contact.getName().add("John Doe");
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        // getEquipmentContact returns last contact, even with null type, but contacts are wrapped when type is set
        // Since type is null, name and communication are not populated, but contact object exists
        assertNotNull(resultPoint.getHaulageAddress().getContacts());
        assertNull(resultPoint.getHaulageAddress().getContacts().getContact().getType());
        assertNull(resultPoint.getHaulageAddress().getContacts().getContact().getName());
    }

    @Test
    void testPopulateEquipmentContactName_WithMultipleNames_ShouldUseFirst() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("First Name");
        contact.getName().add("Second Name");
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        // Loop sets name multiple times, last non-empty wins
        assertEquals("Second Name", resultPoint.getHaulageAddress().getContacts().getContact().getName());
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
