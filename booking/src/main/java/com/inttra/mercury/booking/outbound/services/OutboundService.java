package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.concurrent.CompletableFuture;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundService {

    private EnrichmentService enrichmentService;

    @Inject
    public OutboundService(EnrichmentService enrichmentService) {
        this.enrichmentService = enrichmentService;
    }

    public void processBookingOutbound(
        Contract inputContract, EnrichedAttributes enrichedAttributes) {
        CompletableFuture.runAsync(() -> {
            try {
                process(inputContract,enrichedAttributes);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        });
    }

    private void process(
        Contract inputContract, EnrichedAttributes enrichedAttributes) throws Exception {

        // enrich contract
        enrichmentService.contractEnrichment(inputContract,enrichedAttributes);


    }
}
