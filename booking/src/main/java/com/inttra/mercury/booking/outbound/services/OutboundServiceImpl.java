package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.util.CollectionUtils;
import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3SignatureService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.diffGenerator.DiffGenerator;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.AperakMessage;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.outbound.resources.WatermillReprocessOutboundRequest;
import com.inttra.mercury.booking.util.BackwardCompatibilityUtil;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.joda.time.DateTime;
import org.joda.time.LocalDate;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.core.MultivaluedHashMap;
import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.function.BiFunction;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.validation.ValidationError.extractErrorsOrWarnings;
import static com.inttra.mercury.subscription.SubscriptionPreferences.INCLUDE_CUSTOMS_BROKER;
import static com.inttra.mercury.subscription.SubscriptionPreferences.INCLUDE_LATEST_DGS_IN_EDI;
import static com.inttra.mercury.subscription.SubscriptionPreferences.INCLUDE_NET_WEIGHT_MARKS_AND_NUMBERS_IN_EDI;
import static com.inttra.mercury.subscription.SubscriptionPreferences.INCLUDE_SEAWAYBILL_AND_HOUSEBILLOFLADING;
import static com.inttra.mercury.subscription.SubscriptionPreferences.REMOVEACCENTCHARACTERS;
import static java.util.stream.Collectors.groupingBy;

@Singleton
@Slf4j
public class OutboundServiceImpl implements OutboundService {

    static final String CODE_999999 = "999999";
    private static final MessageSupport messages = new MessageSupport("BookingLocator");
    public static final String COMPONENT_SUFFIX_OUTBOUND = "-outbound";
    public static final String COMPONENT_SUFFIX_OUTBOUND_WATERMILL = "-watermill-outbound";
    private static boolean REMOVE_NESTED_EMAIL_TAG = false;
    private final ExecutorService executorService;
    private final EnrichmentService enrichmentService;
    private final SubscriptionService subscriptionService;
    private final TransformerService transformerService;
    private final IntegrationProfileService integrationProfileService;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final NetworkParticipantService networkParticipantService;
    private final FormatService formatService;
    private final OutboundEmailSender outboundEmailSender;
    private final BlacklistEmailService blacklistEmailService;
    private final EventLogger eventLogger;
    private final SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    private final CustomizationHandler customizationHandler;
    private final BookingDetailDao bookingDetailDao;
    private final DiffGenerator diffGenerator;
    private final WebHookService webHookService;
    private final BookingConfig bookingConfig;
    private final EmailSenderConfig emailSenderConfig;
    private final PartyNameAddressFormatter partyNameAddressFormatter;
    private final ServiceHelper serviceHelper;
    private WatermillConfig watermillConfig;
    private WatermillService watermillService;
    private S3SignatureService s3SignatureService;

    @Inject
    public OutboundServiceImpl(
            EnrichmentService enrichmentService,
            SubscriptionService subscriptionService,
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
            MigrationLogic migrationLogic,
            DiffGenerator diffGenerator,
            WebHookService webHookService,
            IntegrationProfileFormatService integrationProfileFormatService,
            BookingConfig bookingConfig,
            EmailSenderConfig emailSenderConfig,
            PartyNameAddressFormatter partyNameAddressFormatter,
            ServiceHelper serviceHelper,
            WatermillConfig watermillConfig,
            WatermillService watermillService,
            S3SignatureService s3SignatureService) {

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
        this.diffGenerator = diffGenerator;
        this.webHookService = webHookService;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.bookingConfig = bookingConfig;
        this.emailSenderConfig = emailSenderConfig;
        this.partyNameAddressFormatter = partyNameAddressFormatter;
        this.serviceHelper = serviceHelper;
        this.watermillConfig = watermillConfig;
        this.watermillService = watermillService;
        this.s3SignatureService = s3SignatureService;
    }

    @Override
    public void processOutbound(Booking booking, MetaData inMetaData, List<ValidationError> errors) {
        //creates metadata if null - as in the case of api booking
        final MetaData metaData = (inMetaData == null) ? eventLogger.logStartRootWorkflowEvent(true) : inMetaData;

        executorService.submit(() -> {
            try {
                log.debug("Outbound executor: {}", executorService);
                process(booking, metaData, errors,false);
            } catch (Exception ex) {
                log.error("Exception while processing booking with workflowId {}.Message {}"
                        ,Booking.getWorkflowId(metaData),ex.getMessage(), ex);
                BookingDetail detail = booking.getDetails().get(booking.getDetails().size() - 1);
                Contract inputContract = detail.getPayload();
                processInternalError(inputContract,
                        new InternalException("Error in Outbound Service", ex), metaData);
                eventLogger.logCloseWorkflowEvent(metaData, false);
            }
        });
    }

