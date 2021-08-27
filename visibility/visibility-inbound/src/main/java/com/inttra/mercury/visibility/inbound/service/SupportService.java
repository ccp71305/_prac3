package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.inbound.reporting.ContainerEventInboundErrorReportService;
import com.inttra.mercury.visibility.inbound.reporting.EmailSender;
import joptsimple.internal.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;

import javax.ws.rs.WebApplicationException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class SupportService {
    private static final String REPORT_CONTEXT = "errorReport";
    private static final String EMAIL_STATUS = "emailStatus";
    private static final String EMAIL_DATE = "emailDate";
    private final NetworkParticipantService networkParticipantService;
    private final SubscriptionService subscriptionService;
    private final EmailSender emailSender;
    private final ContainerEventInboundErrorReportService reportService;

    @Inject
    public SupportService(NetworkParticipantService networkParticipantService,
                          SubscriptionService subscriptionService,
                          EmailSender emailSender,
                          ContainerEventInboundErrorReportService reportService) {
        this.networkParticipantService = networkParticipantService;
        this.subscriptionService = subscriptionService;
        this.emailSender = emailSender;
        this.reportService = reportService;
    }

    public Map<String, String> sendInboundErrorReportByScacCode(String scacCode, LocalDate startDate, LocalDate endDate) {
        if (Strings.isNullOrEmpty(scacCode)) {
            throw new WebApplicationException(String.format("Missing value for %s", CustomerType.scacCode), HttpStatus.SC_BAD_REQUEST);
        }
        scacCode = scacCode.toUpperCase();
        NetworkParticipant networkParticipant = getNetworkParticipantFromScac(scacCode);
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByCompanyId(networkParticipant.getInttraCompanyId());
        Subscription subscription = getReportSubscription(subscriptions);
        String subject = String.format("%s Container Event Errors", scacCode);
        String body = String.format("Dear %s,\n\nPlease find attached the Container Event Errors.\n", networkParticipant.getName());
        startDate = LocalDate.of(2021, 8, 26);
        endDate = LocalDate.of(2021, 8, 27);
        return sendReport(reportService::getInboundErrorsByScac,
                CustomerType.scacCode, scacCode, startDate, endDate,
                subscription, subject, body);
    }

    public Map<String, String> sendInboundErrorReportByEdiId(String ediId, LocalDate startDate, LocalDate endDate) {
        if (Strings.isNullOrEmpty(ediId)) {
            throw new WebApplicationException(String.format("Missing value for %s", CustomerType.ediId), HttpStatus.SC_BAD_REQUEST);
        }
        ediId = ediId.toUpperCase();
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByEdiId(ediId);
        Subscription subscription = getReportSubscription(subscriptions);
        startDate = LocalDate.of(2021, 8, 26);
        endDate = LocalDate.of(2021, 8, 27);
        String subject = String.format("%s Container Event Errors", ediId);
        String body = String.format("Dear %s,\n\nPlease find attached the Container Event Errors.\n", "Customer");
        return sendReport(reportService::getInboundErrorsByEdiId,
                CustomerType.ediId, ediId, startDate, endDate,
                subscription, subject, body);
    }

    private NetworkParticipant getNetworkParticipantFromScac(String scacCode) {
        Optional<NetworkParticipant> optionalNetworkParticipant = networkParticipantService.getByScacCode(scacCode);
        if (optionalNetworkParticipant.isEmpty()) {
            throw new WebApplicationException("Invalid Scac Code", HttpStatus.SC_BAD_REQUEST);
        }
        return optionalNetworkParticipant.get();
    }

    private Subscription getReportSubscription(List<Subscription> subscriptions) {
        return subscriptions
                .stream()
                .filter(subscription -> REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode())
                        && subscription.getErrorEmailActions().size() > 0)
                .findFirst()
                .orElseThrow(() -> new WebApplicationException("No subscription found", HttpStatus.SC_BAD_REQUEST));
    }

    private Map<String, String> sendReport(CheckedTriFunction<String, LocalDate, LocalDate, List<String>> reportFunction,
                                           CustomerType customerType, String customer, LocalDate startDate, LocalDate endDate,
                                           Subscription subscription, String subject, String body) {
        Map<String, String> result = new HashMap<>();
        result.put(customerType.name(), customer);
        try {
            List<String> report = reportFunction.apply(customer, startDate, endDate);
            if (report != null && report.size() > 1) {
                for (Action action : subscription.getErrorEmailActions()) {
                    emailSender.sendReport(action.getRefId(), subject, body, report);
                }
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
