package com.inttra.mercury.booking.outbound.services;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.subscription.SubscriptionProvider;

import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundServiceImpl implements OutboundService {

    private EnrichmentService enrichmentService;
    private SubscriptionProvider subscriptionProvider;
    private TransformerService transformerService;
    private NetworkParticipantServiceImpl networkParticipantService;
    private TemplateEmailSender templateEmailSender;

    @Inject
    public OutboundServiceImpl(
        EnrichmentService enrichmentService,
        SubscriptionProvider subscriptionProvider,
        TransformerService transformerService,
        NetworkParticipantServiceImpl networkParticipantService,
        TemplateEmailSender templateEmailSender) {

        this.enrichmentService = enrichmentService;
        this.subscriptionProvider = subscriptionProvider;
        this.transformerService = transformerService;
        this.networkParticipantService = networkParticipantService;
        this.templateEmailSender = templateEmailSender;
    }

    @Override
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

    @Override
	public void process(
        Contract inputContract, EnrichedAttributes enrichedAttributes) throws Exception {

    	log.info("Outbound proccesing started for bookingId: " + Strings.nullToEmpty(inputContract.getInttraReference()));

    	// get subscriptions
    	List<Subscription> subscriptionList = subscriptionProvider.getSubscriptions(inputContract, enrichedAttributes);
    	log.info("Subscriptions received count {} ", Optional.ofNullable(subscriptionList).map(List::size).orElse(0));

    	Contract copyOfContract;
    	for (Subscription subscription : subscriptionList) {
    		copyOfContract = inputContract;

    		Integer ownerNetworkParticipantId = getNetworkParticipant(subscription.getInttraCompanyId());
    		// enrichment for party
    		enrichmentService.contractEnrichment(copyOfContract,
                enrichedAttributes,
                ownerNetworkParticipantId,
                subscription.isConvertContainerCodes());
    		log.info("enrichment completed for participantId : {} " , ownerNetworkParticipantId);

    		// send to transformer
    		transformerService.sendToTransformer(copyOfContract,subscription.getEDIActions(),copyOfContract.getBookingStateValue().getContextCode());
    		log.info("Send to transformer (if any).");

    		// send to email.
            if (inputContract.getBookingStateValue() == BookingState.REQUEST) {
                for (Action action : subscription.getEmailActions()) {
                    templateEmailSender.sendTemplateEmail("RequestTemplate", action.getRefId(), null, null);
                }
            }
        }


    }

    private Integer getNetworkParticipant(Integer inttraCompanyId) throws Exception{
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if(!networkParticipant.isPresent())
            throw new Exception("Network participant not found for InttraCompanyId:" + inttraCompanyId.toString());

        return  networkParticipant.get().getId();
    }


}
