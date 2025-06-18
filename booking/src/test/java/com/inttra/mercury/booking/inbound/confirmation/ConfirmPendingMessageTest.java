package com.inttra.mercury.booking.inbound.confirmation;

import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfirmPendingMessageTest {

    @Test
    void testGetSinglePartyOfTypeReturnsPresent() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).build();
        msg.addTransactionParty(party);
        assertTrue(msg.getSinglePartyOfType(PartyRole.Carrier).isPresent());
    }

    @Test
    void testGetSinglePartyOfTypeReturnsEmpty() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertTrue(msg.getSinglePartyOfType(PartyRole.Carrier).isEmpty());
    }

    @Test
    void testGetPartyIDReturnsId() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyINTTRACompanyId("ID123")
                .build();
        msg.addTransactionParty(party);
        assertEquals("ID123", msg.getPartyID(PartyRole.Carrier));
    }

    @Test
    void testGetPartyIDReturnsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.getPartyID(PartyRole.Carrier));
    }

    @Test
    void testGetCarrierId() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyINTTRACompanyId("CARRIERID")
                .build();
        msg.addTransactionParty(party);
        assertEquals("CARRIERID", msg.getCarrierId());
    }

    @Test
    void testGetShipperId() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Shipper.toString())
                .partyINTTRACompanyId("SHIPPERID")
                .build();
        msg.addTransactionParty(party);
        assertEquals("SHIPPERID", msg.getShipperId());
    }

    @Test
    void testGetForwarderId() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Forwarder.toString())
                .partyINTTRACompanyId("FORWARDERID")
                .build();
        msg.addTransactionParty(party);
        assertEquals("FORWARDERID", msg.getForwarderId());
    }

    @Test
    void testGetBookerId() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder()
                .partyRole(PartyRole.Booker.toString())
                .partyINTTRACompanyId("BOOKERID")
                .build();
        msg.addTransactionParty(party);
        assertEquals("BOOKERID", msg.getBookerId());
    }

    @Test
    void testGetCarrierReturnsParty() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).build();
        msg.addTransactionParty(party);
        assertNotNull(msg.getCarrier());
    }

    @Test
    void testGetCarrierReturnsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.getCarrier());
    }

    @Test
    void testGetBookerReturnsParty() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).build();
        msg.addTransactionParty(party);
        assertNotNull(msg.getBooker());
    }

    @Test
    void testGetBookerReturnsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.getBooker());
    }

    @Test
    void testGetBookingStateValue() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setBookingState(BookingState.REQUEST);
        assertEquals(BookingState.REQUEST, msg.getBookingStateValue());
    }

    @Test
    void testGetShipmentIdReturnsValue() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        BCReference ref = new BCReference();
        ref.setReferenceType(BCReferenceType.ShipmentID);
        ref.setReferenceValue("SHIPID");
        msg.addReference(ref);
        assertEquals("SHIPID", msg.getShipmentId());
    }

    @Test
    void testGetShipmentIdReturnsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.getShipmentId());
    }

    @Test
    void testAddEquipment() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        Equipment eq = Equipment.builder().build();
        msg.addEquipment(eq);
        assertTrue(msg.getEquipments().contains(eq));
    }

    @Test
    void testAddTransportLeg() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        Leg leg = Leg.builder().build();
        msg.addTransportLeg(leg);
        assertTrue(msg.getTransportLegs().contains(leg));
    }

    @Test
    void testAddTransactionParties() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().build();
        msg.addTransactionParties(party);
        assertTrue(msg.getParties().contains(party));
    }

    @Test
    void testGetTransactionParties() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().build();
        msg.addTransactionParty(party);
        assertTrue(msg.getTransactionParties().contains(party));
    }

    @Test
    void testGetPartyReturnsParty() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).build();
        msg.addTransactionParty(party);
        assertNotNull(msg.getParty(PartyRole.Booker));
    }

    @Test
    void testGetPartyReturnsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.getParty(PartyRole.Booker));
    }

    @Test
    void testAddTransactionParty() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        TransactionParty party = TransactionParty.builder().build();
        msg.addTransactionParty(party);
        assertTrue(msg.getParties().contains(party));
    }

    @Test
    void testAddReference() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        BCReference ref = new BCReference();
        msg.addReference(ref);
        assertTrue(msg.getReferences().contains(ref));
    }

    @Test
    void testCalcTransactionReferences() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        BCReference ref = new BCReference();
        msg.addReference(ref);
        List<TransactionReference> refs = msg.calcTransactionReferences();
        assertEquals(1, refs.size());
    }

    @Test
    void testCalcTransactionReferencesNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setReferences(null);
        List<TransactionReference> refs = msg.calcTransactionReferences();
        assertNotNull(refs);
        assertTrue(refs.isEmpty());
    }

    @Test
    void testCalcTrasnportLegs() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        Leg leg = Leg.builder().build();
        msg.addTransportLeg(leg);
        List<TransportLeg> legs = msg.calcTrasnportLegs();
        assertEquals(1, legs.size());
    }

    @Test
    void testCalcTrasnportLegsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setTransportLegs(null);
        List<TransportLeg> legs = msg.calcTrasnportLegs();
        assertNotNull(legs);
        assertTrue(legs.isEmpty());
    }

    @Test
    void testCalcEquipment() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        Equipment eq = Equipment.builder().build();
        msg.addEquipment(eq);
        List<Equipment> eqs = msg.calcEquipment();
        assertEquals(1, eqs.size());
    }

    @Test
    void testCalcEquipmentNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setEquipments(null);
        List<Equipment> eqs = msg.calcEquipment();
        assertNotNull(eqs);
        assertTrue(eqs.isEmpty());
    }

    @Test
    void testCalcPackageDetails() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        PackageDetails pd = PackageDetails.builder().build();
        msg.setPackageDetails(Collections.singletonList(pd));
        List<PackageDetails> pds = msg.calcPackageDetails();
        assertEquals(1, pds.size());
    }

    @Test
    void testCalcPackageDetailsNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setPackageDetails(null);
        List<PackageDetails> pds = msg.calcPackageDetails();
        assertNotNull(pds);
        assertTrue(pds.isEmpty());
    }

    @Test
    void testCalcSiDueDate() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.calcSiDueDate());
    }

    @Test
    void testCalcVgmDueDate() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.calcVgmDueDate());
    }

    @Test
    void testIsSplit() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setSplit(true);
        assertTrue(msg.isSplit());
    }

    @Test
    void testCalcCarrierSourceBookingNumber() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        BCReference ref = new BCReference();
        ref.setReferenceType(BCReferenceType.CarrierSourceBookingNumber);
        ref.setReferenceValue("CSBN");
        msg.addReference(ref);
        assertEquals("CSBN", msg.calcCarrierSourceBookingNumber());
    }

    @Test
    void testCalcCarrierSourceBookingNumberNull() {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        assertNull(msg.calcCarrierSourceBookingNumber());
    }
}