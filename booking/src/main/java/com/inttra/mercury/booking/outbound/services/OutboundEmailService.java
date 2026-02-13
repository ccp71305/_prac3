package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.service.EmailResultCollector;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class OutboundEmailService {

    private final BlacklistEmailService blacklistEmailService;
    private final EventLogger eventLogger;
    private EnrichmentService enrichmentService;
    private PartyNameAddressFormatter partyNameAddressFormatter;
    private OutboundEmailSender outboundEmailSender;

    @Inject
    public OutboundEmailService(
            BlacklistEmailService blacklistEmailService,
            EventLogger eventLogger,
            EnrichmentService enrichmentService,
            PartyNameAddressFormatter partyNameAddressFormatter,
            OutboundEmailSender outboundEmailSender) {
        this.blacklistEmailService = blacklistEmailService;
        this.eventLogger = eventLogger;
        this.enrichmentService = enrichmentService;
        this.partyNameAddressFormatter = partyNameAddressFormatter;
        this.outboundEmailSender = outboundEmailSender;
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
            log.info("VP/Booker push notification email addresses processed for workflow Id {} are: {}",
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
        log.info("All email addresses before blacklist validation for workflow Id {} are: {}",
                Booking.getWorkflowId(metaData), allRecipients);
        filteredRecipients = blacklistEmailService.validate(allRecipients.stream().distinct().collect(Collectors.toList()));
        log.info("Filtered email addresses before blacklist validation for workflow Id {} are: {}",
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
        EmailContext emailContextForBooker = EmailContext.builder().channel(emailContext.getChannel())
                .originalInttraReferenceNumber(detail.getOriginalInttraReferenceNumber())
                .bookingVersionNumber(booking.getDetails().size())
                .errors(emailContext.getErrors()).sendLegalTerms(true).build();
        if (!bookerPushNotificationEmails.isEmpty()) {
            bookerSendResults = outboundEmailSender.sendPushNotificationEmail(
                    inputContract, (BookingRequestContract) latestCustomerContract,
                    latestCarrierContract, bookerPushNotificationEmails, emailContextForBooker);

            // Remove booker emails from filteredRecipients to avoid duplicates
            filteredRecipients.removeAll(bookerPushNotificationEmails);
            log.info("Removed booker emails from non-booker recipients. Final non-booker recipients for workflow Id {} are: {}",
                    Booking.getWorkflowId(metaData), filteredRecipients);
        }

        // Send regular push notification emails
        EmailContext emailContextForNonBooker = EmailContext.builder()
                .channel(emailContext.getChannel())
                .originalInttraReferenceNumber(detail.getOriginalInttraReferenceNumber())
                .bookingVersionNumber(booking.getDetails().size())
                .errors(emailContext.getErrors())
                .sendLegalTerms(false).build();
        EmailResultCollector<EmailSendResult> sendResults = outboundEmailSender.sendPushNotificationEmail(
                inputContract, (BookingRequestContract) latestCustomerContract,
                latestCarrierContract, filteredRecipients, emailContextForNonBooker);

        log.info("Push / notify me emails sent to addresses {} workflow Id {} ",
                filteredRecipients, Booking.getWorkflowId(metaData));


        final String tokenNotifyEmails = StringUtils.join(notifyMeEmailAddresses, ",");
        notificationTokens.put(EventGenerator.TOKEN_NOTIFYME_EMAILS, tokenNotifyEmails);
        log.debug(String.format("NotifyMe emails: %s", tokenNotifyEmails));

        final String tokenPushNotifEmails = StringUtils.join(pushNotificationEmailAddresses.addAll(bookerPushNotificationEmails), ";");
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
    
}
