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
import com.inttra.mercury.watermill.booking.model.BookingStateModel;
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
            log.info("Processing workflowId :" + metaData.getWorkflowId());
            try {
                String fileContent = workspaceService.getContent(metaData.getBucket(), metaData.getFileName(),
                        StandardCharsets.ISO_8859_1);

                log.info("workflowId: {} s3Payload: {}",metaData.getWorkflowId(),fileContent);

                try {
                    BookingStateModel bookingStateModel = Json.fromJsonString(fileContent, BookingStateModel.class);
                    tokens.put("inttraRef",bookingStateModel.getInttraReference());
                    tokens.put("bookingStatus",bookingStateModel.getBookingStateValue().name());

                    final com.inttra.mercury.booking.util.MetaData bookingMetaData =
                            Json.fromJsonString(message.getBody(), com.inttra.mercury.booking.util.MetaData.class);
                    List<TransactionParty> notificationParties = bookingMetaData.getNotificationParties();

                    //Retaining this confirm publish for backward compatability
                    if(bookingStateModel.getBookingStateValue().isCarrierStatus()){
                        transformAndPublishConfirm(message, metaData, fileContent,notificationParties);
                    }

                    transformAndPublishBooking(message, metaData, fileContent,bookingStateModel,notificationParties);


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

    private void transformAndPublishBooking(Message message, MetaData metaData, String fileContent, BookingStateModel bookingStateModel, List<TransactionParty> notificationParties) {
        BookingChangeEvent bookingChangeEvent=bkProtobufTransformer.transform(fileContent,bookingStateModel,notificationParties);
        if(bookingChangeEvent!=null){
            bookingGrpcClient.invoke(bookingChangeEvent, metaData,
                    message.getReceiptHandle(),bookingStateModel);
        }


    }

    private void transformAndPublishConfirm(Message message, MetaData metaData, String fileContent,List<TransactionParty> notificationParties) {
        ConfirmPendingMessage confirm = Json.fromJsonString(fileContent, ConfirmPendingMessage.class);
        BookingConfirmationChangeEvent bkConfirmStatusChangeEvent = null;
        bkConfirmStatusChangeEvent = transformer.transform(confirm,notificationParties);
        if (bkConfirmStatusChangeEvent != null)
            grpcClient.invoke(bkConfirmStatusChangeEvent, metaData,
                    message.getReceiptHandle(),confirm);
    }
}
