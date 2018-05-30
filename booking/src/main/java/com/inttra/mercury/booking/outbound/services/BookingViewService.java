package com.inttra.mercury.booking.outbound.services;


import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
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

    public Map<String, String> getBookingView(List<BookingDetail> bookingDetails) {
        //TODO
        Map<String, String>[] test = objectMapper.convertValue(bookingDetails, Map[].class);
        return null;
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
