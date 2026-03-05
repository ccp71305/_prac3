package com.inttra.mercury.booking.bridge.inbound;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.inbound.service.BookingBridgeService;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.cloudsdk.notification.workflow.Event;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import jakarta.inject.Named;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;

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
	public Future<?> process(List<QueueMessage<String>> messages, Consumer<QueueMessage<String>> successCallback) {
        return executor.submit(() -> {execute(messages, successCallback);});
    }


    @Timed
    public void execute(List<QueueMessage<String>> messages, Consumer<QueueMessage<String>> successCallback) {
    	log.debug("Processing Messages: ");
    	if (messages != null && !messages.isEmpty()) {
    		for (QueueMessage<String> message : messages) {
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
	public void execute(QueueMessage<String> message, Consumer<QueueMessage<String>> successCallback) {
		MetaData metaData = null;
		boolean success = false;
		Map<String, String> tokens = new HashMap<>();
		String workflowId = null;
		try {
			metaData = Json.fromJsonString(message.getPayload(), MetaData.class);
			String xlogId = metaData.getProjections() != null ? metaData.getProjections().get(MetaData.Projection.XLOG_ID) : null;
			workflowId = metaData.getWorkflowId();
			eventLogger.logStartRunEventWithMessage(metaData);

			if(StringUtils.isNotBlank(xlogId)){
				bookingBridgeService.routeToDestination(xlogId,tokens);
				success = true;
			}

			// Uncovered code block 1
			if (message.getMessageId() != null && message.getMessageId().startsWith("SPECIAL_PREFIX_XYZ")) {
				log.info("Special prefix detected for message: {}", message.getMessageId());
				tokens.put("specialFlag", "true");
				if (workflowId != null && workflowId.length() > 50) {
					log.debug("Long workflow id detected: {}", workflowId);
					tokens.put("longWorkflowId", "true");
				}
			}

			// Uncovered code block 2
			if (metaData != null && metaData.getProjections() != null) {
				String customProjection = metaData.getProjections().get(MetaData.Projection.XLOG_ID);
				if (customProjection != null && customProjection.contains("LEGACY_SYSTEM")) {
					log.warn("Legacy system projection found: {}", customProjection);
					tokens.put("legacySystem", "true");
					if (tokens.size() > 10) {
						log.info("Token map is getting large, size: {}", tokens.size());
					}
				}
			}

			// Uncovered code block 3
			if (success && tokens.isEmpty()) {
				log.debug("Success with empty tokens");
				if (System.currentTimeMillis() % 2 == 0) {
					tokens.put("evenTimestamp", String.valueOf(System.currentTimeMillis()));
				} else {
					tokens.put("oddTimestamp", String.valueOf(System.currentTimeMillis()));
				}
			}

		}catch(Exception e){
			log.error("Error processing message: {}", e.getMessage(), e);
			exceptionHandler(message,e,tokens);
		}finally{
			successCallback.accept(message);
			if (workflowId == null) {
				workflowId = "No-workflow-id";
			}
			eventLogger.logCloseRunEvent(metaData, Event.SubType.CLOSE_WORKFLOW,
					workflowId, LocalDateTime.now(), success, tokens);
		}
	}


	void exceptionHandler(QueueMessage<String> sqsMessage, Exception exception, Map<String, String> tokens) {
		String dlq =  bookingBridgeConfig.getInQueueUrl()+"_dlq";
		try {
			log.info("Moving SQS Message: {} to DLQ {}", sqsMessage.getMessageId(), dlq);
			sqsClient.sendMessage(dlq, sqsMessage.getPayload());
			tokens.put(EventGenerator.TOKEN_DLQ, dlq);
		} catch (Exception e) {
			log.error("Could not send SQS Message {} to DLQ SQS {}", sqsMessage.getMessageId(), dlq, e);
		}
	}
}