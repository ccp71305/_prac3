package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundService {

    private EnrichmentService enrichmentService;
    private SubscriptionService subscriptionService;
    private TransformerService transformerService;


    @Inject
    public OutboundService(EnrichmentService enrichmentService, SubscriptionService subscriptionService, TransformerService transformerService) {
        this.enrichmentService = enrichmentService;
        this.subscriptionService = subscriptionService;
        this.transformerService = transformerService;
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

    public void process(
        Contract inputContract, EnrichedAttributes enrichedAttributes) throws Exception {

        log.info("Outbound proccesing started for bookingId: " + Strings.nullToEmpty(inputContract.getInttraReference()));

        // get subscriptions
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inputContract);
        log.info("Subscriptions fetched. ");

        Contract copyOfContract;
        for (Subscription subscription : subscriptionList) {
            copyOfContract = inputContract;

            // enrichment for party
            enrichmentService.contractEnrichment(copyOfContract,enrichedAttributes,subscription.getParticipantId());
            log.info("enrichment completed for participantId : " + String.valueOf(subscription.getParticipantId()));

            // ContextCode
            String contextCode = getContextCodeForTransformer(inputContract);
            // send to transformer
            transformerService.sendToTransformer(copyOfContract,subscription.getEDIActions(),contextCode);
            log.info("Send to transformer (if any).");

            // send to email.
        }


        // send to Transformer
        log.info("send to transformer");


    }


    private String getContextCodeForTransformer(Contract contract){
        return (contract instanceof BookingRequestContract || contract instanceof CancelMessage) ? "requestBooking" : "confirmBooking" ;
    }


}
