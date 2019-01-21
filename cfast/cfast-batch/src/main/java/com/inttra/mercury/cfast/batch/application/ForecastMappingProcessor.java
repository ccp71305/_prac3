package com.inttra.mercury.cfast.batch.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.queue.DropOffQueue;
import com.inttra.atlantida.queue.ImmutableQueueMessage;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cfast.batch.infrastructure.configs.AppianWayConfig;
import com.inttra.mercury.cfast.batch.infrastructure.modules.Bindings;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;

import static com.inttra.atlantida.appianway.AppianWayConstants.Events;
import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
public class ForecastMappingProcessor {
    private final DropOffQueue dynamoDropOffQueue;
    private final ObjectMapper objectMapper;
    private final TxTracker txTracker;
    private final IdFactory idFactory;
    private final AppianWayConfig appianWayConfig;
    private final ForecastWorkbookMapper forecastWorkbookMapper;
    private final ErrorMessagesService errorMessagesService;

    @Inject
    public ForecastMappingProcessor(@Bindings.DynamoDropOffQueue DropOffQueue dynamoDropOffQueue,
                                    ObjectMapper objectMapper, TxTracker txTracker, IdFactory idFactory, AppianWayConfig appianWayConfig, ForecastWorkbookMapper forecastWorkbookMapper, ErrorMessagesService errorMessagesService) {
        this.dynamoDropOffQueue = dynamoDropOffQueue;
        this.objectMapper = objectMapper;
        this.txTracker = txTracker;
        this.idFactory = idFactory;
        this.appianWayConfig = appianWayConfig;
        this.forecastWorkbookMapper = forecastWorkbookMapper;
        this.errorMessagesService = errorMessagesService;
    }

    /**
     * @param metaData
     * @param tenantContext
     * @param workbook
     * @return batch size
     */
    BatchWorkResult forecastsBatchWork(MetaData metaData, TenantContext tenantContext, ExcelWorkbook workbook) {
        log.info("Started importing cfast forecasts.");
        List<ProcessedRecord<MultiForecast>> processedRecords = forecastWorkbookMapper.map(tenantContext, workbook);

        List<String> rowErrors = collectProcessingErrors(tenantContext, processedRecords);

        if (rowErrors.isEmpty()) {
            List<Forecast> forecasts = processedRecords.stream()
                    .flatMap(record -> record.getBean().toSingleWeekForecasts().stream())
                    .peek(forecast -> forecast.setUniqueId(idFactory.get()))
                    .collect(toList());
            forecasts.forEach(item -> processSuccess(tenantContext, metaData, item));
            log.info("Done importing cfast forecasts.");
            return BatchWorkResult.builder()
                    .isSuccessful(true)
                    .batchSize(forecasts.size())
                    .build();
        } else {
            rowErrors.forEach(err -> processFailure(metaData, err));
            log.info("Done logging cfast forecasts import errors.");
            return BatchWorkResult.builder()
                    .isSuccessful(false)
                    .batchSize(rowErrors.size())
                    .build();
        }
    }


    private List<String> collectProcessingErrors(TenantContext tenantContext,
                                                 List<ProcessedRecord<MultiForecast>> processedMultiforecasts) {
        return processedMultiforecasts.stream()
                .filter(it -> !it.isValid())
                .sorted(Comparator.comparingInt(ProcessedRecord::getRowIndex))
                .flatMap(processedRecord ->
                        processedRecord.getErrors().stream()
                                .map(message -> errorMessagesService.formatError(tenantContext, message))
                                .map(message -> "Row " + processedRecord.getRowIndex() + ": " + message)

                ).collect(toList());
    }

    private void processSuccess(TenantContext tenantContext, MetaData workflow, Forecast forecast) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(Events.STATUS_SUCCESS)
                .build();
        txTracker.logStartDynamoWorkflow(dynamoMetadata);
        if (forecast.getQuantity() == 0) {
            QueueCommand.ForecastDeleteCommand deleteCommand = QueueCommand.ForecastDeleteCommand.builder()
                    .context(tenantContext)
                    .forecast(forecast)
                    .build();
            sendToQueue(dynamoMetadata, deleteCommand);
        } else {
            QueueCommand.ForecastSaveCommand saveCommand = QueueCommand.ForecastSaveCommand.builder()
                    .context(tenantContext)
                    .forecast(forecast)
                    .build();
            sendToQueue(dynamoMetadata, saveCommand);
        }
    }

    private void processFailure(MetaData metaData, String error) {
        MetaData dynamoMetadata = new MetaData.Builder(metaData)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(metaData.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(Events.STATUS_FAILURE)
                .build();
        txTracker.logStartDynamoWorkflow(dynamoMetadata);
        String metaDataJson = toJson(dynamoMetadata);
        String pickUpQueue = metaData.getProjections().getOrDefault(AppianWayConstants.Token.PICK_UP_QUEUE, "");
        Event startRunEvent = txTracker.logStartRunEvent(dynamoMetadata, pickUpQueue, metaDataJson);
        txTracker.logFailCloseDynamoWorkflow(dynamoMetadata);
        txTracker.logDynamoFailCloseRun(dynamoMetadata, startRunEvent, metaDataJson, error);
    }

    private void sendToQueue(MetaData dynamoMetadata, QueueCommand command) {
        try {
            String commandJson = objectMapper.writeValueAsString(command);
            dynamoMetadata.getProjections().put(QueueCommand.COMMAND, commandJson);
            String metaData = objectMapper.writeValueAsString(dynamoMetadata);
            dynamoDropOffQueue.put(ImmutableQueueMessage.builder()
                    .body(metaData)
                    .build());
        } catch (JsonProcessingException e) {
            log.error("Unable to convert save command to json: " + command, e);
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error("Unable to send command to queue", e);
            throw e;
        }
    }

    private String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Unable to convert to json: " + object, e);
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error("Unable to send command to queue", e);
            throw e;
        }
    }
}
