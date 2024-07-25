package com.inttra.mercury.webbl.inbound.pdf;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.RetryConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.elasticsearch.ElasticSearchService;
import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.exceptions.BLNumberNotFound;
import com.inttra.mercury.webbl.exceptions.BillOfLadingNotFound;
import com.inttra.mercury.webbl.exceptions.CarrierNotFound;
import com.inttra.mercury.webbl.inbound.service.RetryRequestService;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.RetryRequest;
import com.inttra.mercury.webbl.model.WebBLResult;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.MessageSupport;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Consumer;

@Singleton
@Slf4j
public class WebBLPDFInboundProcessorTask {
    public static final String PDF_FILE_EXTENSION_SMALL = ".pdf";
    public static final String PDF = ".PDF";
    public static final int MAX_RETRY_COUNT = 5;
    public static final String ORIGINAL_FILE_NAME = "originalFileName";
    public static final String STATUS_IN_QUEUE = "IN_QUEUE";
    public static final String PDF_PROCESSOR = "pdfProcessor";
    protected final MessageSupport messages = new MessageSupport("ValidationError");
    private final ExecutorService executor;
    private final EventLogger eventLogger;
    private final ElasticSearchService elasticSearchService;
    private final BLDao dao;
    private final OutboundService outboundService;
    private final CacheNetworkParticipantService networkParticipantService;
    private final RetryRequestService retryService;
    private final WebBLConfig webBLConfig;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public WebBLPDFInboundProcessorTask(@Named(PDF_PROCESSOR) ExecutorService executor, EventLogger eventLogger, ElasticSearchService elasticSearchService, BLDao dao, OutboundService outboundService, CacheNetworkParticipantService networkParticipantService, RetryRequestService retryService, WebBLConfig webBLConfig, S3WorkspaceService s3WorkspaceService) {
        this.executor = executor;
        this.eventLogger = eventLogger;
        this.elasticSearchService = elasticSearchService;
        this.dao = dao;
        this.outboundService = outboundService;
        this.networkParticipantService = networkParticipantService;
        this.retryService = retryService;
        this.webBLConfig = webBLConfig;
        this.s3WorkspaceService = s3WorkspaceService;
    }

    private static Date getNextRetryDate(RetryRequest retryRequest, RetryConfig config) {
        return switch (retryRequest.getRetryCount() + 1) {
            case 2 ->
                    Date.from(retryRequest.getNextRetryDate().toInstant().plus(config.getSecondRetryGapInMinutes(), ChronoUnit.MINUTES));
            case 3 ->
                    Date.from(retryRequest.getNextRetryDate().toInstant().plus(config.getThirdRetryGapInMinutes(), ChronoUnit.MINUTES));
            case 4 ->
                    Date.from(retryRequest.getNextRetryDate().toInstant().plus(config.getFourthRetryGapInMinutes(), ChronoUnit.MINUTES));
            case 5 ->
                    Date.from(retryRequest.getNextRetryDate().toInstant().plus(config.getLastRetryGapInDays(), ChronoUnit.DAYS));
            default ->
                    Date.from(retryRequest.getNextRetryDate().toInstant().plus(config.getFirstRetryGapInMinutes(), ChronoUnit.MINUTES));
        };
    }

    public static Optional<String> extractSCACCode(String fileName) {
        Optional<String> scac = Optional.empty();
        if (StringUtils.isNotBlank(fileName)) {
            int start = 0;
            int end = fileName.indexOf("_");
            if (end > start) {
                scac = Optional.of(fileName.substring(start, end));
            }
        }
        return scac;
    }

    @Timed
    public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return executor.submit(() -> execute(messages, successCallback));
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

    @Timed
    public WebBLResult execute(Message message, Consumer<Message> successCallback) {
        return execute(message, successCallback, new ArrayList<>(), null);
    }

