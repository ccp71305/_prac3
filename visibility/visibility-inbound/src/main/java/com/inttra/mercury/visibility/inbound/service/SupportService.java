package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.inbound.reporting.ContainerEventInboundErrorReportService;
import com.inttra.mercury.visibility.inbound.email.EmailSender;
import joptsimple.internal.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class SupportService {
    private static final DateTimeFormatter SUBJECT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MMM-dd");
    private static final String REPORT_CONTEXT = "errorReport";
    private static final String EMAIL_STATUS = "emailStatus";
    private static final String EMAIL_DATE = "emailDate";
    private final NetworkParticipantService networkParticipantService;
    private final SubscriptionService subscriptionService;
    private final EmailSender emailSender;
    private final ContainerEventInboundErrorReportService reportService;
    private final BlacklistEmailService blacklistEmailService;

    @Inject
    public SupportService(NetworkParticipantService networkParticipantService,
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
        if (Strings.isNullOrEmpty(scacCode)) {
            throw new WebApplicationException(String.format("Missing value for %s", CustomerType.scacCode), Response.Status.BAD_REQUEST);
        }
        scacCode = scacCode.toUpperCase();
        NetworkParticipant networkParticipant = getNetworkParticipantFromScac(scacCode);
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByCompanyId(networkParticipant.getInttraCompanyId());
        Set<String> recipients = getRecipients(subscriptions);
        String subject = String.format("%s Container Event Errors", scacCode);
        String body = String.format("Dear %s,\n\nPlease find attached the Container Event Errors.\n", networkParticipant.getName());
        return sendReport(reportService::getInboundErrorsByScac,
                CustomerType.scacCode, scacCode, startDate, endDate,
                recipients, subject, body);
    }

    public Map<String, String> sendInboundErrorReportByEdiId(String ediId, LocalDate startDate, LocalDate endDate) {
        if (Strings.isNullOrEmpty(ediId)) {
            throw new WebApplicationException(String.format("Missing value for %s", CustomerType.ediId), Response.Status.BAD_REQUEST);
        }
        ediId = ediId.toUpperCase();
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByEdiId(ediId);
        Set<String> recipients = getRecipients(subscriptions);
        String subject = String.format("%s Container Event Errors", ediId);
        String body = String.format("Dear %s,\n\nPlease find attached the Container Event Errors.\n", "Customer");
        return sendReport(reportService::getInboundErrorsByEdiId,
                CustomerType.ediId, ediId, startDate, endDate,
                recipients, subject, body);
    }

    private NetworkParticipant getNetworkParticipantFromScac(String scacCode) {
        Optional<NetworkParticipant> optionalNetworkParticipant = networkParticipantService.getByScacCode(scacCode);
        if (optionalNetworkParticipant.isEmpty()) {
            throw new WebApplicationException("Invalid Scac Code", Response.Status.BAD_REQUEST);
        }
        return optionalNetworkParticipant.get();
    }

    private Set<String> getRecipients(List<Subscription> subscriptions) {
        Set<String> recipients = blacklistEmailService.validate(
                subscriptions
                .stream()
                .filter(subscription -> REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode())
                        && subscription.getErrorEmailActions().size() > 0)
                .flatMap(subscription -> subscription.getErrorEmailActions().stream())
                .map(Action::getRefId)
                .collect(Collectors.toList())
        );
        if (recipients.isEmpty()) {
            throw new WebApplicationException("Could not find any valid email addresses", Response.Status.BAD_REQUEST);
        }
        return recipients;
    }

    private Map<String, String> sendReport(CheckedTriFunction<String, LocalDateTime, LocalDateTime, List<String>> reportFunction,
                                           CustomerType customerType, String customer, LocalDate startDate, LocalDate endDate,
                                           Set<String> recipients, String subject, String body) {
        Map<String, String> result = new HashMap<>();
        result.put(customerType.name(), customer);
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
            List<String> report = reportFunction.apply(customer, startDateTime, endDateTime);
            if (report != null && report.size() > 1 && recipients.size() > 0) {
                recipients.forEach(recipient -> emailSender.sendReport(recipient, emailSubject, body, report));
                result.put(EMAIL_STATUS, "Successfully sent email");
                result.put(EMAIL_DATE,  LocalDateTime.now(Clock.systemUTC()).toString());
            } else {
                result.put(EMAIL_STATUS, "No errors to report - did not send email");
            }
        } catch (Exception e) {
            log.error("Failed to send email to {}-{}", customerType, customer, e);
            result.put(EMAIL_STATUS, String.format("Failed to send email due to processing error - %s", e.getMessage()));
        }
        return result;
    }
}
