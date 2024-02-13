package com.inttra.mercury.watermill.bookingaperak.task;

import com.amazonaws.services.sqs.model.Message;
import com.e2open.watermill.proto.logistics.AperakEvent;
import com.google.inject.Inject;
import com.inttra.mercury.booking.outbound.model.AperakMessage;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.bookingaperak.config.WatermillBookingAperakConfig;
import com.inttra.mercury.watermill.bookingaperak.grpc.BookingAperakGrpcClient;
import com.inttra.mercury.watermill.bookingaperak.transformer.BKAperakTransformer;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.s3.WorkspaceService;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import com.inttra.mercury.watermill.commons.support.Json;
import com.inttra.mercury.watermill.commons.task.Task;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
public class WatermillBKAperakTask implements Task {
    private final WorkspaceService workspaceService;
    private final SQSClient sqsClient;
    private final WatermillBookingAperakConfig configuration;
    private final BookingAperakGrpcClient bookingAperakGrpcClient;

    private EventLogHandler eventLogHandler;
    private BKAperakTransformer bkAperakTransformer;
    private HashMap<String,String> tokens=new HashMap<String,String>();


    @Inject
    public WatermillBKAperakTask(final WorkspaceService workspaceService,
                                 final SQSClient sqsClient,
                                 final WatermillBookingAperakConfig configuration,
                                 final EventLogHandler eventLogHandler,
                                  BookingAperakGrpcClient bookingAperakGrpcClient,
                                 final BKAperakTransformer bkAperakTransformer) {
        this.workspaceService = workspaceService;
        this.sqsClient = sqsClient;
        this.configuration = configuration;
        this.eventLogHandler = eventLogHandler;
        this.bookingAperakGrpcClient = bookingAperakGrpcClient;
        this.bkAperakTransformer=bkAperakTransformer;

    }

    @Override
    public void execute(List<Message> messages, String queueUrl) {
        //If the line is at the end - then if an error - "Stream is already completed, no further calls are allowed" occurs
        //the stream is never recreated.
        bookingAperakGrpcClient.handleStreamTermination();
        for (Message message : messages) {
            log.info("Metadata {} ",message.getBody());
            final MetaData metaData = Json.fromJsonString(message.getBody(), MetaData.class);
            final com.inttra.mercury.booking.util.MetaData bookingAperakMetaData = Json.fromJsonString(message.getBody(), com.inttra.mercury.booking.util.MetaData.class);
            Map<String, Set<String>> externalIdentifiers= bookingAperakMetaData.getExternalIdentifiers();
            log.info("Processing workflowId :" + metaData.getWorkflowId());
            try {
                String fileContent = workspaceService.getContent(metaData.getBucket(), metaData.getFileName(),
                        StandardCharsets.ISO_8859_1);
                log.info("workflowId: {} s3Payload: {}",metaData.getWorkflowId(),fileContent);
                try {
                    transformAndPublishBookingAperak(message, metaData, fileContent,externalIdentifiers);
                } catch (Exception ex) {
                    sqsClient.deleteMessage(configuration.getSqsPickupConfig().getQueueUrl(), message.getReceiptHandle());
                    ex.printStackTrace();
                    log.error("Transformation Error -> MetaData: " + metaData, ex);
                    eventLogHandler.logEvent(metaData, com.inttra.mercury.messaging.util.Json.toJsonString(metaData),
                            "watermill-publisher-booking-aperak", false,
                            new HashMap<>(), ex);
                }



            } catch (Exception e) {
                log.error("Exception in BK Aperak Watermill publisher", e);
                throw new RuntimeException(e);
            }
        }
    }

    private void transformAndPublishBookingAperak(Message message, MetaData metaData, String fileContent, Map<String, Set<String>> externalIdentifiers) {
        AperakMessage aperakMessage = Json.fromJsonString(fileContent, AperakMessage.class);
        AperakEvent aperakEvent=bkAperakTransformer.transform(aperakMessage,externalIdentifiers);
        if(aperakEvent!=null){
            bookingAperakGrpcClient.invoke(aperakEvent, metaData,
                    message.getReceiptHandle(),aperakMessage);
        }
    }


}
