package com.inttra.mercury.webbl.inbound.pdf;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.elasticsearch.ElasticSearchService;
import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.exceptions.BLNumberNotFound;
import com.inttra.mercury.webbl.exceptions.BillOfLadingNotFound;
import com.inttra.mercury.webbl.exceptions.CarrierNotFound;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.WebBLResult;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.MessageSupport;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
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
    protected final MessageSupport messages = new MessageSupport("ValidationError");
    private final ExecutorService executor;
    private final EventLogger eventLogger;
    private final ElasticSearchService elasticSearchService;
    private final BLDao dao;
    private final OutboundService outboundService;
    private final CacheNetworkParticipantService networkParticipantService;

    @Inject
    public WebBLPDFInboundProcessorTask(@Named("pdfProcessor") ExecutorService executor, EventLogger eventLogger, ElasticSearchService elasticSearchService, BLDao dao, OutboundService outboundService, CacheNetworkParticipantService networkParticipantService) {
        this.executor = executor;
        this.eventLogger = eventLogger;
        this.elasticSearchService = elasticSearchService;
        this.dao = dao;
        this.outboundService = outboundService;
        this.networkParticipantService = networkParticipantService;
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
        return execute(message, successCallback, new ArrayList<ValidationError>());
    }

    @Timed
    public WebBLResult execute(Message message, Consumer<Message> successCallback, List<ValidationError> errors) {
        MetaData metaData = null;
        Map<String, String> tokens = new HashMap<>();
        String workFlowId = null;
        boolean status = true;
        try {
            metaData = Json.fromJsonString(message.getBody(), MetaData.class);
            workFlowId = metaData.getWorkflowId();
            String fileName = metaData.getFileName();
            String originalFileName = metaData.getProjections().get("originalFileName");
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
                       log.info("Outbound processing starting for bl Number: "+searchResult.get().getBlReferenceNumbers());
                       outboundService.processOutbound(blVersion, metaData,errors);
                    }
                } else {
                    errors.add(ValidationError.builder().key("2001").code("2001").message("Bill of lading could not be found for bl number : "+blNumber.get()).messages(messages).build());
                    log.error(String.format("Bill of lading could not be found %s", blNumber.get()));
                    throw new BillOfLadingNotFound(String.format("Bill of lading could not be found %s", blNumber.get()));
                }
            } else {
                errors.add(ValidationError.builder().key("2000").code("2000").message("BL Number or Carrier could not be extracted from the file name"+fileName).messages(messages).build());
                String errorMessage = String.format("BL Number or Carrier could not be extracted from file name %s", originalFileName);
                log.error(errorMessage);
                throw new BLNumberNotFound(errorMessage);
            }
        } catch (BillOfLadingNotFound | BLNumberNotFound | CarrierNotFound e) {
            status = false;
            outboundService.processError(metaData,errors);
        } catch (Exception e) {
            log.error("Unknown error while processing BL ", e);
            status = false;
        }
        finally {
            if(workFlowId == null) {
                workFlowId = String.valueOf(UUID.randomUUID());
            }
            eventLogger.logCloseRunEvent(metaData, Event.SubType.CLOSE_WORKFLOW, workFlowId, message.getBody(), "pdfProcessor",LocalDateTime.now(),status, tokens);
            successCallback.accept(message);
        }
        return WebBLResult.builder().errors(errors).build();
    }

    private Optional<String> extractBlNumber(String fileName) {
        Optional<String> blNumber = Optional.empty();
        if (StringUtils.isNotBlank(fileName)) {
            int start = fileName.indexOf("_")+1;
            int end = fileName.lastIndexOf(PDF_FILE_EXTENSION_SMALL)  > start ?  fileName.lastIndexOf(PDF_FILE_EXTENSION_SMALL) : fileName.lastIndexOf(PDF);
            if (end > start) {
                blNumber = Optional.of(fileName.substring(start, end));
            }
        }
        return blNumber;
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

    private BLVersion getRelavantBLVersion(List<BLVersion> blVersions){
        BLVersion blVersion = null;
        if(blVersions!= null && !blVersions.isEmpty()) {
            if (blVersions.size() ==1) {
                blVersion = blVersions.get(0);
            } else {
               Optional<BLVersion> finalBLVersion = blVersions.stream()
                       .filter(bl -> bl.getSequenceNumber().contains("FinalTransmission"))
                       .max(Comparator.comparing(BLVersion::getExpiresOn));
                blVersion = finalBLVersion.orElseGet(() -> blVersions.stream().max(Comparator.comparing(BLVersion::getExpiresOn)).get());

            }
        }
        return  blVersion;
    }
}
