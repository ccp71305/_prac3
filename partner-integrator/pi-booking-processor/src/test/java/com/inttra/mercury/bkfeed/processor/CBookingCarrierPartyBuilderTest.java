package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.AddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartiesType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;

/**
 * Unit tests for CBookingCarrierPartyBuilder class
 * Tests party population via the public populateParties method
 */
class CBookingCarrierPartyBuilderTest {

    private PIBCDetailsType piBCDetailsType;
    private DetailsType detailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        piBCDetailsType = new PIBCDetailsType();
        detailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
    }

    // Tests for populateParties

    @Test
    void testPopulateParties_WithValidParty_PopulatesParties() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties());
        assertNotNull(piBCDetailsType.getParties().getParty());
        assertEquals(1, piBCDetailsType.getParties().getParty().size());
        assertEquals(PIBCHdrPartyTypeValues.BOOKER, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulateParties_WithNullParties_DoesNotPopulate() {
        // Arrange
        detailsType.setParties(null);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties());
    }

    @Test
    void testPopulateParties_WithNullPartyList_DoesNotPopulate() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties());
    }

    @Test
    void testPopulateParties_WithEmptyPartyList_DoesNotPopulate() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        partiesType.getParty().clear();
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties());
    }

    // Tests for populatePartyRole - all 12 role mappings

    @Test
    void testPopulatePartyRole_WithBooker_SetsBooker() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.BOOKER, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithBookingOffice_SetsBookingOffice() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("BookingOffice");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.BOOKING_OFFICE, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithCarrier_SetsCarrier() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Carrier");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.CARRIER, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithConsignee_SetsConsignee() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Consignee");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.CONSIGNEE, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithContractParty_SetsContractParty() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("ContractParty");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.CONTRACT_PARTY, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithFirstAdditionalNotifyParty_SetsFirstAdditionalNotifyParty() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("FirstAdditionalNotifyParty");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.FIRST_ADDITIONAL_NOTIFY_PARTY, 
                piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithForwarder_SetsForwarder() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Forwarder");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.FORWARDER, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithFreightPayer_SetsFreightPayer() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("FreightPayer");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.FREIGHT_PAYER, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithMainNotifyParty_SetsMainNotifyParty() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("MainNotifyParty");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.MAIN_NOTIFY_PARTY, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithMessageRecipient_SetsMessageRecipient() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("MessageRecipient");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.MESSAGE_RECIPIENT, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithShipper_SetsShipper() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Shipper");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.SHIPPER, piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithSecondAdditionalNotifyParty_SetsSecondAdditionalNotifyParty() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("SecondAdditionalNotifyParty");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIBCHdrPartyTypeValues.SECOND_ADDITIONAL_NOTIFY_PARTY, 
                piBCDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulatePartyRole_WithEmptyRole_DoesNotAddParty() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertTrue(piBCDetailsType.getParties().getParty().isEmpty());
    }

    @Test
    void testPopulatePartyRole_WithNullRole_DoesNotAddParty() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole(null);
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertTrue(piBCDetailsType.getParties().getParty().isEmpty());
    }

    @Test
    void testPopulatePartyRole_WithUnknownRole_DoesNotSetRole() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("UnknownRole");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertTrue(piBCDetailsType.getParties().getParty().isEmpty());
    }

    // Tests for party name

    @Test
    void testPopulatePartyName_WithMultipleNames_PopulatesAllNames() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Company Name Line 1");
        partyType.getPartyName().add("Company Name Line 2");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(2, piBCDetailsType.getParties().getParty().get(0).getPartyName().size());
        assertEquals("Company Name Line 1", piBCDetailsType.getParties().getParty().get(0).getPartyName().get(0));
        assertEquals("Company Name Line 2", piBCDetailsType.getParties().getParty().get(0).getPartyName().get(1));
    }

    @Test
    void testPopulatePartyName_WithLongName_TruncatesTo35Characters() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("This is a very long company name that exceeds thirty five characters");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        String resultName = piBCDetailsType.getParties().getParty().get(0).getPartyName().get(0);
        assertEquals(35, resultName.length());
    }

    @Test
    void testPopulatePartyName_WithEmptyName_DoesNotAddName() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("");
        partyType.getPartyName().add("Valid Name");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(1, piBCDetailsType.getParties().getParty().get(0).getPartyName().size());
        assertEquals("Valid Name", piBCDetailsType.getParties().getParty().get(0).getPartyName().get(0));
    }

    // Tests for DUNS Number and Pass Through Code

    @Test
    void testPopulatePartyDUNSNumber_WithDUNSNumber_SetsDUNSNumber() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("123456789");
        partyType.getPartyIdentifier().add(identifier);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals("123456789", piBCDetailsType.getParties().getParty().get(0).getDUNSNumber());
    }

    @Test
    void testPopulatePartyPassThroughCode_WithPassThroughCode_SetsPassThroughCode() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("PassThroughCode");
        identifier.setValue("PTC123");
        partyType.getPartyIdentifier().add(identifier);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals("PTC123", piBCDetailsType.getParties().getParty().get(0).getPassThroughCode());
    }

    @Test
    void testPopulatePartyIdentifier_WithNullValue_DoesNotSetIdentifier() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue(null);
        partyType.getPartyIdentifier().add(identifier);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties().getParty().get(0).getDUNSNumber());
    }

    // Tests for party address

    @Test
    void testPopulatePartyAddress_WithStructuredAddress_PopulatesAddress() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        AddressType addressType = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("New York");
        addressType.setStructuredAddress(structuredAddress);
        partyType.setAddress(addressType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress());
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress().getStructuredAddress());
    }

    @Test
    void testPopulatePartyAddress_WithUnstructuredAddress_PopulatesAddress() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        AddressType addressType = new AddressType();
        UnstructuredAddressType unstructuredAddress = new UnstructuredAddressType();
        unstructuredAddress.getAddressLine().add("123 Main St");
        addressType.setUnstructuredAddress(unstructuredAddress);
        partyType.setAddress(addressType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress());
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress().getUnstructuredAddress());
    }

    @Test
    void testPopulatePartyAddress_WithBothAddressTypes_PopulatesBoth() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        AddressType addressType = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("New York");
        UnstructuredAddressType unstructuredAddress = new UnstructuredAddressType();
        unstructuredAddress.getAddressLine().add("123 Main St");
        addressType.setStructuredAddress(structuredAddress);
        addressType.setUnstructuredAddress(unstructuredAddress);
        partyType.setAddress(addressType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress().getStructuredAddress());
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress().getUnstructuredAddress());
    }

    @Test
    void testPopulatePartyAddress_WithNullAddress_DoesNotPopulateAddress() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        partyType.setAddress(null);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties().getParty().get(0).getAddress());
    }

    // Tests for party contacts

    @Test
    void testPopulatePartyContacts_WithInformationContact_PopulatesContact() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("InformationContact");
        contactType.getName().add("John Doe");
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getContacts());
        assertEquals(1, piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().size());
        assertEquals(PIContactTypeValues.INFORMATION_CONTACT, 
                piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().get(0).getType());
        assertEquals("John Doe", piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().get(0).getName());
    }

    @Test
    void testPopulatePartyContacts_WithNotificationContact_PopulatesContact() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("NotificationContact");
        contactType.getName().add("Jane Smith");
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(PIContactTypeValues.NOTIFICATION_CONTACT, 
                piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().get(0).getType());
    }

    @Test
    void testPopulatePartyContacts_WithEmptyContactType_DoesNotAddContact() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("");
        contactType.getName().add("John Doe");
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertTrue(piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().isEmpty());
    }

    @Test
    void testPopulatePartyContacts_WithMultipleNames_UsesLastName() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("InformationContact");
        contactType.getName().add("First Name");
        contactType.getName().add("Last Name");
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals("Last Name", piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().get(0).getName());
    }

    @Test
    void testPopulatePartyContacts_WithCommunicationDetails_PopulatesDetails() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("InformationContact");
        contactType.getName().add("John Doe");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("test@example.com");
        commDetails.getPhone().add("123-456-7890");
        commDetails.getFax().add("098-765-4321");
        contactType.setCommunicationDetails(commDetails);
        
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().get(0).getCommunicationDetails());
    }

    @Test
    void testPopulatePartyContacts_WithEmptyCommunicationDetails_DoesNotPopulateDetails() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("InformationContact");
        contactType.getName().add("John Doe");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        contactType.setCommunicationDetails(commDetails);
        
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties().getParty().get(0).getContacts().getContact().get(0).getCommunicationDetails());
    }

    @Test
    void testPopulatePartyContacts_WithNullContacts_DoesNotPopulateContacts() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        partyType.setContacts(null);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties().getParty().get(0).getContacts());
    }

    @Test
    void testPopulatePartyContacts_WithEmptyContactList_DoesNotPopulateContacts() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        
        ContactsType contactsType = new ContactsType();
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getParties().getParty().get(0).getContacts());
    }

    // Integration test with all fields

    @Test
    void testPopulateParties_WithCompletePartyData_PopulatesAllFields() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("Carrier");
        partyType.getPartyName().add("Complete Company Name");
        
        // Add identifier
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("987654321");
        partyType.getPartyIdentifier().add(identifier);
        
        // Add address
        AddressType addressType = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("Los Angeles");
        addressType.setStructuredAddress(structuredAddress);
        partyType.setAddress(addressType);
        
        // Add contact
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("InformationContact");
        contactType.getName().add("Complete Contact");
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("complete@example.com");
        contactType.setCommunicationDetails(commDetails);
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getParties());
        assertEquals(1, piBCDetailsType.getParties().getParty().size());
        assertEquals(PIBCHdrPartyTypeValues.CARRIER, piBCDetailsType.getParties().getParty().get(0).getRole());
        assertEquals("Complete Company Name", piBCDetailsType.getParties().getParty().get(0).getPartyName().get(0));
        assertEquals("987654321", piBCDetailsType.getParties().getParty().get(0).getDUNSNumber());
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getAddress());
        assertNotNull(piBCDetailsType.getParties().getParty().get(0).getContacts());
    }

    @Test
    void testPopulateParties_WithMultipleParties_PopulatesAllValid() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        
        PartyType party1 = new PartyType();
        party1.setRole("Booker");
        party1.getPartyName().add("Company 1");
        partiesType.getParty().add(party1);
        
        PartyType party2 = new PartyType();
        party2.setRole("Carrier");
        party2.getPartyName().add("Company 2");
        partiesType.getParty().add(party2);
        
        PartyType party3 = new PartyType();
        party3.setRole("UnknownRole");
        party3.getPartyName().add("Company 3");
        partiesType.getParty().add(party3);
        
        detailsType.setParties(partiesType);

        // Act
        CBookingCarrierPartyBuilder.populateParties(piBCDetailsType, detailsType, bookingVO);

        // Assert
        assertEquals(2, piBCDetailsType.getParties().getParty().size());
        assertEquals(PIBCHdrPartyTypeValues.BOOKER, piBCDetailsType.getParties().getParty().get(0).getRole());
        assertEquals(PIBCHdrPartyTypeValues.CARRIER, piBCDetailsType.getParties().getParty().get(1).getRole());
    }

    // Test getObject utility method

    @Test
    @SuppressWarnings("unchecked")
    void testGetObject_WithNullObject_CreatesNewInstance() {
        // Act
        ArrayList<String> result = CBookingCarrierPartyBuilder.getObject(ArrayList.class, null);

        // Assert
        assertNotNull(result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetObject_WithExistingObject_ReturnsExistingObject() {
        // Arrange
        ArrayList<String> existing = new ArrayList<>();
        existing.add("test");

        // Act
        ArrayList<String> result = CBookingCarrierPartyBuilder.getObject(ArrayList.class, existing);

        // Assert
        assertEquals(existing, result);
        assertEquals(1, result.size());
    }
}
