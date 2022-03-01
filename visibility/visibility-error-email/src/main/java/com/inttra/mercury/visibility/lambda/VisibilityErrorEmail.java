package com.inttra.mercury.visibility.lambda;

import com.google.common.base.Strings;
import com.google.inject.Injector;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.lambda.networkservices.erroremail.ErrorEmailService;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.lambda.util.HandlerSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class VisibilityErrorEmail {
    private static final Logger log = LoggerFactory.getLogger(VisibilityErrorEmail.class);
    private final SubscriptionService subscriptionService;
    private final ErrorEmailService errorEmailService;

    public VisibilityErrorEmail() {
        this(HandlerSupport.createInjector(HandlerSupport.getEnvironment()));
    }

    private VisibilityErrorEmail(Injector injector) {
        this(injector.getInstance(SubscriptionService.class), injector.getInstance(ErrorEmailService.class));
    }

    public VisibilityErrorEmail(SubscriptionService subscriptionService,  ErrorEmailService errorEmailService) {
        this.subscriptionService = subscriptionService;
        this.errorEmailService = errorEmailService;
    }

    public void handleRequest() {
        log.info("Start automated error email");
        List<Subscription> subscriptionList;
        try {
            subscriptionList = subscriptionService.getSubscriptions()
                    .stream()
                    .filter(subscription -> ProcessingConstants.REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode()))
                    .collect(Collectors.toList());
            subscriptionList.forEach(subscription -> {
                try {
                    if (Strings.isNullOrEmpty(subscription.getEdiId()) && subscription.getInttraCompanyId() != null) {

                        Map<String, Object> result = errorEmailService.sendEmailByCompanyId(subscription.getInttraCompanyId().toString());
                        log.info("Sent email to INTTRA Company Id {}, with result {}", subscription.getInttraCompanyId(), result);
                    } else if (!Strings.isNullOrEmpty(subscription.getEdiId())) {
                        Map<String, Object> result = errorEmailService.sendEmailByEdiId(subscription.getEdiId());
                        log.info("Sent email to EDI ID {}, with result {}", subscription.getEdiId(), result);
                    } else {
                        log.error("Invalid subscription - EDI ID: {} INTTRA Company ID: {}", subscription.getEdiId(), subscription.getInttraCompanyId());
                    }
                } catch (Exception e) {
                    log.error("Failed to send email to subscription: {} - EDI ID: {} INTTRA Company ID: {}", subscription.getHashKey(), subscription.getEdiId(), subscription.getInttraCompanyId(), e);
                }
            });
            log.info("Completed automated error email");
        } catch (Exception e) {
            log.error("Failed to process Error Email subscriptions", e);
        }
    }

}
