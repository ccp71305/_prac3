package com.inttra.mercury.cfast.batch.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.filestorage.FileItem;
import com.inttra.atlantida.filestorage.FileStorageReader;
import com.inttra.atlantida.filestorage.ImmutableFileAddress;
import com.inttra.atlantida.helper.Predicates;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class CfastBatchFileDispatcher implements QueueMessagesHandler {
    private static final String CFAST_FORECAST = "CFast_Forecast";
    private static final String CFAST_SUPPLY = "CFast_Supply";
    public static final int BATCH_SIZE_UNKNOWN = -1;
    private final ObjectMapper objectMapper;
    private final FileStorageReader fileStorageReader;
    private final TenantContextFactory tenantContextFactory;
    private final TxTracker txTracker;
    private final ForecastMappingProcessor forecastProcessor;
    private final SupplyMappingProcessor supplyProcessor;

    @Inject
    public CfastBatchFileDispatcher(ObjectMapper objectMapper,
                                    FileStorageReader fileStorageReader,
                                    TenantContextFactory tenantContextFactory,
                                    TxTracker txTracker,
                                    ForecastMappingProcessor forecastProcessor, SupplyMappingProcessor supplyProcessor) {
        this.objectMapper = objectMapper;
        this.fileStorageReader = fileStorageReader;
        this.tenantContextFactory = tenantContextFactory;
        this.txTracker = txTracker;
        this.forecastProcessor = forecastProcessor;
        this.supplyProcessor = supplyProcessor;
    }

    @Override
    public void onMessagesPolled(PickUpQueue sourceQueue, List<QueueMessage> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (QueueMessage message : messages) {
                handleMessage(sourceQueue, message);
            }
        }
    }

    private void handleMessage(PickUpQueue sourceQueue, QueueMessage message) {
        MetaData metaData = MetaData.from(message, objectMapper);
        Event startEvent = txTracker.logStartRunEvent(metaData, sourceQueue.toString(), message.getBody());
        BatchWorkResult batchWorkResult = BatchWorkResult.builder()
                .batchSize(BATCH_SIZE_UNKNOWN)
                .isSuccessful(false)
                .build();
        try {
            FileItem fileItem = fileStorageReader.read(ImmutableFileAddress.builder()
                    .bucket(metaData.getBucket())
                    .path(metaData.getFileName())
                    .build());

            TenantContext tenantContext = getTenantContext(metaData);

            ExcelWorkbook workbook = objectMapper.readValue(fileItem.getContent(), ExcelWorkbook.class);

            metaData.getUploadTrackingId()
                    .orElseThrow(() -> new RuntimeException("File to process should have upload tracking id"));

            String fileType = metaData.getFileType()
                    .orElseThrow(() -> new RuntimeException("File Type is not provided in file message."));
            switch (fileType) {
                case CFAST_FORECAST:
                    batchWorkResult = forecastProcessor.forecastsBatchWork(metaData, tenantContext, workbook);
                    break;
                case CFAST_SUPPLY:
                    batchWorkResult = supplyProcessor.supplyBatchWork(metaData, tenantContext, workbook);
                    break;
                default:
                    throw new RuntimeException("File type " + fileType + " is not supported.");
            }

            if (batchWorkResult.isSuccessful()) {
                txTracker.logSplitterSuccessCloseWorkflow(metaData);
                txTracker.logFileSuccessCloseRun(metaData, startEvent, message.getBody(), batchWorkResult.getBatchSize());
            } else {
                txTracker.logSplitterFailCloseWorkflow(metaData);
                txTracker.logFailureCloseEvent(metaData, startEvent, message.getBody(), null, batchWorkResult.getBatchSize());
            }

            sourceQueue.ack(message.getReceiptHandle());
        } catch (Exception ex) {
            log.error("Error importing data", ex);
            txTracker.logSplitterFailCloseWorkflow(metaData);
            txTracker.logFailureCloseEvent(metaData, startEvent, message.getBody(), ex.getMessage(), batchWorkResult.getBatchSize());
        }
    }

    private TenantContext getTenantContext(MetaData metaData) {
        User user = new User();

        String companyIdString = metaData.getProjections().get(AppianWayConstants.Projection.INTTRA_COMPANY_ID);
        String userName = metaData.getProjections().get(AppianWayConstants.Projection.FIRST_NAME_ATTRIBUTE);
        String userSurName = metaData.getProjections().get(AppianWayConstants.Projection.SUR_NAME_ATTRIBUTE);
        String userId = metaData.getProjections().get(AppianWayConstants.Projection.USER_ID_ATTRIBUTE);
        if (Predicates.isBlank(companyIdString) || !Predicates.isNumeric(companyIdString)) {
            throw new NetworkParticipantNotFoundException(0);
        }
        user.setCompanyId(Integer.parseInt(companyIdString));
        user.setFirstName(userName);
        user.setSurName(userSurName);
        user.setUserId(Integer.parseInt(userId));
        return tenantContextFactory.from(user);
    }

}
