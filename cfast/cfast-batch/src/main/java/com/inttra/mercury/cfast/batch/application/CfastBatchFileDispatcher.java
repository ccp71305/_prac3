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
import com.inttra.mercury.cam.core.service.external.UploadClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import lombok.extern.slf4j.Slf4j;

import java.util.Base64;
import java.util.List;

import static com.inttra.atlantida.appianway.AppianWayConstants.Projection.BASE64_PICKUP_FILENAME;
import static com.inttra.atlantida.helper.Predicates.isBlank;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.UNABLE_TO_PROCESS;

@Slf4j
@Singleton
public class CfastBatchFileDispatcher implements QueueMessagesHandler {
    private static final String CFAST_FORECAST = "CFast_Forecast";
    private static final String CFAST_SUPPLY = "CFast_Supply";
    public static final int BATCH_SIZE_UNKNOWN = -1;
    public static final String CFAST_APP = "cfast";
    public static final String FORECAST_TYPE = "forecast";
    public static final String SUPPLY_TYPE = "supply";
    private final ObjectMapper objectMapper;
    private final FileStorageReader fileStorageReader;
    private final TenantContextFactory tenantContextFactory;
    private final TxTracker txTracker;
    private final ForecastMappingProcessor forecastProcessor;
    private final SupplyMappingProcessor supplyProcessor;
    private final UploadClient uploadClient;

    @Inject
    public CfastBatchFileDispatcher(ObjectMapper objectMapper,
                                    FileStorageReader fileStorageReader,
                                    TenantContextFactory tenantContextFactory,
                                    TxTracker txTracker,
                                    ForecastMappingProcessor forecastProcessor, SupplyMappingProcessor supplyProcessor, UploadClient uploadClient) {
        this.objectMapper = objectMapper;
        this.fileStorageReader = fileStorageReader;
        this.tenantContextFactory = tenantContextFactory;
        this.txTracker = txTracker;
        this.forecastProcessor = forecastProcessor;
        this.supplyProcessor = supplyProcessor;
        this.uploadClient = uploadClient;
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

            String uploadTrackingId = metaData.getUploadTrackingId()
                    .orElseThrow(() -> new RuntimeException("File to process should have upload tracking id"));

            String fileType = metaData.getFileType()
                    .orElseThrow(() -> new RuntimeException("File Type is not provided in file message."));
            String base64FileName = metaData.getProjections().get(BASE64_PICKUP_FILENAME);

            switch (fileType) {
                case CFAST_FORECAST:
                    initUpload(base64FileName, tenantContext, FORECAST_TYPE, uploadTrackingId);
                    ExcelWorkbook forecastsWorkbook = objectMapper.readValue(fileItem.getContent(), ExcelWorkbook.class);
                    batchWorkResult = forecastProcessor.forecastsBatchWork(metaData, tenantContext, forecastsWorkbook);
                    break;
                case CFAST_SUPPLY:
                    initUpload(base64FileName, tenantContext, SUPPLY_TYPE, uploadTrackingId);
                    ExcelWorkbook supplyWorkbook = objectMapper.readValue(fileItem.getContent(), ExcelWorkbook.class);
                    batchWorkResult = supplyProcessor.supplyBatchWork(metaData, tenantContext, supplyWorkbook);
                    break;
                default:
                    throw new RuntimeException("File type " + fileType + " is not supported.");
            }

            if (batchWorkResult.isSuccessful()) {
                txTracker.logSplitterSuccessCloseWorkflow(metaData);
                txTracker.logFileSuccessCloseRun(metaData, startEvent, message.getBody(), batchWorkResult.getBatchSize());
            } else {
                txTracker.logSplitterFailCloseWorkflow(metaData);
                txTracker.logFailureCloseEvent(metaData, startEvent, null, batchWorkResult.getBatchSize());
            }

            sourceQueue.ack(message.getReceiptHandle());
        } catch (UploadClient.UnableToInitUploadTrackingException ex) {
            log.error("File has to be registered as upload to proceed. Retrying.", ex);
        } catch (Exception ex) {
            log.error("Error importing data", ex);
            txTracker.logSplitterFailCloseWorkflow(metaData);
            String errorMessage = String.format(UNABLE_TO_PROCESS, ex.getMessage());
            txTracker.logFailureCloseEvent(metaData, startEvent, errorMessage, batchWorkResult.getBatchSize());
        }
    }

    private void initUpload(String base64Name, TenantContext tenantContext, String type, String uploadTrackingId) {
        if (isBlank(base64Name)) {
            throw new RuntimeException("Import file name should not be blank.");
        }
        String fileName;
        try {
            fileName = new String(Base64.getDecoder().decode(base64Name));
        } catch (Exception ex) {
            throw new RuntimeException("Cannot decode filename '"+base64Name+"'.", ex);
        }
        UploadClient.InitUploadBody initUploadBody = UploadClient.InitUploadBody.builder()
                .fileName(fileName)
                .inttraCompanyId(tenantContext.getCompanyId())
                .userLoginName(tenantContext.getLoginName())
                .userName(tenantContext.getFirstName())
                .userSurname(tenantContext.getSurName())
                .build();
        uploadClient.initUpload(CFAST_APP, type, uploadTrackingId, initUploadBody);
    }

    private TenantContext getTenantContext(MetaData metaData) {
        User user = new User();

        String companyIdString = metaData.getProjections().get(AppianWayConstants.Projection.INTTRA_COMPANY_ID);
        String userName = metaData.getProjections().get(AppianWayConstants.Projection.FIRST_NAME_ATTRIBUTE);
        String userSurName = metaData.getProjections().get(AppianWayConstants.Projection.SUR_NAME_ATTRIBUTE);
        String userId = metaData.getProjections().get(AppianWayConstants.Projection.USER_ID_ATTRIBUTE);
        if (isBlank(companyIdString) || !Predicates.isNumeric(companyIdString)) {
            throw new NetworkParticipantNotFoundException(0);
        }
        user.setCompanyId(Integer.parseInt(companyIdString));
        user.setFirstName(userName);
        user.setSurName(userSurName);
        user.setUserId(Integer.parseInt(userId));
        return tenantContextFactory.from(user);
    }

}
