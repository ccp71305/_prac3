package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.util.CollectionUtils;
import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.AperakMessage;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.util.CollectionSupport;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import static java.util.stream.Collectors.groupingBy;

@Singleton
@Slf4j
public class OutboundServiceImpl implements OutboundService {

    private EnrichmentService enrichmentService;
    private SubscriptionServiceImpl subscriptionService;
    private TransformerService transformerService;
    private IntegrationProfileService integrationProfileService;
    private NetworkParticipantService networkParticipantService;
    private FormatService formatService;
    private OutboundEmailSender outboundEmailSender;
    private BlacklistEmailService blacklistEmailService;
    private EventLogger eventLogger;
    private SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    private CustomizationHandler customizationHandler;
    private BookingDetailDao bookingDetailDao;
    private final ExecutorService executorService;
    private MigrationLogic migrationLogic;

    private static final MessageSupport messages = new MessageSupport("BookingLocator");
    static final String CODE_999999 = "999999";
    static final String PARTYID_ROLE_FRMT = "%s_%s";


    @Inject
    public OutboundServiceImpl(
            EnrichmentService enrichmentService,
            SubscriptionServiceImpl subscriptionService,
            TransformerService transformerService,
            NetworkParticipantService networkParticipantService,
            IntegrationProfileService integrationProfileService,
            FormatService formatService,
            OutboundEmailSender outboundEmailSender,
            BlacklistEmailService blacklistEmailService,
            EventLogger eventLogger,
            SubscriptionConditionEvaluator subscriptionConditionEvaluator,
            CustomizationHandler customizationHandler,
            BookingDetailDao bookingDetailDao,
            @Named("outbound") ExecutorService executor,
            MigrationLogic migrationLogic) {

        this.enrichmentService = enrichmentService;
        this.subscriptionService = subscriptionService;
        this.transformerService = transformerService;
        this.networkParticipantService = networkParticipantService;
        this.formatService = formatService;
        this.integrationProfileService = integrationProfileService;
        this.outboundEmailSender = outboundEmailSender;
        this.blacklistEmailService = blacklistEmailService;
        this.eventLogger = eventLogger;
        this.subscriptionConditionEvaluator = subscriptionConditionEvaluator;
        this.customizationHandler = customizationHandler;
        this.bookingDetailDao = bookingDetailDao;
        this.executorService = executor;
        this.migrationLogic = migrationLogic;
    }

    @Override
    public void processOutbound(Booking booking, MetaData inMetaData) {
        final MetaData metaData = (inMetaData == null ) ? eventLogger.logStartRootWorkflowEvent(true) : inMetaData;
        
        executorService.submit(() -> {
            try {
                log.info("Outbound executor: {}", executorService);
                process(booking, metaData);
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
                BookingDetail detail = booking.getDetails().get(booking.getDetails().size()-1);
                Contract inputContract = detail.getPayload();
                processInternalError(inputContract,
                        new InternalException("Error in Outbound Service", ex), null);
                eventLogger.logCloseWorkflowEvent(metaData, false);
            }
        });
    }
    
    @Timed
    void process(Booking booking, MetaData metaData) {
        Event event = eventLogger.logStartRunEvent(metaData, "-outbound");

        BookingDetail detail = booking.getDetails().get(booking.getDetails().size()-1);
        Contract inputContract = detail.getPayload();

        Map<String, String> tokenAccumalator = calcTokens(booking);

        log.info("Outbound proccesing started for bookingId: " + Strings.nullToEmpty(inputContract.getInttraReference()));
        Channel channel = booking.getChannel();
        EnrichedAttributes enrichedAttributes = detail.getEnrichedAttributes();
        // get subscriptions
        List<TransactionParty> allHeaderParties = getAllHeaderParties(booking);
        List<TransactionParty> transactionPartyList = allHeaderParties.stream()
        		// XXX provisional step to suppress duplicate output for non-INTTRA bookings
        		// that are also being processed by the legacy system
                .filter(party -> PartyRole.Carrier.name().equals(party.getPartyRole()) || (detail.isNonInttraBooking() ? migrationLogic.isParticipantMigrated(party) : true))
                .collect(Collectors.toList());
        
        // Override Carrier from calcCarrier for Brand swap
        for (int i=0; i<transactionPartyList.size(); i++) {
        	if (PartyRole.Carrier.name().equals(transactionPartyList.get(i).getPartyRole())){
        		transactionPartyList.set(i, booking.calcCarrier());
        		break;
        	}
        }
        
        // XXX provisional step to suppress duplicate output for non-INTTRA bookings
        // that are also processed by the legacy system; if only one party is left after
        // filtering and that party is also the carrier, then don't generate any output
        // as it will be handled by legacy
        if (detail.isNonInttraBooking() && transactionPartyList.size() == 1 && PartyRole.Carrier.name().equals(transactionPartyList.get(0).getPartyRole())) {
        	transactionPartyList.clear();
        }
        
        Set<Integer> inttraCompanyIdList = transactionPartyList.stream()
            .filter(party -> StringUtils.isNumeric(party.getPartyId()))
            .map(party -> Integer.valueOf(party.getPartyId()))
            .collect(Collectors.toSet());

        eventLogger.logCloseRunEvent(event, metaData,true, tokenAccumalator);

        for (Integer inttraCompanyId : inttraCompanyIdList) {
            List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inttraCompanyId);
        	processSubscriptions(subscriptionList, booking, metaData, event, detail,inputContract, channel, enrichedAttributes);
        }

