package com.inttra.mercury.booking.bridge.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.common.event.Event;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.inbound.service.BookingBridgeService;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.booking.bridge.util.Json;
import com.inttra.mercury.messaging.model.MetaData;
import jakarta.inject.Named;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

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
	private BookingBridgeConfig bookingBridgeConfig;

    public BookingBridgeProcessorTask(BookingBridgeService bookingBridgeService,
									  EventLogger eventLogger, BookingBridgeConfig config) {
        this(bookingBridgeService, eventLogger,
            Executors.newSingleThreadExecutor(), config);
    }

    @Inject
    public BookingBridgeProcessorTask(BookingBridgeService bookingBridgeService,
									  EventLogger eventLogger,
									  @Named("processor") ExecutorService executorService,
									  BookingBridgeConfig config) {
        this.bookingBridgeService = bookingBridgeService;
        this.eventLogger = eventLogger;
        this.executor = executorService;
        this.bookingBridgeConfig = config;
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
	public XlogDetail execute(Message message, Consumer<Message> successCallback) {
		MetaData metaData = null;
		Event inbound = null;
		boolean success = false;
		Map<String, String> tokens = new HashMap<>();
		try {
			metaData = Json.fromJsonString(message.getBody(), MetaData.class);
			inbound = eventLogger.logStartRunEventWithMessage(metaData,"-inbound");
			String xlogId = metaData.getProjections() != null ? metaData.getProjections().get(MetaData.Projection.XLOG_ID) : null;

			inbound = eventLogger.logStartRunEventWithMessage(metaData, "-inbound");

			if(StringUtils.isNotBlank(xlogId)){
				bookingBridgeService.routeToDestination(xlogId,inbound);
			}
			success = true;
		}catch(Exception e){
		}finally{
			successCallback.accept(message);
			eventLogger.logCloseRunEvent(inbound, metaData, success, tokens);
		}
		return null;
	}
}