    @Timed
    void process(Booking booking, MetaData metaData, List<ValidationError> errors,boolean isReprocess) {
        boolean bkCompanyObComplete = true;
        BookingDetail detail = booking.getDetails().get(booking.getDetails().size() - 1);
        EnrichedAttributes enrichedAttributes = detail.getEnrichedAttributes();
        Contract inputContract = detail.getPayload();
        //SEGREGATION GROUP BACKWARD COMPATIBILITY - START
        BackwardCompatibilityUtil.mergeSegregationGroups(inputContract);
        //SEGREGATION GROUP BACKWARD COMPATIBILITY - END
        Map<String, String> tokenAccumalator = calcTokens(booking, detail.getSequenceNumber());

        // Publish Warnings (if any) for success case
        if (errors != null && !errors.isEmpty()) {
            publishWarningsToTracking(inputContract, metaData, ValidationError.validationErrorsToResponse(errors), tokenAccumalator, enrichedAttributes);
        }

        Event event = eventLogger.logStartRunEvent(metaData, COMPONENT_SUFFIX_OUTBOUND);
        log.info("Outbound processing started for inttraRef {} with workflowId {} and JVM free memory {} MB",
                Strings.nullToEmpty(inputContract.getInttraReference()),
                Booking.getWorkflowId(metaData),
                Runtime.getRuntime().freeMemory() / (1024 *1024)
        );
        Channel channel = booking.getChannel();

        Map<String, List<Action>> watermillActionMap = new LinkedHashMap<>();

        try{
            // get parties
            Set<Integer> inttraCompanyIdList = getOutboundParties(booking);
            for (Integer inttraCompanyId : inttraCompanyIdList) {
                fetchAndProcessSubscriptions(booking, metaData, errors, detail,
                        enrichedAttributes, inputContract, channel, inttraCompanyId, watermillActionMap,bkCompanyObComplete);
            }
            //bkCompanyObComplete = true;
            eventLogger.logCloseRunEvent(event, metaData, true, tokenAccumalator);

        }catch(Exception e){
            bkCompanyObComplete = false;
            throw e;
        }
        /**
         * outbound to watermill should happen even if any bk ob to a subscribed company encounters any
         * error. Hence the code is contained in a finally block. Exceptions that may occur in the finally block are handled
         * in a separate try-catch. These exceptions will not be propagated but be logged as events which can be tracked/monitored
         * via kibana.Since watermill related exceptions will not be propagated, the notification flow that succeeds will get
         * executed as it was being done before.
         **/
        finally {
            if(!isReprocess) { // no need to send to watermill again if the normal booking ob is being reprocessed.
                Event watermillEvent = eventLogger.logStartRunEvent(metaData, COMPONENT_SUFFIX_OUTBOUND_WATERMILL);
                try {
                    if (!bkCompanyObComplete) {
                        //Exception has occurred in the booking outbound flow. All identifiers might not have been captured.
                        watermillActionMap.clear();
                        log.info("Recalculating identifiers for workflow id " + Booking.getWorkflowId(metaData));
                        watermillActionMap = fetchWatermillIdentifiers(metaData, booking, detail);
                    }
                    //watermill flow - watermill company id
                    watermillService.populateWatermillIdentifiers(metaData, watermillActionMap);

                    fetchAndProcessSubscriptions(booking, metaData, errors, detail,
                            enrichedAttributes, inputContract, channel, watermillConfig.getWatermillInttraCompanyId(), null, bkCompanyObComplete);

                    eventLogger.logCloseRunEvent(watermillEvent, metaData, true, tokenAccumalator);

                    log.info("Outbound processing completed for workflowId {}", Booking.getWorkflowId(metaData));
                } catch (Exception ex) {
                    log.error("Exception while processing watermill out bound for booking with workflowId {}.Message {}"
                            , Booking.getWorkflowId(metaData), ex.getMessage(), ex);
                    tokenAccumalator.put(EventGenerator.TOKEN_WM_OB_ERROR, ExceptionUtils.getStackTrace(ex));
                    tokenAccumalator.put(EventGenerator.EXTERNAL_IDENTIFIERS, String.valueOf(watermillActionMap));
                    eventLogger.logCloseRunEvent(watermillEvent, metaData, false, tokenAccumalator);
                }
            }
        }

            Event notificationEvent = eventLogger.logStartRunEvent(metaData, "-notifcation");
            Map<String, String> notificationTokens = new HashMap<>();

            // send notification(Push & NotifyMe).
            List<String> filteredRecipients = new ArrayList<>();
            Contract latestCustomerContract = null;
            List<String> pushNotificationEmailAddresses;

            if (detail.getState().isCarrierStatus()) {
                // get the aggregated push NT emails for all customer versions from MVA
                pushNotificationEmailAddresses = booking.calcAllPushNotificationsFromEnrichedAttributes()
                        .stream()
                        .filter(Objects::nonNull)
                        .filter(nc -> !nc.isCarrierStatus())
                        .map(NotificationCollector::getPushNTEmails)
                        .flatMap(Collection::stream)
                        .distinct()
                        .collect(Collectors.toList());

                // add all the carrier Push NT from latest carrier version payload
                pushNotificationEmailAddresses.addAll(
                        detail.getPayload().getTransactionParties()
                                .stream()
                                .map(TransactionParty::getPushNotificationEmailAddresses)
                                .flatMap(Collection::stream)
                                .distinct()
                                .collect(Collectors.toList()));
            } else {
                // booking state is customer version Request/Amend so get aggregated list of push NT emails from MVA
                pushNotificationEmailAddresses = booking.calcAllPushNotificationsFromEnrichedAttributes()
                        .stream()
                        .filter(Objects::nonNull)
                        .filter(nc -> !nc.isCarrierStatus())
                        .map(NotificationCollector::getPushNTEmails)
                        .flatMap(Collection::stream)
                        .distinct()
                        .collect(Collectors.toList());
            }

            // filter blacklisted email
            pushNotificationEmailAddresses = filterBlackListEmails(pushNotificationEmailAddresses);
            log.info("Push notification email addresses processed are for workflow Id {} are {}"
                    , Booking.getWorkflowId(metaData), pushNotificationEmailAddresses);

            // Add to filtered list.
            filteredRecipients.addAll(pushNotificationEmailAddresses);

            /**
             *
             * 6/12/20
             * Notify Me feature will now be sent on any type of message to match logic in BK2.
             * Previously it only sent notifications for Carrier Status messages.
             *
             */
            Map<String, Boolean> emailAddressNotifiyMeMap = new HashMap<>();

            // fetch latest notifyme flag for each email address in Request/Amend transactions
            booking.getDetails().stream()
                    .map(BookingDetail::getPayload)
                    .filter(contract -> contract.getBookingStateValue().isActive() && !contract.getBookingStateValue().isCarrierStatus())
                    .map(BookingRequestContract.class::cast)
                    .forEach(contract -> {
                        if (contract.getTransactionContact() != null && contract.getTransactionContact().getEmails() != null) {
                            contract.getTransactionContact().getEmails()
                                    .forEach(emailAddress -> emailAddressNotifiyMeMap.put(emailAddress, contract.isNotifyMe()));
                        }
                    });

            List<String> notifyMeEmailAddresses = emailAddressNotifiyMeMap.entrySet().stream()
                    .filter(Map.Entry::getValue).map(Map.Entry::getKey)
                    .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress)).distinct().collect(Collectors.toList());

            // filter blacklisted email
            notifyMeEmailAddresses = filterBlackListEmails(notifyMeEmailAddresses);
            // Add to filtered list.
            filteredRecipients.addAll(notifyMeEmailAddresses);

            // enrich it with 0 as the ownerid , No alias resolution
            SupplementationUtil.supplementOutboundContract(inputContract, booking);
            inputContract = enrichmentService.enrich(inputContract, enrichedAttributes, null, 0, false, false, false);

            // remove carrierScac
            inputContract.getTransactionParties().stream().filter(party -> PartyRole.Carrier.equals(party.calcPartyRole()))
                    .forEach(transactionParty -> {
                        transactionParty.setPartyScac(null);
                        transactionParty.setPartyResolvedAlias(null);
                    });


            BookingDetail latestCustomerBookingDetail = booking.getLatestCustomerBookingDetail();

            if (latestCustomerBookingDetail != null) {
                latestCustomerContract = latestCustomerBookingDetail.getPayload();
                EnrichedAttributes latestCustomerEnrichedAttributes = latestCustomerBookingDetail.getEnrichedAttributes();
                SupplementationUtil.supplementOutboundContract(latestCustomerContract, booking);
                partyNameAddressFormatter.formatPartyAddressGeneralComments(latestCustomerContract);
                latestCustomerContract = enrichmentService.enrich(latestCustomerContract,
                        latestCustomerEnrichedAttributes, null, 0, false, false, false);
                // remove carrierScac
                latestCustomerContract.getTransactionParties().stream().filter(party -> PartyRole.Carrier.equals(party.calcPartyRole()))
                        .forEach(transactionParty -> {
                            transactionParty.setPartyScac(null);
                            transactionParty.setPartyResolvedAlias(null);
                        });
            }

            EmailResultCollector<EmailSendResult> sendResults;
            ConfirmPendingMessage latestCarrierContract = booking.getLatestCarrierContract();
            List<String> distinctFilteredRecipients = filteredRecipients.stream().distinct().collect(Collectors.toList());
            sendResults = outboundEmailSender.sendPushNotificationEmail(inputContract, (BookingRequestContract) latestCustomerContract,
                    latestCarrierContract, distinctFilteredRecipients, channel,
                    detail.getOriginalInttraReferenceNumber(),
                    booking.getDetails().size(), errors);

            log.info("Push / notify me emails sent to addresses {} workflow Id {} "
                    , distinctFilteredRecipients, Booking.getWorkflowId(metaData));

            final String tokenNotifyEmails = StringUtils.join(notifyMeEmailAddresses, ",");
            notificationTokens.put(EventGenerator.TOKEN_NOTIFYME_EMAILS, tokenNotifyEmails);
            log.debug(String.format("NotifyMe emails: %s", tokenNotifyEmails));

            final String tokenPushNotifEmails = StringUtils.join(pushNotificationEmailAddresses, ";");
            notificationTokens.put(EventGenerator.TOKEN_PUSHNOTIFICATION_EMAILS, tokenPushNotifEmails);
            log.debug(String.format("PushNotificationEmails: %s", tokenPushNotifEmails));

            if (sendResults != null && sendResults.getFailCount() > 0) {
                final String tokenEmailSendFails = StringUtils.join(sendResults.getFailedEmailListAsString(), ",");
                notificationTokens.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
                log.debug(String.format("EmailSendFailures: %s", tokenEmailSendFails));
            }
            eventLogger.logCloseRunEvent(notificationEvent, metaData, true, notificationTokens);

    }

    private static Set<Integer> getOutboundParties(Booking booking) {
        List<TransactionParty> transactionPartyList = booking.calcAllHeaderPartiesFromEnrichedAttributes();

        // Override Carrier from calcCarrier for Brand swap
        for (int i = 0; i < transactionPartyList.size(); i++) {
            if (PartyRole.Carrier.name().equals(transactionPartyList.get(i).getPartyRole())) {
                transactionPartyList.set(i, booking.calcCarrier());
                break;
            }
        }

        Set<Integer> inttraCompanyIdList = transactionPartyList.stream()
                .filter(party -> StringUtils.isNumeric(party.getPartyId()))
                .map(party -> Integer.valueOf(party.getPartyId()))
                .collect(Collectors.toSet());

        //static list of user ids using cloud logistics
        Set<String> staticUserIdList = new HashSet<>();

        // get userid from latestcustomer version and compare with static list of users in cloud logistics
        BookingDetail latestCustomerDetail = booking.getLatestCustomerBookingDetail();
        if (latestCustomerDetail != null) {
            Audit audit = latestCustomerDetail.getAudit();
            if (audit != null) {
                String clientId = audit.getCreatedById();
                if (!Strings.isNullOrEmpty(clientId) && StringUtils.isNumeric(clientId)) {
                    if (staticUserIdList.contains(clientId)) {
                        inttraCompanyIdList.add(Integer.valueOf(clientId));
                    }
                }
            }
        }
        return inttraCompanyIdList;
    }

    private void fetchAndProcessSubscriptions(Booking booking, MetaData metaData,
                                              List<ValidationError> errors, BookingDetail detail,
                                              EnrichedAttributes enrichedAttributes, Contract inputContract,
                                              Channel channel, Integer inttraCompanyId,
                                              Map<String,List<Action>> watermillActionMap, boolean bkCompanyObComplete) {
        log.info(String.format("Start - Subscription processing for InttraRef# %s, InttraCompanyID: %s and workflowId %s", inputContract.getInttraReference(), inttraCompanyId,Booking.getWorkflowId(metaData)));
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inttraCompanyId);//TODO check if below line can be a lambda
        processSubscriptions(subscriptionList, booking, metaData, detail, inputContract, channel, enrichedAttributes, true, errors,watermillActionMap,bkCompanyObComplete);
        log.info(String.format("End - Subscription processing for InttraRef# %s, InttraCompanyID: %s and workFlowId %s", inputContract.getInttraReference(), inttraCompanyId,Booking.getWorkflowId(metaData)));
    }

    /*
     *  Partner Integration Subscription processing.
     * */
    public boolean processPartnerIntegrationSubscriptions(String bookingId, String sequenceNumber, Integer piInttraCompanyId) {
        MetaData metadata = eventLogger.logStartRootWorkflowEvent(true);
        Event event = eventLogger.logStartRunEvent(metadata, "-outbound-partnerintegration");

        /**
         * Business has confirmed that for SA (stand-alone) bookings, only the last CONFIRM be loaded
         * This method processPartnerIntegrationSubscriptions() s triggered async when an INSERT happens to BookingDetail table
         * Following chain of events commences : SNS event -> SQS message -> PI Booking Lambda trigger -> calls OutboundResource's "/partnerintegration" endpoint
         *
         * Check if the booking is a SA booking (invariant is BookingDetail record will have the nonInttraBooking attribute set to true for SA bookings)
         *      call getSABooking(bookingid, sequenceNo)         *
         *      use this booking version to process the PI subscription for the SA booking
         * call getBooking(bookingId) if not
         */
        Booking booking;
        Optional<Booking> result = getSABooking(bookingId, sequenceNumber);
        booking = result.orElseGet(() -> getBooking(bookingId));
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions(piInttraCompanyId);
        Map<String, String> tokenAccumalator = calcTokens(booking, sequenceNumber);
        tokenAccumalator.put(EventGenerator.TOKEN_PARTNER_INTEGRATOR, Boolean.TRUE.toString());

        BookingDetail detail = booking.getDetails().stream().filter(x -> sequenceNumber.equalsIgnoreCase(x.getSequenceNumber())).findFirst().orElse(null);
        if (detail == null) {
            throw new IllegalArgumentException(String.format("Cannot find booking with bookingid: %s & sequence number %s", bookingId, sequenceNumber));
        }

        //SEGREGATION GROUP BACKWARD COMPATIBILITY - START
        BackwardCompatibilityUtil.mergeSegregationGroups(detail.getPayload());
        //SEGREGATION GROUP BACKWARD COMPATIBILITY - END
        processSubscriptions(subscriptionList, booking, metadata, detail, detail.getPayload(), detail.getChannel(),
                detail.getEnrichedAttributes(), false, null,null, true);
        eventLogger.logCloseRunEvent(event, metadata, true, tokenAccumalator);
        return true;
    }

    private Booking getBooking(String bookingId) {
        List<BookingDetail> bookingDetailList = bookingDetailDao.findByBookingId(bookingId);
        if (bookingDetailList != null && !bookingDetailList.isEmpty()) {
            return new Booking(bookingDetailList);
        } else {
            throw new IllegalArgumentException(String.format("Cannot find booking with bookingid: %s", bookingId));
        }
    }

    private Optional<Booking> getSABooking(String bookingId, String seqNo) {
        Booking booking = null;
        BookingDetail detail = bookingDetailDao.findByBookingIdSequenceNumber(bookingId, seqNo);
        if(detail == null) throw new IllegalArgumentException(String.format("Booking not found with bookingId= %s and sequenceNumber=%s", bookingId, seqNo));
        if(detail.isNonInttraBooking()) {
            log.info((String.format("Stand-alone booking found with bookingId = %s and sequenceNumber = %s", bookingId, seqNo)));
            booking = new Booking(detail);
        }
        return Optional.ofNullable(booking);
    }
    /**
     * Entry point for manually (re)processing outbound for a single subscription.
     */
    public List<Action> reprocessOutbound(String inttraReferenceNumber, String sequenceNumber, String subscriptionHashKey, Integer inttraCompanyId, String rootWorkflowId, String parentWorkflowId, String workflowId) {
        MetaData metaData = eventLogger.buildInitialMetaData(
                StringUtils.isBlank(rootWorkflowId) ? workflowId : rootWorkflowId,
                StringUtils.isBlank(parentWorkflowId) ? workflowId : parentWorkflowId,
                workflowId);
        metaData.getProjections().put(MetaData.Projection.REPROCESS, "true");
        return withBooking(inttraReferenceNumber, sequenceNumber, (booking, bookingDetail) ->
        {
            //SEGREGATION GROUP BACKWARD COMPATIBILITY - START
            BackwardCompatibilityUtil.mergeSegregationGroups(bookingDetail.getPayload());
            //SEGREGATION GROUP BACKWARD COMPATIBILITY - END
            if (subscriptionHashKey != null) {
                List<Subscription> watermillSubs = subscriptionService.
                        getSubscriptions(watermillConfig.getWatermillInttraCompanyId());
                if(watermillSubs != null){
                    for(Subscription subscription : watermillSubs){
                        if(subscription.getHashKey().equals(subscriptionHashKey)){
                            //this is a watermill reprocess
                            return reprocessWatermill(inttraReferenceNumber,sequenceNumber,metaData,booking,bookingDetail,subscription);
                        }
                    }
                }
                return processSubscription(booking, metaData, bookingDetail, subscriptionHashKey, null);
            } else if (inttraCompanyId != null) {
                return processAllSubscriptions(booking, metaData, bookingDetail, inttraCompanyId, null);
            } else {
                //Improve in future to respond with executed Actions.
                // Warnings will not be handled in Phase 1 for reprocess. We will implement this at a later date.
                process(booking, metaData, null,true);
                return Collections.emptyList();
            }
        });
    }

    List<Action> processSubscription(Booking booking, MetaData metaData, BookingDetail bookingDetail, String subscriptionHashKey, List<ValidationError> errors) {
        Subscription subscription = subscriptionService.findByHashKey(subscriptionHashKey);
        List<Action> actions;
        if (subscription != null) {
            Event event = eventLogger.logStartRunEvent(metaData, COMPONENT_SUFFIX_OUTBOUND);
            actions = processSubscriptions(CollectionSupport.list(subscription), booking, metaData, bookingDetail, bookingDetail.getPayload(),
                    booking.getChannel(), bookingDetail.getEnrichedAttributes(), true, errors,null,true);
            eventLogger.logCloseRunEvent(event, metaData, true, calcTokens(booking, bookingDetail.getSequenceNumber()));
            return actions;
        } else {
            throw new IllegalArgumentException(String.format("No subscription %s", subscriptionHashKey));
        }
    }

    List<Action> processAllSubscriptions(Booking booking, MetaData metaData, BookingDetail bookingDetail, Integer inttraCompanyId, List<ValidationError> errors) {
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inttraCompanyId);
        List<Action> actions;
        if (!subscriptionList.isEmpty()) {
            Event event = eventLogger.logStartRunEvent(metaData, COMPONENT_SUFFIX_OUTBOUND);
            actions = processSubscriptions(subscriptionList, booking, metaData, bookingDetail, bookingDetail.getPayload(),
                    booking.getChannel(), bookingDetail.getEnrichedAttributes(), true, errors,null, true);
            eventLogger.logCloseRunEvent(event, metaData, true, calcTokens(booking, bookingDetail.getSequenceNumber()));
            return actions;
        } else {
            throw new IllegalArgumentException("No subscriptions found");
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
            Contract contractForSupplementation = bookingDetail.getPayload();
            SupplementationUtil.supplementOutboundContract(contractForSupplementation, booking);
            Contract copyOfContract = enrichmentService.enrich(contractForSupplementation,
                    bookingDetail.getEnrichedAttributes(), null, ownerNetworkParticipantId, true);
            partyNameAddressFormatter.formatPartyAddressGeneralComments(copyOfContract);
            copyOfContract.setInttraReference(booking.getInttraReferenceNumber());
            List<Action> emailActions = CollectionSupport.list(Action.builder().actionType(ActionType.EMAIL).refId(email).build());

            Event event = eventLogger.logStartRunEvent(metaData, "-email");
            Map<String, String> tokens = new HashMap<>();
            List<Action> actionsPerformed = processEmail(booking, metaData, bookingDetail, booking.getChannel(), copyOfContract, tokens, emailActions, generateDiff(bookingDetail.getPayload(), booking), false, null, null);
            eventLogger.logCloseRunEvent(event, metaData, true, tokens);

            return actionsPerformed;
        } else {
            throw new IllegalArgumentException(String.format("No network participant for company %s", ownerCompanyId));
        }
    }

    Map<String, String> calcTokens(Booking booking, String sequenceNumber) {
        Map<String, String> tokenAccumulator = new HashMap<>();
        tokenAccumulator.put(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER, booking.getInttraReferenceNumber());
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKING_ID, booking.getBookingId());
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKING_SEQUNCE_NR, sequenceNumber);
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPMENT_ID, booking.getShipmentId());
        tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_REF, booking.getCarrierReferenceNumber());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_REF,
                StringUtils.join(booking.calcShipperReferenceNumbers(), ','));
        tokenAccumulator.put(EventGenerator.TOKEN_FORWARDER_REF,
                StringUtils.join(booking.calcForwarderReferenceNumbers(), ','));
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKER_COMPANY_ID, booking.getBookerId());
        tokenAccumulator.put(EventGenerator.TOKEN_BOOKER_NAME, booking.getBookerName());
        tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_ID, booking.getCarrierId());
        tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_NAME, booking.getCarrierName());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_ID, booking.getShipperId());
        tokenAccumulator.put(EventGenerator.TOKEN_SHIPPER_NAME, booking.getShipperName());
        tokenAccumulator.put(EventGenerator.TOKEN_FORWARDER_ID, booking.getForwarderId());
        tokenAccumulator.put(EventGenerator.TOKEN_FORWARDER_NAME, booking.getForwarderName());

        tokenAccumulator.put(EventGenerator.TOKEN_CHANNEL, "" + booking.getChannel());
        tokenAccumulator.put(EventGenerator.TOKEN_USER, booking.calcCreatedBy());
        tokenAccumulator.put(EventGenerator.TOKEN_STATE, booking.calcState().getDisplayCode());
        tokenAccumulator.put(EventGenerator.TOKEN_NON_INTTRA_BOOKING, "" + booking.isNonInttraBooking());

        return tokenAccumulator;
    }

    List<Action> processSubscriptions(List<Subscription> subscriptionList, Booking booking, MetaData metaData,
                                      BookingDetail detail, Contract inputContract, Channel channel, EnrichedAttributes enrichedAttributes,
                                      boolean enrichContract, List<ValidationError> errors, Map<String, List<Action>> watermillActionMap, boolean bkCompanyObComplete) {
        log.debug("Subscriptions received count {} ", subscriptionList == null ? 0 : subscriptionList.size());

        List<Action> actionsPerformed = new ArrayList<>();

        if(subscriptionList != null && !subscriptionList.isEmpty()) {
            Optional<TransactionParty> booker = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, PartyRole.Booker);

            List<Subscription> resultSubscriptionList = getApplicableSubscriptions(subscriptionList, booking, metaData, detail);

            if (resultSubscriptionList != null && !resultSubscriptionList.isEmpty()) {
                log.info("Begin Supplement OB for workflowId {}",Booking.getWorkflowId(metaData));
                SupplementationUtil.supplementOutboundContract(inputContract, booking);
                log.info("End Supplement OB for workflowId {}",Booking.getWorkflowId(metaData));
                partyNameAddressFormatter.formatPartyAddressGeneralComments(inputContract);

                for (Subscription subscription : resultSubscriptionList) {
                    Event subscriptionEvent = eventLogger.logStartRunEvent(metaData, "-subscription");
                    boolean subscriptionProcessingStatus = true;
                    Map<String, String> subscriptionTokens = new HashMap<>();
                    subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION, subscription.getHashKey());

                    try {
                        Contract copyOfContract = Json.fromJsonString(Json.toJsonString(inputContract), inputContract.getClass());

                        Map<String, Object> vars = checkSubscriptionPreferences(subscription, copyOfContract);
                        if(vars != null && !vars.isEmpty()){
                            String payload = (String) vars.get(ServiceHelper.CONTRACT_PAYLOAD);
                            if(StringUtils.isNotEmpty(payload)){
                                log.info("Payload returned from check subscription preferences for workflowId {} " +
                                        "and subscription {}",Booking.getWorkflowId(metaData),subscription.getHashKey());
                                copyOfContract = Json.fromJsonString(payload, inputContract.getClass());
                            }
                        }

                        if (!ServiceHelper.carrierScacHasSpecialCharConfig(copyOfContract) && subscription.isRemoveAccentCharacters() ) {
                            // Per requirement, same REMOVE_ACCENT_CHAR preference is used for both Spl Char and Accent.
                            // When Carrier Scac has Spl Char translations in config splchar.yaml that takes precedence over removing Accent chars
                            log.info("No Special char translation was found for carrier scac and REMOVE_ACCENT preference is ON, " +
                                    "removing diacritics for workflowId {}  and subscription {}",Booking.getWorkflowId(metaData),subscription.getHashKey());
                            copyOfContract = Json.fromJsonString(removeDiacriticAccentsAndSuperscripts(Json.toJsonString(copyOfContract)), copyOfContract.getClass());
                        }

                        if (subscription.isRemoveNewLineCharacters()) {
                            removeNewLineFromAddressAndComments(copyOfContract);
                        }

                        if (enrichContract) {

                            if(watermillConfig.getWatermillInttraCompanyId().equals(subscription.getInttraCompanyId())){
                                copyOfContract = enrichmentService.enrich(copyOfContract, enrichedAttributes,
                                        null, 0, false, false, false);
                                supplementParties(booking, metaData, subscription, copyOfContract);
                                supplementMVAForExistingLegacyBk(booking, enrichedAttributes, copyOfContract);
                            }else {
                                Integer ownerNetworkParticipantId = getNetworkParticipant(subscription.getInttraCompanyId());
                                copyOfContract = enrichmentService.enrich(copyOfContract, enrichedAttributes, subscription,
                                        ownerNetworkParticipantId, subscription.isConvertContainerCodes());
                            }
                        } else {
                            copyOfContract = enrichmentService.enrich(copyOfContract, enrichedAttributes,
                                    null, 0, false, false, false);
                            supplementParties(booking, metaData, subscription, copyOfContract);
                            supplementMVAForExistingLegacyBk(booking, enrichedAttributes, copyOfContract);
                        }

                        if (subscription.concatenateHeaderPartyNames()) {
                            copyOfContract.getTransactionParties().stream().filter(Objects::nonNull).forEach(hdrParty -> {
                                List<String> nameList = Arrays.asList(Strings.nullToEmpty(hdrParty.getPartyName1()), Strings.nullToEmpty(hdrParty.getPartyName2()));
                                hdrParty.setPartyName1(nameList.stream().filter(x -> !Strings.isNullOrEmpty(x)).collect(Collectors.joining(" ")));
                                hdrParty.setPartyName2(null);
                            });
                        }

                        customizationHandler.customize(subscription.getInttraCompanyId(), copyOfContract, booking, metaData);

                        List<Action> ediAndEdiWebHookActions = subscription.getEDIAndSQSActions();
                        List<Action> emailActions = subscription.getEmailActions();
                        List<Action> webHookActions = subscription.getWebHookActions();
                        List<Action> watermillActions = subscription.getWatermillActions();

                        if(watermillActions!=null && !watermillActions.isEmpty() && watermillActionMap!=null){
                            watermillActionMap.put(subscription.getHashKey(),watermillActions);
                        }

                        //process subscription preferences
                        SubscriptionPreferenceProcessor.process(copyOfContract, subscription);

                        // send to transformer if EDI or EDI_WEBHOOK Actions Exists
                        if (!ediAndEdiWebHookActions.isEmpty()) {
                            List<BRReference> customerReferences = booking.getLatestCustomerContract() != null ? booking.getLatestCustomerContract().getReferences() : null;
                            if (!detail.isNonInttraBooking()) {
                                customizationHandler.applyCommonEDICustomizations(copyOfContract, customerReferences);
                                // Added for support of Requested date in confirm messages to PI, this field is mapped
                                // only in the PI BC maps, https://jira.dev.e2open.com/jira/browse/ION-37
                                supplementRequestedDate(booking, copyOfContract);
                            }
                            if (customizationHandler.applyCompanySpecificEDICustomizations(copyOfContract, enrichedAttributes,
                                    subscription.getCustomizations(), customerReferences)) {
                                if(watermillConfig.getWatermillInttraCompanyId().equals(subscription.getInttraCompanyId())){
                                    subscriptionTokens = watermillService.sendToWatermill(copyOfContract, ediAndEdiWebHookActions,
                                            metaData, subscriptionTokens, detail);
                                    log.info("Watermill OB sent for workflowId {} and subscription {}",
                                            Booking.getWorkflowId(metaData), subscription.getHashKey());
                                }else {
                                    subscriptionTokens = transformerService.sendToTransformer(copyOfContract, ediAndEdiWebHookActions,
                                            metaData, subscriptionEvent, subscriptionTokens, copyOfContract.getBookingStateValue(), detail.isSOBooking(), subscription.getHashKey());
                                    log.info("EDI/SQS OB sent for workflowId {} and subscription {}",
                                            Booking.getWorkflowId(metaData), subscription.getHashKey());
                                }
                                actionsPerformed.addAll(ediAndEdiWebHookActions);
                                log.info("EDI/SQS OB sent for workflowId {} and subscription {}",Booking.getWorkflowId(metaData),subscription.getHashKey());
                            }else{
                                log.error("Customization failed for workflowId {} and subscription {} .",
                                        Booking.getWorkflowId(metaData), subscription.getHashKey());
                                subscriptionTokens.put(EventGenerator.TOKEN_ERRORS,"Customization Failed.Outbound not sent for subscription "+subscription.getHashKey());
                            }
                        }

                        // send to web hook if web hook action exists
                        log.debug("Checking for Webhooks");
                        if (!webHookActions.isEmpty()) {
                            log.info("Webhooks found for workflowId {} and subscription {} is {} :"
                                    ,Booking.getWorkflowId(metaData),subscription.getHashKey(),webHookActions.size());
                            processWebHooks(copyOfContract, webHookActions);
                            actionsPerformed.addAll(webHookActions);
                        }

                        //Send INTTRA Accepted APERAK to submitter if subscription exists
                        if (booker.isPresent() && subscription.getInttraCompanyId()
                                .equals(Integer.parseInt(booker.get().getPartyId()))){
                            actionsPerformed.addAll(sendOutboundAperak(copyOfContract, null, subscriptionEvent, subscription, metaData, subscriptionTokens));
                            //same map is used for ob external identifiers. Clear it once aperak is sent.
                            metaData.setExternalIdentifiers(null);
                            metaData.getProjections().remove(MetaData.Projection.APERAK_ACTION);
                        }

                        actionsPerformed.addAll(processEmail(booking, metaData, detail, channel, copyOfContract, subscriptionTokens,
                                emailActions, generateDiff(inputContract, booking), subscription.isIncludeHTMLAttachment(), errors,
                                subscription.getInttraCompanyId())); // TODO remove this last argument. Temporary check for Kintetsu companies
                        log.info("Email processing done for workflowId {} for subscription {} ",Booking.getWorkflowId(metaData),subscription.getHashKey());
                    }catch (Exception e) {
                        log.error(String.format("Error in processing subscription for inttraref: %s for subscription hashkey: %s and workflowId: %s",
                                booking.getInttraReferenceNumber(), subscription.getHashKey(),Booking.getWorkflowId(metaData)), e);
                        subscriptionTokens.put(EventGenerator.TOKEN_ERRORS, Json.toJsonString(e));
                        subscriptionProcessingStatus = false;
                        bkCompanyObComplete = false;
                    } finally {
                        eventLogger.logCloseRunEvent(subscriptionEvent, metaData, subscriptionProcessingStatus, subscriptionTokens);
                    }
                }
            }

            actionsPerformed.removeIf(a -> a.getActionType() == null);
            return actionsPerformed;
        }
        return actionsPerformed;
    }

    private void supplementParties(Booking booking, MetaData metaData, Subscription subscription, Contract copyOfContract) {
        //temp fix - ION-5754
        //supplement MR and MN from customer version parties for ITV watermill confirm - specific use case
        //other parties are not supplemented
        //carrier version MR and MN parties will be overwritten with latest customer version for MR and MN
        //assumption for ITV is that all customer versions will have the required MR or MN parties.
        if(metaData.getNotificationParties() != null){
            metaData.getNotificationParties().clear();
        }
        if (copyOfContract.getBookingStateValue().isCarrierStatus() && watermillService.isWatermillSubscription(subscription)) {

            List<TransactionParty> notificationParties = new ArrayList<>();

            //non inttra with no customer version will be handled in internal null check in calcLatestCustomerVersionPartyByRole
            TransactionParty custMNParty = booking.calcCustomerVersionPartyByRole(PartyRole.MainNotifyParty);
            TransactionParty custMRParty = booking.calcCustomerVersionPartyByRole(PartyRole.MessageRecipient);

            //if no main notify party/ MR party exists in latest customer contract - do nothing, else
            if (custMNParty != null) {
                // add the customer provided main notify party
                notificationParties.add(custMNParty);
            }
            if (custMRParty != null) {
                // add the customer provided message recipient party
                notificationParties.add(custMRParty);
            }
            metaData.setNotificationParties(notificationParties);
            log.info("MR and MN parties set for workflowId {} : {}",Booking.getWorkflowId(metaData),notificationParties);
        }
    }

    private static void supplementMVAForExistingLegacyBk(Booking booking, EnrichedAttributes enrichedAttributes, Contract copyOfContract) {
        if(booking.isCoreBooking() &&
                (enrichedAttributes == null
                        || enrichedAttributes.getMultiVersionAttributes() == null
                        || enrichedAttributes.getMultiVersionAttributes().getPartyMap()==null
                        || enrichedAttributes.getMultiVersionAttributes().getPartyMap().isEmpty())){
            MultiVersionAttributes coreBookingMVA = new MultiVersionAttributes();
            copyOfContract.getTransactionParties().forEach(transactionParty -> {
                coreBookingMVA.addCodedParty(PartyRole.valueOf(transactionParty.getPartyRole()), transactionParty);
            });
        }
    }

    private static void piWatermillPartyResolution(EnrichedAttributes enrichedAttributes, Contract copyOfContract) {
        if (enrichedAttributes.getTransactionPartyList() != null && !enrichedAttributes.getTransactionPartyList().isEmpty()) {
            for (TransactionParty party : enrichedAttributes.getTransactionPartyList()) {
                copyOfContract.getTransactionParties().stream().filter(x -> x.calcPartyRole().equals(party.calcPartyRole())).forEach(y -> {
                    y.setPartyINTTRACompanyId(party.getPartyINTTRACompanyId());
                });
                if (copyOfContract.calcEquipment() != null && !copyOfContract.calcEquipment().isEmpty()) {
                    for (Equipment equipment : copyOfContract.calcEquipment()) {
                        if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                            equipment.getHaulage().getPoints().stream().filter(x -> x.getHaulageParty() != null && x.getHaulageParty().calcPartyRole().equals(party.calcPartyRole())).forEach(y -> {
                                y.getHaulageParty().setPartyINTTRACompanyId(party.getPartyINTTRACompanyId());
                            });
                        }
                    }
                }
            }
        }
    }

    private List<Subscription> getApplicableSubscriptions(List<Subscription> subscriptionList, Booking booking, MetaData metaData, BookingDetail detail) {

        List<Subscription> resultSubscriptionList = new ArrayList<>();
        // Get values from Booking.
        Map<String, Object> conditionValueMap = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking, detail);

        // fetch non-grouped subscriptions.
        List<Subscription> nonGroupedSubscriptions = subscriptionList.stream().filter(subscription -> Strings.isNullOrEmpty(subscription.getGroupName())).collect(Collectors.toList());

        List<Subscription> evaluatedNonGroupedSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(nonGroupedSubscriptions, conditionValueMap, this::successPredicate);

        log.info("Subscriptions count after condition evaluation (Non-Grouped ) {} for workflowId {}", evaluatedNonGroupedSubscriptionList == null ? 0 : evaluatedNonGroupedSubscriptionList.size() ,Booking.getWorkflowId(metaData));
        log.info("Non-grouped subscriptions with condition evaluation true are : {} for workflowId {}", evaluatedNonGroupedSubscriptionList == null ? "0" : evaluatedNonGroupedSubscriptionList.stream().map(Subscription::getHashKey).collect(Collectors.joining(", ")),Booking.getWorkflowId(metaData));

        resultSubscriptionList.addAll(evaluatedNonGroupedSubscriptionList);

        // fetch Grouped Subscriptions.
        Map<String, List<Subscription>> subscriptionsGroupedByGroupName = subscriptionList.stream().filter(subscription -> !Strings.isNullOrEmpty(subscription.getGroupName()))
                .collect(groupingBy(Subscription::getGroupName));

        // evaluated grouped subscriptions.
        List<Subscription> evaluatedGroupedSubscriptionList = evaluateGroupedSubscriptions(subscriptionsGroupedByGroupName, conditionValueMap);
        log.info("Subscriptions count after condition evaluation (Grouped ) is {} for workflowId {}", evaluatedGroupedSubscriptionList == null ? 0 : evaluatedGroupedSubscriptionList.size(),Booking.getWorkflowId(metaData));
        log.info("Subscriptions after condition evaluation (Grouped ) is {} for workflowId {}", evaluatedGroupedSubscriptionList == null ? "0" : evaluatedGroupedSubscriptionList.stream().map(Subscription::getHashKey).collect(Collectors.joining(", ")),Booking.getWorkflowId(metaData));
        resultSubscriptionList.addAll(evaluatedGroupedSubscriptionList);

        //to send legacy bk/so to watermill and not process watermill for cloud bk via PI flow.
        resultSubscriptionList.removeIf(sub->sub.getInttraCompanyId().equals(-100) && !detail.isCoreBooking() && sub.getWatermillSQSActions() != null && !sub.getWatermillSQSActions().isEmpty());
        return resultSubscriptionList;
    }

    private Map<String, Object> checkSubscriptionPreferences(Subscription subscription, Contract copyOfContract) {
        Map<String, Object> vars = Collections.EMPTY_MAP;
        if (subscription != null && copyOfContract != null && !subscription.getEDIActions().isEmpty()) {
            if (!subscription.isPreferenceEnabled(INCLUDE_SEAWAYBILL_AND_HOUSEBILLOFLADING)) {
               vars = serviceHelper.processSubscriptionPreference(INCLUDE_SEAWAYBILL_AND_HOUSEBILLOFLADING, copyOfContract);
            }

            if (!subscription.isPreferenceEnabled(INCLUDE_NET_WEIGHT_MARKS_AND_NUMBERS_IN_EDI)) {
               vars = serviceHelper.processSubscriptionPreference(INCLUDE_NET_WEIGHT_MARKS_AND_NUMBERS_IN_EDI, copyOfContract);
            }

            if (!subscription.isPreferenceEnabled(INCLUDE_LATEST_DGS_IN_EDI)) {
               vars = serviceHelper.processSubscriptionPreference(INCLUDE_LATEST_DGS_IN_EDI, copyOfContract);
            }else{
               vars = ServiceHelper.modifyForBackwardCompatibility(copyOfContract);
            }

            if (subscription.isPreferenceEnabled(REMOVEACCENTCHARACTERS)) {
               vars = serviceHelper.processSubscriptionPreference(REMOVEACCENTCHARACTERS, copyOfContract);
            }
            if (!subscription.isPreferenceEnabled(INCLUDE_CUSTOMS_BROKER)) {
                vars = serviceHelper.processSubscriptionPreference(INCLUDE_CUSTOMS_BROKER, copyOfContract);
            }
        }
        return vars;
    }

    private void supplementRequestedDate(Booking booking, Contract copyOfContract) {
        if (copyOfContract instanceof ConfirmPendingMessage) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) copyOfContract;
            BookingDetail firstCustomerVersion = booking.getEarliestCustomerBookingDetail();
            if (null != firstCustomerVersion && null != firstCustomerVersion.getPayload()) {
                BookingRequestContract requestContract = (BookingRequestContract) firstCustomerVersion.getPayload();
                if (requestContract.getCreationDate() != null) {
                    DateFormat format = requestContract.getCreationDate().getDateFormat();
                    String dateValue = requestContract.getCreationDate().getDateValue();
                    LocalDateTime dt = requestContract.getCreationDate().getLocalDateTime();
                    if(dt == null){
                        log.info("Invalid DateFormat {} found in Request version for datevalue {}, for InttraReference # {}",
                                format, dateValue, requestContract.getInttraReference());
                        DateFormat dateFormat = getCorrectDateFormat(dateValue);
                        if(dateFormat != null){
                            Date correctRequestDate = Date.builder().dateFormat(dateFormat).dateValue(dateValue).build();
                            confirmPendingMessage.setRequestedDate(correctRequestDate);
                        }else{
                            // edge scenario as there is no check of dateformat/datevalue during request creation
                            log.info("No valid supported DateFormat was found for given datevalue {} in request version", dateValue);
                            confirmPendingMessage.setRequestedDate(requestContract.getCreationDate());
                        }
                    }else{
                        // request version creation date's dateformat and datevalue are compatible and correct
                        confirmPendingMessage.setRequestedDate(requestContract.getCreationDate());
                    }
                }
            }
        }
    }

    private DateFormat getCorrectDateFormat(String dateValue){
        DateFormat df = null;
        LocalDateTime dateTime;
        for(DateFormat format : DateFormat.values()){
            dateTime = Date.builder().dateFormat(format).dateValue(dateValue).build().getLocalDateTime();
            if(dateTime != null) {
                df = format;
                break;
            }
        }
        return df;
    }

    private void removeNewLineFromAddressAndComments(Contract copyOfContract) {
        // Get all Address String non-final fields
        copyOfContract.getTransactionParties().stream().filter(y -> y.getAddress() != null).forEach(x -> {
            checkAndRemoveNewLineFromAddress(x.getAddress());
        });
        // Check and remove newline from HaulageParty addresses
        if (!copyOfContract.calcEquipment().isEmpty()) {
            copyOfContract.calcEquipment().stream().
                    filter(e -> e != null && e.getHaulage() != null && !e.getHaulage().getPoints().isEmpty()).
                    forEach(y -> {
                        y.getHaulage().getPoints().stream().
                                filter(hp -> hp != null && hp.getHaulageParty() != null && hp.getHaulageParty().getAddress() != null).
                                forEach(hp -> checkAndRemoveNewLineFromAddress(hp.getHaulageParty().getAddress()));
                    });
        }
        // Check and remove newline from generalComments
        if (copyOfContract.getGeneralComments() != null && !copyOfContract.getGeneralComments().isEmpty()) {
            List<String> list = new ArrayList<>();
            copyOfContract.getGeneralComments().stream().filter(s -> !Strings.isNullOrEmpty(s)).forEach(x -> {
                list.add(stripNewLine(x));
            });
            if (!list.isEmpty()) {
                copyOfContract.setGeneralComments(list);
            }
        }
    }

    private void checkAndRemoveNewLineFromAddress(Address address) {
        if (!Strings.isNullOrEmpty(address.getUnstructuredAddress01())) {
            address.setUnstructuredAddress01(stripNewLine(address.getUnstructuredAddress01()));
        }
        if (!Strings.isNullOrEmpty(address.getUnstructuredAddress02())) {
            address.setUnstructuredAddress02(stripNewLine(address.getUnstructuredAddress02()));
        }
        if (!Strings.isNullOrEmpty(address.getUnstructuredAddress03())) {
            address.setUnstructuredAddress03(stripNewLine(address.getUnstructuredAddress03()));
        }
        if (!Strings.isNullOrEmpty(address.getUnstructuredAddress04())) {
            address.setUnstructuredAddress04(stripNewLine(address.getUnstructuredAddress04()));
        }
        if (!Strings.isNullOrEmpty(address.getStreet01())) {
            address.setStreet01(stripNewLine(address.getStreet01()));
        }
        if (!Strings.isNullOrEmpty(address.getStreet02())) {
            address.setStreet02(stripNewLine(address.getStreet02()));
        }
        if (!Strings.isNullOrEmpty(address.getCity())) {
            address.setCity(stripNewLine(address.getCity()));
        }
        if (!Strings.isNullOrEmpty(address.getState())) {
            address.setState(stripNewLine(address.getState()));
        }
        if (!Strings.isNullOrEmpty(address.getPostalCode())) {
            address.setPostalCode(stripNewLine(address.getPostalCode()));
        }
    }

    private List<Subscription> evaluateGroupedSubscriptions(Map<String, List<Subscription>> groupedSubscriptions, Map<String, Object> conditionValueMap) {
        // get CompanyDefault grouped Subscription. This Subscription should be used, when all other grouped subscription failed.
        // Key for company default = "{inttraCompanyId}_DEFAULT";
        String inttraCompanyID = groupedSubscriptions.values().stream().flatMap(List::stream).map(subs -> subs.getInttraCompanyId().toString()).findFirst().orElse(null);
        String key = String.format("%s_%s", inttraCompanyID, "DEFAULT");
        List<Subscription> groupedDefaultSubscription = new ArrayList<>();
        if (groupedSubscriptions.containsKey(key)) {
            groupedDefaultSubscription.addAll(groupedSubscriptions.get(key));
            groupedSubscriptions.remove(key);
        }

        for (List<Subscription> subscriptionsGroupedByGrpName : groupedSubscriptions.values()) {

            // Group Subscriptions by Priority. (All subscriptions belonging to same priority should be evaluated)
            Map<Integer, List<Subscription>> subscriptionsGroupedByPriority = subscriptionsGroupedByGrpName.stream().collect(groupingBy(Subscription::getPriority));

            PriorityQueue<Map.Entry<Integer, List<Subscription>>> subscriptionsPriorityQueue = new PriorityQueue<>(Map.Entry.comparingByKey());
            subscriptionsPriorityQueue.addAll(subscriptionsGroupedByPriority.entrySet());

            while (!subscriptionsPriorityQueue.isEmpty()) {
                List<Subscription> evaluatedSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionsPriorityQueue.remove().getValue(), conditionValueMap, this::successPredicate);
                if (evaluatedSubscriptionList != null && !evaluatedSubscriptionList.isEmpty()) {
                    return evaluatedSubscriptionList;
                }
            }

        }

        // evaluate default subscription
        if (!groupedDefaultSubscription.isEmpty()) {
            return subscriptionConditionEvaluator.evaluateSubscriptionConditions(groupedDefaultSubscription, conditionValueMap, this::successPredicate);
        }

        return Collections.emptyList();
    }

    List<Action> processEmail(Booking booking, MetaData metaData, BookingDetail detail, Channel channel, Contract copyOfContract,
                              Map<String, String> subscriptionTokens, List<Action> emailActions, List<TranslatedDiff> diff, Boolean isIncludeHTMLAttachment, List<ValidationError> errors,
                              Integer companyId) { // TODO remove the CompanyId argument. Temp code to check for Kintetsu companies

        BookingRequestContract latestCustomerContract = booking.getLatestCustomerContract();
        ConfirmPendingMessage latestCarrierContract = booking.getLatestCarrierContract();
        // send to email.
        Set<String> recipients = emailActions
                .stream()
                .map(Action::getRefId)
                .collect(Collectors.toSet());

        // filterout blacklisted email
        List<String> filteredRecipients = filterBlackListEmails(recipients);
        EmailResultCollector<EmailSendResult> emailSendResults = null;

        // TODO temporary check here
        // Check if the Company id passed from the Subscription is a Kintetsu Company and if the
        // flag to remove nested email tag in Config is true
        REMOVE_NESTED_EMAIL_TAG = isKintetsuCompanyAndRemoveNestedFlagTrue(companyId);
        if (!filteredRecipients.isEmpty()) {
            emailSendResults = outboundEmailSender.sendSuccessEmail(copyOfContract, latestCustomerContract, latestCarrierContract,
                    filteredRecipients, channel, detail.getOriginalInttraReferenceNumber(),
                    booking.getDetails().size(), diff, isIncludeHTMLAttachment, errors, REMOVE_NESTED_EMAIL_TAG);
        }

        log.info("Emails via subscription processed for workflowId {} for inttra company {} : {}",Booking.getWorkflowId(metaData),companyId,filteredRecipients);
        final String tokenSubscriptionEmails = StringUtils.join(filteredRecipients, ",");
        subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION_EMAILS, tokenSubscriptionEmails);
        log.debug(String.format("subscriptionEmails: %s", tokenSubscriptionEmails));

        if (emailSendResults != null && emailSendResults.getFailCount() > 0) {
            final String tokenEmailSendFails = StringUtils.join(emailSendResults.getFailedEmailListAsString(), ",");
            log.error("Email send failed for workflow Id {} for inttra company {} for emails {}"
                    , Booking.getWorkflowId(metaData),companyId,tokenEmailSendFails);
            subscriptionTokens.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
            log.debug(String.format("EmailSendFailures %s", tokenEmailSendFails));
        }
        return emailActions.stream().filter(x -> filteredRecipients.contains(x.getRefId())).collect(Collectors.toList());
    }

    @Override
    public void processBusinessErrors(Contract inputContract, EnrichedAttributes enrichedAttributes,
                                      MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData) {

        if (inputContract == null) {
            processExternalErrorByEdiId(errors, metaData);
            processAlertError(errors, metaData);
            return;
        }

        List<String> errorEmailList = new ArrayList<>();
        Event event = eventLogger.logStartRunEvent(metaData, "-error");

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

        // TODO - Hardcoded Carrier Ids ?  Should this temp fix still remain ?
        // temp fix for only 4 companies to receive carrier error emails (HAMBURG SÜD, MSC, CCNI, JAPAN TRUST NVOCC)
        List<String> companiesRequestingCarrierErrorNotification = Arrays.asList("800002", "800541", "925596", "972551");
        boolean proceed = !inputContract.getBookingStateValue().isCarrierStatus() ||
                (inputContract.getBookingStateValue().isCarrierStatus() && companiesRequestingCarrierErrorNotification.contains(inputContract.getCarrierId()));

        List<String> emailSendFailures = new ArrayList<>();
        EmailResultCollector<EmailSendResult> sendResultSpecificCarriers = null;
        if (proceed) {
            //send email to transaction contact.
            Contact transactionContact = inputContract.getTransactionContact();
            if (transactionContact != null && !CollectionUtils.isNullOrEmpty(transactionContact.getEmails())) {
                // filter blacklist emails
                List<String> transactionContactEmailList = filterBlackListEmails(transactionContact.getEmails());
                if (party != null) {
                    Integer ownerNetworkParticipantId = getNetworkParticipant(Integer.parseInt(party.getPartyINTTRACompanyId()));
                    Contract enrichedContract = enrichmentService.enrich(inputContract, enrichedAttributes, null,
                            ownerNetworkParticipantId, false);
                    sendResultSpecificCarriers = outboundEmailSender.sendValidationErrorEmail(enrichedContract, errors, transactionContactEmailList, metaData, format, profile);
                } else {
                    sendResultSpecificCarriers = outboundEmailSender.sendValidationErrorEmail(inputContract, errors, transactionContactEmailList, metaData, format, profile);
                }
                errorEmailList.addAll(transactionContactEmailList);
                if (sendResultSpecificCarriers != null && sendResultSpecificCarriers.getFailCount() > 0) {
                    emailSendFailures.addAll(sendResultSpecificCarriers.getFailedEmailListAsString());
                }
            }
        }

        if (party != null) {

            BookingDetail newBookingDetail = new BookingDetail(null, null, inputContract, java.util.Date.from(OffsetDateTime.now().toInstant()));
            newBookingDetail.setState(inputContract.getBookingStateValue());
            newBookingDetail.setEnrichedAttributes(enrichedAttributes);
            newBookingDetail.setBookerId(inputContract.getBookerId());
            newBookingDetail.setCarrierId(inputContract.getCarrierId());

            Booking newBooking = new Booking(newBookingDetail);

            // get subscriptions
            List<Subscription> subscriptionList = subscriptionService.getSubscriptions(Integer.valueOf(party.getPartyINTTRACompanyId()));
            log.debug("Subscriptions received count {} ", subscriptionList == null ? 0 : subscriptionList.size());

            subscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, newBooking, this::failurePredicate);
            log.debug("Subscriptions count after condition evaluation {} ", subscriptionList == null ? 0 : subscriptionList.size());

            //Send Emails.
            if (subscriptionList != null) {
                for (Subscription subscription : subscriptionList) {
                    List<Action> actions = subscription.getErrorEmailActions();
                    Integer ownerNetworkParticipantId = getNetworkParticipant(subscription.getInttraCompanyId());

                    Contract enrichedContract = null;
                    try {
                        enrichedContract = enrichmentService.enrich(inputContract, enrichedAttributes, subscription,
                                ownerNetworkParticipantId, subscription.isConvertContainerCodes());
                    } catch (Exception e) {
                        // eat it. sending errors on a bad contract so enrichment might fail.
                        log.error("Exception caught after enrichmentService call when " +
                                "processing business errors for workflowId:"+Booking.getWorkflowId(metaData), ExceptionUtils.getStackTrace(e));
                        enrichedContract = inputContract;
                    }
                    if (actions != null && !actions.isEmpty()) {
                        List<String> emails = actions.stream().map(Action::getRefId).collect(Collectors.toList());
                        // filterout blacklisted email
                        List<String> filteredRecipients = filterBlackListEmails(emails);
                        EmailResultCollector<EmailSendResult> sendResults = outboundEmailSender.sendValidationErrorEmail(enrichedContract, errors, filteredRecipients, metaData, format, profile);
                        errorEmailList.addAll(filteredRecipients);
                        if (sendResults != null && sendResults.getFailCount() > 0) {
                            emailSendFailures.addAll(sendResults.getFailedEmailListAsString());
                        }
                    }

                    //Send INTTRA Rejected APERAK if subscription exists
                    if (IsPartyTheBookerForSubscription(party, subscription)) {
                        //no need to filter aperaks if only watermill aperaks go to watermill sqs
                       // filterWatermillAperaks(null,subscription,aperakDone);
                        sendOutboundAperak(enrichedContract, errors, event, subscription, metaData, tokenAccumalator);
                        metaData.setExternalIdentifiers(null);
                        metaData.getProjections().remove(MetaData.Projection.APERAK_ACTION);
                    }
                }
            }
        } else {
            Map<String, String> tokenAccumulator = processExternalErrorByEdiId(errors, metaData);
            if (tokenAccumulator != null) {
                if (tokenAccumulator.containsKey(EventGenerator.TOKEN_BUSINESS_ERROR_EMAILS)) {
                    errorEmailList.addAll(Arrays.asList(tokenAccumulator.get(EventGenerator.TOKEN_BUSINESS_ERROR_EMAILS).split(",")));
                }

                if (tokenAccumulator.containsKey(EventGenerator.TOKEN_EMAIL_SEND_FAILURES)) {
                    emailSendFailures.addAll(Arrays.asList(tokenAccumulator.get(EventGenerator.TOKEN_BUSINESS_ERROR_EMAILS).split(",")));
                }
            }
        }
        final String tokenBusinessErrorEmails = StringUtils.join(errorEmailList, ",");
        tokenAccumalator.put(EventGenerator.TOKEN_BUSINESS_ERROR_EMAILS, tokenBusinessErrorEmails);
        log.debug(String.format("businessErrorEmails %s", tokenBusinessErrorEmails));

        final String tokenEmailSendFails = StringUtils.join(emailSendFailures, ",");
        tokenAccumalator.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
        log.debug(String.format("EmailSendFailures %s", tokenEmailSendFails));

        publishErrorsToTracking(inputContract, metaData, errors, tokenAccumalator, event, null);
        Map<String, String> tokenAccumalatorWarnings = new HashMap<>();
        tokenAccumalatorWarnings.putAll(tokenAccumalator);
        tokenAccumalatorWarnings.remove(EventGenerator.TOKEN_ERRORS);
        publishWarningsToTracking(inputContract, metaData, errors, tokenAccumalatorWarnings, enrichedAttributes);
    }

    private boolean IsPartyTheBookerForSubscription(TransactionParty party, Subscription subscription) {
        return party.calcPartyRole().equals(PartyRole.Booker) && subscription.getInttraCompanyId().equals(Integer.parseInt(party.getPartyId()));
    }

    @Override
    public void processInternalError(Contract inputContract, InternalException exception, MetaData metaData) {
        Event event = eventLogger.logStartRunEvent(metaData, "-error");
        Map<String, String> tokenAccumalator = processExternalErrorByEdiId(exception.parseErrors(), metaData);

        Format format = getFormat(metaData);
        IntegrationProfile profile = getIntegrationProfileById(metaData);
        List<String> internalRecipients = emailSenderConfig.getInternalEmails();
        // filter for blacklist emails
        internalRecipients = filterBlackListEmails(internalRecipients);
        if (!internalRecipients.isEmpty()) {
            EmailResultCollector<EmailSendResult> sendResults = outboundEmailSender.sendInternalErrorEmail(inputContract, exception, metaData, format, profile, internalRecipients);
            if (sendResults != null && sendResults.getFailCount() > 0) {
                final String tokenEmailSendFails = StringUtils.join(sendResults.getFailedEmailListAsString(), ",");
                tokenAccumalator.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
                log.debug(String.format("EmailSendFailures %s", tokenEmailSendFails));
            }
        } else {
            // Internal email is configured in booking config.
            // if this is empty then it is either not configured or has been blacklisted
            log.warn("Internal Email {} is blacklisted or not configured for workflowId {}", emailSenderConfig.getInternalEmails(),Booking.getWorkflowId(metaData));
        }
        publishErrorsToTracking(inputContract, metaData, null, tokenAccumalator, event, exception);
    }

    private void processAlertError(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData) {

        Event event = eventLogger.logStartRunEvent(metaData, "-error");

        Map<String, String> tokenAccumalator = new HashMap<>();

        Format format = getFormat(metaData);
        IntegrationProfile profile = getIntegrationProfileById(metaData);
        List<String> internalRecipients = emailSenderConfig.getInternalEmails();
        // Filer for blacklist
        internalRecipients = filterBlackListEmails(internalRecipients);
        if (!internalRecipients.isEmpty()) {
            EmailResultCollector<EmailSendResult> sendResults = outboundEmailSender.sendAlertEmail(errors, metaData, format, profile, internalRecipients);
            if (sendResults != null && sendResults.getFailCount() > 0) {
                final String tokenEmailSendFails = StringUtils.join(sendResults.getFailedEmailListAsString(), ",");
                tokenAccumalator.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
                log.debug(String.format("EmailSendFailures %s", tokenEmailSendFails));
            }
        } else {
            // Internal email is configured in booking config.
            // if this is empty then it is either not configured or has been blacklisted
            log.warn("Internal Email {} is blacklisted or not configured for workflowId {} ", emailSenderConfig.getInternalEmails(),Booking.getWorkflowId(metaData));
        }
        publishErrorsToTracking(null, metaData, errors, tokenAccumalator, event, null);
    }

    @Override
    public void processTransformationErrors(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData) {
        Event event = eventLogger.logStartRunEvent(metaData, "-error");
        Map<String, String> tokenAccumulator = processExternalErrorByEdiId(errors, metaData);
        publishErrorsToTracking(null, metaData, errors, tokenAccumulator, event, null);
    }

    private Map<String, String> processExternalErrorByEdiId(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData) {

        Map<String, String> tokenAccumulator = new HashMap<>();
        String ediId = getProjectionFromMetaData(metaData, MetaData.Projection.EDIID);

        if (StringUtils.isNotBlank(ediId)) {
            // get subscriptions by edi id
            List<Subscription> subscriptionList = subscriptionService.getSubscriptionsByEdiId(ediId);
            //Send Emails.
            if (subscriptionList != null) {
                Format format = getFormat(metaData);
                IntegrationProfile profile = getIntegrationProfileById(metaData);

                for (Subscription subscription : subscriptionList) {
                    List<Action> actions = subscription.getErrorEmailActions();
                    if (actions != null && !actions.isEmpty()) {
                        List<String> recipients = actions.stream().map(Action::getRefId).collect(Collectors.toList());
                        recipients = filterBlackListEmails(recipients);
                        EmailResultCollector<EmailSendResult> sendResults = outboundEmailSender.sendValidationErrorEmail(null, errors, recipients, metaData, format, profile);
                        final String tokenBusinessErrorEmails = StringUtils.join(recipients, ",");
                        tokenAccumulator.put(EventGenerator.TOKEN_BUSINESS_ERROR_EMAILS, tokenBusinessErrorEmails);
                        if (sendResults != null && sendResults.getFailCount() > 0) {
                            final String tokenEmailSendFails = StringUtils.join(sendResults.getFailedEmailListAsString(), ",");
                            tokenAccumulator.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
                            log.debug(String.format("EmailSendFailures %s", tokenEmailSendFails));
                        }
                    }
                }
            }
        }
        return tokenAccumulator;
    }

    @Override
    public BookingDetail getBookingDetail(InttraPrincipal actor, String inttraReferenceNumber, Integer versionNumber) {
        List<BookingDetail> bookingDetailList = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);

        Booking booking = new Booking(bookingDetailList);
        String versionNumberStr = versionNumber == null ? "" : versionNumber.toString();

        // throw error if Booking Detail is not found or version number is out of range.
        if (bookingDetailList == null || bookingDetailList.isEmpty()
                || (versionNumber != null && !(versionNumber > 0 && versionNumber <= bookingDetailList.size()))) {
            throw new BookingNotFoundException(CODE_999999, messages.resolveMessage(CODE_999999,
                    MessageSupport.newELContext("inttraReference", inttraReferenceNumber, "versionNumber", versionNumberStr)),
                    null, null);
        }

        if (booking != null && hasAccess(actor.getCompanyId(), booking)) {
            // 0 based list.
            versionNumber = versionNumber == null ? bookingDetailList.size() - 1 : versionNumber - 1;
            BookingDetail bookingDetail = bookingDetailList.get(versionNumber);

            // enrich the contract. No Alias resolution is needed.
            Contract contractForSupplementation = bookingDetail.getPayload();
            SupplementationUtil.supplementOutboundContract(contractForSupplementation, booking);
            // Format party name address general comments
            partyNameAddressFormatter.formatPartyAddressGeneralComments(contractForSupplementation);
            Contract contract = enrichmentService.enrich(contractForSupplementation,
                    bookingDetail.getEnrichedAttributes(), null, actor.getNetworkParticipantId(), false, false, false);
            bookingDetail.setPayload(contract);
            //SEGREGATION GROUP BACKWARD COMPATIBILITY - START
            BackwardCompatibilityUtil.mergeSegregationGroups(bookingDetail.getPayload());
            //SEGREGATION GROUP BACKWARD COMPATIBILITY - END
            return bookingDetail;
        } else {
            return null;
        }
    }

    private List<String> filterBlackListEmails(Collection<String> emailAddress) {
        return blacklistEmailService.validate(emailAddress);
    }

    private void publishErrorsToTracking(Contract inputContract, MetaData metaData, MultivaluedHashMap<String, ValidationMessage> errors, Map<String, String> tokenAccumalator, Event event, InternalException exception) {
        addCommonTokensForErrorsAndWarnings(inputContract, tokenAccumalator);

        if (errors != null) {
            MultivaluedHashMap<String, String> outmapErrors = extractErrorsOrWarnings(errors, ValidationType.ERROR);
            if (!outmapErrors.isEmpty()) {
                tokenAccumalator.put(EventGenerator.TOKEN_ERRORS, Json.toJsonString(outmapErrors));
            }else {
                if (exception != null) {
                    tokenAccumalator.put(EventGenerator.TOKEN_ERRORS, Json.toJsonString(exception));
                }
            }
        } else if (exception != null) {
            tokenAccumalator.put(EventGenerator.TOKEN_ERRORS, Json.toJsonString(exception));
        }

        eventLogger.logCloseRunEvent(event, metaData, false, tokenAccumalator);
    }

    private void publishWarningsToTracking(Contract inputContract, MetaData metaData, MultivaluedHashMap<String, ValidationMessage> errors, Map<String, String> tokenAccumalator, EnrichedAttributes enrichedAttributes) {
        MultivaluedHashMap<String, String> outmapWarnings = extractErrorsOrWarnings(errors, ValidationType.WARNING);
        if (!outmapWarnings.isEmpty()) {
            Event event = eventLogger.logStartRunEvent(metaData, "-warning");
            addCommonTokensForErrorsAndWarnings(inputContract, tokenAccumalator);
            Optional<TransactionParty> booker = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, PartyRole.Booker);
            String bookerId = inputContract.getBookerId();
            String carrierId = inputContract.getCarrierId();
            String bookerName = inputContract.getBooker().getPartyName();
            if (booker.isPresent()) {
                bookerId = booker.get().getPartyId();
                bookerName = booker.get().getPartyName();
                tokenAccumalator.put(EventGenerator.TOKEN_BOOKER_COMPANY_ID, bookerId);
            }
            if (Strings.isNullOrEmpty(carrierId)) {
                Optional<TransactionParty> carrierParty = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, PartyRole.Carrier);
                if (carrierParty.isPresent()) {
                    carrierId = carrierParty.get().getPartyId();
                    tokenAccumalator.put(EventGenerator.TOKEN_CARRIER_ID, carrierId);
                }
            }
            String warningString = Json.toJsonString(outmapWarnings);
            LocalDate date = DateTime.now().toLocalDate();
            tokenAccumalator.put(EventGenerator.TOKEN_WARNINGS, warningString);
            String ediId = getProjectionFromMetaData(metaData, MetaData.Projection.EDIID);
            if (Strings.isNullOrEmpty(ediId)) {
                if (inputContract.getBookingStateValue().equals(BookingState.REQUEST) ||
                        inputContract.getBookingStateValue().equals(BookingState.AMEND)) {
                    ediId = ((BookingRequestContract) inputContract).getSenderID();
                }
            }
            tokenAccumalator.put(EventGenerator.TOKEN_EDI_ID, ediId);
            Optional<NetworkParticipant> networkParticipant = getGlobalParent(Integer.parseInt(bookerId));
            String globalId = networkParticipant.get().getGlobalId();
            tokenAccumalator.put(EventGenerator.TOKEN_GLOBAL_ID, globalId);
            String countryName = "";
            if (networkParticipant.get().getAddress() != null &&
                    !networkParticipant.get().getAddress().isEmpty()) {
                countryName = networkParticipant.get().getAddress().stream()
                        .map(com.inttra.mercury.booking.networkservices.participant.model.Address::getCountry).filter(Objects::nonNull).findFirst().orElse(null);
                tokenAccumalator.put(EventGenerator.TOKEN_COUNTRY, countryName);
            }
            tokenAccumalator.put(EventGenerator.TOKEN_BOOKER_NAME, bookerName);
            tokenAccumalator.put(EventGenerator.TOKEN_CONTRACT_CREATION_DATE, (inputContract.getCreationDate() != null ? inputContract.getCreationDate().getDateValue() : date.toString()));
            eventLogger.logCloseRunEvent(event, metaData, true, tokenAccumalator);
            log.info("{\"logName\" : \"BookingWarnings\", \"InttraReferenceNumber\" : \"" + inputContract.getInttraReference() + "\", \"ShipmentId\" : \"" + inputContract.getShipmentId()
                    + "\", \"CarrierRef\" : \"" + inputContract.getCarrierReferenceNumber() + "\", \"BookerCompanyId\" : \"" + bookerId
                    + "\", \"CarrierId\": \"" + carrierId
                    + "\", \"ShipperId\" : \"" + inputContract.getShipperId()
                    + "\", \"BookingState\" : \"" + (inputContract.getBookingStateValue() == null ? "" : inputContract.getBookingStateValue().getDisplayCode())
                    + "\", \"Warnings\" : \"" + warningString
                    + "\", \"EDId\" : \"" + ediId
                    + "\", \"GlobalId\" : \"" + globalId
                    + "\", \"Country\" : \"" + countryName
                    + "\", \"BookerName\" : \"" + bookerName
                    + "\", \"Date\" : " + (inputContract.getCreationDate() != null ? inputContract.getCreationDate().getDateValue() : date.toString()) + "}");
        }
    }

    private void addCommonTokensForErrorsAndWarnings(Contract inputContract, Map<String, String> tokenAccumalator) {
        if (inputContract != null) {
            tokenAccumalator.put(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER, inputContract.getInttraReference());
            tokenAccumalator.put(EventGenerator.TOKEN_SHIPMENT_ID, inputContract.getShipmentId());
            tokenAccumalator.put(EventGenerator.TOKEN_CARRIER_REF, inputContract.getCarrierReferenceNumber());
            tokenAccumalator.put(EventGenerator.TOKEN_BOOKER_COMPANY_ID, inputContract.getBookerId());
            tokenAccumalator.put(EventGenerator.TOKEN_CARRIER_ID, inputContract.getCarrierId());
            tokenAccumalator.put(EventGenerator.TOKEN_SHIPPER_ID, inputContract.getShipperId());
            tokenAccumalator.put(EventGenerator.TOKEN_STATE, (inputContract.getBookingStateValue() == null ? "" : inputContract.getBookingStateValue().getDisplayCode()));
        }
    }

    private Integer getNetworkParticipant(Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if (!networkParticipant.isPresent())
            throw new RuntimeException("Network participant not found for InttraCompanyId:" + inttraCompanyId);

        return networkParticipant.get().getId();
    }

    private Optional<NetworkParticipant> getGlobalParent(Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if (!networkParticipant.isPresent())
            throw new RuntimeException("Network participant not found for InttraCompanyId:" + inttraCompanyId);

        return networkParticipant;
    }

    private IntegrationProfile getIntegrationProfileById(MetaData metaData) {
        try {
            return integrationProfileService.getIntegrationProfileById(metaData.getProjections().get(MetaData.Projection.INTEGRATION_PROFILE_ID));
        } catch (Exception e) {
            log.error("Unable to resolve integrationProfileId: ", e);
        }
        return null;
    }

    private Format getFormat(MetaData metaData) {
        try {
            return formatService.findFormat(metaData.getProjections().get(MetaData.Projection.FORMAT_ID));
        } catch (Exception e) {
            //eat exception email should go out regardless.
            log.error("Unable to resolve Format: ", e);
        }
        return null;
    }

    private String getReferenceValue(List<TransactionReference> referenceList, ReferenceType referenceType) {
        if (referenceList != null) {
            return referenceList.stream()
                    .filter(x -> referenceType.toString().equals(x.calcReferenceType()) && !Strings.isNullOrEmpty(x.getReferenceValue()))
                    .filter(Objects::nonNull).map(TransactionReference::getReferenceValue).findFirst().orElse(null);
        }

        return null;
    }

    private boolean successPredicate(List<Action> actions) {
        if (actions == null) {
            return false;
        }
        return actions.stream().anyMatch(action -> action.getActionType() == ActionType.EDI
                || action.getActionType() == ActionType.SQS
                || action.getActionType() == ActionType.EMAIL
                || action.getActionType() == ActionType.WEBHOOK
                || action.getActionType() == ActionType.EDI_WEBHOOK
                || action.getActionType() == ActionType.APERAK_EDI
                || action.getActionType() == ActionType.APERAK_WATERMILL
                || action.getActionType() == ActionType.EDI_WATERMILL);
    }

    private boolean failurePredicate(List<Action> actions) {
        if (actions == null) {
            return false;
        }
        return actions.stream().anyMatch(action -> action.getActionType() == ActionType.ERROR_EMAIL
                || action.getActionType() == ActionType.APERAK_EDI
                || action.getActionType() == ActionType.APERAK_WATERMILL);
    }

    private List<Action> sendOutboundAperak(Contract enrichedContract,
                                            MultivaluedHashMap<String, ValidationMessage> errors,
                                            Event event,
                                            Subscription subscription,
                                            MetaData metaData,
                                            Map<String, String> tokenAccumalator) {
        if (!subscription.getAperakActions().isEmpty() || subscription.hasWatermillAperak()) {
            AperakMessage aperakMessage = Json.fromJsonString(Json.toJsonString(enrichedContract), AperakMessage.class);
            aperakMessage.setBookingState(enrichedContract.getBookingStateValue());
            if (errors != null && errors.size() > 0) {
                List<Error> listOfErrors = new ArrayList<>();
                errors.forEach((key, values) -> values.forEach(value -> listOfErrors.add(new Error(key, value.getMessage()))));
                aperakMessage.setErrors(listOfErrors);
            }

            metaData.getProjections().put(MetaData.Projection.APERAK_ACTION, "true");
            log.info("Sending Aperak for workflowId {} for subscription {}",Booking.getWorkflowId(metaData),subscription.getHashKey());
            watermillService.populateExternalIdentifiersForAperak(subscription.getWatermillAperakActions(),metaData);
            return sendAperakMessageToTransformer(event, subscription, metaData, tokenAccumalator, aperakMessage);
        }
        return Collections.emptyList();
    }

    private List<Action> sendAperakMessageToTransformer(Event event, Subscription subscription, MetaData metaData, Map<String, String> tokenAccumalator, AperakMessage aperakMessage) {
        String ediId = getProjectionFromMetaData(metaData, MetaData.Projection.EDIID);
        String mftId = getProjectionFromMetaData(metaData, MetaData.Projection.MFT_ID);

        log.info("APERAK ==> IB file ediId for workflowId {} for subscription {} is {} ",Booking.getWorkflowId(metaData), subscription.getHashKey(),ediId);
        log.info("APERAK ==> IB file ftpID for workflowId {} for subscription {} is {} ",Booking.getWorkflowId(metaData), subscription.getHashKey(),mftId);

        List<Action> aperakActions = subscription.getAperakActions();
        aperakActions.addAll(subscription.getWatermillAperakActions());

        for (Action action : aperakActions) {
            if (action.getActionType()==ActionType.APERAK_WATERMILL
                    || isAperakForB2BOnly(action.getRefId(), ediId, mftId)) {
                // send to transformer
                transformerService.sendToTransformer(aperakMessage, Collections.singletonList(action),
                        metaData, event, tokenAccumalator, aperakMessage.getBookingState(), false, subscription.getHashKey());

            }
        }
        return aperakActions;
    }

    /**
     * Given an INTTRA ref and sequence number, find a booking and validate that both it and  the specified detail
     * exist, passing them into the supplied function for further processing.
     */
    private List<Action> withBooking(String inttraReferenceNumber, String sequenceNumber, BiFunction<Booking, BookingDetail, List<Action>> f) {
        List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);
        if (details != null && !details.isEmpty()) {
            BookingDetail bookingDetail = details.stream()
                    .filter(x -> x.getSequenceNumber().equals(sequenceNumber))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(String.format("No detail with sequence number %s on booking %s", sequenceNumber, inttraReferenceNumber)));
            Booking booking = new Booking(details);
            return f.apply(booking, bookingDetail);
        } else {
            throw new IllegalArgumentException(String.format("No booking %s", inttraReferenceNumber));
        }
    }

    private List<TranslatedDiff> generateDiff(Contract inputContract, Booking booking) {
        List<TranslatedDiff> diff = new ArrayList<>();
        if (inputContract.getBookingStateValue().equals(BookingState.AMEND)) {
            try {
                diff = diffGenerator.generateDiff(booking);
            } catch (Exception ex) {
                log.error("Error in Diff :" + ExceptionUtils.getStackTrace(ex));
            }
        }
        return diff;
    }

    private void processWebHooks(Contract inputContract, List<Action> webHookActions) {
        for (Action action : webHookActions) {
            try {
                if (Strings.isNullOrEmpty(action.getRefId())) {
                    log.error("URL not provided in Web Hook Subscription");
                }
                else {
                    webHookService.postToWebHookUrl(action, inputContract);
                }
            } catch (Exception ex) {
                log.error("Error in WebHook :" + ExceptionUtils.getStackTrace(ex));
            }
        }
    }

    String getProjectionFromMetaData(MetaData metaData, String key) {
        if (metaData.getProjections().containsKey(key)) {
            return metaData.getProjections().get(key);
        }
        return null;
    }

    private boolean isAperakForB2BOnly(String aperakRefId, String ediId, String mftId) {
        IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(aperakRefId);
        if (integrationProfileFormat != null) {
            IntegrationProfile integrationProfileById = integrationProfileService.getIntegrationProfileById(String.valueOf(integrationProfileFormat.getIntegrationProfileId()));
            List<IntegrationProfileAttribute> attributes = integrationProfileById.getIntegrationProfileAttributes();
            Optional<IntegrationProfileAttribute> ediIdAttribute = attributes.stream().filter(a -> a.getCode().equalsIgnoreCase(MetaData.Projection.EDIID)).findFirst();
            Optional<IntegrationProfileAttribute> mftIddAttribute = attributes.stream().filter(a -> a.getCode().equalsIgnoreCase(MetaData.Projection.MFT_ID)).findFirst();
            if (ediIdAttribute.isPresent() && mftIddAttribute.isPresent()) {
                String subscriptionEdiId = ediIdAttribute.get().getValue();
                String subscriptionMftId = mftIddAttribute.get().getValue();

                log.info("APERAK ==> subscription EDI id: " + subscriptionEdiId);
                log.info("APERAK ==> subscription FTP id: " + subscriptionMftId);

                return subscriptionMftId.equalsIgnoreCase(mftId)
                        && (ediId == null || subscriptionEdiId.equalsIgnoreCase(ediId));
            }
        }
        return false;
    }

    private boolean hasAccess(Integer actorInttraCompanyId, Booking booking) {
        String actorCompanyId = String.valueOf(actorInttraCompanyId);
        Set<String> companiesWithAccess = booking.calcAllCompanyIdsWithAccess();

        if (companiesWithAccess.contains(actorCompanyId)) {
            return true;
        } else {
            Set<String> childrenCompanies = getChildren(actorCompanyId);
            companiesWithAccess.retainAll(childrenCompanies);
            return !companiesWithAccess.isEmpty();
        }
    }

    private Set<String> getChildren(String inttraCompanyId) {
        Optional<List<ParticipantHierarchy>> participantHierarchies = networkParticipantService.getAllChildren(inttraCompanyId);

        return participantHierarchies.map(hierarchies -> hierarchies.stream()
                        .filter(Objects::nonNull)
                        .map(ParticipantHierarchy::getChildInttraCompanyId)
                        .map(String::valueOf)
                        .collect(Collectors.toSet()))
                .orElse(new HashSet<>());

    }

    private String removeDiacriticAccentsAndSuperscripts(String inputString) {
        String s = stripAccents(inputString);
        return org.apache.commons.codec.binary.StringUtils.newStringUtf8(org.apache.commons.codec.binary.StringUtils.getBytesUtf8(s));
    }

    private String stripAccents(String input) {
        if (input == null) {
            return null;
        } else {
            Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
            String decomposed = Normalizer.normalize(input, Normalizer.Form.NFKD);
            return pattern.matcher(decomposed).replaceAll("");
        }
    }

    private String stripNewLine(String input) {
        return input.replace("\n", " ").
                replace("\r", " ").
                replace("\r\n", " ").
                replace("\n\r", " ");
    }

    /* TODO - temporary check for Kintetsu companies. Will be removed with next release */
    private boolean isKintetsuCompanyAndRemoveNestedFlagTrue(Integer company) {
        // return true only if the company passed in argument is in the list and the email config is true
        // else return false
        List<String> kintetsuCompanies = Arrays.asList(
                "824042",
                "804709",
                "805438",
                "825460",
                "807306",
                "808066",
                "838506",
                "828593",
                "839644",
                "817262",
                "817327",
                "841068",
                "842525",
                "820858",
                "844591",
                "823174",
                "857115",
                "861525",
                "850019",
                "862535",
                "851031",
                "852614",
                "864537",
                "872362",
                "853921",
                "854518",
                "866918",
                "873401",
                "856272",
                "873754",
                "856770",
                "874657",
                "875225",
                "875676",
                "877028",
                "877432",
                "891007",
                "893135",
                "885586",
                "886704",
                "887616",
                "887728",
                "911618",
                "889262",
                "912814",
                "901774",
                "901789",
                "930065",
                "930066",
                "930067",
                "913804",
                "931630",
                "947018",
                "953161",
                "919123",
                "954642",
                "920558",
                "921119",
                "924220",
                "925590",
                "969125",
                "972883",
                "976473",
                "983988",
                "986471",
                "987023",
                "988197",
                "991308",
                "991366",
                "991413",
                "991426",
                "991456",
                "991458",
                "991459",
                "991464",
                "991530",
                "992220",
                "806895", // CVT companies
                "808439",
                "808397",
                "808440",
                "808441",
                "808443",
                "808444",
                "808445",
                "808446",
                "802442", // not a Kintetsu company, for Testing purpose only
                "804545" // QA CVT company
        );
        if (company != null && bookingConfig.getMailConfig() != null && bookingConfig.getMailConfig().getRemoveNestedEmailTag() != null) {
            return kintetsuCompanies.contains(company.toString()) && bookingConfig.getMailConfig().getRemoveNestedEmailTag();
        } else {
            return false;
        }
    }

    Map<String, List<Action>> fetchWatermillIdentifiers(MetaData metaData, Booking booking, BookingDetail bookingDetail) {

        //all parties involved in the booking - multiversion
        Set<Integer> transactionCompanyIds = getOutboundParties(booking);
        Map<String, List<Action>> watermillActionMap = new LinkedHashMap<>();
        if (transactionCompanyIds != null) {
            for (Integer inttraCompanyId : transactionCompanyIds) {
                List<Subscription> subscriptionList = subscriptionService.getSubscriptions(inttraCompanyId);
                List<Subscription> applicableSubscriptions = getApplicableSubscriptions(subscriptionList, booking,
                        metaData, bookingDetail);

                for (Subscription subscription : applicableSubscriptions) {
                    List<Action> watermillActions = subscription.getWatermillActions();
                    watermillActionMap.put(subscription.getHashKey(), watermillActions);
                }

            }
        }
        return watermillActionMap;
    }
    /**WM REPROCESSING LOGIC STARTS**/

    public List<Action> reprocessWatermillOutbound(WatermillReprocessOutboundRequest request) {
        if(StringUtils.isNotBlank(request.getInttraReferenceNumber())) {
            MetaData metaData;
            if(StringUtils.isNotBlank(request.getWorkflowId())) {
                 metaData = eventLogger.buildInitialMetaData(
                        StringUtils.isBlank(request.getRootWorkflowId()) ? request.getWorkflowId() : request.getRootWorkflowId(),
                        StringUtils.isBlank(request.getParentWorkflowId()) ? request.getWorkflowId() : request.getParentWorkflowId(),
                         request.getWorkflowId());
            }else {
                 metaData = eventLogger.logStartRootWorkflowEvent(true);
            }
            if(StringUtils.isBlank(request.getWorkflowId())) {
                request.setWorkflowId(metaData.getWorkflowId());
            }
            metaData.getProjections().put(MetaData.Projection.WATERMILL_REPROCESS, "true");
            List<Subscription> subscriptionList = subscriptionService.getSubscriptions(watermillConfig.getWatermillInttraCompanyId());
            return withBooking(request.getInttraReferenceNumber(), request.getSequenceNumber(), (booking, bookingDetail) ->
            {
                if (subscriptionList != null) {
                    List<Action> executedActions = new ArrayList<>();
                    for (Subscription subscription : subscriptionList) {
                        executedActions = reprocessWatermill(request.getInttraReferenceNumber(), request.getSequenceNumber(), metaData, booking, bookingDetail, subscription);
                    }
                    return executedActions;
                } else {
                    return Collections.emptyList();
                }
            });
        }
        return Collections.emptyList();
    }

    private List<Action> reprocessWatermill(String inttraReferenceNumber, String sequenceNumber, MetaData metaData, Booking booking, BookingDetail bookingDetail, Subscription subscription) {
       log.info("Reprocessing watermill OB for inttraRefernce {} , sequenceNumber {}, workflowId {} ", inttraReferenceNumber, sequenceNumber, Booking.getWorkflowId(metaData));
       watermillService.populateWatermillIdentifiers(metaData, fetchWatermillIdentifiers(metaData, booking, bookingDetail));
       return processWatermillSubscription(booking, metaData, bookingDetail, subscription.getHashKey(), null);
    }

    List<Action> processWatermillSubscription(Booking booking, MetaData metaData, BookingDetail bookingDetail,
                                              String subscriptionHashKey, List<ValidationError> errors) {
        Subscription subscription = subscriptionService.findByHashKey(subscriptionHashKey);
        if (subscription != null) {

            Event event = eventLogger.logStartRunEvent(metaData, COMPONENT_SUFFIX_OUTBOUND_WATERMILL);
            List<Action> actions = processSubscriptions(CollectionSupport.list(subscription), booking, metaData, bookingDetail, bookingDetail.getPayload(),
                    booking.getChannel(), bookingDetail.getEnrichedAttributes(), true, errors,null, true);
            eventLogger.logCloseRunEvent(event, metaData, true, calcTokens(booking, bookingDetail.getSequenceNumber()));
            return actions;
        } else {
            throw new IllegalArgumentException(String.format("No subscription %s", subscriptionHashKey));
        }
    }



    @Override
    public String batchReprocessWatermillOutbound(List<WatermillReprocessOutboundRequest> input) {
        List<WatermillReprocessOutboundRequest> processedTransactions = new LinkedList<>();
        if(input.size() <= watermillConfig.getReprocessBatchSize()) {
            for (WatermillReprocessOutboundRequest request : input) {
                List<Action> actions = reprocessWatermillOutbound(request);
                if(actions != null && actions.size()>0) {
                    processedTransactions.add(request);
                }
            }
        }else{
            return "Only "+watermillConfig.getReprocessBatchSize() +
                    " or less transaction outbounds can be processed at a time.";
        }
        if(processedTransactions.size()>0) {
            String fileName = watermillConfig.getReprocessOutputFileName() + "_" + Instant.now().toEpochMilli();
            watermillService.sendToS3(watermillConfig.getReprocessS3OutputLocation(), fileName
                    , Json.toJsonStringPretty(processedTransactions));
            return s3SignatureService.getPresignedUrl(watermillConfig.getReprocessS3OutputLocation(), fileName);
        }else{
            return "Could not reprocess transactions.";
        }
    }
          /**WM REPROCESSING LOGIC ENDS**/
}