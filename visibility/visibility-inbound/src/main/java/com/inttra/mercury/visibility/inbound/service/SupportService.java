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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class SupportService {
    private static final String REPORT_CONTEXT = "errorReport";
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

    public Map<String, String> sendInboundErrorReportForScac(String scacCode) {
        if (Strings.isNullOrEmpty(scacCode)) {
            throw new WebApplicationException("Missing Scac Code", HttpStatus.SC_BAD_REQUEST);
        }
        try {
            String inttraCompanyId = getNetworkParticipantFromScac(scacCode);
            Subscription subscription = getReportSubscription(subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId));
            List<String> report = reportService.getInboundErrorsByScac(scacCode, null, null);
            for (Action action: subscription.getErrorEmailActions()) {
                emailSender.sendReport(action.getRefId(), "INTTRA - Container Event Daily Inbound Error Report", report);
            }
        } catch (Exception e) {
            throw new WebApplicationException(String.format("Did not send email for %s", scacCode), HttpStatus.SC_INTERNAL_SERVER_ERROR);
        }
        return Map.of(
                "scacCode", scacCode
                ,"emailDeliveryDatetime", LocalDateTime.now(Clock.systemUTC()).toString()
        );
    }

    public Map<String, String> sendInboundErrorReportForEdiId(String ediId) {
        if (Strings.isNullOrEmpty(ediId)) {
            throw new WebApplicationException("Missing EDI ID", HttpStatus.SC_BAD_REQUEST);
        }
        try {
            Subscription subscription = getReportSubscription(subscriptionService.getSubscriptionsByEdiId(ediId));
            List<String> report = reportService.getInboundErrorsByEdiId(ediId, null, null);
            for (Action action: subscription.getErrorEmailActions()) {
                emailSender.sendReport(action.getRefId(), "INTTRA - Container Event Daily Inbound Error Report", report);
            }
        } catch (Exception e) {
            throw new WebApplicationException(String.format("Did not send email for %s", ediId), HttpStatus.SC_INTERNAL_SERVER_ERROR);
        }
        return Map.of(
                "ediId", ediId
                ,"emailDeliveryDatetime", LocalDateTime.now(Clock.systemUTC()).toString()
        );
    }

    private String getNetworkParticipantFromScac(String scacCode) {
        Optional<NetworkParticipant> optionalNetworkParticipant = networkParticipantService.getByScacCode(scacCode);
        if (optionalNetworkParticipant.isEmpty()) {
            throw new WebApplicationException("Invalid Scac Code", HttpStatus.SC_BAD_REQUEST);
        }
        return optionalNetworkParticipant.get().getInttraCompanyId();
    }

    private Subscription getReportSubscription(List<Subscription> subscriptions) {
        return subscriptions
                .stream()
                .filter(subscription -> REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode())
                        && subscription.getErrorEmailActions().size() > 0)
                .findFirst()
                .orElseThrow(() -> new WebApplicationException("Not properly configured", HttpStatus.SC_BAD_REQUEST));
    }
}
