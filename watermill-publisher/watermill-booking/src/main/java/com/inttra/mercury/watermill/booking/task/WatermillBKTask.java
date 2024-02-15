package com.inttra.mercury.watermill.booking.task;

import com.amazonaws.services.sqs.model.Message;
import com.e2open.watermill.proto.logistics.BookingChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.grpc.BookingConfirmGrpcClient;
import com.inttra.mercury.watermill.booking.grpc.booking.BookingGrpcClient;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.booking.transformer.BKConfirmProtobufTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKProtobufTransformer;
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
public class WatermillBKTask implements Task {
    private final WorkspaceService workspaceService;
    private final BKConfirmProtobufTransformer transformer;
    private final SQSClient sqsClient;
    private final WatermillBookingConfig configuration;
    private final BookingConfirmGrpcClient grpcClient;
    private final BookingGrpcClient bookingGrpcClient;

    private EventLogHandler eventLogHandler;
    private BKProtobufTransformer bkProtobufTransformer;
    private HashMap<String,String> tokens=new HashMap<String,String>();


    @Inject
    public WatermillBKTask(final WorkspaceService workspaceService,
                           final BKConfirmProtobufTransformer transformer,
                           final SQSClient sqsClient,
                           final BookingConfirmGrpcClient grpcClient,
                           final WatermillBookingConfig configuration,
                           final EventLogHandler eventLogHandler,
                           BookingGrpcClient bookingGrpcClient,
                           final BKProtobufTransformer bkProtobufTransformer) {
        this.workspaceService = workspaceService;
        this.transformer = transformer;
        this.sqsClient = sqsClient;
        this.grpcClient = grpcClient;
        this.configuration = configuration;
        this.eventLogHandler = eventLogHandler;
        this.bookingGrpcClient = bookingGrpcClient;
        this.bkProtobufTransformer=bkProtobufTransformer;

    }

    @Override
    public void execute(List<Message> messages, String queueUrl) {
        //If the line is at the end - then if an error - "Stream is already completed, no further calls are allowed" occurs
        //the stream is never recreated.


        grpcClient.handleStreamTermination();
        bookingGrpcClient.handleStreamTermination();
        for (Message message : messages) {
            final MetaData metaData = Json.fromJsonString(message.getBody(), MetaData.class);
            final com.inttra.mercury.booking.util.MetaData bookingMetaData = Json.fromJsonString(message.getBody(), com.inttra.mercury.booking.util.MetaData.class);
            Map<String, Set<String>> externalIdentifiers = bookingMetaData.getExternalIdentifiers();
            log.info("Processing workflowId :" + metaData.getWorkflowId());
            try {
                String fileContent = workspaceService.getContent(metaData.getBucket(), metaData.getFileName(),
                        StandardCharsets.ISO_8859_1);

                log.info("workflowId: {} , s3Payload: {} , Metadata:  {} ",metaData.getWorkflowId(),fileContent,message.getBody());

                try {
                    WatermillBookingDetail bookingDetail = Json.fromJsonString(fileContent, WatermillBookingDetail.class);
                    tokens.put("inttraRef",bookingDetail.getPayload().getInttraReference());
                    tokens.put("bookingStatus",bookingDetail.getState().name());

                    List<TransactionParty> notificationParties = bookingMetaData.getNotificationParties();

                    //Retaining this confirm publish for backward compatability
                    if(bookingDetail.getState().isCarrierStatus()){
                        transformAndPublishConfirm(message, metaData, bookingDetail,notificationParties);
                    }

                    transformAndPublishBooking(message, metaData, bookingDetail,notificationParties,externalIdentifiers);


                } catch (Exception ex) {
                    sqsClient.deleteMessage(configuration.getSqsPickupConfig().getQueueUrl(), message.getReceiptHandle());
                    ex.printStackTrace();
                    log.error("Transformation Error -> MetaData: " + metaData, ex);
                    eventLogHandler.logEvent(metaData, com.inttra.mercury.messaging.util.Json.toJsonString(metaData),
                            "watermill-publisher-booking", false,
                            new HashMap<>(), ex);
                }



            } catch (Exception e) {
                log.error("Exception in Watermill publisher", e);
                throw new RuntimeException(e);
            }
        }
    }

    private void transformAndPublishBooking(Message message, MetaData metaData, WatermillBookingDetail bookingDetail, List<TransactionParty> notificationParties,Map<String, Set<String>> externalIdentifiers) {
        BookingChangeEvent bookingChangeEvent=bkProtobufTransformer.transform(bookingDetail,notificationParties,externalIdentifiers);
        if(bookingChangeEvent!=null){
            bookingGrpcClient.invoke(bookingChangeEvent, metaData,
                    message.getReceiptHandle(),bookingDetail);
        }


    }

    private void transformAndPublishConfirm(Message message, MetaData metaData, WatermillBookingDetail bookingDetail,List<TransactionParty> notificationParties) {
        ConfirmPendingMessage confirm = (ConfirmPendingMessage) bookingDetail.getPayload();
        BookingConfirmationChangeEvent bkConfirmStatusChangeEvent = null;
        bkConfirmStatusChangeEvent = transformer.transform(confirm,notificationParties,bookingDetail);
        if (bkConfirmStatusChangeEvent != null)
            grpcClient.invoke(bkConfirmStatusChangeEvent, metaData,
                    message.getReceiptHandle(),confirm);
    }
}
