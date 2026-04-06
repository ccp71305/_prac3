package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.outbound.diffGenerator.DiffGenerator;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class OutboundEmailService {

    private static boolean REMOVE_NESTED_EMAIL_TAG = false;
    
    private final BlacklistEmailService blacklistEmailService;
    private final EventLogger eventLogger;
    private EnrichmentService enrichmentService;
    private PartyNameAddressFormatter partyNameAddressFormatter;
    private OutboundEmailSender outboundEmailSender;
    private final BookingConfig bookingConfig;
    private NetworkParticipantService networkParticipantService;
    private DiffGenerator diffGenerator;

    @Inject
    public OutboundEmailService(
            BlacklistEmailService blacklistEmailService,
            EventLogger eventLogger,
            EnrichmentService enrichmentService,
            PartyNameAddressFormatter partyNameAddressFormatter,
            OutboundEmailSender outboundEmailSender,
            BookingConfig bookingConfig,
            NetworkParticipantService networkParticipantService,
            DiffGenerator diffGenerator) {
        this.blacklistEmailService = blacklistEmailService;
        this.eventLogger = eventLogger;
        this.enrichmentService = enrichmentService;
        this.partyNameAddressFormatter = partyNameAddressFormatter;
        this.outboundEmailSender = outboundEmailSender;
        this.bookingConfig = bookingConfig;
        this.networkParticipantService = networkParticipantService;
        this.diffGenerator = diffGenerator;        
    }

    public void sendPushNotificationNotifyMeEmails(Booking booking, MetaData metaData, BookingDetail detail, Contract inputContract, EnrichedAttributes enrichedAttributes, EmailContext emailContext) {
        List<String> allRecipients = new ArrayList<>();
        List<String> filteredRecipients = new ArrayList<>();
        Event notificationEvent = eventLogger.logStartRunEvent(metaData, "-notifcation");
        Map<String, String> notificationTokens = new HashMap<>();
        Contract latestCustomerContract = null;

        final boolean sendLegalTerms = emailContext.isSendLegalTerms(); // Make effectively final for lambda use

        // Collect push notification emails from enriched attributes (non-Booker, or all if vpActive is false)
        List<String> pushNotificationEmailAddresses = booking.calcAllPushNotificationsFromEnrichedAttributes()
                .stream()
                .filter(Objects::nonNull)
                .filter(nc -> !nc.isCarrierStatus())
                .filter(nc -> !sendLegalTerms || !"Booker".equals(nc.getPartyRole())) // exclude Booker if vpActive
                .map(NotificationCollector::getPushNTEmails)
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toList());

        // If carrier status, add carrier push notifications (excluding Booker if vpActive)
        if (detail.getState().isCarrierStatus()) {
            pushNotificationEmailAddresses.addAll(
                    detail.getPayload().getTransactionParties()
                            .stream()
                            /*
                             * This filter is used to conditionally exclude Booker emails when sendLegalTerms is true:
                             * When sendLegalTerms = false: All emails are collected together (Booker + non-Booker)
                             * When sendLegalTerms = true: Only non-Booker emails are collected here (Booker emails are handled separately with legal terms)
                             */
                            .filter(party -> !sendLegalTerms || !"Booker".equals(party.getPartyRole()))
                            .map(TransactionParty::getPushNotificationEmailAddresses)
                            .flatMap(Collection::stream)
                            .distinct()
                            .collect(Collectors.toList()));
        }

        // Filter blacklisted emails and add to recipients
       // pushNotificationEmailAddresses = blacklistEmailService.validate(pushNotificationEmailAddresses);
        log.info("Push notification email addresses processed for workflow Id {} are: {}",
                Booking.getWorkflowId(metaData), pushNotificationEmailAddresses);
        allRecipients.addAll(pushNotificationEmailAddresses);

        // If vpActive, process booker emails separately
        List<String> bookerPushNotificationEmails = new ArrayList<>();
        if (sendLegalTerms) {
            bookerPushNotificationEmails = booking.calcAllPushNotificationsFromEnrichedAttributes()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(nc -> !nc.isCarrierStatus())
                    .filter(nc -> "Booker".equals(nc.getPartyRole()))
                    .map(NotificationCollector::getPushNTEmails)
                    .flatMap(Collection::stream)
                    .distinct()
                    .collect(Collectors.toList());

            // If carrier status, add carrier booker push notifications
            if (detail.getState().isCarrierStatus()) {
                bookerPushNotificationEmails.addAll(
                        detail.getPayload().getTransactionParties()
                                .stream()
                                .filter(party -> "Booker".equals(party.getPartyRole()))
                                .map(TransactionParty::getPushNotificationEmailAddresses)
                                .flatMap(Collection::stream)
                                .distinct()
                                .collect(Collectors.toList()));
            }

            // Filter blacklisted emails for booker
            bookerPushNotificationEmails = blacklistEmailService.validate(bookerPushNotificationEmails);
            log.info("VP/Booker push notification email addresses after blacklist validation for workflow Id {} are: {}",
                    Booking.getWorkflowId(metaData), bookerPushNotificationEmails);
        }
      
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
       // notifyMeEmailAddresses = blacklistEmailService.validate(notifyMeEmailAddresses);
        // Add to filtered list.
        allRecipients.addAll(notifyMeEmailAddresses);
        log.info("All non vp email addresses before blacklist validation for workflow Id {} are: {}",
                Booking.getWorkflowId(metaData), allRecipients);
        filteredRecipients = blacklistEmailService.validate(allRecipients.stream().distinct().collect(Collectors.toList()));
        log.info("Filtered non vp email addresses after blacklist validation for workflow Id {} are: {}",
                Booking.getWorkflowId(metaData), filteredRecipients);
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

        ConfirmPendingMessage latestCarrierContract = booking.getLatestCarrierContract();

        // Send booker emails separately if vpActive
        EmailResultCollector<EmailSendResult> bookerSendResults = null;
        if (bookerPushNotificationEmails!= null && !bookerPushNotificationEmails.isEmpty()) {
            EmailContext emailContextForBooker = EmailContext.builder().channel(emailContext.getChannel())
                    .originalInttraReferenceNumber(detail.getOriginalInttraReferenceNumber())
                    .bookingVersionNumber(booking.getDetails().size())
                    .errors(emailContext.getErrors()).sendLegalTerms(true).build();
            bookerSendResults = outboundEmailSender.sendPushNotificationEmail(
                    inputContract, (BookingRequestContract) latestCustomerContract,
                    latestCarrierContract, bookerPushNotificationEmails, emailContextForBooker);

            log.info("Push / notify me emails sent to VP active email addresses {} workflow Id {} ",
                    bookerPushNotificationEmails, Booking.getWorkflowId(metaData));
            
            // Remove booker emails from filteredRecipients to avoid duplicates
            filteredRecipients.removeAll(bookerPushNotificationEmails);
            log.info("Removed booker emails from non-booker recipients. Final non-booker recipients for workflow Id {} are: {}",
                    Booking.getWorkflowId(metaData), filteredRecipients);
        }

        EmailResultCollector<EmailSendResult> sendResults = null;
        if(filteredRecipients != null && !filteredRecipients.isEmpty()) {
            // Send regular push notification emails
            EmailContext emailContextForNonBooker = EmailContext.builder()
                    .channel(emailContext.getChannel())
                    .originalInttraReferenceNumber(detail.getOriginalInttraReferenceNumber())
                    .bookingVersionNumber(booking.getDetails().size())
                    .errors(emailContext.getErrors())
                    .sendLegalTerms(false).build();
            sendResults = outboundEmailSender.sendPushNotificationEmail(
                    inputContract, (BookingRequestContract) latestCustomerContract,
                    latestCarrierContract, filteredRecipients, emailContextForNonBooker);

            log.info("Push / notify me emails sent to addresses {} workflow Id {} ",
                    filteredRecipients, Booking.getWorkflowId(metaData));
        }


        final String tokenNotifyEmails = StringUtils.join(notifyMeEmailAddresses, ",");
        notificationTokens.put(EventGenerator.TOKEN_NOTIFYME_EMAILS, tokenNotifyEmails);
        log.debug(String.format("NotifyMe emails: %s", tokenNotifyEmails));

        // Combine all push notification emails for token
        List<String> allPushNotificationEmails = new ArrayList<>(pushNotificationEmailAddresses);
        allPushNotificationEmails.addAll(bookerPushNotificationEmails);
        final String tokenPushNotifEmails = StringUtils.join(allPushNotificationEmails, ",");
        notificationTokens.put(EventGenerator.TOKEN_PUSHNOTIFICATION_EMAILS, tokenPushNotifEmails);
        log.debug(String.format("PushNotificationEmails: %s", tokenPushNotifEmails));

        // Combine email send failures from both regular and booker email sends
        List<String> allFailedEmails = new ArrayList<>();
        if (sendResults != null && sendResults.getFailCount() > 0) {
            allFailedEmails.addAll(sendResults.getFailedEmailListAsString());
        }
        if (bookerSendResults != null && bookerSendResults.getFailCount() > 0) {
            allFailedEmails.addAll(bookerSendResults.getFailedEmailListAsString());
        }
        if (!allFailedEmails.isEmpty()) {
            final String tokenEmailSendFails = StringUtils.join(allFailedEmails, ",");
            notificationTokens.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
            log.debug(String.format("EmailSendFailures: %s", tokenEmailSendFails));
        }
        eventLogger.logCloseRunEvent(notificationEvent, metaData, true, notificationTokens);
    }

    public List<Action> processEmail(Booking booking, MetaData metaData, BookingDetail detail, Contract copyOfContract,
                              Map<String, String> subscriptionTokens, EmailContext emailContext) { // TODO remove the CompanyId argument. Temp code to check for Kintetsu companies

        BookingRequestContract latestCustomerContract = booking.getLatestCustomerContract();
        ConfirmPendingMessage latestCarrierContract = booking.getLatestCarrierContract();
        // send to email.
        Set<String> recipients = emailContext.getEmailActions()
                .stream()
                .map(Action::getRefId)
                .collect(Collectors.toSet());

        // filterout blacklisted email
        List<String> filteredRecipients = blacklistEmailService.validate(recipients);
        EmailResultCollector<EmailSendResult> emailSendResults = null;

        // TODO temporary check here
        // Check if the Company id passed from the Subscription is a Kintetsu Company and if the
        // flag to remove nested email tag in Config is true
        REMOVE_NESTED_EMAIL_TAG = isKintetsuCompanyAndRemoveNestedFlagTrue(emailContext.getSubscriptionCompanyId());
        if (!filteredRecipients.isEmpty()) {
            emailContext.setChannel(booking.getChannel());
            emailContext.setOriginalInttraReferenceNumber(detail.getOriginalInttraReferenceNumber());
            emailContext.setBookingVersionNumber(booking.getDetails().size());
            emailContext.setRemoveNestedEmailFlag(REMOVE_NESTED_EMAIL_TAG);
            emailSendResults = outboundEmailSender.sendSuccessEmail(copyOfContract, latestCustomerContract, latestCarrierContract,
                    filteredRecipients, emailContext);
        }

        log.info("Emails via subscription processed for workflowId {} for inttra company {} : {}",Booking.getWorkflowId(metaData),emailContext.getSubscriptionCompanyId(),filteredRecipients);
        final String tokenSubscriptionEmails = StringUtils.join(filteredRecipients, ",");
        subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION_EMAILS, tokenSubscriptionEmails);
        log.debug(String.format("subscriptionEmails: %s", tokenSubscriptionEmails));

        if (emailSendResults != null && emailSendResults.getFailCount() > 0) {
            final String tokenEmailSendFails = StringUtils.join(emailSendResults.getFailedEmailListAsString(), ",");
            log.error("Email send failed for workflow Id {} for inttra company {} for emails {}"
                    , Booking.getWorkflowId(metaData),emailContext.getSubscriptionCompanyId(),tokenEmailSendFails);
            subscriptionTokens.put(EventGenerator.TOKEN_EMAIL_SEND_FAILURES, tokenEmailSendFails);
            log.debug(String.format("EmailSendFailures %s", tokenEmailSendFails));
        }
        return emailContext.getEmailActions().stream().filter(x -> filteredRecipients.contains(x.getRefId())).collect(Collectors.toList());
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

    public List<Action> processEmail(Booking booking, MetaData metaData, BookingDetail bookingDetail, Integer ownerCompanyId, String email,boolean sendLegalTerms) {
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

            EmailContext emailContext = EmailContext.builder().emailActions(emailActions)
                    .diff(generateDiff(bookingDetail.getPayload(), booking))
                    .includeHTMLAttachment(false).errors(null).subscriptionCompanyId(null).sendLegalTerms(sendLegalTerms).build();
            List<Action> actionsPerformed = processEmail(booking, metaData, bookingDetail, copyOfContract, tokens, emailContext);
            eventLogger.logCloseRunEvent(event, metaData, true, tokens);

            return actionsPerformed;
        } else {
            throw new IllegalArgumentException(String.format("No network participant for company %s", ownerCompanyId));
        }
    }

    public Integer getNetworkParticipant(Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString());
        if (!networkParticipant.isPresent())
            throw new RuntimeException("Network participant not found for InttraCompanyId:" + inttraCompanyId);

        return networkParticipant.get().getId();
    }

    public List<TranslatedDiff> generateDiff(Contract inputContract, Booking booking) {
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
}
