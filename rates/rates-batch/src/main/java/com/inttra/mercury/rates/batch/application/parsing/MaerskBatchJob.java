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
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.inttra.mercury.rates.commons.domain.model.ChargeCodes.BAS;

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
                Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);

                if (validated.isSuccess()) {
                    canonicalRate.onRateDataValidated(validated.get());
                    canonicalRate.assignKeys(rateKeyFactory);
                    spy.obtainInfoData("OK: " + spyReportItem(canonicalRate));

                    QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                            .canonicalRate(canonicalRate)
                            .commandTrigger(QueueCommand.CommandTrigger.FILE)
                            .byFilename(fileStorageItem.getOriginalFileName())
                            .created(LocalDateTime.now(clock))
                            .build();

                    ratesPersistenceQueue.put(rateSaveCommand);
                } else {
                    canonicalRate.onRateRejected(validated.getErrors());
                    spy.obtainErrorData("ERR: " + spyReportItem(canonicalRate));
                }
            }
        } catch (Exception ex) {
            spy.obtainErrorData("Error during processing", ex);
        }
    }

    private String spyReportItem(CanonicalRate canonicalRate) {
        List<String> rejectionReasons = canonicalRate.getRejectionReasons();
        if (rejectionReasons != null && !rejectionReasons.isEmpty()) {
            return logKey(canonicalRate) + ", reasons: [" + String.join(", ", rejectionReasons) + "]";
        } else {
            return logKey(canonicalRate);
        }
    }

    private String logKey(CanonicalRate canonicalRate) {
        StringBuilder stringBuilder = new StringBuilder();
        if (canonicalRate.getRateOwner() != null) {
            stringBuilder.append(canonicalRate.getRateOwner().getGlobalParentId()).append(" - ");
        }
        if (canonicalRate.getCarrier() != null) {
            stringBuilder.append(canonicalRate.getCarrier().getScac()).append(" - ");
        }
        if (canonicalRate.getOrigin() != null) {
            stringBuilder.append(canonicalRate.getOrigin().getUnloCode()).append(" > ");
        }
        if (canonicalRate.getDestination() != null) {
            stringBuilder.append(canonicalRate.getDestination().getUnloCode()).append(" ");
        }
        if (canonicalRate.getEffectiveFrom() != null) {
            stringBuilder.append(canonicalRate.getEffectiveFrom().format(FORMATTER)).append("-");
        }
        if (canonicalRate.getEffectiveUntil() != null) {
            stringBuilder.append(canonicalRate.getEffectiveUntil().format(FORMATTER)).append(" cost=");
        }
        if (canonicalRate.getCharges() != null) {
            stringBuilder.append(" BAS ").append(canonicalRate.getCharges().stream()
                    .filter(charge -> BAS.name().equals(charge.getCode()))
                    .findFirst()
                    .map(CanonicalCharge::getCost)
                    .map(Money::getAmount)
                    .orElse(null));
        }
        return stringBuilder.toString();
    }
}
