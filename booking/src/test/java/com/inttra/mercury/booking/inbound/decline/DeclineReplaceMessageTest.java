package com.inttra.mercury.booking.inbound.decline;

import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeclineReplaceMessageTest {

    @Test
    void getSinglePartyReturnsCorrectParty() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Carrier);
        msg.getParties().add(party);
        assertEquals(party, msg.getSingleParty(PartyRole.Carrier));
    }

    @Test
    void getSinglePartyReturnsNullIfNotFound() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Booker);
        msg.getParties().add(party);
        assertNull(msg.getSingleParty(PartyRole.Carrier));
    }

    @Test
    void getBookingStateValueReturnsBookingState() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setBookingState(BookingState.REQUEST);
        assertEquals(BookingState.REQUEST, msg.getBookingStateValue());
    }

    @Test
    void getBookingStateValueReturnsNullIfNotSet() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getBookingStateValue());
    }

    @Test
    void getCarrierIdReturnsPartyIdIfCarrierPresent() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Carrier);
        when(party.getPartyId()).thenReturn("carrierId");
        msg.getParties().add(party);
        assertEquals("carrierId", msg.getCarrierId());
    }

    @Test
    void getCarrierIdReturnsNullIfCarrierNotPresent() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getCarrierId());
    }

    @Test
    void getShipperIdReturnsNullAlways() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getShipperId());
    }

    @Test
    void getForwarderIdReturnsNullAlways() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getForwarderId());
    }

    @Test
    void getBookerIdReturnsNullAlways() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getBookerId());
    }

    @Test
    void getCarrierReturnsCarrierParty() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Carrier);
        msg.getParties().add(party);
        assertEquals(party, msg.getCarrier());
    }

    @Test
    void getCarrierReturnsNullIfNoCarrier() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getCarrier());
    }

    @Test
    void getCarrierReferenceNumberReturnsValue() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setCarrierReferenceNumber("ref123");
        assertEquals("ref123", msg.getCarrierReferenceNumber());
    }

    @Test
    void getBookerReturnsBookerParty() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Booker);
        msg.getParties().add(party);
        assertEquals(party, msg.getBooker());
    }

    @Test
    void getBookerReturnsNullIfNoBooker() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getBooker());
    }

    @Test
    void getSinglePartyOfTypeReturnsOptionalOfParty() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Booker);
        msg.getParties().add(party);
        assertTrue(msg.getSinglePartyOfType(PartyRole.Booker).isPresent());
    }

    @Test
    void getSinglePartyOfTypeReturnsEmptyIfNotFound() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertFalse(msg.getSinglePartyOfType(PartyRole.Carrier).isPresent());
    }

    @Test
    void getPartyReturnsCorrectParty() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.Carrier);
        msg.getParties().add(party);
        assertEquals(party, msg.getParty(PartyRole.Carrier));
    }

    @Test
    void getTransactionPartiesReturnsPartiesList() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNotNull(msg.getTransactionParties());
        assertEquals(0, msg.getTransactionParties().size());
    }

    @Test
    void addTransactionPartyAddsParty() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        TransactionParty party = mock(TransactionParty.class);
        msg.addTransactionParty(party);
        assertTrue(msg.getParties().contains(party));
    }

    @Test
    void addTransactionPartyInitializesListIfNull() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setParties(null);
        TransactionParty party = mock(TransactionParty.class);
        msg.addTransactionParty(party);
        assertNotNull(msg.getParties());
        assertTrue(msg.getParties().contains(party));
    }

    @Test
    void getTransactionLocationsReturnsNull() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getTransactionLocations());
    }

    @Test
    void getShipmentIdReturnsReferenceValueIfPresent() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        BCReference ref = mock(BCReference.class);
        when(ref.getReferenceType()).thenReturn(BCReferenceType.ShipmentID);
        when(ref.getReferenceValue()).thenReturn("shipment123");
        msg.getReferences().add(ref);
        assertEquals("shipment123", msg.getShipmentId());
    }

    @Test
    void getShipmentIdReturnsNullIfNoReferences() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getShipmentId());
    }

    @Test
    void getShipmentIdReturnsNullIfNoShipmentIdReference() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        BCReference ref = mock(BCReference.class);
        when(ref.getReferenceType()).thenReturn(BCReferenceType.BookingNumber);
        msg.getReferences().add(ref);
        assertNull(msg.getShipmentId());
    }

    @Test
    void calcTransactionReferencesReturnsReferencesList() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        BCReference ref = mock(BCReference.class);
        msg.getReferences().add(ref);
        assertEquals(1, msg.calcTransactionReferences().size());
    }

    @Test
    void calcTransactionReferencesReturnsEmptyListIfNull() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setReferences(null);
        assertTrue(msg.calcTransactionReferences().isEmpty());
    }

    @Test
    void calcTrasnportLegsReturnsEmptyList() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertTrue(msg.calcTrasnportLegs().isEmpty());
    }

    @Test
    void isSplitReturnsSplitValue() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setSplit(true);
        assertTrue(msg.isSplit());
        msg.setSplit(false);
        assertFalse(msg.isSplit());
    }

    @Test
    void addReferenceAddsReference() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        BCReference ref = mock(BCReference.class);
        msg.addReference(ref);
        assertTrue(msg.getReferences().contains(ref));
    }

    @Test
    void addReferenceInitializesListIfNull() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setReferences(null);
        BCReference ref = mock(BCReference.class);
        msg.addReference(ref);
        assertNotNull(msg.getReferences());
        assertTrue(msg.getReferences().contains(ref));
    }

    @Test
    void generalCommentsListIsInitialized() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNotNull(msg.getGeneralComments());
        assertTrue(msg.getGeneralComments().isEmpty());
    }

    @Test
    void setAndGetGlobalId() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setGlobalId("gid");
        assertEquals("gid", msg.getGlobalId());
    }

    @Test
    void setAndGetTransactionContact() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getTransactionContact());
        msg.setTransactionContact(mock(com.inttra.mercury.booking.model.Common.Artifacts.Contact.class));
        assertNotNull(msg.getTransactionContact());
    }

    @Test
    void setAndGetSplitDetails() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        assertNull(msg.getSplitDetails());
        msg.setSplitDetails(mock(com.inttra.mercury.booking.inbound.confirmation.artifacts.Split.class));
        assertNotNull(msg.getSplitDetails());
    }

    @Test
    void setAndGetChannel() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setChannel(Channel.API);
        assertEquals(Channel.API, msg.getChannel());
    }

    @Test
    void setAndGetSenderIDAndPayloadID() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setSenderID("sender");
        msg.setPayloadID("payload");
        assertEquals("sender", msg.getSenderID());
        assertEquals("payload", msg.getPayloadID());
    }

    @Test
    void setAndGetInttraReference() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setInttraReference("inttraRef");
        assertEquals("inttraRef", msg.getInttraReference());
    }

    @Test
    void setAndGetMessageDateAndCreationDate() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        com.inttra.mercury.booking.model.Common.Artifacts.Date date = mock(com.inttra.mercury.booking.model.Common.Artifacts.Date.class);
        msg.setMessageDate(date);
        msg.setCreationDate(date);
        assertEquals(date, msg.getMessageDate());
        assertEquals(date, msg.getCreationDate());
    }

    @Test
    void setAndGetShipmentIdField() {
        DeclineReplaceMessage msg = new DeclineReplaceMessage();
        msg.setShipmentId("sid");
        assertEquals(null, msg.getShipmentId());
    }
}