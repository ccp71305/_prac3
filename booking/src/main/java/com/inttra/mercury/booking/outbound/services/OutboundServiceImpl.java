package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.BookingValidationException;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class OutboundServiceImpl implements OutboundService {

    private EnrichmentService enrichmentService;
    private SubscriptionServiceImpl subscriptionService;
    private TransformerService transformerService;
    private NetworkParticipantServiceImpl networkParticipantService;
    private OutboundEmailSender outboundEmailSender;

    @Inject
    public OutboundServiceImpl(
        EnrichmentService enrichmentService,
        SubscriptionServiceImpl subscriptionService,
        TransformerService transformerService,
        NetworkParticipantServiceImpl networkParticipantService,
        OutboundEmailSender outboundEmailSender) {

        this.enrichmentService = enrichmentService;
        this.subscriptionService = subscriptionService;
        this.transformerService = transformerService;
        this.networkParticipantService = networkParticipantService;
        this.outboundEmailSender = outboundEmailSender;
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

    public void processValidationErrors(BookingValidationException validationException) {
        Contract inputContract = validationException.getContract();
        EnrichedAttributes enrichedAttributes = validationException.getEnrichedAttributes();

        // get subscriptions
        List<Subscription> subscriptionList = getSubscriptions(inputContract.getTransactionParties(),
                enrichedAttributes.getTransactionPartyList(), inputContract.getBookingStateValue());
        log.info("Subscriptions received count {} ", Optional.ofNullable(subscriptionList).map(List::size).orElse(0));

        //Send Emails.
    }

    @Override
	public void process(Contract inputContract, EnrichedAttributes enrichedAttributes) {

    	log.info("Outbound proccesing started for bookingId: " + Strings.nullToEmpty(inputContract.getInttraReference()));

    	// get subscriptions
        List<Subscription> subscriptionList = getSubscriptions(inputContract.getParties(),
                enrichedAttributes.getTransactionPartyList(),
                inputContract.getBookingStateValue());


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
            List<String> recipients = subscription.getEmailActions()
                .stream()
                .map(Action::getRefId)
                .collect(Collectors.toList());
            outboundEmailSender.sendSuccessEmail(inputContract, recipients);
        }


    }

    private Integer getNetworkParticipant(Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if(!networkParticipant.isPresent())
            throw new RuntimeException("Network participant not found for InttraCompanyId:" + inttraCompanyId.toString());

        return  networkParticipant.get().getId();
    }

    private List<Subscription> getSubscriptions(List<? extends Party> parties,
                                                             List<? extends Party> resolvedParties,
                                                             BookingState bookingState) {

        List<Integer> inttraCompanyIdList = new ArrayList<>();

        final Set<PartyRole> transactionRoles = parties.stream().map(x -> x.calcPartyRole()).collect(Collectors.toSet());
        List<Integer> inttraCopanyIdList = resolvedParties.stream()
                .filter(x -> transactionRoles.contains(x.calcPartyRole()))
                .map(resolvedParty -> Integer.valueOf(resolvedParty.getPartyId()))
                .collect(Collectors.toList());

        return subscriptionService.getSubscriptions(inttraCompanyIdList,bookingState.getContextCode());
    }


}
