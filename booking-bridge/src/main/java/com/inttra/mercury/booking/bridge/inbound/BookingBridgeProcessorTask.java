package com.inttra.mercury.booking.bridge.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.inbound.service.BookingBridgeService;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import jakarta.inject.Named;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

@Singleton
@Slf4j
public class BookingBridgeProcessorTask {

	private BookingBridgeService bookingBridgeService;
	private EventLogger eventLogger;
	final ExecutorService executor;
	SQSClient sqsClient;
	private BookingBridgeConfig bookingBridgeConfig;

    public BookingBridgeProcessorTask(BookingBridgeService bookingBridgeService,
									  EventLogger eventLogger, BookingBridgeConfig config,SQSClient sqsClient) {
        this(bookingBridgeService, eventLogger,
            Executors.newSingleThreadExecutor(), config, sqsClient);
    }

    @Inject
    public BookingBridgeProcessorTask(BookingBridgeService bookingBridgeService,
									  EventLogger eventLogger,
									  @Named("processor") ExecutorService executorService,
									  BookingBridgeConfig config,
									  SQSClient sqsClient) {
        this.bookingBridgeService = bookingBridgeService;
        this.eventLogger = eventLogger;
        this.executor = executorService;
        this.bookingBridgeConfig = config;
		this.sqsClient = sqsClient;
    }

    @Timed
	public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return executor.submit(() -> {execute(messages, successCallback);});
    }


    @Timed
    public void execute(List<Message> messages, Consumer<Message> successCallback) {
    	log.debug("Processing Messages: ");
    	if (messages != null && !messages.isEmpty()) {
    		for (Message message : messages) {
    			try {
    				execute(message, successCallback);
    			}
    			catch (Exception e) {
    				log.error(String.format("Error handling message %s with receipt handle %s: %s", message.getMessageId(), message.getReceiptHandle(), e.toString()), e);
    			}
    		}
    	}
    }

	@Timed
	public void execute(Message message, Consumer<Message> successCallback) {
		MetaData metaData = null;
		boolean success = false;
		Map<String, String> tokens = new HashMap<>();
		Map<String, Object> messages = new HashMap<>();
		String workflowId = null;
		try {
			metaData = Json.fromJsonString(message.getBody(), MetaData.class);
			String xlogId = metaData.getProjections() != null ? metaData.getProjections().get(MetaData.Projection.XLOG_ID) : null;
			workflowId = metaData.getWorkflowId();
			eventLogger.logStartRunEventWithMessage(metaData,"-inbound");

			if(StringUtils.isNotBlank(xlogId)){
				bookingBridgeService.routeToDestination(xlogId,tokens);
			}
			success = true;
		}catch(Exception e){
			exceptionHandler(message,e,tokens);
		}finally{
			successCallback.accept(message);
			if (workflowId == null) {
				workflowId = "No-workflow-id";
			}
			eventLogger.logCloseRunEvent(metaData, Event.SubType.CLOSE_WORKFLOW,
					workflowId, "booking-bridge", LocalDateTime.now(), success, tokens);
		}
	}


	protected void exceptionHandler(Message sqsMessage, Exception exception, Map<String, String> tokens) {
		String dlq =  bookingBridgeConfig.getInQueueUrl()+"_dlq";
		try {
			log.info("Moving SQS Message: {} to DLQ {}", sqsMessage.getMessageId(), dlq);
			sqsClient.sendMessage(dlq, sqsMessage.getBody());
			tokens.put(EventGenerator.TOKEN_DLQ, dlq);
		} catch (Exception e) {
			log.error("Could not send SQS Message {} to DLQ SQS {}", sqsMessage.getMessageId(), dlq, e);
		}
	}
}