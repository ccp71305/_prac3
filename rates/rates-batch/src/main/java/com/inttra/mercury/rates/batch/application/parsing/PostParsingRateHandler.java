package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.application.spy.RateSpyFormatter;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.appianway.SimpleTxTracking;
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
    private static final String UNKNOWN_FILENAME = "UNKNOWN_FILENAME";

    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;
    private final Clock clock;
    private final FilenamePrepender filenamePrepender;
    private final RateSpyFormatter rateSpyFormatter;
    private final SimpleTxTracking simpleTxTracking;

    @Inject
    PostParsingRateHandler(RatesPersistenceQueue ratesPersistenceQueue, RatesValidator ratesValidator,
                           IRateKeyFactory rateKeyFactory, Clock clock, SimpleTxTracking simpleTxTracking,
                           FilenamePrepender filenamePrepender, RateSpyFormatter rateSpyFormatter) {
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.ratesValidator = ratesValidator;
        this.rateKeyFactory = rateKeyFactory;
        this.clock = clock;
        this.simpleTxTracking = simpleTxTracking;
        this.filenamePrepender = filenamePrepender;
        this.rateSpyFormatter = rateSpyFormatter;
    }

    void handle(CanonicalRate canonicalRate, Spy spy, FileStorageItem fileStorageItem, MetaData workflow) {
        try {
            Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
            if (validated.isSuccess()) {
                onSuccess(canonicalRate, workflow, spy, fileStorageItem, validated);
            } else {
                onError(canonicalRate, workflow, spy, validated.getErrors());
            }
        } catch (Exception ex) {
            onError(canonicalRate, workflow, spy, Collections.singletonList("Unable to process rate: " + ex.getMessage()));
        }
    }

    private void onSuccess(CanonicalRate canonicalRate, MetaData workflow, Spy spy,
                           FileStorageItem fileStorageItem, Result<RateDataValidated> validated) {
        MetaData dynamoMetadata = simpleTxTracking.onSuccess(workflow);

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
                fileStorageItem.getOriginalFileName(), rateSpyFormatter.format(canonicalRate)));
    }

    private void onError(CanonicalRate canonicalRate, MetaData workflow, Spy spy, List<String> errors) {
        canonicalRate.onRateRejected(errors);
        String errorMessage = "ERR: " + filenamePrepender.prependFilename(
                workflow.getOriginalFilename().orElse(UNKNOWN_FILENAME), rateSpyFormatter.format(canonicalRate));
        simpleTxTracking.onError(workflow, Collections.singletonList(errorMessage));
        spy.obtainErrorData(errorMessage);
    }
}
