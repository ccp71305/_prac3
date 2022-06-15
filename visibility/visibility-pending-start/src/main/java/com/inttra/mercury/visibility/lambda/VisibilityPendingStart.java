package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.visibility.common.processor.model.PendingFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.LocalDate;
import java.util.stream.IntStream;


public class VisibilityPendingStart {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JodaModule())
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private static final Logger log = LoggerFactory.getLogger(VisibilityPendingStart.class);
    private final String pendingSqsUrl;
    private final AmazonSQS sqsClient;

    public VisibilityPendingStart() {
        this(HandlerSupport.newSQSClient(), HandlerSupport.getPendingSqsUrl());
    }

    public VisibilityPendingStart(AmazonSQS sqsClient, String pendingSqsUrl) {
        this.sqsClient = sqsClient;
        this.pendingSqsUrl = pendingSqsUrl;
    }

    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start pending");
        LocalDate now = LocalDate.now(Clock.systemUTC());
        IntStream.range(1,8).forEach(day -> {
            sendPendingFilterToSqs(pendingSqsUrl, now.minusDays(day));
        });
        IntStream.range(2,5).forEach(day ->{
            sendPendingFilterToSqs(pendingSqsUrl, now.minusDays(day * 7L));
        });
    }

    private void sendPendingFilterToSqs(String sqsUrl, LocalDate dateFilter) {
        HandlerSupport.PREFIX_LIST.forEach(prefix ->{
            PendingFilter pendingFilter = new PendingFilter(dateFilter, prefix);
            try {
                sqsClient.sendMessage(sqsUrl, OBJECT_MAPPER.writeValueAsString(pendingFilter));
                log.info("Sent -> date: {} with prefix: {}", dateFilter, prefix);
            } catch (Exception e) {
                log.error("Did not send Pending Filter {} to SQS {}", pendingFilter, sqsUrl);
            }
        });
    }

}
