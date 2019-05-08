package com.inttra.mercury.cfast.batch.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.queue.DropOffQueue;
import com.inttra.atlantida.queue.ImmutableQueueMessage;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.supply.ExcelRowToSupplyMapper;
import com.inttra.mercury.cam.excel.supply.SupplyExcelRow;
import com.inttra.mercury.cam.excel.supply.SupplyRecordParser;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyFactory;
import com.inttra.mercury.cfast.batch.infrastructure.configs.AppianWayConfig;
import com.inttra.mercury.cfast.batch.infrastructure.modules.Bindings;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.atlantida.appianway.AppianWayConstants.Events;
import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
public class SupplyMappingProcessor {
    private final DropOffQueue dynamoDropOffQueue;
    private final ObjectMapper objectMapper;
    private final TxTracker txTracker;
    private final IdFactory idFactory;
    private final AppianWayConfig appianWayConfig;
    private final ExcelRowToSupplyMapper rowToSupplyMapper;
    private final ErrorMessagesService errorMessagesService;
    private final SupplyFactory supplyFactory;
    private final SupplyRecordParser supplyRecordParser = new SupplyRecordParser();

    @Inject
    public SupplyMappingProcessor(@Bindings.DynamoDropOffQueue DropOffQueue dynamoDropOffQueue,
                                  ObjectMapper objectMapper, TxTracker txTracker, IdFactory idFactory,
                                  AppianWayConfig appianWayConfig, ExcelRowToSupplyMapper rowToSupplyMapper, ErrorMessagesService errorMessagesService, SupplyFactory supplyFactory) {
        this.dynamoDropOffQueue = dynamoDropOffQueue;
        this.objectMapper = objectMapper;
        this.txTracker = txTracker;
        this.idFactory = idFactory;
        this.appianWayConfig = appianWayConfig;
        this.rowToSupplyMapper = rowToSupplyMapper;
        this.errorMessagesService = errorMessagesService;
        this.supplyFactory = supplyFactory;
    }

    /**
     * @param metaData
     * @param tenantContext
     * @param workbook
     * @return batch size
     */
    BatchWorkResult supplyBatchWork(MetaData metaData, TenantContext tenantContext, ExcelWorkbook workbook) {
        log.info("Started importing cfast supplies.");
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        ExcelRow weeksRow = excelRows.get(0);
        ExcelRow headersRow = excelRows.get(1);
        List<ExcelRow> multiSupplyRows = excelRows.subList(2, excelRows.size());

        List<ProcessedRecord<SupplyExcelRow>> parsedRecordsList = parseRows(weeksRow, headersRow, multiSupplyRows);
        List<String> rowErrors = collectRowErrors(tenantContext, parsedRecordsList);
        if (!rowErrors.isEmpty()) {
            rowErrors.forEach(error -> processFailure(metaData, error));
            return BatchWorkResult.builder()
                    .batchSize(rowErrors.size())
                    .isSuccessful(false)
                    .build();
        }

        List<ProcessedRecord<MultiSupply>> multiSupplies = getMultiSupplies(tenantContext, parsedRecordsList);
        rowErrors = collectRowErrors(tenantContext, multiSupplies);
        if (!rowErrors.isEmpty()) {
            rowErrors.forEach(error -> processFailure(metaData, error));
            return BatchWorkResult.builder()
                    .batchSize(rowErrors.size())
                    .isSuccessful(false)
                    .build();
        }
        List<ProcessedRecord<Supply>> convertedMultiSupplies = toSupplies(tenantContext, multiSupplies);
        rowErrors = collectRowErrors(tenantContext, convertedMultiSupplies);
        if (rowErrors.isEmpty()) {
            List<Supply> supplyList = convertedMultiSupplies.stream()
                    .map(ProcessedRecord::getBean)
                    .collect(Collectors.toList());
            for (Supply supply : supplyList) {
                processSuccess(tenantContext, metaData, supply);
            }
            return BatchWorkResult.builder()
                    .isSuccessful(true)
                    .batchSize(supplyList.size())
                    .build();
        } else {
            rowErrors.forEach(error -> processFailure(metaData, error));
            return BatchWorkResult.builder()
                    .batchSize(rowErrors.size())
                    .isSuccessful(false)
                    .build();
        }
    }

    private void processSuccess(TenantContext tenantContext, MetaData workflow, Supply supply) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(Events.STATUS_SUCCESS)
                .build();
        txTracker.logStartDynamoWorkflow(dynamoMetadata);

        if (supply.getTeuQuantity() == 0) {
            QueueCommand.SupplyDeleteCommand supplyDeleteCommand = QueueCommand.SupplyDeleteCommand.builder()
                    .context(tenantContext)
                    .supply(supply)
                    .build();
            sendToQueue(dynamoMetadata, supplyDeleteCommand);
        } else {
            QueueCommand.SupplySaveCommand saveCommand = QueueCommand.SupplySaveCommand.builder()
                    .context(tenantContext)
                    .supply(supply)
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
        txTracker.logDynamoFailCloseRun(dynamoMetadata, startRunEvent, error);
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


    private List<ProcessedRecord<Supply>> toSupplies(TenantContext tenantContext,
                                                     List<ProcessedRecord<MultiSupply>> multiSupplies) {
        return multiSupplies.stream()
                .flatMap(multiRecord -> {
                    MultiSupply bean = multiRecord.getBean();
                    try {
                        List<Supply> supplies = supplyFactory.createSupplies(tenantContext, bean);
                        return supplies.stream().
                                map(supply ->
                                        new ProcessedRecord<>(multiRecord.getRowIndex(), supply, Collections.emptyList()));
                    } catch (ValidationException e) {
                        List<ErrorString> errorStrings = e.getErrors().stream()
                                .map(ErrorString::wrap)
                                .collect(Collectors.toList());
                        return Stream.of(new ProcessedRecord<Supply>(multiRecord.getRowIndex(), null, errorStrings));
                    }
                })
                .collect(toList());
    }

    private List<ProcessedRecord<MultiSupply>> getMultiSupplies(TenantContext tenantContext, List<ProcessedRecord<SupplyExcelRow>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .map(record -> rowToSupplyMapper.convert(tenantContext, record))
                .collect(toList());
    }

    private List<ProcessedRecord<SupplyExcelRow>> parseRows(ExcelRow weeksRow, ExcelRow headersRow, List<ExcelRow> multiSupplyRows) {
        return multiSupplyRows.stream()
                .map(valueRow -> supplyRecordParser.parse(weeksRow, headersRow, valueRow))
                .collect(toList());
    }

    private <T> List<String> collectRowErrors(TenantContext context, List<ProcessedRecord<T>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .filter(record -> !record.isValid())
                .flatMap(processedRecord ->
                        processedRecord.getErrors().stream()
                                .map(message -> errorMessagesService.formatError(context, message))
                                .map(message -> "Row " + processedRecord.getRowIndex() + ": " + message)
                ).collect(toList());
    }
}
