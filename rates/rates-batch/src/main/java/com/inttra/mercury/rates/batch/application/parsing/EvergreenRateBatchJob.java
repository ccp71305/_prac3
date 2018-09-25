package com.inttra.mercury.rates.batch.application.parsing;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.persistence.RatesPersistenceQueue;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.api.v1.Rates;
import com.inttra.mercury.rates.commons.application.RateToCanonicalMapper;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class EvergreenRateBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final XmlMapper xmlMapper;
    private final RateToCanonicalMapper rateToCanonicalMapper;
    private final RatesPersistenceQueue ratesPersistenceQueue;
    private final RatesValidator ratesValidator;
    private final IRateKeyFactory rateKeyFactory;
    private final Clock clock;

    @Inject
    public EvergreenRateBatchJob(FileStorage fileStorage, XmlMapper xmlMapper, RateToCanonicalMapper rateToCanonicalMapper,
                                 RatesPersistenceQueue ratesPersistenceQueue, RatesValidator ratesValidator,
                                 IRateKeyFactory rateKeyFactory, Clock clock) {
        this.fileStorage = fileStorage;
        this.xmlMapper = xmlMapper;
        this.rateToCanonicalMapper = rateToCanonicalMapper;
        this.ratesPersistenceQueue = ratesPersistenceQueue;
        this.ratesValidator = ratesValidator;
        this.rateKeyFactory = rateKeyFactory;
        this.clock = clock;
    }

    @Override
    public void start(FileStorageItem fileStorageItem, Spy spy) {
        try {
            List<CanonicalRate> canonicalRates = getCanonicalRates(fileStorageItem, spy);

            for (CanonicalRate canonicalRate : canonicalRates) {
                Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
                if (validated.isSuccess()) {
                    canonicalRate.onRateDataValidated(validated.get());
                    canonicalRate.assignKeys(rateKeyFactory);
                    spy.obtainInfoData("OK: " + spy.formatReportItem(canonicalRate));

                    QueueCommand.CanonicalRateSaveCommand rateSaveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                            .canonicalRate(canonicalRate)
                            .commandTrigger(QueueCommand.CommandTrigger.FILE)
                            .byFilename(fileStorageItem.getOriginalFileName())
                            .created(LocalDateTime.now(clock))
                            .build();

                    ratesPersistenceQueue.put(rateSaveCommand);
                } else {
                    canonicalRate.onRateRejected(validated.getErrors());
                    spy.obtainErrorData("ERR: " + spy.formatReportItem(canonicalRate));
                }
            }
        } catch (Exception ex) {
            spy.obtainErrorData("Error processing rates", ex);
        }
    }

    private List<CanonicalRate> getCanonicalRates(FileStorageItem fileStorageItem, Spy spy) {
        try {
            spy.obtainDebugData("File download: " + fileStorageItem);
            String ratesXml = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());
            Rates rates = xmlMapper.readValue(ratesXml, Rates.class);
            return rates.getRateItem().stream()
                    .map(rateToCanonicalMapper)
                    .collect(Collectors.toList());
        } catch (IOException ex) {
            spy.obtainErrorData("Error reading rates xml", ex);
            throw new UncheckedIOException(ex);
        }
    }

}
