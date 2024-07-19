package com.inttra.mercury.webbl.inbound.zip;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.exceptions.CodedException;
import com.inttra.mercury.webbl.model.WebBLResult;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.MessageSupport;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * Processes the message, gets the file from S3 and maps it to canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class WebBLZipInboundProcessorTask {
    public static final MessageSupport messages = new MessageSupport("webbl");
    final ExecutorService executor;
    private final S3WorkspaceService s3WorkspaceService;
    private final OutboundService outboundService;
    private final WebBLConfig webBLConfig;


    @Inject
    public WebBLZipInboundProcessorTask(S3WorkspaceService s3WorkspaceService, OutboundService outboundService,
                                        @Named("zipProcessor") ExecutorService executorService,
                                        WebBLConfig config) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.outboundService = outboundService;
        this.executor = executorService;
        this.webBLConfig = config;
    }

    @Timed
    public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return executor.submit(() -> execute(messages, successCallback));
    }

    @Timed
    public WebBLResult execute(Message message, Consumer<Message> successCallback) {
        return execute(message, successCallback, new ArrayList<>());
    }

    @Timed
    public WebBLResult execute(Message message, Consumer<Message> successCallback, List<ValidationError> errors) {
        MetaData metaData = null;
        Event inbound = null;
        boolean success = true;
        boolean reprocessInbFailure = false;
        Map<String, String> tokens = new HashMap<>();
        try {
            metaData = Json.fromJsonString(message.getBody(), MetaData.class);
            String bucketName = metaData.getBucket();
            String fileName = metaData.getFileName();
            String responseString;
            String annotations = "";
            return WebBLResult.builder().build();

        } catch (Exception e) {
            log.error("Unexpected exception occurred for workflowId {}  :", e);
            return WebBLResult.builder().build();
        } finally {
            log.info("Message not deleted. Will be retried by a consumer thread after visibility timeout. Filename = {}, Message id = {}, Workflow id = {}",
                    metaData.getFileName(),
                    metaData.getMessageId(),
                    metaData.getWorkflowId());

        }
    }

    @Timed
    public void execute(List<Message> messages, Consumer<Message> successCallback) {
        log.debug("Processing Messages: ");
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                try {
                    execute(message, successCallback);
                } catch (Exception e) {
                    log.error(String.format("Error handling message %s with receipt handle %s: %s", message.getMessageId(), message.getReceiptHandle(), e), e);
                }
            }
        }
    }

   /* private <T extends Contract> BookingResult applyService(T message, PartyRole role,
                                                   BookingServiceFunction<T> service, BookingState validState, MetaData metaData) {
        Client principal = calcPrincipal(partyLocator, role, message);

        // Take channel value from EDI, or if value empty then fallback on default
        if (message.getChannel() == null) {
            message.setChannel(Channel.EDI);
        }
        final BookingResult result = service.accept(principal, message, metaData);
        return result;
    }*/

    protected <T> T convertFromJson(String json, Class<T> type) {
        return Json.fromJsonString(json, type);
    }

    @Data
    @AllArgsConstructor
    private static final class CodedExceptionImpl implements CodedException {
        private String code;
        private String message;
    }
}

