package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.application.spy.AddonSpyFormatter;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.appianway.SimpleTxTracking;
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
    private static final String UNKNOWN_FILENAME = "UNKNOWN_FILENAME";

    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final AddonValidator addonValidator;
    private final IAddonKeyFactory addonKeyFactory;
    private final Clock clock;
    private final AddonSpyFormatter spyFormatter;
    private final SimpleTxTracking simpleTxTracking;
    private final FilenamePrepender filenamePrepender;

    @Inject
    PostParsingAddonHandler(RatesPersistenceQueue ratesPersistenceQueue, AddonValidator addonValidator,
                            IAddonKeyFactory addonKeyFactory, Clock clock, AddonSpyFormatter spyFormatter,
                            SimpleTxTracking simpleTxTracking, FilenamePrepender filenamePrepender) {
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.addonValidator = addonValidator;
        this.addonKeyFactory = addonKeyFactory;
        this.clock = clock;
        this.spyFormatter = spyFormatter;
        this.simpleTxTracking = simpleTxTracking;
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
        MetaData dynamoMetadata = simpleTxTracking.onSuccess(workflow);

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
                fileStorageItem.getOriginalFileName(), spyFormatter.formatItem(canonicalAddon)));
    }

    private void onError(CanonicalAddon canonicalAddon, MetaData workflow, Spy spy, List<String> errors) {
        canonicalAddon.onAddonRejected(errors);
        String errorMessage = "ERR: " + filenamePrepender.prependFilename(
                workflow.getOriginalFilename().orElse(UNKNOWN_FILENAME), spyFormatter.formatItem(canonicalAddon));
        simpleTxTracking.onError(workflow, Collections.singletonList(errorMessage));
        spy.obtainErrorData(errorMessage);
    }
}
