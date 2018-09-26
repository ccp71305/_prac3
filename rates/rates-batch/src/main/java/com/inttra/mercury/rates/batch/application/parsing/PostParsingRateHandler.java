package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Singleton
public class PostParsingRateHandler {
    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;
    private final Clock clock;

    @Inject
    PostParsingRateHandler(RatesPersistenceQueue ratesPersistenceQueue, RatesValidator ratesValidator,
                           IRateKeyFactory rateKeyFactory, Clock clock) {
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.ratesValidator = ratesValidator;
        this.rateKeyFactory = rateKeyFactory;
        this.clock = clock;
    }

    void handle(CanonicalRate canonicalRate, Spy spy, FileStorageItem fileStorageItem) {
        try {
            Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
            if (validated.isSuccess()) {
                onSuccess(canonicalRate, spy, fileStorageItem, validated);
            } else {
                onError(canonicalRate, spy, validated.getErrors());
            }
        } catch (Exception ex) {
            onError(canonicalRate, spy, Collections.singletonList("Unable to process rate: " + ex.getMessage()));
        }
    }

    private void onSuccess(CanonicalRate canonicalRate, Spy spy, FileStorageItem fileStorageItem, Result<RateDataValidated> validated) {
        canonicalRate.onRateDataValidated(validated.get());
        canonicalRate.assignKeys(rateKeyFactory);

        QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                .canonicalRate(canonicalRate)
                .commandTrigger(QueueCommand.CommandTrigger.FILE)
                .byFilename(fileStorageItem.getOriginalFileName())
                .created(LocalDateTime.now(clock))
                .build();

        ratesPersistenceQueue.put(rateSaveCommand);
        spy.obtainInfoData("OK: " + spy.formatReportItem(canonicalRate));
    }

    private void onError(CanonicalRate canonicalRate, Spy spy, List<String> errors) {
        canonicalRate.onRateRejected(errors);
        spy.obtainErrorData("ERR: " + spy.formatReportItem(canonicalRate));
    }
}
