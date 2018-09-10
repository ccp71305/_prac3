package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateToCanonicalRateMapper;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class MaerskBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper;
    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;

    @Inject
    public MaerskBatchJob(FileStorage fileStorage, UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper,
                          RatesPersistenceQueue ratesPersistenceQueue, RatesValidator ratesValidator, IRateKeyFactory rateKeyFactory) {
        this.fileStorage = fileStorage;
        this.unresolvedRateToCanonicalRateMapper = unresolvedRateToCanonicalRateMapper;
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.ratesValidator = ratesValidator;
        this.rateKeyFactory = rateKeyFactory;
    }

    @Override
    public void start(FileStorageItem fileStorageItem) {
        String content = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());
        try (CsvReader csvReader = new CsvReader(content)) {
            UnresolvedRate unresolvedRate;
            while ((unresolvedRate = csvReader.readUnresolvedRate()) != null) {
                CanonicalRate canonicalRate = unresolvedRateToCanonicalRateMapper.map(unresolvedRate);
                Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
                if (validated.isSuccess()) {
                    canonicalRate.onRateDataValidated(validated.get());
                    canonicalRate.assignKeys(rateKeyFactory);
                    ratesPersistenceQueue.put(canonicalRate);
                    log.debug("Rate sent to persistence queue: {}.",
                            canonicalRate.getHashKey());
                } else {
                    canonicalRate.onRateRejected(validated.getErrors());
                    log.error("Rejected rate with errors: " + canonicalRate);
                }
            }
        } catch (Exception ex) {
            log.error("Unable to process import", ex);
            throw ex;
        }
    }
}
