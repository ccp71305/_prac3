package com.inttra.mercury.booking.cargoscreen.processor;


import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.s3.event.S3EventNotification;
import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.inttra.mercury.booking.cargoscreen.config.BookingCargoScreenProcessorConfig;
import com.inttra.mercury.booking.cargoscreen.logging.EventLogHandler;
import com.inttra.mercury.booking.cargoscreen.processor.exception.ProcessingException;
import com.inttra.mercury.booking.cargoscreen.processor.model.CargoScreeningOutbound;
import com.inttra.mercury.booking.cargoscreen.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.booking.cargoscreen.service.CargoScreeningService;
import com.inttra.mercury.booking.cargoscreen.service.S3WorkspaceService;
import com.inttra.mercury.booking.cargoscreen.service.SNSMapper;
import com.inttra.mercury.messaging.logging.EventGenerator;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.sqs.SQSClient;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Slf4j
public class CargoScreenEventProcessor implements Processor<Message> {
    public static final String COMPONENT = "booking-cargoscreen";

    private final EventLogHandler eventLogHandler;
    private final SqsMessageHandler sqsMessageHandler;
    private final BookingCargoScreenProcessorConfig config;
    private final S3WorkspaceService s3WorkspaceService;
    private  final CargoScreeningService cargoScreeningService ;

    @Inject
    public CargoScreenEventProcessor(SQSClient sqsClient,
                                     BookingCargoScreenProcessorConfig config,
                                     EventLogHandler eventLogHandler,
                                     S3WorkspaceService s3WorkspaceService,
                                     CargoScreeningService cargoScreeningService) {
        this.config = config;
        this.sqsMessageHandler = new SqsMessageHandler(sqsClient, config.getInboundSqsConfig(), config.getThreadPoolConfig(), this::process);
        this.eventLogHandler = eventLogHandler;
        this.s3WorkspaceService = s3WorkspaceService;
        this.cargoScreeningService=cargoScreeningService;
    }

    @Override
    public void start() {
        sqsMessageHandler.start();
    }

    @Override
    public void stop()  {
        sqsMessageHandler.stop();
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void process(Message sqsMessage) throws ProcessingException {
        MetaData metaData = createMetadata();
        CargoScreeningOutbound cargoScreenResponse=null;
        try {
             cargoScreenResponse = getCargoScreenEventFromSqsMessage(sqsMessage);
            if (cargoScreenResponse == null) {
                throw new ProcessingException("Could not retrieve cargo screening response from  SQS Body");
            } else if (cargoScreenResponse.getTransactionHeader() == null || cargoScreenResponse.getTransactionHeader().getSourceTxId()==null) {
                log.warn("Missing cargo screen response event transactions. Skipping SQS Message {}", sqsMessage);
            } else {
                processCargoScreenEvents(cargoScreenResponse);
                logEvent(metaData, null, createTokens(cargoScreenResponse),true, null);
            }
        } catch (Exception e) {
            log.error("Failed to process SQS Message {}", sqsMessage, e);
            logEvent(metaData, null, createTokens(cargoScreenResponse),false, null);
            throw new ProcessingException(e);
        }
    }

    private void processCargoScreenEvents(CargoScreeningOutbound cargoScreenResponse) {

        String inttraReferenceNumber = cargoScreenResponse.getTransactionHeader().getSourceTxId();
        String cargoScreenStatus = cargoScreenResponse.getTransactionHeader().getExStatus();
        cargoScreeningService.process(inttraReferenceNumber, cargoScreenStatus);


    }

    // S3 create -> SNS -> SQS
    private CargoScreeningOutbound getCargoScreenEventFromSqsMessage(Message sqsMessage) throws IOException {
        SNSEvent.SNS sns = SNSMapper.fromJsonString(sqsMessage.getBody(), SNSEvent.SNS.class);
        S3EventNotification s3EventNotification = S3Event.parseJson(sns.getMessage());
        S3EventNotification.S3EventNotificationRecord s3EventNotificationRecord = s3EventNotification.getRecords().get(0);
        S3EventNotification.S3Entity s3Entity = s3EventNotificationRecord.getS3();
        String content = s3WorkspaceService.getEncodedContent(s3Entity.getBucket().getName(), s3Entity.getObject().getKey());
        return SNSMapper.fromJsonString(content, CargoScreeningOutbound.class);
    }


    private Map<String, String> createTokens(CargoScreeningOutbound cargoScreeningOutbound) {
        Map<String, String> tokens = new HashMap<>();
        if(cargoScreeningOutbound!=null){
            tokens.put("inttraReferenceNumber", cargoScreeningOutbound.getTransactionHeader().getSourceTxId());
            tokens.put("cargoScreenStatus", cargoScreeningOutbound.getTransactionHeader().getExStatus());
        }
        return tokens;

    }


    private void logEvent(MetaData metaData, String content, Map<String, String>  tokens, boolean status, Exception exception) {
        tokens = Objects.requireNonNullElse(tokens, new HashMap<>());
        tokens.put(EventGenerator.PICK_UP_QUEUE, config.getInboundSqsConfig().getUrl());
        eventLogHandler.logEvent(metaData, content, COMPONENT, status, tokens, exception);
    }

    private MetaData createMetadata() {
        String rootWorkflowId = UUID.randomUUID().toString();
        Map<String, String> projections = new HashMap<>();

        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }

}


