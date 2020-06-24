package com.inttra.mercury.reportbridge;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.inttra.mercury.reportbridge.common.FeedProcessorTask;
import com.inttra.mercury.reportbridge.common.listener.SQSListener;
import com.inttra.mercury.reportbridge.common.messaging.SQSClient;
import com.inttra.mercury.reportbridge.config.ReportBridgeConfig;
import com.inttra.mercury.reportbridge.config.SQSConfiguration;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import sun.rmi.rmic.Names;

@Slf4j
public class ReportBridgeApplication {

    private static void startListener(ReportBridgeConfig reportBridgeConfig, Environment env, Injector injector) {

        if (reportBridgeConfig.getSqsConfigurations() == null || reportBridgeConfig.getSqsConfigurations().isEmpty()) {
            throw new IllegalArgumentException("Sqs configuration missing");
        }

        SQSClient sqsClient = injector.getInstance(SQSClient.class);
        for (SQSConfiguration sqsConfiguration : reportBridgeConfig.getSqsConfigurations()) {
            FeedProcessorTask feedProcessorTask = injector.getInstance(Key.get(FeedProcessorTask.class, Names.named()))

        }
    }

    private static SQSListener buildSQSListner(final SQSClient sqsClient, final SQSConfiguration sqsConfiguration,  final FeedProcessorTask feedProcessorTask) {
        return new SQSListener(sqsClient, sqsConfiguration.getWaitTimeInSeconds(),
                sqsConfiguration.getMaxNumberOfMessages(), sqsConfiguration.getQueueUrl(),
                feedProcessorTask::process);
    }
}
