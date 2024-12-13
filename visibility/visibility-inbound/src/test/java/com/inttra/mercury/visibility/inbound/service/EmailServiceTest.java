package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.email.EmailSender;
import com.inttra.mercury.visibility.inbound.reporting.ContainerEventInboundErrorReportService;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {
    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private EmailSender emailSender;

    @Mock
    private ContainerEventInboundErrorReportService reportService;

    @Mock
    private BlacklistEmailService blacklistEmailService;

    private EmailService emailService;

    @BeforeEach
    public void setup() {
        emailService = new EmailService(
                networkParticipantService,
                subscriptionService,
                emailSender,
                reportService,
                blacklistEmailService);
    }

    @Test
    public void sendByScacNullScac() {
        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByScacCode(null, null, null));
        doReturn(Optional.empty()).when(networkParticipantService).getByScacCode(anyString());
        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByScacCode("CA20", null, null));
    }

    @Test
    public void sendByScacNoEmail() {
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(null, Integer.parseInt(inttraCompanyId));
        when(networkParticipantService.getByScacCode(upperScac)).thenReturn(Optional.of(networkParticipant));
        when(subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId)).thenReturn(List.of(subscription));
        when(blacklistEmailService.validate(any())).thenReturn(Collections.emptySet());
        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByScacCode(scac, null, null));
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
        when(networkParticipantService.getByScacCode(upperScac)).thenReturn(Optional.of(networkParticipant));
        when(subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId)).thenReturn(List.of(subscription));
        when(blacklistEmailService.validate(any())).thenReturn(emails);
        when(reportService.getInboundErrorsByScac(anyString(), any(), any())).thenReturn(Collections.emptyList());
        Map<String, String> result = emailService.sendInboundErrorReportByScacCode(scac, null, null);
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
        when(networkParticipantService.getByScacCode(upperScac)).thenReturn(Optional.of(networkParticipant));
        when(subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId)).thenReturn(List.of(subscription));
        when(blacklistEmailService.validate(any())).thenReturn(emails);
        when(reportService.getInboundErrorsByScac(anyString(), any(), any())).thenReturn(errors);
        when(emailSender.sendReport(anyString(), anyString(), anyString(), eq(errors))).thenReturn(true);
        Map<String, String> result = emailService.sendInboundErrorReportByScacCode(scac, null, null);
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
        when(networkParticipantService.getByInttraCompanyId(inttraCompanyId)).thenReturn(Optional.of(networkParticipant));
        when(subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId)).thenReturn(List.of(subscription));
        when(blacklistEmailService.validate(any())).thenReturn(emails);
        when(reportService.getInboundErrorsByScac(anyString(), any(), any())).thenReturn(errors);
        when(emailSender.sendReport(anyString(), anyString(), anyString(), eq(errors))).thenReturn(true);
        Map<String, String> result = emailService.sendInboundErrorReportByInttraCompanyId(inttraCompanyId, null, null);
        assertEquals(3, result.size());
        assertEquals("Successfully sent email", result.getOrDefault(ProcessingConstants.EMAIL_STATUS, ""));
        assertTrue(result.containsKey(ProcessingConstants.EMAIL_DATE));

        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByInttraCompanyId("", null, null));

        doReturn(Optional.empty()).when(networkParticipantService).getByInttraCompanyId(anyString());
        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByInttraCompanyId("123", null, null));

        networkParticipant.setScacCode("");
        doReturn(Optional.of(networkParticipant)).when(networkParticipantService).getByInttraCompanyId(anyString());
        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByInttraCompanyId("123", null, null));
    }

    @Test
    public void sendByEdiId() throws IOException {

        assertThrows(WebApplicationException.class, ()-> emailService.sendInboundErrorReportByEdiId(" ", null, null));

        String ediId = "edi";
        String upperEdiId = ediId.toUpperCase();
        String scac = "scac";
        String upperScac = scac.toUpperCase();
        String inttraCompanyId = "123";
        Set<String> emails = Set.of("em1", "em2");
        List<String> errors = List.of("header", "error 1");
        NetworkParticipant networkParticipant = createNetworkParticipant(upperScac, inttraCompanyId);
        Subscription subscription = createSubscription(upperEdiId, null);
        when(subscriptionService.getSubscriptionsByEdiId(upperEdiId)).thenReturn(List.of(subscription));
        when(blacklistEmailService.validate(any())).thenReturn(emails);
        when(reportService.getInboundErrorsByScac(anyString(), any(), any())).thenReturn(errors);
        when(emailSender.sendReport(anyString(), anyString(), anyString(), eq(errors))).thenReturn(true);
        Map<String, String> result = emailService.sendInboundErrorReportByEdiId(ediId, null, null);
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