package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionHelper;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundService {

    private EnrichmentService enrichmentService;
    private SubscriptionService subscriptionService;
    private TransformerService transformerService;
    private NetworkParticipantService networkParticipantService;


    @Inject
    public OutboundService(
        EnrichmentService enrichmentService,
        SubscriptionService subscriptionService,
        TransformerService transformerService,
        NetworkParticipantService networkParticipantService) {

        this.enrichmentService = enrichmentService;
        this.subscriptionService = subscriptionService;
        this.transformerService = transformerService;
        this.networkParticipantService = networkParticipantService;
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
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inputContract, enrichedAttributes);
        log.info("Subscriptions fetched. ");

        Contract copyOfContract;
        for (Subscription subscription : subscriptionList) {
            copyOfContract = inputContract;

            Integer ownerNetworkParticipantId = getNetworkParticipant(subscription.getInttraCompnayId());
            // enrichment for party
            enrichmentService.contractEnrichment(copyOfContract,enrichedAttributes,ownerNetworkParticipantId);
            log.info("enrichment completed for participantId : " + String.valueOf(ownerNetworkParticipantId));

            // send to transformer
            String contextCode = String.valueOf(
                SubscriptionHelper.
                    getContextCodeFromBookingState(copyOfContract.getBookingStateValue()));
            transformerService.sendToTransformer(copyOfContract,subscription.getEDIActions(),contextCode);
            log.info("Send to transformer (if any).");

            // send to email.
        }


        // send to Transformer
        log.info("send to transformer");


    }

    private Integer getNetworkParticipant(Integer inttraCompanyId) throws Exception{
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if(!networkParticipant.isPresent())
            throw new Exception("Network participant not found for InttraCompanyId:" + inttraCompanyId.toString());

        return  networkParticipant.get().getId();
    }


}
