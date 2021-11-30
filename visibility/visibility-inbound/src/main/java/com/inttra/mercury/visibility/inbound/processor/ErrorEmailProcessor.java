package com.inttra.mercury.visibility.inbound.processor;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.inbound.config.ErrorEmailProcessorConfig;
import com.inttra.mercury.visibility.inbound.service.SupportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ErrorEmailProcessor implements StatusEventProcessor<Message> {
    public static final String COMPONENT = "visibility-error-notification";
    private final ErrorEmailProcessorConfig config;
    private final EventLogHandler eventLogHandler;
    private final SqsMessageHandler sqsMessageHandler;
    private final SupportService supportService;
    private final SubscriptionService subscriptionService;
    private final RandomGenerator randomGenerator;

    @Inject
    public ErrorEmailProcessor(SQSClient sqsClient,
                               ErrorEmailProcessorConfig config,
                               EventLogHandler eventLogHandler,
                               SupportService supportService,
                               SubscriptionService subscriptionService,
                               RandomGenerator randomGenerator) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.eventLogHandler = eventLogHandler;
        this.supportService = supportService;
        this.subscriptionService = subscriptionService;
        this.randomGenerator = randomGenerator;
    }

    @Override
    public void start() {
        sqsMessageHandler.start();
    }

    @Override
    public void stop() {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        List<Subscription> subscriptions = subscriptionService.getSubscriptions()
                .stream()
                .filter(subscription -> SupportService.REPORT_CONTEXT.equalsIgnoreCase(subscription.getContextCode()))
                .collect(Collectors.toList());
        subscriptions.parallelStream().forEach(this::sendErrorEmail);
    }

    private void sendErrorEmail(Subscription subscription) {
        try {
            if (Strings.isNotBlank(subscription.getEdiId())) {
                Map<String, String> results = supportService.sendInboundErrorReportByEdiId(subscription.getEdiId(), null, null);
                sendEvent(results, true, null);
            } else if (subscription.getInttraCompanyId() != null) {
                Map<String, String> results = supportService.sendInboundErrorReportByInttraCompanyId(subscription.getInttraCompanyId().toString(), null, null);
                sendEvent(results, true, null);
            } else {
                log.warn("Did not send email notification for {}", subscription);
            }
        } catch (Exception e) {
            log.error("Failed process subscription {}", subscription, e);
            Map<String, String> projects = Map.of("subscriptionKey", subscription.getHashKey()
                    , "inttraCompanyId", (subscription.getInttraCompanyId()!= null)?subscription.getInttraCompanyId().toString():""
                    , "ediId", subscription.getEdiId()
            );
            sendEvent(projects, false, e);
        }
    }

    private void sendEvent(Map<String, String> projections, boolean status, Exception exception) {
        String workflowId = randomGenerator.randomUUID();
        MetaData errorEmailWorkflow =   new MetaData.Builder(
                workflowId,
                workflowId,
                workflowId,
                null,
                null,
                COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus((status) ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE)
                .setProjections(projections)
                .build();
        eventLogHandler.logEvent(errorEmailWorkflow, null, COMPONENT,status, null, exception);
    }
}
