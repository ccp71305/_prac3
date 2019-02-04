package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.AddonSpyFormater;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.validation.AddonDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.AddonValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IAddonKeyFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Singleton
public class PostParsingAddonHandler {
    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final AddonValidator addonValidator;
    private final IAddonKeyFactory addonKeyFactory;
    private final Clock clock;
    private final AddonSpyFormater spyFormater;

    @Inject
    PostParsingAddonHandler(RatesPersistenceQueue ratesPersistenceQueue, AddonValidator addonValidator,
                            IAddonKeyFactory addonKeyFactory, Clock clock, AddonSpyFormater spyFormater) {
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.addonValidator = addonValidator;
        this.addonKeyFactory = addonKeyFactory;
        this.clock = clock;
        this.spyFormater = spyFormater;
    }

    void handle(CanonicalAddon canonicalAddon, Spy spy, FileStorageItem fileStorageItem) {
        try {
            Result<AddonDataValidated> validated = addonValidator.validate(canonicalAddon);
            if (validated.isSuccess()) {
                onSuccess(canonicalAddon, spy, fileStorageItem, validated);
            } else {
                onError(canonicalAddon, spy, validated.getErrors());
            }
        } catch (Exception ex) {
            onError(canonicalAddon, spy, Collections.singletonList("Unable to process rate: " + ex.getMessage()));
        }
    }

    private void onSuccess(CanonicalAddon canonicalAddon, Spy spy, FileStorageItem fileStorageItem, Result<AddonDataValidated> validated) {
        canonicalAddon.onAddonDataValidated(validated.get());
        canonicalAddon.assignKeys(addonKeyFactory);

        QueueCommand.CanonicalAddonSaveCommand rateSaveCommand = QueueCommand.CanonicalAddonSaveCommand.builder()
                .canonicalAddon(canonicalAddon)
                .commandTrigger(QueueCommand.CommandTrigger.FILE)
                .byFilename(fileStorageItem.getOriginalFileName())
                .created(LocalDateTime.now(clock))
                .build();

        ratesPersistenceQueue.put(rateSaveCommand);
        spy.obtainInfoData("OK: " + spyFormater.formatItem(canonicalAddon));
    }

    private void onError(CanonicalAddon canonicalAddon, Spy spy, List<String> errors) {
        canonicalAddon.onAddonRejected(errors);
        spy.obtainErrorData("ERR: " + spyFormater.formatItem(canonicalAddon));
    }
}
