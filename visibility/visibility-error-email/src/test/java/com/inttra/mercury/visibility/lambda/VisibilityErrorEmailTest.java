package com.inttra.mercury.visibility.lambda;

import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.lambda.networkservices.erroremail.ErrorEmailService;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Subscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;

import jakarta.ws.rs.WebApplicationException;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class VisibilityErrorEmailTest {
    VisibilityErrorEmail visibilityErrorEmail;
    @Mock
    private SubscriptionService subscriptionService;
    @Mock
    private ErrorEmailService errorEmailService;

    @BeforeEach
    public void setup() {
        visibilityErrorEmail = new VisibilityErrorEmail(subscriptionService, errorEmailService);
    }

    @Test
    public void noSubscriptions() {
        when(subscriptionService.getSubscriptions()).thenReturn(Collections.emptyList());
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, never()).sendEmailByCompanyId(anyString());
        verify(errorEmailService, never()).sendEmailByEdiId(anyString());
    }

    @Test
    public void noReportSubscriptions() {
        Integer companyId = null;
        String ediId = null;
        List<Subscription> subscriptions = List.of(createSubscription("not-report", companyId, ediId));
        when(subscriptionService.getSubscriptions()).thenReturn(subscriptions);
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, never()).sendEmailByCompanyId(anyString());
        verify(errorEmailService, never()).sendEmailByEdiId(anyString());
    }

    @Test
    public void inttraCompanyIdReportSubscription() {
        Integer companyId = 1;
        String ediId = null;
        List<Subscription> subscriptions = List.of(createSubscription(ProcessingConstants.REPORT_CONTEXT, companyId, ediId));

        Map<String, Object> reportApiResponse = new HashMap<>();
        reportApiResponse.put("CA20", "Sent email");
        when(subscriptionService.getSubscriptions()).thenReturn(subscriptions);
        when(errorEmailService.sendEmailByCompanyId(companyId.toString())).thenReturn(reportApiResponse);
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, times(1)).sendEmailByCompanyId(anyString());
        verify(errorEmailService, never()).sendEmailByEdiId(anyString());
    }

    @Test
    public void ediIdReportSubscription() {
        Integer companyId = null;
        String ediId = "ediId";
        List<Subscription> subscriptions = List.of(createSubscription(ProcessingConstants.REPORT_CONTEXT, companyId, ediId));

        Map<String, Object> reportApiResponse = new HashMap<>();
        reportApiResponse.put("EDI-ID", "Sent email");
        when(subscriptionService.getSubscriptions()).thenReturn(subscriptions);
        when(errorEmailService.sendEmailByEdiId(ediId)).thenReturn(reportApiResponse);
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, never()).sendEmailByCompanyId(anyString());
        verify(errorEmailService, times(1)).sendEmailByEdiId(anyString());
    }

    @Test
    public void bothReportSubscription() {
        Integer companyId = 1;
        String ediId = "ediId";
        List<Subscription> subscriptions = List.of(
                createSubscription(ProcessingConstants.REPORT_CONTEXT, companyId, null),
                createSubscription(ProcessingConstants.REPORT_CONTEXT, null, ediId),
                createSubscription(ProcessingConstants.REPORT_CONTEXT, null, null),
                createSubscription("not-report", null, null)
        );

        Map<String, Object> reportApiResponse = new HashMap<>();
        reportApiResponse.put("Customer", "Sent email");
        when(subscriptionService.getSubscriptions()).thenReturn(subscriptions);
        when(errorEmailService.sendEmailByCompanyId(companyId.toString())).thenReturn(reportApiResponse);
        when(errorEmailService.sendEmailByEdiId(ediId)).thenReturn(reportApiResponse);
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, times(1)).sendEmailByCompanyId(anyString());
        verify(errorEmailService, times(1)).sendEmailByEdiId(anyString());
    }

    @Test
    public void failedToCollectSubscriptions() {
        when(subscriptionService.getSubscriptions()).thenThrow(new WebApplicationException("Failed to get subscriptions"));
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, never()).sendEmailByCompanyId(anyString());
        verify(errorEmailService, never()).sendEmailByEdiId(anyString());
    }

    @Test
    public void failedToSendAllEmails() {
        Integer companyId = 1;
        String ediId = "ediId";
        List<Subscription> subscriptions = List.of(
                createSubscription(ProcessingConstants.REPORT_CONTEXT, companyId, null),
                createSubscription(ProcessingConstants.REPORT_CONTEXT, null, ediId),
                createSubscription(ProcessingConstants.REPORT_CONTEXT, null, null),
                createSubscription("not-report", null, null)
        );

        Map<String, Object> reportApiResponse = new HashMap<>();
        reportApiResponse.put("Customer", "Sent email");
        when(subscriptionService.getSubscriptions()).thenReturn(subscriptions);
        when(errorEmailService.sendEmailByCompanyId(companyId.toString())).thenThrow(new WebApplicationException("Failed to send company error email"));
        when(errorEmailService.sendEmailByEdiId(ediId)).thenReturn(reportApiResponse);
        visibilityErrorEmail.handleRequest();
        verify(errorEmailService, times(1)).sendEmailByCompanyId(anyString());
        verify(errorEmailService, times(1)).sendEmailByEdiId(anyString());
    }


    private Subscription createSubscription(String contextCode, Integer inttraCompanyId, String ediId) {
        return Subscription.builder()
                .activeFlag(true)
                .inttraCompanyId(inttraCompanyId)
                .ediId(ediId)
                .contextCode(contextCode)
                .actions(List.of(
                        Action.builder()
                                .actionType(ActionType.ERROR_EMAIL)
                                .refId("email@email.com")
                                .build()
                ))
                .hashKey("sub-1")
                .build();
    }
}