package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateToCanonicalRateMapper;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.InformationLogger;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Singleton
public class MaerskBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper;
    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;
    private final Clock clock;

    @Inject
    public MaerskBatchJob(FileStorage fileStorage, UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper,
                          RatesPersistenceQueue ratesPersistenceQueue, RatesValidator ratesValidator,
                          IRateKeyFactory rateKeyFactory, Clock clock) {
        this.fileStorage = fileStorage;
        this.unresolvedRateToCanonicalRateMapper = unresolvedRateToCanonicalRateMapper;
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.ratesValidator = ratesValidator;
        this.rateKeyFactory = rateKeyFactory;
        this.clock = clock;
    }

    @Override
    public void start(FileStorageItem fileStorageItem, InformationLogger logger) {
        logger.addDebugLog("File download started: " + fileStorageItem);
        String content = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());
        logger.addDebugLog("File content: " + content);

        try (CsvReader csvReader = new CsvReader(content)) {
            while (csvReader.hasNext()) {
                UnresolvedRate unresolvedRate = csvReader.next();
                logger.addDebugLog("Unresolved rate: " + unresolvedRate);

                CanonicalRate canonicalRate = unresolvedRateToCanonicalRateMapper.map(unresolvedRate);
                logger.addDebugLog("CanonicalRate from unresolved: " + canonicalRate);

                Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
                if (validated.isSuccess()) {
                    logger.addInfoLog("Rate validation success");
                } else {
                    logger.addErrorLog("Rate validation errors: " + validated.getErrors().stream().collect(Collectors.joining("\n")));
                }

                if (validated.isSuccess()) {
                    canonicalRate.onRateDataValidated(validated.get());
                    logger.addDebugLog("Assigning keys to rate before storing to database");
                    canonicalRate.assignKeys(rateKeyFactory);
                    logger.addDebugLog(new StringBuilder()
                            .append("Assigned hashKey: ")
                            .append(canonicalRate.getHashKey())
                            .append("\nAssigned searchHashKey: ")
                            .append(canonicalRate.getSearchHashKey())
                            .append("\nAssigned searchRangeKey: ")
                            .append(canonicalRate.getSearchRangeKey())
                            .toString());

                    QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                            .canonicalRate(canonicalRate)
                            .commandTrigger(QueueCommand.CommandTrigger.FILE)
                            .byFilename(fileStorageItem.getOriginalFileName())
                            .created(LocalDateTime.now(clock))
                            .build();
                    logger.addDebugLog("Created save command: " + rateSaveCommand);

                    logger.addDebugLog("Sending rate to persistence queue with hashKey: " + canonicalRate.getHashKey());
                    ratesPersistenceQueue.put(rateSaveCommand);
                } else {
                    canonicalRate.onRateRejected(validated.getErrors());
                    logger.addErrorLog("Rejected rate with errors: " + canonicalRate);
                }
            }
        } catch (Exception ex) {
            logger.addErrorLog("Unable to process import", ex);
        }
    }
}
