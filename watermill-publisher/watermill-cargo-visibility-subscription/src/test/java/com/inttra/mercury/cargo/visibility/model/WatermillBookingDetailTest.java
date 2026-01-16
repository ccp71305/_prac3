package com.inttra.mercury.cargo.visibility.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WatermillBookingDetailTest {
    @Test
    void getBookingNumber_returnsEmpty_whenPayloadIsNull() {
        WatermillBookingDetail detail = WatermillBookingDetail.builder().payload(null).build();
        assertTrue(detail.getBookingNumber().isEmpty());
    }

    @Test
    void getBookingNumber_returnsEmpty_whenReferencesIsNull() {
        BookingContract payload = mockBookingContract(null);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().payload(payload).build();
        assertTrue(detail.getBookingNumber().isEmpty());
    }

    @Test
    void getBookingNumber_returnsEmpty_whenReferencesIsEmpty() {
        BookingContract payload = mockBookingContract(Collections.emptyList());
        WatermillBookingDetail detail = WatermillBookingDetail.builder().payload(payload).build();
        assertTrue(detail.getBookingNumber().isEmpty());
    }

    @Test
    void getBookingNumber_returnsEmpty_whenNoBookingNumberReference() {
        Reference ref = new Reference();
        ref.setReferenceType(ReferenceType.INTTRAReferenceNumber);
        ref.setReferenceValue("inttra ref");
        BookingContract payload = mockBookingContract(List.of(ref));
        WatermillBookingDetail detail = WatermillBookingDetail.builder().payload(payload).build();
        assertTrue(detail.getBookingNumber().isEmpty());
    }

    @Test
    void getBookingNumber_returnsBookingNumber_whenPresent() {
        Reference ref1 = new Reference();
        ref1.setReferenceType(ReferenceType.ShipperReferenceNumber);
        ref1.setReferenceValue("Shiiper Ref");
        Reference ref2 = new Reference();
        ref2.setReferenceType(ReferenceType.BookingNumber);
        ref2.setReferenceValue("BN123");
        BookingContract payload = mockBookingContract(List.of(ref1, ref2));
        WatermillBookingDetail detail = WatermillBookingDetail.builder().payload(payload).build();
        assertEquals(Optional.of("BN123"), detail.getBookingNumber());
    }

    @Test
    void getBookingParties_returnsEmptySet_whenEnrichedAttributesIsNull() {
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(null).build();
        assertTrue(detail.getBookingParties().isEmpty());
    }

    @Test
    void getBookingParties_returnsEmptySet_whenMultiVersionAttributesIsNull() {
        EnrichedAttributes attrs = mockEnrichedAttributes(null);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertTrue(detail.getBookingParties().isEmpty());
    }

    @Test
    void getBookingParties_returnsEmptySet_whenPartyMapIsEmpty() {
        MultiVersionAttributes mva = mockMultiVersionAttributes(Collections.emptyMap());
        EnrichedAttributes attrs = mockEnrichedAttributes(mva);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertTrue(detail.getBookingParties().isEmpty());
    }

    @Test
    void getBookingParties_skipsNullAndEmptyPartyLists() {
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("A", null);
        partyMap.put("B", Collections.emptyList());
        MultiVersionAttributes mva = mockMultiVersionAttributes(partyMap);
        EnrichedAttributes attrs = mockEnrichedAttributes(mva);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertTrue(detail.getBookingParties().isEmpty());
    }

    @Test
    void getBookingParties_skipsNullCompanyIds() {
        TransactionParty party1 = new TransactionParty();
        party1.setPartyINTTRACompanyId(null);
        TransactionParty party2 = new TransactionParty();
        party2.setPartyINTTRACompanyId("ID1");
        List<TransactionParty> parties = Arrays.asList(party1, party2);
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("A", parties);
        MultiVersionAttributes mva = mockMultiVersionAttributes(partyMap);
        EnrichedAttributes attrs = mockEnrichedAttributes(mva);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        Set<String> result = detail.getBookingParties();
        assertEquals(Set.of("ID1"), result);
    }

    @Test
    void getBookingParties_returnsAllValidCompanyIds() {
        TransactionParty party1 = new TransactionParty();
        party1.setPartyINTTRACompanyId("ID1");
        TransactionParty party2 = new TransactionParty();
        party2.setPartyINTTRACompanyId("ID2");
        List<TransactionParty> parties = Arrays.asList(party1, party2);
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("A", parties);
        partyMap.put("B", List.of(party1));
        MultiVersionAttributes mva = mockMultiVersionAttributes(partyMap);
        EnrichedAttributes attrs = mockEnrichedAttributes(mva);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        Set<String> result = detail.getBookingParties();
        assertEquals(Set.of("ID1", "ID2"), result);
    }

    // Helper methods to mock dependencies
    private BookingContract mockBookingContract(List<Reference> refs) {
        BookingContract contract = new BookingContract();
        contract.setReferences(refs);
        return contract;
    }

    private EnrichedAttributes mockEnrichedAttributes(MultiVersionAttributes mva) {
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(mva);
        return attrs;
    }

    private MultiVersionAttributes mockMultiVersionAttributes(Map<String, List<TransactionParty>> partyMap) {
        MultiVersionAttributes mva = new MultiVersionAttributes();
        mva.setPartyMap(partyMap);
        return mva;
    }

    @Test
    void getCarrierParty_returnsNull_whenEnrichedAttributesIsNull() {
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(null).build();
        assertNull(detail.getCarrierParty());
    }

    @Test
    void getCarrierParty_returnsNull_whenMultiVersionAttributesIsNull() {
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(null);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertNull(detail.getCarrierParty());
    }

    @Test
    void getCarrierParty_returnsNull_whenPartyMapIsEmpty() {
        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(new HashMap<>());
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertNull(detail.getCarrierParty());
    }

    @Test
    void getCarrierParty_returnsNull_whenNoCarrierPartyExists() {
        TransactionParty party1 = new TransactionParty();
        party1.setPartyRole("shipper");
        party1.setPartyINTTRACompanyId("SHIP123");
        TransactionParty party2 = new TransactionParty();
        party2.setPartyRole("consignee");
        party2.setPartyINTTRACompanyId("CONS123");

        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Shipper", List.of(party1));
        partyMap.put("Consignee", List.of(party2));

        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(partyMap);
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertNull(detail.getCarrierParty());
    }

    @Test
    void getCarrierParty_returnsCarrier_whenCarrierPartyExists() {
        TransactionParty carrierParty = new TransactionParty();
        carrierParty.setPartyRole("carrier");
        carrierParty.setPartyINTTRACompanyId("CARRIER123");
        TransactionParty shipperParty = new TransactionParty();
        shipperParty.setPartyRole("shipper");
        shipperParty.setPartyINTTRACompanyId("SHIP123");

        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Carrier", List.of(carrierParty));
        partyMap.put("Shipper", List.of(shipperParty));

        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(partyMap);
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        TransactionParty result = detail.getCarrierParty();
        assertNotNull(result);
        assertEquals("carrier", result.getPartyRole().toLowerCase());
        assertEquals("CARRIER123", result.getPartyINTTRACompanyId());
    }

    @Test
    void getCarrierParty_returnsCarrier_caseInsensitive() {
        TransactionParty carrierParty = new TransactionParty();
        carrierParty.setPartyRole("CARRIER");
        carrierParty.setPartyINTTRACompanyId("CARRIER456");

        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("carrier", List.of(carrierParty));

        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(partyMap);
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        TransactionParty result = detail.getCarrierParty();
        assertNotNull(result);
        assertEquals("CARRIER", result.getPartyRole());
        assertEquals("CARRIER456", result.getPartyINTTRACompanyId());
    }

    @Test
    void getCarrierParty_returnsFirstCarrier_whenMultipleCarriersExist() {
        TransactionParty carrier1 = new TransactionParty();
        carrier1.setPartyRole("Carrier");
        carrier1.setPartyINTTRACompanyId("CARRIER1");
        TransactionParty carrier2 = new TransactionParty();
        carrier2.setPartyRole("Carrier");
        carrier2.setPartyINTTRACompanyId("CARRIER2");

        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Carrier", Arrays.asList(carrier1, carrier2));

        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(partyMap);
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        TransactionParty result = detail.getCarrierParty();
        assertNotNull(result);
        assertEquals("CARRIER1", result.getPartyINTTRACompanyId());
    }

    @Test
    void getCarrierParty_returnsNull_whenCarrierListIsEmpty() {
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Carrier", Collections.emptyList());

        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(partyMap);
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertNull(detail.getCarrierParty());
    }

    @Test
    void getCarrierParty_returnsNull_whenCarrierListIsNull() {
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Carrier", null);

        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        multiVersion.setPartyMap(partyMap);
        EnrichedAttributes attrs = new EnrichedAttributes();
        attrs.setMultiVersionAttributes(multiVersion);
        WatermillBookingDetail detail = WatermillBookingDetail.builder().enrichedAttributes(attrs).build();
        assertNull(detail.getCarrierParty());
    }
}
