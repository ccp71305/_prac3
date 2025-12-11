package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartiesType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDocumentType;

/**
 * Unit tests for CSOCustomerPartyBuilder class
 * Tests party population via the protected populateParties method
 */
class CSOCustomerPartyBuilderTest {

    private CSOCustomerPartyBuilder builder;
    private PIBRDetailsType piBRDetailsType;
    private DetailsType detailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        builder = new CSOCustomerPartyBuilder();
        piBRDetailsType = new PIBRDetailsType();
        detailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
    }

    // Tests for populateParties

    @Test
    void testPopulateParties_WithValidParty_PopulatesParties() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("UltimateConsignee");
        partyType.getPartyName().add("Test Company");
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        builder.populateParties(piBRDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getParties());
        assertNotNull(piBRDetailsType.getParties().getParty());
        assertEquals(1, piBRDetailsType.getParties().getParty().size());
        assertEquals(PIBRHdrPartyTypeValues.ULTIMATE_CONSIGNEE, 
                piBRDetailsType.getParties().getParty().get(0).getRole());
    }

    @Test
    void testPopulateParties_WithNullParties_DoesNotPopulate() {
        // Arrange
        detailsType.setParties(null);

        // Act
        builder.populateParties(piBRDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getParties());
    }

    @Test
    void testPopulateParties_WithNullPartyList_DoesNotPopulate() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        detailsType.setParties(partiesType);

        // Act
        builder.populateParties(piBRDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getParties());
    }

    @Test
    void testPopulateParties_WithEmptyPartyList_DoesNotPopulate() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        partiesType.getParty().clear();
        detailsType.setParties(partiesType);

        // Act
        builder.populateParties(piBRDetailsType, detailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getParties());
    }

    // Tests for populatePartyRole - CSOCustomer specific roles

    @Test
    void testPopulatePartyRole_WithUltimateConsignee_SetsUltimateConsignee() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole("UltimateConsignee");

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert
        assertNotNull(partyType.getRole());
        assertEquals(PIBRHdrPartyTypeValues.ULTIMATE_CONSIGNEE, partyType.getRole());
    }

    @Test
    void testPopulatePartyRole_WithShipAgentParty_SetsShipAgentParty() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole("ShipAgentParty");

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert
        assertNotNull(partyType.getRole());
        assertEquals(PIBRHdrPartyTypeValues.SHIP_AGENT_PARTY, partyType.getRole());
    }

    @Test
    void testPopulatePartyRole_WithExporter_SetsExporter() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole("Exporter");

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert
        assertNotNull(partyType.getRole());
        assertEquals(PIBRHdrPartyTypeValues.EXPORTER, partyType.getRole());
    }

    @Test
    void testPopulatePartyRole_WithShipFromParty_SetsShipFromDoor() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole("ShipFrom");

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert
        assertNotNull(partyType.getRole());
        assertEquals(PIBRHdrPartyTypeValues.SHIP_FROM_DOOR, partyType.getRole());
    }

    @Test
    void testPopulatePartyRole_WithShipToParty_SetsShipToDoor() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole("ShipTo");

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert
        assertNotNull(partyType.getRole());
        assertEquals(PIBRHdrPartyTypeValues.SHIP_TO_DOOR, partyType.getRole());
    }

    @Test
    void testPopulatePartyRole_WithNullRole_DoesNotSetRole() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole(null);

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert
        assertNull(partyType.getRole());
    }

    @Test
    void testPopulatePartyRole_WithUnknownRole_CallsSuper() {
        // Arrange
        PIBRHdrPartyType partyType = new PIBRHdrPartyType();
        PartyType bkHarmPartyType = new PartyType();
        bkHarmPartyType.setRole("Booker"); // Known in parent class

        // Act
        builder.populatePartyRole(partyType, bkHarmPartyType);

        // Assert - Should be set by parent class
        assertNotNull(partyType.getRole());
        assertEquals(PIBRHdrPartyTypeValues.BOOKER, partyType.getRole());
    }

    // Tests for populateContactType

    @Test
    void testPopulateContactType_WithAlternateContact_SetsAlternateContact() {
        // Arrange
        PIContactType contactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        bkHarmContactType.setType("AlternateContact");

        // Act
        builder.populateContactType(contactType, bkHarmContactType);

        // Assert
        assertNotNull(contactType.getType());
        assertEquals(PIContactTypeValues.ALTERNATE_CONTACT, contactType.getType());
    }

    @Test
    void testPopulateContactType_WithInformationContact_CallsSuper() {
        // Arrange
        PIContactType contactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        bkHarmContactType.setType("InformationContact");

        // Act
        builder.populateContactType(contactType, bkHarmContactType);

        // Assert - Should be set by parent class
        assertNotNull(contactType.getType());
        assertEquals(PIContactTypeValues.INFORMATION_CONTACT, contactType.getType());
    }

    @Test
    void testPopulateContactType_WithNullContactType_DoesNotSetType() {
        // Arrange
        PIContactType contactType = new PIContactType();
        ContactType bkHarmContactType = null;

        // Act
        builder.populateContactType(contactType, bkHarmContactType);

        // Assert
        assertNull(contactType.getType());
    }

    // Tests for populateParty with requested documents

    @Test
    void testPopulateParty_WithRequestedDocuments_PopulatesDocuments() {
        // Arrange
        PIBRHdrPartiesType partiesType = new PIBRHdrPartiesType();
        List<PartyType> partyList = new ArrayList<>();
        PartyType partyType = new PartyType();
        partyType.setRole("UltimateConsignee");
        partyType.getPartyName().add("Test Company");
        partyList.add(partyType);

        // Setup requested documents
        Map<String, List<PIDocumentType>> requestedDocMap = new HashMap<>();
        List<PIDocumentType> docList = new ArrayList<>();
        PIDocumentType doc = new PIDocumentType();
        doc.setQuantity(1);
        docList.add(doc);
        requestedDocMap.put("UltimateConsignee", docList);
        bookingVO.setPartyRequestedDocument(requestedDocMap);

        // Act
        builder.populateParty(partiesType, partyList, bookingVO);

        // Assert
        assertNotNull(partiesType.getParty());
        assertEquals(1, partiesType.getParty().size());
        PIBRHdrPartyType resultParty = partiesType.getParty().get(0);
        assertNotNull(resultParty.getRequestedDocuments());
        assertNotNull(resultParty.getRequestedDocuments().getDocument());
        assertEquals(1, resultParty.getRequestedDocuments().getDocument().size());
        assertEquals(Integer.valueOf(1), resultParty.getRequestedDocuments().getDocument().get(0).getQuantity());
    }

    @Test
    void testPopulateParty_WithNullRequestedDocuments_DoesNotPopulateDocuments() {
        // Arrange
        PIBRHdrPartiesType partiesType = new PIBRHdrPartiesType();
        List<PartyType> partyList = new ArrayList<>();
        PartyType partyType = new PartyType();
        partyType.setRole("UltimateConsignee");
        partyType.getPartyName().add("Test Company");
        partyList.add(partyType);

        bookingVO.setPartyRequestedDocument(null);

        // Act
        builder.populateParty(partiesType, partyList, bookingVO);

        // Assert
        assertNotNull(partiesType.getParty());
        assertEquals(1, partiesType.getParty().size());
        assertNull(partiesType.getParty().get(0).getRequestedDocuments());
    }

    @Test
    void testPopulateParty_WithNullRole_DoesNotAddParty() {
        // Arrange
        PIBRHdrPartiesType partiesType = new PIBRHdrPartiesType();
        List<PartyType> partyList = new ArrayList<>();
        PartyType partyType = new PartyType();
        partyType.setRole(null);
        partyType.getPartyName().add("Test Company");
        partyList.add(partyType);

        // Act
        builder.populateParty(partiesType, partyList, bookingVO);

        // Assert
        assertTrue(partiesType.getParty().isEmpty());
    }

    @Test
    void testPopulateParty_WithUnmappedRole_DoesNotAddParty() {
        // Arrange
        PIBRHdrPartiesType partiesType = new PIBRHdrPartiesType();
        List<PartyType> partyList = new ArrayList<>();
        PartyType partyType = new PartyType();
        partyType.setRole("UnknownRole");
        partyType.getPartyName().add("Test Company");
        partyList.add(partyType);

        // Act
        builder.populateParty(partiesType, partyList, bookingVO);

        // Assert
        assertTrue(partiesType.getParty().isEmpty());
    }

    @Test
    void testPopulateParty_WithMultipleParties_PopulatesAllValid() {
        // Arrange
        PIBRHdrPartiesType partiesType = new PIBRHdrPartiesType();
        List<PartyType> partyList = new ArrayList<>();
        
        PartyType party1 = new PartyType();
        party1.setRole("UltimateConsignee");
        party1.getPartyName().add("Company 1");
        partyList.add(party1);
        
        PartyType party2 = new PartyType();
        party2.setRole("Exporter");
        party2.getPartyName().add("Company 2");
        partyList.add(party2);
        
        PartyType party3 = new PartyType();
        party3.setRole("UnknownRole");
        party3.getPartyName().add("Company 3");
        partyList.add(party3);

        // Act
        builder.populateParty(partiesType, partyList, bookingVO);

        // Assert
        assertNotNull(partiesType.getParty());
        assertEquals(2, partiesType.getParty().size()); // Only valid roles added
        assertEquals(PIBRHdrPartyTypeValues.ULTIMATE_CONSIGNEE, partiesType.getParty().get(0).getRole());
        assertEquals(PIBRHdrPartyTypeValues.EXPORTER, partiesType.getParty().get(1).getRole());
    }

    // Integration test for full populateParties flow

    @Test
    void testPopulateParties_WithCompletePartyData_PopulatesAllFields() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.setRole("ShipAgentParty");
        partyType.getPartyName().add("Complete Company Name");
        
        // Add contact
        ContactsType contactsType = new ContactsType();
        ContactType contactType = new ContactType();
        contactType.setType("AlternateContact");
        contactType.getName().add("John Doe");
        contactsType.getContact().add(contactType);
        partyType.setContacts(contactsType);
        
        partiesType.getParty().add(partyType);
        detailsType.setParties(partiesType);

        // Act
        builder.populateParties(piBRDetailsType, detailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getParties());
        PIBRHdrPartyType resultParty = piBRDetailsType.getParties().getParty().get(0);
        assertEquals(PIBRHdrPartyTypeValues.SHIP_AGENT_PARTY, resultParty.getRole());
        assertEquals("Complete Company Name", resultParty.getPartyName().get(0));
        assertNotNull(resultParty.getContacts());
        assertEquals(PIContactTypeValues.ALTERNATE_CONTACT, 
                resultParty.getContacts().getContact().get(0).getType());
        assertEquals("John Doe", resultParty.getContacts().getContact().get(0).getName());
    }

    @Test
    void testPopulateParty_WithRequestedDocumentsNullRole_DoesNotCrash() {
        // Arrange
        PIBRHdrPartiesType partiesType = new PIBRHdrPartiesType();
        List<PartyType> partyList = new ArrayList<>();
        PartyType partyType = new PartyType();
        partyType.setRole("Booker");
        partyType.getPartyName().add("Test Company");
        partyList.add(partyType);

        Map<String, List<PIDocumentType>> requestedDocMap = new HashMap<>();
        List<PIDocumentType> docList = new ArrayList<>();
        PIDocumentType doc = new PIDocumentType();
        doc.setQuantity(2);
        docList.add(doc);
        requestedDocMap.put("Booker", docList);
        bookingVO.setPartyRequestedDocument(requestedDocMap);

        // Act
        builder.populateParty(partiesType, partyList, bookingVO);

        // Assert - Should complete without exception
        assertNotNull(partiesType.getParty());
        assertEquals(1, partiesType.getParty().size());
    }

    @Test
    void testPopulatePartyRole_WithShipFromAndShipTo_BothAreHandled() {
        // Arrange - Test ShipFrom first
        PIBRHdrPartyType partyType1 = new PIBRHdrPartyType();
        PartyType bkHarmPartyType1 = new PartyType();
        bkHarmPartyType1.setRole("ShipFrom");

        // Act
        builder.populatePartyRole(partyType1, bkHarmPartyType1);

        // Assert
        assertEquals(PIBRHdrPartyTypeValues.SHIP_FROM_DOOR, partyType1.getRole());

        // Arrange - Test ShipTo
        PIBRHdrPartyType partyType2 = new PIBRHdrPartyType();
        PartyType bkHarmPartyType2 = new PartyType();
        bkHarmPartyType2.setRole("ShipTo");

        // Act
        builder.populatePartyRole(partyType2, bkHarmPartyType2);

        // Assert
        assertEquals(PIBRHdrPartyTypeValues.SHIP_TO_DOOR, partyType2.getRole());
    }

    @Test
    void testPopulateContactType_WithUnknownType_DoesNotSetType() {
        // Arrange
        PIContactType contactType = new PIContactType();
        ContactType bkHarmContactType = new ContactType();
        bkHarmContactType.setType("UnknownType");

        // Act
        builder.populateContactType(contactType, bkHarmContactType);

        // Assert
        assertNull(contactType.getType());
    }
}
