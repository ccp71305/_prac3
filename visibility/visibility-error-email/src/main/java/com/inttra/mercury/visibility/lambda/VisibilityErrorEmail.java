package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.google.common.base.Strings;
import com.google.inject.Injector;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.lambda.util.ErrorEmailClient;
import com.inttra.mercury.visibility.lambda.util.HandlerSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class VisibilityErrorEmail {
    private static final Logger log = LoggerFactory.getLogger(VisibilityErrorEmail.class);
    private SubscriptionService subscriptionService;
    private ErrorEmailClient errorEmailClient;

    public VisibilityErrorEmail() {
        this(HandlerSupport.getEnvironment());
    }

    public VisibilityErrorEmail(String env) {
        final Injector injector = HandlerSupport.createInjector(env);
        subscriptionService = injector.getInstance(SubscriptionService.class);
        errorEmailClient = injector.getInstance(ErrorEmailClient.class);
    }

    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start automated error email");
        List<Subscription> subscriptionList = subscriptionService.getSubscriptions()
                .stream()
                .filter(subscription -> ProcessingConstants.REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode()))
                .collect(Collectors.toList());
        subscriptionList.forEach(subscription -> {
            if (Strings.isNullOrEmpty(subscription.getEdiId()) && subscription.getInttraCompanyId() != null) {

                Map result = errorEmailClient.sendEmailByCompanyId(subscription.getInttraCompanyId().toString());
                log.info("Sent email to INTTRA Company Id {}, with result {}", subscription.getInttraCompanyId(), result);
            } else if (!Strings.isNullOrEmpty(subscription.getEdiId())) {
                Map result = errorEmailClient.sendEmailByEdiId(subscription.getEdiId());
                log.info("Sent email to EDI ID {}, with result {}", subscription.getEdiId(), result);
            } else {
                log.error("Invalid subscription - EDI ID: {} INTTRA Company ID: {}", subscription.getEdiId(), subscription.getInttraCompanyId());
            }
        });
    }

}