        // send notification(Push & NotifyMe).
        List<String> filteredRecipients = new ArrayList<>();
        Event notificationEvent = eventLogger.logStartRunEvent(metaData, "-notifcation");
        Map<String, String> notificationTokens = new HashMap<>();
        Contract latestCustomerContract = null;

        List<String> pushNotificationEmailAddresses = transactionPartyList.stream()
            .map(TransactionParty::getPushNotificationEmailAddresses)
            .flatMap(List::stream).filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .distinct().collect(Collectors.toList());

        // filter blacklisted email
        pushNotificationEmailAddresses = blacklistEmailService.validate(pushNotificationEmailAddresses);
        notificationTokens.put(EventGenerator.TOKEN_PUSHNOTIFICATION_EMAILS, StringUtils.join(pushNotificationEmailAddresses, ","));
        log.debug(String.format("PushNotificationEmails: %s" , StringUtils.join(pushNotificationEmailAddresses, ",")));

        // Add to filtered list.
        filteredRecipients.addAll(pushNotificationEmailAddresses);


        // NotifyMe is triggered only for Carrier based Transaction
        if(booking.calcState().isCarrierStatus()) {
            Map<String, Boolean> emailAddressNotifiyMeMap = new HashMap<>();

            // fetch latest notifyme flag for each email address in Request/Amend transactions
            booking.getDetails().stream()
                .map(BookingDetail::getPayload)
                .filter(contract -> contract.getBookingStateValue().isActive() && !contract.getBookingStateValue().isCarrierStatus())
                .map(contract -> (BookingRequestContract) contract)
                .forEach(contract -> {
                if(contract.getTransactionContact() != null && contract.getTransactionContact().getEmails() != null) {
                    contract.getTransactionContact().getEmails()
                        .forEach(emailAddress -> emailAddressNotifiyMeMap.put(emailAddress, contract.isNotifyMe()));
                }
            });

            List<String> notifyMeEmailAddresses = emailAddressNotifiyMeMap.entrySet().stream()
                .filter(x -> x.getValue()).map(Map.Entry::getKey)
                .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress)).distinct().collect(Collectors.toList());

            // filter blacklisted email
            notifyMeEmailAddresses = blacklistEmailService.validate(notifyMeEmailAddresses);
            notificationTokens.put(EventGenerator.TOKEN_NOTIFYME_EMAILS, StringUtils.join(notifyMeEmailAddresses, ","));
            log.debug(String.format("NotifyMe emails: %s" , StringUtils.join(pushNotificationEmailAddresses, ",")));
            // Add to filtered list.
            filteredRecipients.addAll(notifyMeEmailAddresses);
        }

        // enrich it with 0 as the ownerid , No alias resolution
        inputContract = enrichmentService.enrich(inputContract, enrichedAttributes, 0, false, false, false);
        supplementOutboundContract(inputContract, booking);

        // remove carrierScac
        inputContract.getTransactionParties().stream().filter(party -> PartyRole.Carrier.equals(party.calcPartyRole()))
            .forEach(transactionParty -> {
                transactionParty.setPartyScac(null);
                transactionParty.setPartyResolvedAlias(null);
            });



        BookingDetail latestCustomerBookingDetail = booking.getLatestCustomerBookingDetail();

        if(latestCustomerBookingDetail != null) {
            latestCustomerContract = latestCustomerBookingDetail.getPayload();
            EnrichedAttributes latestCustomerEnrichedAttributes = latestCustomerBookingDetail.getEnrichedAttributes();

            latestCustomerContract = enrichmentService.enrich(latestCustomerContract, latestCustomerEnrichedAttributes, 0, false, false, false);
            supplementOutboundContract(latestCustomerContract, booking);
            // remove carrierScac
            latestCustomerContract.getTransactionParties().stream().filter(party -> PartyRole.Carrier.equals(party.calcPartyRole()))
                .forEach(transactionParty -> {
                    transactionParty.setPartyScac(null);
                    transactionParty.setPartyResolvedAlias(null);
                });
        }
        ConfirmPendingMessage latestCarrierContract = booking.getLatestCarrierContract();
        outboundEmailSender.sendPushNotificationEmail(inputContract, (BookingRequestContract) latestCustomerContract,
            latestCarrierContract, filteredRecipients, channel, getEmailReferences(inputContract),
            detail.getOriginalInttraReferenceNumber(), booking.getDetails().size());

        eventLogger.logCloseRunEvent(notificationEvent, metaData,true, notificationTokens);

    }
    
    /**
     * Entry point for manually (re)processing outbound for a single subscription.
     */
    public List<Action> reprocessOutbound(String inttraReferenceNumber, String sequenceNumber, String subscriptionHashKey, String rootWorkflowId, String parentWorkflowId, String workflowId) {
    	MetaData metaData = eventLogger.buildInitialMetaData(
    			StringUtils.isBlank(rootWorkflowId) ? workflowId : rootWorkflowId, 
    			StringUtils.isBlank(parentWorkflowId) ? workflowId : parentWorkflowId, 
    			workflowId);
    	return withBooking(inttraReferenceNumber, sequenceNumber, (booking, bookingDetail) -> processSubscription(booking, metaData, bookingDetail, subscriptionHashKey));
    }

    List<Action> processSubscription(Booking booking, MetaData metaData, BookingDetail bookingDetail, String subscriptionHashKey) {
    	Subscription subscription = subscriptionService.findByHashKey(subscriptionHashKey);
    	if (subscription != null) {
			Event event = eventLogger.logStartRunEvent(metaData, "-outbound");
			eventLogger.logCloseRunEvent(event, metaData, true, calcTokens(booking));
			return processSubscriptions(CollectionSupport.list(subscription), booking, metaData, event, bookingDetail, bookingDetail.getPayload(), booking.getChannel(), bookingDetail.getEnrichedAttributes());
    	}
    	else {
    		throw new IllegalArgumentException(String.format("No subscription %s", subscriptionHashKey));
    	}
    }
    
    /**
     * Entry point for manually (re)sending an outbound email enriched for a particular company.
     */
    public List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer ownerCompanyId, String email) {
    	return withBooking(inttraReferenceNumber, sequenceNumber, (booking, bookingDetail) -> processEmail(booking, new MetaData(), bookingDetail, ownerCompanyId, email)); 
    }

    List<Action> processEmail(Booking booking, MetaData metaData, BookingDetail bookingDetail, Integer ownerCompanyId, String email) {
        Integer ownerNetworkParticipantId = getNetworkParticipant(ownerCompanyId);
        if (ownerNetworkParticipantId != null) {
        	Contract copyOfContract = enrichmentService.enrich(bookingDetail.getPayload(), bookingDetail.getEnrichedAttributes(), ownerNetworkParticipantId, true);
        	supplementOutboundContract(copyOfContract, booking);
        	copyOfContract.setInttraReference(booking.getInttraReferenceNumber());
        	List<Action> emailActions = CollectionSupport.list(Action.builder().actionType(ActionType.EMAIL).refId(email).build());

            Event event = eventLogger.logStartRunEvent(metaData, "-email");
        	Map<String, String> tokens = new HashMap<String, String>();
        	List<Action> actionsPerformed =  processEmail(booking, metaData, bookingDetail, booking.getChannel(), copyOfContract, tokens, emailActions);
        	eventLogger.logCloseRunEvent(event, metaData, true, tokens);

        	return actionsPerformed;
        }
        else {
        	throw new IllegalArgumentException(String.format("No network participant for company %s", ownerCompanyId));
        }
    }
    
    Map<String, String> calcTokens(Booking booking) {
        Map<String, String> tokenAccumulator = new HashMap<>();
        tokenAccumulator.put(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER, booking.getInttraReferenceNumber());
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKING_ID, booking.getBookingId());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPMENT_ID, booking.getShipmentId());
        tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_REF, booking.getCarrierReferenceNumber());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_REF,
                StringUtils.join(booking.calcShipperReferenceNumbers(), ','));
        tokenAccumulator.put(EventGenerator.TOKEN_FORWARDER_REF,
                StringUtils.join(booking.calcShipperReferenceNumbers(), ','));
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKER_COMPANY_ID, booking.getBookerId());
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKER_NAME, booking.getBookerName());
        tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_ID, booking.getCarrierId());
        tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_NAME, booking.getCarrierName());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_ID, booking.getShipperId());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_NAME, booking.getShipperName());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_ID, booking.getForwarderId());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_NAME, booking.getForwarderName());

        tokenAccumulator.put(EventGenerator.TOKEN_CHANNEL, "" + booking.getChannel());
        tokenAccumulator.put(EventGenerator.TOKEN_USER, booking.calcCreatedBy());
        tokenAccumulator.put(EventGenerator.TOKEN_STATE, booking.calcState().getDisplayCode());
        tokenAccumulator.put(EventGenerator.TOKEN_NON_INTTRA_BOOKING, "" + booking.isNonInttraBooking());

        return tokenAccumulator;
    }

    List<Action> processSubscriptions(List<Subscription> subscriptionList, Booking booking, MetaData metaData, Event event, 
    		BookingDetail detail, Contract inputContract, Channel channel, EnrichedAttributes enrichedAttributes) {
        log.info("Subscriptions received count {} ", subscriptionList == null ? 0 : subscriptionList.size());

        List<Subscription> resultSubscriptionList = new ArrayList<>();

        // Get values from Booking.
        Map<String, String> conditionValueMap = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking);

        // fetch non-grouped subscriptions.
        List<Subscription> nonGroupedSubscriptions = subscriptionList.stream().filter(subscription -> Strings.isNullOrEmpty(subscription.getGroupName())).collect(Collectors.toList());
        List<Subscription> evaluatedNonGroupedSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(nonGroupedSubscriptions, conditionValueMap, this::successPredicate);
        log.info("Subscriptions count after condition evaluation (Non-Grouped ){} ", evaluatedNonGroupedSubscriptionList == null ? 0 : evaluatedNonGroupedSubscriptionList.size());
        resultSubscriptionList.addAll(evaluatedNonGroupedSubscriptionList);

        // fetch Grouped Subscriptions.
        Map<String, List<Subscription>> subscriptionsGroupedByGroupName = subscriptionList.stream().filter(subscription -> !Strings.isNullOrEmpty(subscription.getGroupName()))
            .collect(groupingBy(Subscription::getGroupName));

        // evaluated grouped subscriptions.
        List<Subscription> evaluatedGroupedSubscriptionList = evaluateGroupedSubscriptions(subscriptionsGroupedByGroupName, conditionValueMap);
        log.info("Subscriptions count after condition evaluation (Grouped ){} ", evaluatedGroupedSubscriptionList == null ? 0 : evaluatedGroupedSubscriptionList.size());
        resultSubscriptionList.addAll(evaluatedGroupedSubscriptionList);

        List<Action> actionsPerformed = new ArrayList<Action>();
        
        if (resultSubscriptionList != null && !resultSubscriptionList.isEmpty()) {
            for (Subscription subscription : resultSubscriptionList) {
                Event subscriptionEvent = eventLogger.logStartRunEvent(metaData,"-subscription");
                Map<String, String> subscriptionTokens = new HashMap<>();
                subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION, subscription.getHashKey());

                Integer ownerNetworkParticipantId = getNetworkParticipant(subscription.getInttraCompanyId());

                Contract copyOfContract = enrichmentService.enrich(inputContract, enrichedAttributes, ownerNetworkParticipantId, subscription.isConvertContainerCodes());
                supplementOutboundContract(copyOfContract, booking);
                customizationHandler.customize(subscription.getInttraCompanyId(), copyOfContract, booking, metaData);
                
                List<Action> ediActions = subscription.getEDIActions();
                List<Action> emailActions = subscription.getEmailActions();

                // send to transformer if EDI Actions Exists
                if(ediActions.size() > 0) {
                    subscriptionTokens = transformerService.sendToTransformer(copyOfContract, ediActions,
                            metaData, subscriptionEvent, subscriptionTokens, copyOfContract.getBookingStateValue());
                    actionsPerformed.addAll(ediActions);
                }

                //Send INTTRA Accepted APERAK if subscription exists
                sendOutboundAperakEdi(copyOfContract, null, event, subscription, metaData, subscriptionTokens);

                actionsPerformed.addAll(processEmail(booking, metaData, detail, channel, copyOfContract, subscriptionTokens, emailActions));
                
                eventLogger.logCloseRunEvent(subscriptionEvent, metaData, true, subscriptionTokens);
            }
        }
        
        return actionsPerformed;
    }

    private List<Subscription> evaluateGroupedSubscriptions(Map<String, List<Subscription>> groupedSubscriptions, Map<String, String> conditionValueMap) {
        List<Subscription> result = new ArrayList<>();
        // get CompanyDefault grouped Subscription. This Subscription should be used, when all other grouped subscription failed.
        // Key for company default = "{inttraCompanyId}_DEFAULT";
        String inttraCompanyID = groupedSubscriptions.values().stream().flatMap(List::stream).map(subs -> subs.getInttraCompanyId().toString()).findFirst().orElse(null);
        String key = String.format("%s_%s", inttraCompanyID, "DEFAULT");
        List<Subscription> groupedDefaultSubscription = new ArrayList<>();
        if(groupedSubscriptions.containsKey(key)){
            groupedDefaultSubscription.addAll(groupedSubscriptions.get(key));
            groupedSubscriptions.remove(key);
        }

        for (List<Subscription> subscriptionsGroupedByGrpName: groupedSubscriptions.values()) {

            // Group Subscriptions by Priority. (All subscriptions belonging to same priority should be evaluated)
            Map<Integer, List<Subscription>> subscriptionsGroupedByPriority = subscriptionsGroupedByGrpName.stream().collect(groupingBy(Subscription::getPriority));

            PriorityQueue<Map.Entry<Integer, List<Subscription>>> subscriptionsPriorityQueue = new PriorityQueue<>(Map.Entry.comparingByKey());
            subscriptionsPriorityQueue.addAll(subscriptionsGroupedByPriority.entrySet());

            while (!subscriptionsPriorityQueue.isEmpty()) {
                List<Subscription> evaluatedSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionsPriorityQueue.remove().getValue() , conditionValueMap, this::successPredicate);
                if(evaluatedSubscriptionList != null && !evaluatedSubscriptionList.isEmpty()) {
                    return evaluatedSubscriptionList;
                }
            }

        }

        // evaluate default subscription
        if(!groupedDefaultSubscription.isEmpty()) {
            return subscriptionConditionEvaluator.evaluateSubscriptionConditions(groupedDefaultSubscription , conditionValueMap, this::successPredicate);
        }

        return Collections.emptyList();
    }
    
    void supplementOutboundContract(Contract copyOfContract, Booking booking) {
        if (booking != null) {
            //ensure inttraReference is present. 
            copyOfContract.setInttraReference(booking.getInttraReferenceNumber());

            //carrier of record is set in outbound.
            List<TransactionParty> parties = copyOfContract.getTransactionParties();
            if (parties != null) {
                TransactionParty carrier = booking.calcCarrier();
                for (int i=0; i<parties.size(); i++) {
                    TransactionParty curr = parties.get(i);
                    if (curr.getPartyRole().equals(PartyRole.Carrier.name())
                            && !curr.getPartyId().equals(carrier.getPartyId())) {
                        parties.set(i, carrier);
                        break;
                    }
                }
            }

            //ShipmentId is present on outbound to Shippers.
            if (copyOfContract.getBookingStateValue().isCarrierStatus()) {
                BookingRequestContract requestAmend = booking.getLatestCustomerContract();
                if (requestAmend != null) {
                	if (copyOfContract.getBookingStateValue().isActive()) {
                		ConfirmPendingMessage message = (ConfirmPendingMessage) copyOfContract;
                		BCReference shipmentId = new BCReference(BCReferenceType.ShipmentID, requestAmend.getShipmentId());
                		message.addReference(shipmentId);
                	} else {
                		DeclineReplaceMessage message = (DeclineReplaceMessage) copyOfContract;
                		message.setShipmentId(requestAmend.getShipmentId());
                	}
                }
            }
            else { //OCBN on OB cancel to Carriers
                if(!copyOfContract.getBookingStateValue().isActive()){
                    CancelMessage cancelMessage = (CancelMessage) copyOfContract;
                    String carrierReferenceNumber = booking.calcCarrierReferenceNumber();
                    cancelMessage.setCarrierReferenceNumber(carrierReferenceNumber);
                }
            }
        }
    }
    
    List<Action> processEmail(Booking booking, MetaData metaData, BookingDetail detail, Channel channel, Contract copyOfContract, 
    		Map<String, String> subscriptionTokens,	List<Action> emailActions) {
    	
        BookingRequestContract latestCustomerContract = booking.getLatestCustomerContract();
        ConfirmPendingMessage latestCarrierContract = booking.getLatestCarrierContract();
        EmailReferences emailReferences = latestCustomerContract != null ? getEmailReferences(latestCustomerContract) : new EmailReferences();
        // send to email.
        Set<String> recipients = emailActions
                .stream()
                .map(Action::getRefId)
                .collect(Collectors.toSet());

        // filterout blacklisted email
        List<String> filteredRecipients = blacklistEmailService.validate(recipients);
        subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION_EMAILS, StringUtils.join(filteredRecipients, ","));

        if (filteredRecipients.size() > 0) {
	        outboundEmailSender.sendSuccessEmail(copyOfContract, latestCustomerContract, latestCarrierContract,
	            filteredRecipients, channel, emailReferences, detail.getOriginalInttraReferenceNumber(),
	            booking.getDetails().size());
        }
        
        return emailActions.stream().filter(x -> filteredRecipients.contains(x.getRefId())).collect(Collectors.toList());

    }

    @Override
    public void processBusinessErrors(Contract inputContract, EnrichedAttributes enrichedAttributes,
                                      MultivaluedHashMap<String, String> errors, MetaData metaData) {
        
        if (inputContract == null) {
            processAlertError( errors, metaData);
            return;
        }
        
        List<String> errorEmailList = new ArrayList<>();
        Event event = eventLogger.logStartRunEvent(metaData, "-error");;
        Map<String, String> tokenAccumalator = new HashMap<>();
        
        TransactionParty party = null;
        Format format = getFormat(metaData);
        IntegrationProfile profile = getIntegrationProfileById(metaData);

        if (enrichedAttributes != null) {
            if (inputContract.getBookingStateValue().isCarrierStatus()) {
                party = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, PartyRole.Carrier)
                        .orElseThrow(() -> new InternalException("Expected Carrier Party in EnrichedAttributes during outbound error processing."));
            } else {
                party = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, PartyRole.Booker)
                        .orElseThrow(() -> new InternalException("Expected Booker Party in EnrichedAttributes during outbound error processing"));
            }
        }
        
        //send email to transaction contact.
        Contact transactionContact = inputContract.getTransactionContact();
        if (transactionContact != null && !CollectionUtils.isNullOrEmpty(transactionContact.getEmails())) {
            if (party != null) {
                Integer ownerNetworkParticipantId = getNetworkParticipant(Integer.parseInt(party.getPartyINTTRACompanyId()));
                Contract enrichedContract = enrichmentService.enrich(inputContract, enrichedAttributes,
                        ownerNetworkParticipantId, false);
                outboundEmailSender.sendValidationErrorEmail(enrichedContract, errors, transactionContact.getEmails(), metaData, format, profile);
            } else {
                outboundEmailSender.sendValidationErrorEmail(inputContract, errors, transactionContact.getEmails(), metaData, format, profile);
            }
            if (transactionContact.getEmails() == null && !transactionContact.getEmails().isEmpty()) {
                errorEmailList.addAll(transactionContact.getEmails());
            }
        }
        
        if (party != null) {

            BookingDetail newBookingDetail = new BookingDetail(null, null, inputContract, Date.from(OffsetDateTime.now().toInstant()));
            newBookingDetail.setState(inputContract.getBookingStateValue());
            newBookingDetail.setEnrichedAttributes(enrichedAttributes);
            newBookingDetail.setBookerId(inputContract.getBookerId());
            newBookingDetail.setCarrierId(inputContract.getCarrierId());

            Booking newBooking = new Booking(newBookingDetail);

            // get subscriptions
            List<Subscription> subscriptionList = subscriptionService.getSubscriptions(Integer.valueOf(party.getPartyINTTRACompanyId()));
            log.info("Subscriptions received count {} ", subscriptionList == null ? 0 : subscriptionList.size());

            subscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, newBooking, this::failurePredicate);
            log.info("Subscriptions count after condition evaluation {} ", subscriptionList == null ? 0 : subscriptionList.size());

            //Send Emails.
            if (subscriptionList != null) {
                for (Subscription subscription : subscriptionList) {
                    List<Action> actions = subscription.getErrorEmailActions();
                    Integer ownerNetworkParticipantId = getNetworkParticipant(subscription.getInttraCompanyId());

                    if (actions != null && !actions.isEmpty()) {
                        Contract enrichedContract = null;
                        try {
                            enrichedContract = enrichmentService.enrich(inputContract, enrichedAttributes, ownerNetworkParticipantId, subscription.isConvertContainerCodes());
                        } catch (Exception e) {
                            // eat it. sending errors on a bad contract so enrichment might fail.
                            enrichedContract = inputContract;
                        }
                        List<String> emails = actions.stream().map(Action::getRefId).collect(Collectors.toList());
                        // filterout blacklisted email
                        List<String> filteredRecipients = blacklistEmailService.validate(emails);
                        outboundEmailSender.sendValidationErrorEmail(enrichedContract, errors, filteredRecipients, metaData, format, profile);
                        errorEmailList.addAll(filteredRecipients);

                        //Send INTTRA Rejected APERAK if subscription exists
                        sendOutboundAperakEdi(enrichedContract, errors, event, subscription, metaData, tokenAccumalator);
                    }
                }
            }
        }
        tokenAccumalator.put(EventGenerator.TOKEN_BUSINESS_ERROR_EMAILS, String.join("," , errorEmailList));
        publishErrorsToTracking(inputContract, metaData, errors, tokenAccumalator, event);

    }

    @Override
    public void processInternalError(Contract inputContract, InternalException exception, MetaData metaData) {

        Event event = eventLogger.logStartRunEvent(metaData, "-error");;
        Map<String, String> tokenAccumalator = new HashMap<>();

        Format format = getFormat(metaData);
        IntegrationProfile profile = getIntegrationProfileById(metaData);
        publishErrorsToTracking(inputContract, metaData, exception, tokenAccumalator, event);
        outboundEmailSender.sendInternalErrorEmail(inputContract, exception, metaData, format, profile);
    }

    private void processAlertError(MultivaluedHashMap<String, String> errors, MetaData metaData) {

        Event event = eventLogger.logStartRunEvent(metaData, "-error");;
        Map<String, String> tokenAccumalator = new HashMap<>();

        Format format = getFormat(metaData);
        IntegrationProfile profile = getIntegrationProfileById(metaData);
        publishErrorsToTracking(null, metaData, errors, tokenAccumalator, event);
        outboundEmailSender.sendAlertEmail( errors, metaData, format, profile);
    }

    @Override
    public BookingDetail getBookingDetail(InttraPrincipal actor, String inttraReferenceNumber, Integer versionNumber) {
        List<BookingDetail> bookingDetailList = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);
        
        Booking booking = new Booking(bookingDetailList);
        String versionNumberStr = versionNumber == null ? "" : versionNumber.toString();

        // throw error if Booking Detail is not found or version number is out of range.
        if(bookingDetailList == null || bookingDetailList.isEmpty()
            || (versionNumber != null && !(versionNumber > 0 && versionNumber <= bookingDetailList.size())) ) {
            throw new BookingNotFoundException(CODE_999999, messages.resolveMessage(CODE_999999,
                MessageSupport.newELContext("inttraReference", inttraReferenceNumber, "versionNumber", versionNumberStr)),
                null, null);
        }

        // 0 based list.
        versionNumber = versionNumber == null ? bookingDetailList.size() - 1 : versionNumber - 1;
        BookingDetail bookingDetail = bookingDetailList.get(versionNumber);

        // enrich the contract. No Alias resolution is needed.
        Contract contract = enrichmentService.enrich(bookingDetail.getPayload(), bookingDetail.getEnrichedAttributes(), actor.getNetworkParticipantId(), false, false, false);
        supplementOutboundContract(contract, booking);
        bookingDetail.setPayload(contract);
        return bookingDetail;
    }
    
    private <U> void publishErrorsToTracking(Contract inputContract, MetaData metaData, U errors, Map<String, String> tokenAccumalator, Event event) {
       if (inputContract != null) {
            tokenAccumalator.put(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER, inputContract.getInttraReference());
            tokenAccumalator.put(EventGenerator.TOKEN_SHIPMENT_ID, inputContract.getShipmentId());
            tokenAccumalator.put(EventGenerator.TOKEN_CARRIER_REF, inputContract.getCarrierReferenceNumber());
            tokenAccumalator.put(EventGenerator.TOKEN_BOOKER_COMPANY_ID, inputContract.getBookerId());
            tokenAccumalator.put(EventGenerator.TOKEN_CARRIER_ID, inputContract.getCarrierId());
            tokenAccumalator.put(EventGenerator.TOKEN_SHIPPER_ID, inputContract.getShipperId());
            tokenAccumalator.put(EventGenerator.TOKEN_STATE, (inputContract.getBookingStateValue() == null ? "" : inputContract.getBookingStateValue().getDisplayCode()));
       }
        tokenAccumalator.put(EventGenerator.TOKEN_ERRORS, Json.toJsonString(errors));
        eventLogger.logCloseRunEvent(event, metaData, false, tokenAccumalator);
    }
    

    private Integer getNetworkParticipant(Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if (!networkParticipant.isPresent())
            throw new RuntimeException("Network participant not found for InttraCompanyId:" + inttraCompanyId.toString());

        return networkParticipant.get().getId();
    }

    private IntegrationProfile getIntegrationProfileById(MetaData metaData) {
        try {
            return integrationProfileService.getIntegrationProfileById(metaData.getProjections().get(MetaData.Projection.INTEGRATION_PROFILE_ID));
        } catch (Exception e) {
            log.warn("Unable to resolve integrationProfileId: ", e);
        }
        return null;
    }

    private Format getFormat(MetaData metaData) {
        try {
            return formatService.findFormat(metaData.getProjections().get(MetaData.Projection.FORMAT_ID));
        } catch (Exception e) {
            //eat exception email should go out regardless.
            log.warn("Unable to resolve Format: ", e);
        }
        return null;
    }

    private EmailReferences getEmailReferences(Contract contract) {

        // Add Shipment ID
        List<TransactionReference> referenceList = contract.calcTransactionReferences();
        String shipmentId = getReferenceValue(referenceList, ReferenceType.ShipmentID);
        if (shipmentId == null) {
            shipmentId = contract.getShipmentId();
        }
        log.debug(String.format("EmailReference : ShipmentId : %s" ,Strings.nullToEmpty(shipmentId)));

        // Add ShipperReferenceNumber
        String shipperReferenceNumber = getReferenceValue(referenceList, ReferenceType.ShipperReferenceNumber);
        log.debug(String.format("EmailReference : ShipperReferenceNumber : %s" , Strings.nullToEmpty(shipperReferenceNumber)));

        // Add FrieghtForwarderRefNumber
        String frieghtForwarderRefNumber = getReferenceValue(referenceList, ReferenceType.FreightForwarderRefNumber);
        log.debug(String.format("EmailReference : FrieghtForwarderRefNumber : %s" ,Strings.nullToEmpty(frieghtForwarderRefNumber)));

        return EmailReferences.builder().shipmentID(shipmentId).shipperReferenceNumber(shipperReferenceNumber)
            .freightForwarderRefNumber(frieghtForwarderRefNumber).build();
    }

    private String getReferenceValue(List<TransactionReference> referenceList, ReferenceType referenceType) {
        if(referenceList != null){
            return referenceList.stream()
                .filter(x -> referenceType.toString().equals(x.calcReferenceType()) && !Strings.isNullOrEmpty(x.getReferenceValue()))
                .filter(Objects::nonNull).map(x -> x.getReferenceValue()).findFirst().orElse(null);
        }

        return null;
    }
    
    private boolean successPredicate(List<Action> actions) {
        if (actions == null) {
            return false;
        }
        return actions.stream().filter(action -> action.getActionType() == ActionType.EDI || action.getActionType() == ActionType.EMAIL)
                .findFirst().isPresent();
    }

    private boolean failurePredicate(List<Action> actions) {
        if (actions == null) {
            return false;
        }
        return actions.stream().filter(action -> action.getActionType() == ActionType.ERROR_EMAIL)
            .findFirst().isPresent();
    }

    private List<TransactionParty> getAllHeaderParties(Booking booking) {
        Map<String, TransactionParty> transactionPartyMap = new HashMap<>();
        for(int index = 0; index < booking.getDetails().size(); index++) {
            Contract contract = booking.getDetails().get(index).getPayload();
            EnrichedAttributes enrichedAttributes = booking.getDetails().get(index).getEnrichedAttributes();

            for (TransactionParty party : contract.getTransactionParties()) {
                TransactionParty transactionParty = enrichedAttributes.getResolvedParty(party.calcPartyRole());

                // Incase party identifier is not provided.
                if(transactionParty == null){
                    transactionParty = TransactionParty.builder().partyRole(party.getPartyRole())
                        .build();
                }

                // set the contacts from source.
                transactionParty.setContacts(party.getContacts());

                String mapKey = String.format(PARTYID_ROLE_FRMT, Strings.nullToEmpty(transactionParty.getPartyId()),
                    transactionParty.calcPartyRole().toString());

                // For Carrier push notification, always get the latest TransactionParty from the carrier transaction
                if(PartyRole.Carrier.equals(party.calcPartyRole()) && contract.getBookingStateValue().isCarrierStatus()) {
                    transactionPartyMap.put(mapKey, transactionParty);
                }
                else {
                    if(!transactionPartyMap.containsKey(mapKey)) {
                        transactionPartyMap.put(mapKey, transactionParty);
                    }
                    else {
                        // override the party if the latest party has notification email address.
                        if(!transactionParty.getPushNotificationEmailAddresses().isEmpty()) {
                            transactionPartyMap.put(mapKey, transactionParty);
                        }
                    }
                }
            }
        }
        return transactionPartyMap.values().stream().collect(Collectors.toList());
    }

    private void sendOutboundAperakEdi(Contract enrichedContract,
                                       MultivaluedHashMap<String, String> errors,
                                       Event event,
                                       Subscription subscription,
                                       MetaData metaData,
                                       Map<String, String> tokenAccumalator) {
        if (subscription.getAperakActions().size() > 0) {
            AperakMessage aperakMessage = Json.fromJsonString(Json.toJsonString(enrichedContract), AperakMessage.class);
            aperakMessage.setBookingState(enrichedContract.getBookingStateValue());
            if (errors != null && errors.size() > 0) {
                List<Error> listOfErrors = new ArrayList<>();
                errors.forEach((key, values) -> values.forEach(value -> listOfErrors.add(new Error(key, value))));
                aperakMessage.setErrors(listOfErrors);
            }

            // send to transformer
            transformerService.sendToTransformer(aperakMessage, subscription.getAperakActions(),
                    metaData, event, tokenAccumalator, aperakMessage.getBookingState());
        }
    }
    
    /**
     * Given an INTTRA ref and sequence number, find a booking and validate that both it and  the specified detail
     * exist, passing them into the supplied function for further processing.
     */
    private List<Action> withBooking(String inttraReferenceNumber, String sequenceNumber, BiFunction<Booking, BookingDetail, List<Action>> f) {
    	List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);
    	if (details != null && details.size() > 0) {
    		BookingDetail bookingDetail = details.stream()
    				.filter(x -> x.getSequenceNumber().equals(sequenceNumber))
    				.findFirst()
    				.orElseThrow(() -> new IllegalArgumentException(String.format("No detail with sequence number %s on booking %s", sequenceNumber, inttraReferenceNumber)));
    		Booking booking = new Booking(details);
    		return f.apply(booking, bookingDetail);
    	}
    	else {
    		throw new IllegalArgumentException(String.format("No booking %s", inttraReferenceNumber));
    	}
    }
    
}
