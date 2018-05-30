package com.inttra.mercury.booking.outbound.services;


import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.outbound.model.BookingKey;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
import java.util.HashMap;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;

import java.util.List;
import java.util.Map;

@Slf4j
public class BookingViewService {

    private static ObjectMapper objectMapper = new ObjectMapper();
    private EnrichmentService enrichmentService;

    @Inject
    public BookingViewService(EnrichmentService enrichmentService) {
        this.enrichmentService = enrichmentService;
    }

    public Map<String, String> getBookingView(Booking booking) {
        Map<String, String> bookingKeyStringMap = new HashMap<>();
        if(booking != null) {

            // Add Shipment ID
            String shipmentId = booking.calcLastReferenceValue(x ->
                ReferenceType.ShipmentID.toString().equals(x.calcReferenceType()));
            bookingKeyStringMap.put(BookingKey.ShipmentID.toString(), shipmentId);

            // Add ShipperReferenceNumber
            String shipperReferenceNumber = booking.calcLastReferenceValue(x ->
                ReferenceType.ShipperReferenceNumber.toString().equals(x.calcReferenceType()));
            bookingKeyStringMap.put(BookingKey.ShipperReferenceNumber.toString(), shipperReferenceNumber);

            // Add FrieghtForwarderRefNumber
            String frieghtForwarderRefNumber = booking.calcLastReferenceValue(x ->
                ReferenceType.FreightForwarderRefNumber.toString().equals(x.calcReferenceType()));
            bookingKeyStringMap.put(BookingKey.FreightForwarderRefNumber.toString(), frieghtForwarderRefNumber);

        }

        return bookingKeyStringMap;
    }

    public <T extends Contract> Contract enrich(T contract, EnrichedAttributes enrichedAttributes, int networkParticipantId, boolean convertContainerCodes) {
        Contract copyOfContract = Json.fromJsonString(Json.toJsonString(contract), contract.getClass());

        // enrichment for party
        enrichmentService.contractEnrichment(copyOfContract,
                enrichedAttributes,
                networkParticipantId,
                convertContainerCodes);
        log.info("enrichment completed for participantId : {} ", networkParticipantId);
        return copyOfContract;
    }
}
