package com.inttra.mercury.visibility.lambda;

import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.lambda.networkservices.erroremail.ErrorEmailService;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Subscription;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import jakarta.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VisibilityErrorEmailTest {
    VisibilityErrorEmail visibilityErrorEmail;
    @Mocked
    private SubscriptionService subscriptionService;
    @Mocked
    private ErrorEmailService errorEmailService;

    @Before
    public void setup() {
        visibilityErrorEmail = new VisibilityErrorEmail(subscriptionService, errorEmailService);
    }

    @Test
    public void noSubscriptions() {
        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = Collections.emptyList();
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 0;
            errorEmailService.sendEmailByEdiId(anyString); times = 0;
        }};
    }

    @Test
    public void noReportSubscriptions() {
        Integer companyId = null;
        String ediId = null;
        List<Subscription> subscriptions = List.of(createSubscription("not-report", companyId, ediId));

        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = subscriptions;
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 0;
            errorEmailService.sendEmailByEdiId(anyString); times = 0;
        }};

    }

    @Test
    public void inttraCompanyIdReportSubscription() {
        Integer companyId = 1;
        String ediId = null;
        List<Subscription> subscriptions = List.of(createSubscription(ProcessingConstants.REPORT_CONTEXT, companyId, ediId));

        Map<String, Object> reportApiResponse = new HashMap<>();
        reportApiResponse.put("CA20", "Sent email");
        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = subscriptions;

            errorEmailService.sendEmailByCompanyId(companyId.toString());
            result = reportApiResponse;
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 1;
            errorEmailService.sendEmailByEdiId(anyString); times = 0;
        }};

    }

    @Test
    public void ediIdReportSubscription() {
        Integer companyId = null;
        String ediId = "ediId";
        List<Subscription> subscriptions = List.of(createSubscription(ProcessingConstants.REPORT_CONTEXT, companyId, ediId));

        Map<String, Object> reportApiResponse = new HashMap<>();
        reportApiResponse.put("EDI-ID", "Sent email");
        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = subscriptions;

            errorEmailService.sendEmailByEdiId(ediId);
            result = reportApiResponse;
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 0;
            errorEmailService.sendEmailByEdiId(anyString); times = 1;
        }};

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
        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = subscriptions;

            errorEmailService.sendEmailByCompanyId(companyId.toString());
            result = reportApiResponse;

            errorEmailService.sendEmailByEdiId(ediId);
            result = reportApiResponse;
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 1;
            errorEmailService.sendEmailByEdiId(anyString); times = 1;
        }};

    }

    @Test
    public void failedToCollectSubscriptions(@Capturing Logger logger) {
        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = new WebApplicationException("Failed to get subscriptions");
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 0;
            errorEmailService.sendEmailByEdiId(anyString); times = 0;
        }};
    }

    @Test
    public void failedToSendAllEmails(@Capturing Logger logger) {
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
        new Expectations() {{
            subscriptionService.getSubscriptions();
            result = subscriptions;

            errorEmailService.sendEmailByCompanyId(companyId.toString());
            result = new WebApplicationException("Failed to send company error email");

            errorEmailService.sendEmailByEdiId(ediId);
            result = reportApiResponse;
        }};

        visibilityErrorEmail.handleRequest();

        new Verifications() {{
            errorEmailService.sendEmailByCompanyId(anyString); times = 1;
            errorEmailService.sendEmailByEdiId(anyString); times = 1;
        }};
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