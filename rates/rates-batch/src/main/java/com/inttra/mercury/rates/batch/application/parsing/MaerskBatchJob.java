package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateToCanonicalRateMapper;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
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
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Singleton
public class MaerskBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper;
    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;
    private final Clock clock;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
    public void start(FileStorageItem fileStorageItem, Spy spy) {
        spy.obtainDebugData("File download: " + fileStorageItem);
        String content = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());

        try (CsvReader csvReader = new CsvReader(content)) {
            spy.obtainDebugData("Resolving rates from file");

            while (csvReader.hasNext()) {
                UnresolvedRate unresolvedRate = csvReader.next();
                CanonicalRate canonicalRate = unresolvedRateToCanonicalRateMapper.map(unresolvedRate);
                spy.obtainDebugData(new StringBuilder()
                        .append("Parsed canonical rate with RateOnwer: ").append(canonicalRate.getRateOwner().getName())
                        .append("; EffectiveFrom: ").append(canonicalRate.getEffectiveFrom().format(FORMATTER))
                        .append("; EffectiveUntil: ").append(canonicalRate.getEffectiveUntil().format(FORMATTER))
                        .append("; Origin: ").append(canonicalRate.getOrigin().getUnloCode())
                        .append("; Destination: ").append(canonicalRate.getDestination().getUnloCode()).toString());

                Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);

                if (validated.isSuccess()) {
                    canonicalRate.onRateDataValidated(validated.get());
                    canonicalRate.assignKeys(rateKeyFactory);
                    spy.obtainDebugData(new StringBuilder().append("Assigned keys: ")
                            .append("[hashKey: ").append(canonicalRate.getHashKey())
                            .append(", searchHashKey: ").append(canonicalRate.getSearchHashKey())
                            .append(", searchRangeKey: ").append(canonicalRate.getSearchRangeKey())
                            .append("]")
                            .toString());

                    QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                            .canonicalRate(canonicalRate)
                            .commandTrigger(QueueCommand.CommandTrigger.FILE)
                            .byFilename(fileStorageItem.getOriginalFileName())
                            .created(LocalDateTime.now(clock))
                            .build();

                    spy.obtainDebugData("Sending rate to persistence queue");
                    ratesPersistenceQueue.put(rateSaveCommand);
                } else {
                    canonicalRate.onRateRejected(validated.getErrors());
                    spy.obtainErrorData("Rate validation errors: [" + String.join(", ", validated.getErrors()) + "]");
                }
            }
        } catch (Exception ex) {
            spy.obtainErrorData("Error during processing", ex);
        }
    }
}
