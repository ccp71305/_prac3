package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.email.EmailSender;
import com.inttra.mercury.visibility.inbound.reporting.ContainerEventInboundErrorReportService;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SupportServiceTest {
    @Mocked
    private NetworkParticipantService networkParticipantService;

    @Mocked
    private SubscriptionService subscriptionService;

    @Mocked
    private EmailSender emailSender;

    @Mocked
    private ContainerEventInboundErrorReportService reportService;

    @Mocked
    private BlacklistEmailService blacklistEmailService;

    private SupportService supportService;

    @Before
    public void setup() {
        supportService = new SupportService(
                networkParticipantService,
                subscriptionService,
                emailSender,
                reportService,
                blacklistEmailService);
    }

    @Test(expected = WebApplicationException.class)
    public void sendByScacNullScac() {
        supportService.sendInboundErrorReportByScacCode(null, null, null);
    }

    @Test(expected = WebApplicationException.class)
    public void sendByScacNoEmail() {
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(null, Integer.parseInt(inttraCompanyId));
        new Expectations() {{
            networkParticipantService.getByScacCode(upperScac);
            result = Optional.of(networkParticipant);

            subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId);
            result = List.of(subscription);

            blacklistEmailService.validate((List<String>)any);
            result = Collections.emptySet();
        }};
        supportService.sendInboundErrorReportByScacCode(scac, null, null);
    }

    @Test
    public void sendByScacNoErrors() throws IOException {
        String ediId = "edi";
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        Set<String> emails = Set.of("em1", "em2");
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(null, Integer.parseInt(inttraCompanyId));
        new Expectations() {{
            networkParticipantService.getByScacCode(upperScac);
            result = Optional.of(networkParticipant);

            subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId);
            result = List.of(subscription);

            blacklistEmailService.validate((List<String>)any);
            result = emails;

            reportService.getInboundErrorsByScac(anyString, (LocalDateTime)any, (LocalDateTime)any)   ;
            result = Collections.emptyList();

        }};
        Map<String, String> result = supportService.sendInboundErrorReportByScacCode(scac, null, null);
        assertEquals(2, result.size());
        assertEquals("No errors to report - did not send email", result.getOrDefault(ProcessingConstants.EMAIL_STATUS, ""));
    }

    @Test
    public void sendByScac() throws IOException {
        String ediId = "edi";
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        Set<String> emails = Set.of("em1", "em2");
        List<String> errors = List.of("header", "error 1");
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(null, Integer.parseInt(inttraCompanyId));
        new Expectations() {{
            networkParticipantService.getByScacCode(upperScac);
            result = Optional.of(networkParticipant);

            subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId);
            result = List.of(subscription);

            blacklistEmailService.validate((List<String>)any);
            result = emails;

            reportService.getInboundErrorsByScac(anyString, (LocalDateTime)any, (LocalDateTime)any)  ;
            result = errors;

            emailSender.sendReport(anyString, anyString, anyString, errors);
            result = true;

        }};
        Map<String, String> result = supportService.sendInboundErrorReportByScacCode(scac, null, null);
        assertEquals(3, result.size());
        assertEquals("Successfully sent email", result.getOrDefault(ProcessingConstants.EMAIL_STATUS, ""));
        assertTrue(result.containsKey(ProcessingConstants.EMAIL_DATE));

    }

    @Test
    public void sendByInttraCompanyId() throws IOException {
        String ediId = "edi";
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        Set<String> emails = Set.of("em1", "em2");
        List<String> errors = List.of("header", "error 1");
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(null, Integer.parseInt(inttraCompanyId));
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            result = Optional.of(networkParticipant);

            subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId);
            result = List.of(subscription);

            blacklistEmailService.validate((List<String>)any);
            result = emails;

            reportService.getInboundErrorsByScac(anyString, (LocalDateTime)any, (LocalDateTime)any)  ;
            result = errors;

            emailSender.sendReport(anyString, anyString, anyString, errors);
            result = true;

        }};
        Map<String, String> result = supportService.sendInboundErrorReportByInttraCompanyId(inttraCompanyId, null, null);
        assertEquals(3, result.size());
        assertEquals("Successfully sent email", result.getOrDefault(ProcessingConstants.EMAIL_STATUS, ""));
        assertTrue(result.containsKey(ProcessingConstants.EMAIL_DATE));

    }

    @Test
    public void sendByEdiId() throws IOException {
        String ediId = "edi";
        String upperEdiId = ediId.toUpperCase();
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        Set<String> emails = Set.of("em1", "em2");
        List<String> errors = List.of("header", "error 1");
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(upperEdiId, null);
        new Expectations() {{
            subscriptionService.getSubscriptionsByEdiId(upperEdiId);
            result = List.of(subscription);

            blacklistEmailService.validate((List<String>)any);
            result = emails;

            reportService.getInboundErrorsByScac(anyString, (LocalDateTime)any, (LocalDateTime)any)  ;
            result = errors;

            emailSender.sendReport(anyString, anyString, anyString, errors);
            result = true;

        }};
        Map<String, String> result = supportService.sendInboundErrorReportByEdiId(ediId, null, null);
        assertEquals(3, result.size());
        assertEquals("Successfully sent email", result.getOrDefault(ProcessingConstants.EMAIL_STATUS, ""));
        assertTrue(result.containsKey(ProcessingConstants.EMAIL_DATE));
    }

    private NetworkParticipant createNetworkParticipant(String scac, String companyId) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(companyId);
        networkParticipant.setScacCode(scac);
        return networkParticipant;
    }

    private Subscription createSubscription(String ediId, Integer companyId) {
        Subscription subscription = new Subscription();
        subscription.setInttraCompanyId(companyId);
        subscription.setEdiId(ediId);
        subscription.setContextCode(ProcessingConstants.REPORT_CONTEXT);
        List<Action> actions = List.of(
                new Action(ActionType.ERROR_EMAIL, "email1"),
                new Action(ActionType.ERROR_EMAIL, "email2")
        );
        subscription.setActions(actions);
        return subscription;
    }
}