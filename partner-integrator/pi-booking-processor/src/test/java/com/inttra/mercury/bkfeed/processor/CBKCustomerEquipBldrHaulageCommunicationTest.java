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
 * Test class for CBKCustomerEquipmentBuilder communication details and address methods.
 * Tests phone, fax, email, and address population.
 */
class CBKCustomerEquipBldrHaulageCommunicationTest {

    private TestCBKCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
        piBREquipmentType = new PIBREquipmentType();
        equipmentType = new EquipmentType();
    }

    // ==================== Tests for Communication Phone ====================

    @Test
    void testPopulateCommunicationPhone_WithSinglePhone_ShouldPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("+1-555-1234");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertNotNull(resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails());
        assertEquals(1, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().size());
        assertEquals("+1-555-1234", 
            resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().get(0));
    }

    @Test
    void testPopulateCommunicationPhone_WithMultiplePhones_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("+1-555-1234");
        commDetails.getPhone().add("+1-555-5678");
        commDetails.getPhone().add("+1-555-9012");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(3, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().size());
        assertEquals("+1-555-1234", 
            resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().get(0));
        assertEquals("+1-555-5678", 
            resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().get(1));
        assertEquals("+1-555-9012", 
            resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().get(2));
    }

    @Test
    void testPopulateCommunicationPhone_WithEmptyString_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().isEmpty());
    }

    @Test
    void testPopulateCommunicationPhone_WithMixedValidAndEmpty_ShouldPopulateOnlyValid() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("+1-555-1234");
        commDetails.getPhone().add("");
        commDetails.getPhone().add("+1-555-5678");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(2, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getPhone().size());
    }

    // ==================== Tests for Communication Fax ====================

    @Test
    void testPopulateCommunicationFax_WithSingleFax_ShouldPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getFax().add("+1-555-4321");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(1, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getFax().size());
        assertEquals("+1-555-4321", 
            resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getFax().get(0));
    }

    @Test
    void testPopulateCommunicationFax_WithMultipleFaxes_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getFax().add("+1-555-4321");
        commDetails.getFax().add("+1-555-8765");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(2, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getFax().size());
    }

    @Test
    void testPopulateCommunicationFax_WithEmptyString_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getFax().add("");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getFax().isEmpty());
    }

    // ==================== Tests for Communication Email ====================

    @Test
    void testPopulateCommunicationEmail_WithSingleEmail_ShouldPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("contact@example.com");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(1, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getEmail().size());
        assertEquals("contact@example.com", 
            resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getEmail().get(0));
    }

    @Test
    void testPopulateCommunicationEmail_WithMultipleEmails_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("contact1@example.com");
        commDetails.getEmail().add("contact2@example.com");
        commDetails.getEmail().add("contact3@example.com");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertEquals(3, resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getEmail().size());
    }

    @Test
    void testPopulateCommunicationEmail_WithEmptyString_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertTrue(resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails().getEmail().isEmpty());
    }

    // ==================== Tests for Combined Communication Details ====================

    @Test
    void testPopulateCommunicationDetails_WithAllTypes_ShouldPopulateAll() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("John Doe");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("+1-555-1234");
        commDetails.getFax().add("+1-555-4321");
        commDetails.getEmail().add("john@example.com");
        contact.setCommunicationDetails(commDetails);
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        PIEquipmentContactType resultContact = resultPoint.getHaulageAddress().getContacts().getContact();
        
        assertEquals("John Doe", resultContact.getName());
        assertEquals(1, resultContact.getCommunicationDetails().getPhone().size());
        assertEquals(1, resultContact.getCommunicationDetails().getFax().size());
        assertEquals(1, resultContact.getCommunicationDetails().getEmail().size());
        assertEquals("+1-555-1234", resultContact.getCommunicationDetails().getPhone().get(0));
        assertEquals("+1-555-4321", resultContact.getCommunicationDetails().getFax().get(0));
        assertEquals("john@example.com", resultContact.getCommunicationDetails().getEmail().get(0));
    }

    @Test
    void testPopulateCommunicationDetails_WithNullCommunicationDetails_ShouldNotCrash() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("John Doe");
        // No communication details set
        
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertNull(resultPoint.getHaulageAddress().getContacts().getContact().getCommunicationDetails());
    }

    @Test
    void testPopulateContacts_WithNullContacts_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        party.setContacts(null);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertNull(resultPoint.getHaulageAddress().getContacts());
    }

    @Test
    void testPopulateContacts_WithEmptyContactList_ShouldNotPopulate() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        
        ContactsType contacts = new ContactsType();
        // Empty contact list
        party.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBRHaulagePointType resultPoint = piBREquipmentType.getEquipmentHaulage().getHaulagePoint().get(0);
        assertNull(resultPoint.getHaulageAddress().getContacts());
    }

    // ==================== Tests for Complete Integration ====================

    @Test
    void testCompleteHaulagePoint_WithAllDetails_ShouldPopulateEverything() {
        EquipmentHaulageType equipmentHaulage = new EquipmentHaulageType();
        equipmentHaulage.setHaulageArrangement("CarrierMerchant");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        party.getPartyName().add("Test Company");
        
        // Party Identifier
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType partyId = 
            new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        partyId.setType("INTTRACompanyID");
        partyId.setValue("COMP123");
        party.getPartyIdentifier().add(partyId);
        
        // Contacts
        ContactsType contacts = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("Contact Person");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("+1-555-1234");
        commDetails.getEmail().add("test@example.com");
        contact.setCommunicationDetails(commDetails);
        contacts.getContact().add(contact);
        party.setContacts(contacts);
        
        // Date
        DateType date = new DateType();
        date.setType("DeliveryDate");
        date.setFormat("CCYYMMDD");
        date.setValue("20231225");
        haulagePoint.getDate().add(date);
        
        haulagePoint.setHaulageAddress(party);
        equipmentHaulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(equipmentHaulage);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        PIBREquipHaulageType result = piBREquipmentType.getEquipmentHaulage();
        assertNotNull(result);
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues.CARRIER_MERCHANT, 
            result.getHaulageArrangement());
        assertEquals(1, result.getHaulagePoint().size());
        
        PIBRHaulagePointType resultPoint = result.getHaulagePoint().get(0);
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR, resultPoint.getHaulageAddress().getRole());
        assertEquals("Test Company", resultPoint.getHaulageAddress().getPartyName().get(0));
        assertNotNull(resultPoint.getHaulageAddress().getPartyIdentifier());
        assertEquals(1, resultPoint.getDate().size());
        assertNotNull(resultPoint.getHaulageAddress().getContacts());
        // Note: Address requires CBKCustomerHelper which converts AddressType to structured/unstructured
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
