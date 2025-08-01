package com.inttra.mercury.webbl.inbound.xml;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.inbound.service.WebBLService;
import com.inttra.mercury.webbl.model.BillOfLading;
import com.inttra.mercury.webbl.model.Date;
import com.inttra.mercury.webbl.model.ProcessRequest;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.types.DateFormat;
import com.inttra.mercury.webbl.networkservices.geography.CacheGeographyService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.util.FileUtils;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.MappingUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class WebBLArchiveTask {

    public static final String COMPONENT_WEBBL_ARCHIVE = "webbl-archive";
    public static final int BATCH_SIZE = 1;
    public static final boolean IS_PDF_INBOUND_FALSE = false;
    private final S3WorkspaceService s3WorkspaceService;
    private final WebBLService webBLService;
    private final EventLogger eventLogger;
    private final CacheGeographyService geographyService;
    private final CacheNetworkParticipantService networkParticipantService;
    private final WebBLConfig config;

    @Inject
    public WebBLArchiveTask(S3WorkspaceService s3WorkspaceService,
                            WebBLService webBLService,
                            EventLogger eventLogger,
                            CacheGeographyService geographyService,
                            CacheNetworkParticipantService networkParticipantService,
                            WebBLConfig config) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.webBLService = webBLService;
        this.eventLogger = eventLogger;
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
        this.config = config;
    }

    public void process(List<WebBLProcessRequest> requests) {
        if (requests != null && !requests.isEmpty()) {
            log.info("Processing {} Web BL requests for archiving", requests.size());
            List<List<WebBLProcessRequest>> batches = requests.size() > BATCH_SIZE ? Lists.partition(requests, BATCH_SIZE) : Lists.newArrayList(Collections.singleton(requests));
            batches.forEach(request -> {
                List<BillOfLading> archivedBillsOfLadings = Lists.newArrayList();
                List<BillOfLading> erroredBillsOfLadings = Lists.newArrayList();
                request.forEach(webBLProcessRequest -> {
                    mapToBillOfLading(webBLProcessRequest, archivedBillsOfLadings, erroredBillsOfLadings, Optional.empty());
                });
                writeWebBLsToS3(archivedBillsOfLadings, IS_PDF_INBOUND_FALSE, Optional.empty());

                if (!erroredBillsOfLadings.isEmpty()) {
                    webBLService.updateWebBLProcessRequests(MappingUtils.transformToWebBLProcessRequests(erroredBillsOfLadings), ProcessRequest.ERROR.name());
                }
            });
        }
    }

    public void mapToBillOfLading(WebBLProcessRequest webBLProcessRequest,
                                  List<BillOfLading> archivedBillsOfLadings,
                                  List<BillOfLading> erroredBillsOfLadings,
                                  Optional<BlCrossReferenceType> providedCrossReferenceType) {
        String workFlowId = UUID.randomUUID().toString();
        boolean isProcessingStatus = false;
        Map<String, String> tokens = new HashMap<>();
        try {
            BillOfLading billOfLading = new BillOfLading();
            billOfLading.setBlFeedId(String.valueOf(webBLProcessRequest.getWebBLFeedId()));
            billOfLading.setBlId(String.valueOf(webBLProcessRequest.getBlId()));

            BlCrossReferenceType crossReferenceType = providedCrossReferenceType.orElse(webBLService.getBlCrossReferenceType(webBLProcessRequest.getBlId()));
            if (crossReferenceType != null) {
                MappingUtils.populateControl(crossReferenceType, billOfLading);
                MappingUtils.populateComments(crossReferenceType, billOfLading);
                MappingUtils.populateDocument(crossReferenceType, billOfLading);
                MappingUtils.populateReferences(crossReferenceType, billOfLading);
                MappingUtils.populateParties(crossReferenceType, billOfLading, networkParticipantService);
                MappingUtils.populateEquipments(crossReferenceType, billOfLading);
                MappingUtils.populateLetterOfCredit(crossReferenceType, billOfLading);
                MappingUtils.populateSailing(crossReferenceType, billOfLading, geographyService);
            } else {
                throw new Exception("CrossReferenceType is null");
            }
            archivedBillsOfLadings.add(billOfLading);
            isProcessingStatus = true;
        } catch (Exception e) {
            log.error("Error while trying to archive bl with id : {}", webBLProcessRequest.getBlId(), e);
            tokens.put("blId", String.valueOf(webBLProcessRequest.getBlId()));
            BillOfLading billOfLading = new BillOfLading();
            billOfLading.setBlFeedId(String.valueOf(webBLProcessRequest.getWebBLFeedId()));
            billOfLading.setBlId(String.valueOf(webBLProcessRequest.getBlId()));
            erroredBillsOfLadings.add(billOfLading);
        } finally {
            if (!isProcessingStatus) {
                eventLogger.logCloseRunEvent(createMetaData(false, workFlowId, null, null), Event.SubType.CLOSE_WORKFLOW, workFlowId, null, COMPONENT_WEBBL_ARCHIVE, LocalDateTime.now(), false, tokens);
            }
        }
    }

    public void writeWebBLsToS3(List<BillOfLading> archivedBillsOfLadings, boolean isPdfInbound, Optional<String> optionalWorkFlowId) {
        if (!archivedBillsOfLadings.isEmpty()) {
            for (BillOfLading billOfLading : archivedBillsOfLadings) {
                Map<String, String> tokens = new HashMap<>();
                String workFlowId = optionalWorkFlowId.orElse(UUID.randomUUID().toString());
                OffsetDateTime now = OffsetDateTime.now();
                String fileName = FileUtils.calcKey(now, billOfLading.getBlId(), workFlowId);
                Date archiveDate = Date.builder().dateFormat(DateFormat.CCYYMMDDHHMMSS).dateValue(MappingUtils.CCYYMMDDHHMMSS_FORMAT.format(java.util.Date.from(now.toInstant()))).build();
                billOfLading.setArchiveDate(archiveDate);
                String bucketName = config.getS3ArchiveBucket();
                try {
                    s3WorkspaceService.putObject(bucketName, fileName, Json.toJsonString(billOfLading));
                    if (!isPdfInbound) {
                        webBLService.updateWebBLProcessRequests(MappingUtils.transformToWebBLProcessRequests(archivedBillsOfLadings), ProcessRequest.COMPLETED.name());
                    } else {
                        tokens.put("isBlPDF", Boolean.TRUE.toString());
                    }
                    tokens.put("blId", billOfLading.getBlId());
                    eventLogger.logCloseRunEvent(createMetaData(true, workFlowId, bucketName, fileName), Event.SubType.CLOSE_WORKFLOW, workFlowId, null, COMPONENT_WEBBL_ARCHIVE, LocalDateTime.now(), true, tokens);
                    log.info("Successfully archived Web BL with id {} to S3 location {}", billOfLading.getBlId(), fileName);
                } catch (Exception e) {
                    log.error("Error while archiving Web BLs to S3", e);
                    tokens.put("error", e.getMessage());
                    if (!isPdfInbound) {
                        webBLService.updateWebBLProcessRequests(MappingUtils.transformToWebBLProcessRequests(archivedBillsOfLadings), ProcessRequest.ERROR.name());
                    } else {
                        tokens.put("isBlPDF", Boolean.TRUE.toString());
                    }
                    eventLogger.logCloseRunEvent(createMetaData(false, workFlowId, bucketName, fileName), Event.SubType.CLOSE_WORKFLOW, workFlowId, null, COMPONENT_WEBBL_ARCHIVE, LocalDateTime.now(), false, tokens);
                }
            }
        }
    }

    protected MetaData createMetaData(boolean exitStatus, String rootWorkFlowId, String bucketName, String fileName) {
        Map<String, String> projections = new HashMap<>();
        return new MetaData.Builder(
                rootWorkFlowId,
                rootWorkFlowId,
                rootWorkFlowId,
                bucketName,
                fileName,
                COMPONENT_WEBBL_ARCHIVE,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(exitStatus ? MetaData.EXIT_STATUS_SUCCESS : MetaData.EXIT_STATUS_FAILURE)
                .setProjections(projections)
                .build();
    }
}