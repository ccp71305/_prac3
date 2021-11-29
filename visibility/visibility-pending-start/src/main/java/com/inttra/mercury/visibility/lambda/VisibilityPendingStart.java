package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.LocalDate;
import java.util.stream.IntStream;

public class VisibilityPendingStart {
    private static final Logger log = LoggerFactory.getLogger(VisibilityPendingStart.class);
    private String pendingSqsUrl;
    private AmazonSQS sqsClient;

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
            String date = now.minusDays(day).toString();
            sqsClient.sendMessage(pendingSqsUrl, date);
            log.info("Sent - {}", date);
        });
        IntStream.range(2,5).forEach(day ->{
            String date = now.minusDays(day * 7L).toString();
            sqsClient.sendMessage(pendingSqsUrl, date);
            log.info("Sent - {}", date);
        });
    }

}
