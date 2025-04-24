package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.email.EmailSender;
import com.inttra.mercury.visibility.inbound.reporting.ContainerEventInboundErrorReportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class EmailService {
    private static final DateTimeFormatter SUBJECT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MMM-dd");
    private final NetworkParticipantService networkParticipantService;
    private final SubscriptionService subscriptionService;
    private final EmailSender emailSender;
    private final ContainerEventInboundErrorReportService reportService;
    private final BlacklistEmailService blacklistEmailService;

    @Inject
    public EmailService(NetworkParticipantService networkParticipantService,
                        SubscriptionService subscriptionService,
                        EmailSender emailSender,
                        ContainerEventInboundErrorReportService reportService,
                        BlacklistEmailService blacklistEmailService) {
        this.networkParticipantService = networkParticipantService;
        this.subscriptionService = subscriptionService;
        this.emailSender = emailSender;
        this.reportService = reportService;
        this.blacklistEmailService = blacklistEmailService;
    }

    public Map<String, String> sendInboundErrorReportByScacCode(String scacCode, LocalDate startDate, LocalDate endDate) {
        scacCode = StringUtils.trimToEmpty(scacCode).toUpperCase();
        if (StringUtils.isBlank(scacCode)) {
            throw new WebApplicationException("Missing value for SCAC Code", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = getNetworkParticipantFromScac(scacCode);
        return sendInboundErrorReportByCustomer(networkParticipant, startDate, endDate);
    }

    public Map<String, String> sendInboundErrorReportByInttraCompanyId(String inttraCompanyId, LocalDate startDate, LocalDate endDate) {
        inttraCompanyId = StringUtils.trimToEmpty(inttraCompanyId).toUpperCase();
        if (StringUtils.isBlank(inttraCompanyId)) {
            throw new WebApplicationException("Missing value for INTTRA Company Id", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = getNetworkParticipantFromInttraCompanyId(inttraCompanyId);
        if (StringUtils.isBlank(networkParticipant.getScacCode())) {
            throw new WebApplicationException("Invalid INTTRA Company Id.", Response.Status.BAD_REQUEST);
        }
        return sendInboundErrorReportByCustomer(networkParticipant, startDate, endDate);
    }

    private NetworkParticipant getNetworkParticipantFromScac(String scacCode) {
        Optional<NetworkParticipant> optionalNetworkParticipant = networkParticipantService.getByScacCode(scacCode);
        if (optionalNetworkParticipant.isEmpty()) {
            throw new WebApplicationException("Invalid Scac Code", Response.Status.BAD_REQUEST);
        }
        return optionalNetworkParticipant.get();
    }

    private NetworkParticipant getNetworkParticipantFromInttraCompanyId(String inttraCompanyId) {
        Optional<NetworkParticipant> optionalNetworkParticipant = networkParticipantService.getByInttraCompanyId(inttraCompanyId);
        if (optionalNetworkParticipant.isEmpty()) {
            throw new WebApplicationException("Invalid INTTRA Company Id", Response.Status.BAD_REQUEST);
        }
        return optionalNetworkParticipant.get();
    }

    private Map<String, String> sendInboundErrorReportByCustomer(NetworkParticipant networkParticipant, LocalDate startDate, LocalDate endDate) {
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByCompanyId(networkParticipant.getInttraCompanyId());
        return sendReport(
                reportService::getInboundErrorsByScac,
                subscriptions,
                CustomerType.scacCode,
                networkParticipant.getScacCode().toUpperCase(),
                networkParticipant.getName(),
                startDate,
                endDate);
    }

    public Map<String, String> sendInboundErrorReportByEdiId(String ediId, LocalDate startDate, LocalDate endDate) {
        ediId = StringUtils.trimToEmpty(ediId).toUpperCase();
        if (StringUtils.isBlank(ediId)) {
            throw new WebApplicationException("Missing value for EDI ID", Response.Status.BAD_REQUEST);
        }
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByEdiId(ediId);
        return sendReport(
                reportService::getInboundErrorsByEdiId,
                subscriptions,
                CustomerType.ediId,
                ediId,
                "Customer",
                startDate,
                endDate);
    }

    private Map<String, String> sendReport(CheckedTriFunction<String, LocalDateTime, LocalDateTime, List<String>> reportFunction,
                                           List<Subscription> subscriptions,
                                           CustomerType customerType,
                                           String customerValue,
                                           String customerName,
                                           LocalDate startDate,
                                           LocalDate endDate) {
        Set<String> recipients = getRecipients(subscriptions);
        String subject = String.format("%s Container Event Errors", customerValue);
        String body = String.format("Dear %s,\n\nPlease find attached the Container Event Errors.\n", customerName);

        Map<String, String> result = new HashMap<>();
        result.put(customerType.name(), customerValue);
        try {
            LocalDateTime endDateTime = (endDate == null)
                    ? LocalDate.now(Clock.systemUTC()).atStartOfDay()
                    : endDate.atStartOfDay();
            LocalDateTime startDateTime = (startDate == null)
                    ? endDateTime.minusDays(1)
                    : startDate.atStartOfDay();

            String emailSubject = String.format("%s: %s to %s",
                    subject,
                    startDateTime.format(SUBJECT_DATE_FORMAT),
                    endDateTime.format(SUBJECT_DATE_FORMAT));
            List<String> report = reportFunction.apply(customerValue, startDateTime, endDateTime);
            if (report != null && report.size() > 1 && !recipients.isEmpty()) {
                recipients.forEach(recipient -> emailSender.sendReport(recipient, emailSubject, body, report));
                result.put(ProcessingConstants.EMAIL_STATUS, "Successfully sent email");
                result.put(ProcessingConstants.EMAIL_DATE,  LocalDateTime.now(Clock.systemUTC()).toString());
            } else {
                result.put(ProcessingConstants.EMAIL_STATUS, "No errors to report - did not send email");
            }
        } catch (Exception e) {
            log.error("Failed to send email to {}-{}", customerType, customerValue, e);
            result.put(ProcessingConstants.EMAIL_STATUS, String.format("Failed to send email due to processing error - %s", e.getMessage()));
        }
        return result;
    }

    private Set<String> getRecipients(List<Subscription> subscriptions) {
        Set<String> recipients = blacklistEmailService.validate(
                subscriptions
                        .stream()
                        .filter(subscription -> ProcessingConstants.REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode())
                                && !subscription.getErrorEmailActions().isEmpty())
                        .flatMap(subscription -> subscription.getErrorEmailActions().stream())
                        .map(Action::getRefId)
                        .collect(Collectors.toList())
        );
        if (recipients.isEmpty()) {
            throw new WebApplicationException("Could not find any valid email addresses", Response.Status.BAD_REQUEST);
        }
        return recipients;
    }
}
