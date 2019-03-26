package com.inttra.mercury.rates.batch.application.parsing;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.application.spy.RateSpyFormatter;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.appianway.RatesAppianWayConfig;
import com.inttra.mercury.rates.batch.infrastructure.appianway.TxTracking;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class PostParsingRateHandler {
    private static final String DELIMITER = ", ";
    private static final String UNKNOWN_FILENAME = "UNKNOWN_FILENAME";

    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;
    private final Clock clock;
    private final TxTracking txTracking;
    private final ObjectMapper objectMapper;
    private final RatesAppianWayConfig appianWayConfig;
    private final IdFactory idFactory;
    private final FilenamePrepender filenamePrepender;
    private final RateSpyFormatter rateSpyFormatter;

    @Inject
    PostParsingRateHandler(RatesPersistenceQueue ratesPersistenceQueue, RatesValidator ratesValidator,
                           IRateKeyFactory rateKeyFactory, Clock clock, TxTracking txTracking,
                           ObjectMapper objectMapper, RatesAppianWayConfig appianWayConfig, IdFactory idFactory,
                           FilenamePrepender filenamePrepender, RateSpyFormatter rateSpyFormatter) {
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.ratesValidator = ratesValidator;
        this.rateKeyFactory = rateKeyFactory;
        this.clock = clock;
        this.txTracking = txTracking;
        this.objectMapper = objectMapper;
        this.appianWayConfig = appianWayConfig;
        this.idFactory = idFactory;
        this.filenamePrepender = filenamePrepender;
        this.rateSpyFormatter = rateSpyFormatter;
    }

    void handle(CanonicalRate canonicalRate, Spy spy, FileStorageItem fileStorageItem, MetaData workflow) {
        try {
            Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
            if (validated.isSuccess()) {
                onSuccess(canonicalRate, workflow, spy, fileStorageItem, validated);
            } else {
                onError(canonicalRate, workflow,spy, validated.getErrors());
            }
        } catch (Exception ex) {
            onError(canonicalRate, workflow, spy, Collections.singletonList("Unable to process rate: " + ex.getMessage()));
        }
    }

    private void onSuccess(CanonicalRate canonicalRate, MetaData workflow, Spy spy,
                           FileStorageItem fileStorageItem, Result<RateDataValidated> validated) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(AppianWayConstants.Events.STATUS_SUCCESS)
                .build();
        txTracking.logStartDynamoWorkflow(dynamoMetadata);

        canonicalRate.onRateDataValidated(validated.get());
        canonicalRate.assignKeys(rateKeyFactory);

        QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                .canonicalRate(canonicalRate)
                .commandTrigger(QueueCommand.CommandTrigger.FILE)
                .byFilename(fileStorageItem.getOriginalFileName())
                .created(LocalDateTime.now(clock))
                .build();

        ratesPersistenceQueue.put(dynamoMetadata, rateSaveCommand);
        spy.obtainInfoData("OK: " + filenamePrepender.prependFilename(
                workflow.getOriginalFilename().get(), rateSpyFormatter.format(canonicalRate)));
    }

    private void onError(CanonicalRate canonicalRate, MetaData workflow, Spy spy, List<String> errors) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(AppianWayConstants.Events.STATUS_FAILURE)
                .build();
        txTracking.logStartDynamoWorkflow(dynamoMetadata);
        String metaDataJson = toJson(dynamoMetadata);
        String pickUpQueue = workflow.getProjections().getOrDefault(AppianWayConstants.Token.PICK_UP_QUEUE, "");
        Event startRunEvent = txTracking.logStartRunEvent(dynamoMetadata, pickUpQueue, metaDataJson);
        txTracking.logFailCloseDynamoWorkflow(dynamoMetadata);
        txTracking.logDynamoFailCloseRun(dynamoMetadata, startRunEvent, String.join(DELIMITER, errors));

        canonicalRate.onRateRejected(errors);
        spy.obtainErrorData("ERR: " + filenamePrepender.prependFilename(
                workflow.getOriginalFilename().orElse(UNKNOWN_FILENAME), rateSpyFormatter.format(canonicalRate)));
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
