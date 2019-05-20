package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.task.AbstractTask;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.service.SubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.service.SupplementationService;
import com.inttra.mercury.sefeed.outprocessor.support.Utils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class OutboundProcessor extends AbstractTask {
    private final ContainerEventDao dao;
    private final SubscriptionService subscriptionService;
    private final AppianwayIntegrator appianwayIntegrator;
    private final SupplementationService supplementationService;

    @Inject
    public OutboundProcessor(final SQSClient sqsClient,
                             final ContainerEventDao dao,
                             final SubscriptionService subscriptionService,
                             final AppianwayIntegrator appianwayIntegrator,
                             final SupplementationService supplementationService) {
        super(sqsClient);
        this.dao = dao;
        this.subscriptionService = subscriptionService;
        this.appianwayIntegrator = appianwayIntegrator;
        this.supplementationService = supplementationService;
    }

    @Override
    public void process(final Message message,
                        final String pickupQueueUrl) {
        processMessage(getKey(message));
    }

    public void processMessage(String keyId) {
        log.info("Processing SE message with id :" + keyId);
        try {
            ExportSEPartInt exportSEPartInt = getContainerEvent(keyId);
            List<String> ipfIds = subscriptionService.getSubscriptionList(exportSEPartInt);
            if (ipfIds != null && !ipfIds.isEmpty()) {
                String outContent = buildOutboundMessage(exportSEPartInt);
                appianwayIntegrator.outbound(outContent, ipfIds, keyId);
            }
            log.info("Successfully Processed SE message with id :" + keyId);
        } catch (Exception ex) {
            log.error("Error processing SE message with id :" + keyId, ex);
            throw new RuntimeException(ex);
        }
    }

    private String getKey(final Message message) {
        ObjectMapper objectMapper = Utils.newObjectMapper();
        SNSEvent.SNS snsMessage = Utils.fromJson(objectMapper, message.getBody(), SNSEvent.SNS.class);
        DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = Utils.fromJson(objectMapper, snsMessage.getMessage(),
                DynamodbEvent.DynamodbStreamRecord.class);
        Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
        if (!keys.keySet().contains("id")) {
            throw new RuntimeException("id key not found.");
        }
        return keys.get("id").getS();
    }

    private ExportSEPartInt getContainerEvent(String keyId) throws Exception {
        ContainerEvent containerEvent = dao.load(keyId);
        ExportSEPartInt exportSEPartInt;
        exportSEPartInt = Utils.unmarshalPayloadToObject(
                containerEvent.getMessage(), ExportSEPartInt.class,
                "com.inttra.mercury.common.schema.visibility.export.v1");
        log.info("Message unmarshaled to ExportSEPartInt.class");
        return exportSEPartInt;
    }

    private String buildOutboundMessage(ExportSEPartInt exportSEPartInt) throws EException {
        supplementationService.SupplementStatusEventsExport(exportSEPartInt);
        log.info("Supplementation completed");
        return Utils.marshalAnnotatedObject(exportSEPartInt);
    }
}