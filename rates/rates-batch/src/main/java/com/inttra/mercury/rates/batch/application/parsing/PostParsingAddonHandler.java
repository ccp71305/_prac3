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
import com.inttra.mercury.rates.batch.application.spy.AddonSpyFormatter;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.appianway.RatesAppianWayConfig;
import com.inttra.mercury.rates.batch.infrastructure.appianway.TxTracking;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.validation.AddonDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.AddonValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IAddonKeyFactory;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class PostParsingAddonHandler {
    private static final String DELIMITER = ", ";
    private static final String UNKNOWN_FILENAME = "UNKNOWN_FILENAME";

    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final AddonValidator addonValidator;
    private final IAddonKeyFactory addonKeyFactory;
    private final Clock clock;
    private final AddonSpyFormatter spyFormater;
    private final TxTracking txTracking;
    private final ObjectMapper objectMapper;
    private final RatesAppianWayConfig appianWayConfig;
    private final IdFactory idFactory;
    private final FilenamePrepender filenamePrepender;

    @Inject
    PostParsingAddonHandler(RatesPersistenceQueue ratesPersistenceQueue, AddonValidator addonValidator,
                            IAddonKeyFactory addonKeyFactory, Clock clock, AddonSpyFormatter spyFormater,
                            TxTracking txTracking, ObjectMapper objectMapper, RatesAppianWayConfig appianWayConfig,
                            IdFactory idFactory, FilenamePrepender filenamePrepender) {
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.addonValidator = addonValidator;
        this.addonKeyFactory = addonKeyFactory;
        this.clock = clock;
        this.spyFormater = spyFormater;
        this.txTracking = txTracking;
        this.objectMapper = objectMapper;
        this.appianWayConfig = appianWayConfig;
        this.idFactory = idFactory;
        this.filenamePrepender = filenamePrepender;
    }

    void handle(CanonicalAddon canonicalAddon, Spy spy, FileStorageItem fileStorageItem, MetaData workflow) {
        try {
            Result<AddonDataValidated> validated = addonValidator.validate(canonicalAddon);
            if (validated.isSuccess()) {
                onSuccess(canonicalAddon, workflow, spy, fileStorageItem, validated);
            } else {
                onError(canonicalAddon, workflow, spy, validated.getErrors());
            }
        } catch (Exception ex) {
            onError(canonicalAddon, workflow, spy, Collections.singletonList("Unable to process rate: " + ex.getMessage()));
        }
    }

    private void onSuccess(CanonicalAddon canonicalAddon, MetaData workflow, Spy spy,
                           FileStorageItem fileStorageItem, Result<AddonDataValidated> validated) {
        MetaData dynamoMetadata = new MetaData.Builder(workflow)
                .setWorkflowId(idFactory.get())
                .setParentWorkflowId(workflow.getWorkflowId())
                .setComponent(appianWayConfig.getComponentName())
                .setExitStatus(AppianWayConstants.Events.STATUS_SUCCESS)
                .build();
        txTracking.logStartDynamoWorkflow(dynamoMetadata);

        canonicalAddon.onAddonDataValidated(validated.get());
        canonicalAddon.assignKeys(addonKeyFactory);

        QueueCommand.CanonicalAddonSaveCommand rateSaveCommand = QueueCommand.CanonicalAddonSaveCommand.builder()
                .canonicalAddon(canonicalAddon)
                .commandTrigger(QueueCommand.CommandTrigger.FILE)
                .byFilename(fileStorageItem.getOriginalFileName())
                .created(LocalDateTime.now(clock))
                .build();

        ratesPersistenceQueue.put(dynamoMetadata, rateSaveCommand);
        spy.obtainInfoData("OK: " + filenamePrepender.prependFilename(
                fileStorageItem.getOriginalFileName(), spyFormater.formatItem(canonicalAddon)));
    }

    private void onError(CanonicalAddon canonicalAddon, MetaData workflow, Spy spy, List<String> errors) {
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

        canonicalAddon.onAddonRejected(errors);
        spy.obtainErrorData("ERR: " + filenamePrepender.prependFilename(
                workflow.getOriginalFilename().orElse(UNKNOWN_FILENAME), spyFormater.formatItem(canonicalAddon)));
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