    @Timed
    public WebBLResult execute(Message message, Consumer<Message> successCallback, List<ValidationError> errors, RetryRequest retryRequest) {
        MetaData metaData = null;
        Map<String, String> tokens = new HashMap<>();
        String workFlowId = null;
        boolean isProcessingSuccess = true;
        int attemptCount = retryRequest != null ? retryRequest.getRetryCount() + 1 : 0;
        try {
            if (retryRequest == null) {
                metaData = Json.fromJsonString(message.getBody(), MetaData.class);
            } else {
                metaData = Json.fromJsonString(s3WorkspaceService.getContent(webBLConfig.getAppianWayConfig().getS3WorkSpaceLocation(), retryRequest.getWorkspaceFilePath()), MetaData.class);
            }
            workFlowId = metaData.getWorkflowId();
            String fileName = metaData.getFileName();
            String originalFileName = metaData.getProjections().get(ORIGINAL_FILE_NAME);
            Optional<String> blNumber = extractBlNumber(originalFileName);
            Optional<String> scacCode = extractSCACCode(originalFileName);
            if (blNumber.isPresent() && scacCode.isPresent()) {
                log.info(String.format("BL Number extracted from file name %s as %s", originalFileName, blNumber.get()));
                tokens.put("blNumber", blNumber.get());
                Reference blReference = Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue(blNumber.get()).build();
                Optional<NetworkParticipant> networkParticipant = networkParticipantService.getNetworkParticipantBySCACCode(scacCode.get());
                if (networkParticipant.isEmpty()) {
                    errors.add(ValidationError.builder().key("2002").code("2002").message("Unable to find carrier by scac code " + scacCode.get()).messages(messages).build());
                    throw new CarrierNotFound();
                }
                Optional<BLSearchResult> searchResult = elasticSearchService.findBillOfLadingIdByReference(blReference, networkParticipant.get().getInttraCompanyId());
                if (searchResult.isPresent()) {
                    List<BLVersion> blVersions = dao.load(searchResult.get().getId());
                    if (blVersions != null && !blVersions.isEmpty()) {
                        BLVersion blVersion = getRelavantBLVersion(blVersions);
                        log.info("Outbound processing starting for bl Number: {}", searchResult.get().getBlReferenceNumbers());
                        outboundService.processOutbound(blVersion, metaData, errors);
                        if (retryRequest != null) {
                            retryService.delete(retryRequest);
                        }
                    }
                } else {
                    errors.add(ValidationError.builder().key("2001").code("2001").message("Bill of lading could not be found for bl number : " + blNumber.get()).messages(messages).build());
                    log.error(String.format("Bill of lading could not be found %s", blNumber.get()));
                    throw new BillOfLadingNotFound(String.format("Bill of lading could not be found %s", blNumber.get()));
                }
            } else {
                errors.add(ValidationError.builder().key("2000").code("2000").message("BL Number or Carrier could not be extracted from the file name" + fileName).messages(messages).build());
                String errorMessage = String.format("BL Number or Carrier could not be extracted from file name %s", originalFileName);
                log.error(errorMessage);
                throw new BLNumberNotFound(errorMessage);
            }
        } catch (BillOfLadingNotFound | BLNumberNotFound | CarrierNotFound e) {
            isProcessingSuccess = false;
            handleError(errors, retryRequest, e, metaData, attemptCount, workFlowId);
        } catch (Exception e) {
            log.error("Unknown error while processing BL ", e);
            isProcessingSuccess = false;
        } finally {
            if (workFlowId == null) {
                workFlowId = String.valueOf(UUID.randomUUID());
            }
            if (retryRequest != null) {
                tokens.put("remainingRetries", String.valueOf(MAX_RETRY_COUNT - retryRequest.getRetryCount()));
                tokens.put("nextRetry", retryRequest.getNextRetryDate().toString());
            } else if (!isProcessingSuccess) {
                tokens.put("remainingRetries", String.valueOf(MAX_RETRY_COUNT));
                tokens.put("nextRetry", Date.from(Instant.now().plus(webBLConfig.getRetryConfig().getFirstRetryGapInMinutes(), ChronoUnit.MINUTES)).toString());
            }
            eventLogger.logCloseRunEvent(metaData, Event.SubType.CLOSE_WORKFLOW, workFlowId, message != null ? message.getBody() : Json.toJsonString(retryRequest), PDF_PROCESSOR, LocalDateTime.now(), isProcessingSuccess, tokens);
            successCallback.accept(message);
        }
        return WebBLResult.builder().errors(errors).build();
    }

    private void handleError(List<ValidationError> errors, RetryRequest retryRequest, Exception e, MetaData metaData, int attemptCount, String workFlowId) {
        if (e instanceof BLNumberNotFound || e instanceof CarrierNotFound) {
            outboundService.processError(metaData, errors);
        } else if (attemptCount > MAX_RETRY_COUNT) {
            outboundService.processError(metaData, errors);
            log.info("Retry exhausted for BL PDF :{}", metaData.getProjections().get(ORIGINAL_FILE_NAME));
            retryService.delete(retryRequest);
        } else if (attemptCount == 0) {
            log.info("Sending BL PDF for first retry :{}", metaData.getProjections().get(ORIGINAL_FILE_NAME));
            if (retryRequest == null) {
                final String metaFileName = metaData.getFileName() + "/" + UUID.randomUUID() + ".json";
                s3WorkspaceService.putObject(webBLConfig.getAppianWayConfig().getS3WorkSpaceLocation(), metaFileName, Json.toJsonString(metaData));
                RetryRequest request = RetryRequest.builder().queueStatus(STATUS_IN_QUEUE).workflowId(workFlowId).workspaceFilePath(metaFileName).retryCount(0).build();
                request.setNextRetryDate(Date.from(Instant.now().plus(webBLConfig.getRetryConfig().getFirstRetryGapInMinutes(), ChronoUnit.MINUTES)));
                retryService.save(request);
            }
        } else {
            retryRequest.setNextRetryDate(getNextRetryDate(retryRequest, webBLConfig.getRetryConfig()));
            retryRequest.setRetryCount(retryRequest.getRetryCount() + 1);
            retryRequest.setQueueStatus(STATUS_IN_QUEUE);
            retryService.update(retryRequest);
            log.info("Sending BL PDF for {} retry :{} at : {}", retryRequest.getRetryCount(), metaData.getProjections().get(ORIGINAL_FILE_NAME), retryRequest.getNextRetryDate());
        }
    }

    private Optional<String> extractBlNumber(String fileName) {
        Optional<String> blNumber = Optional.empty();
        if (StringUtils.isNotBlank(fileName)) {
            int start = fileName.indexOf("_") + 1;
            int end = fileName.lastIndexOf(PDF_FILE_EXTENSION_SMALL) > start ? fileName.lastIndexOf(PDF_FILE_EXTENSION_SMALL) : fileName.lastIndexOf(PDF);
            if (end > start) {
                blNumber = Optional.of(fileName.substring(start, end));
            }
        }
        return blNumber;
    }

    private BLVersion getRelavantBLVersion(List<BLVersion> blVersions) {
        BLVersion blVersion = null;
        if (blVersions != null && !blVersions.isEmpty()) {
            if (blVersions.size() == 1) {
                blVersion = blVersions.get(0);
            } else {
                Optional<BLVersion> finalBLVersion = blVersions.stream()
                        .filter(bl -> bl.getSequenceNumber().contains("FinalTransmission"))
                        .max(Comparator.comparing(BLVersion::getExpiresOn));
                blVersion = finalBLVersion.orElseGet(() -> blVersions.stream().max(Comparator.comparing(BLVersion::getExpiresOn)).get());

            }
        }
        return blVersion;
    }

    public void reprocess(List<RetryRequest> retryRequests) {
        if (retryRequests != null && !retryRequests.isEmpty()) {
            retryRequests.forEach(request -> {
                try {
                    log.info("Reprocessing record : {} with retry time of :{}", request.getWorkflowId(), request.getNextRetryDate());
                    request.setQueueStatus("IN_PROCESSING");
                    retryService.update(request);
                    execute(null, (one) -> log.info("Reprocessing completed for request :{}", request.getWorkflowId()), new ArrayList<>(), request);
                } catch (Exception e) {
                    request.setNextRetryDate(getNextRetryDate(request, webBLConfig.getRetryConfig()));
                    request.setRetryCount(request.getRetryCount() + 1);
                    request.setQueueStatus(STATUS_IN_QUEUE);
                    retryService.update(request);
                    log.error("Unexpected exception during retry of request : {}", request.getWorkflowId(), e);
                }
            });
        }
    }
}
