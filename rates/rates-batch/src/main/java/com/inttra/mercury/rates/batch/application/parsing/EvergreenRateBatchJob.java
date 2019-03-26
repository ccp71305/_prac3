package com.inttra.mercury.rates.batch.application.parsing;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.application.txtracking.BatchWorkResult;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.api.v1.Rates;
import com.inttra.mercury.rates.commons.application.RateToCanonicalMapper;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class EvergreenRateBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final XmlMapper xmlMapper;
    private final RateToCanonicalMapper rateToCanonicalMapper;
    private final PostParsingRateHandler postParsingRateHandler;
    private final FilenamePrepender filenamePrepender;

    @Inject
    public EvergreenRateBatchJob(FileStorage fileStorage, XmlMapper xmlMapper, RateToCanonicalMapper rateToCanonicalMapper,
                                 PostParsingRateHandler postParsingRateHandler, FilenamePrepender filenamePrepender) {
        this.fileStorage = fileStorage;
        this.xmlMapper = xmlMapper;
        this.rateToCanonicalMapper = rateToCanonicalMapper;
        this.postParsingRateHandler = postParsingRateHandler;
        this.filenamePrepender = filenamePrepender;
    }

    @Override
    public BatchWorkResult start(FileStorageItem fileStorageItem, Spy spy, MetaData workflow) {
        try {
            List<CanonicalRate> canonicalRates = getCanonicalRates(fileStorageItem, spy);

            for (CanonicalRate canonicalRate : canonicalRates) {
                postParsingRateHandler.handle(canonicalRate, spy, fileStorageItem, workflow);
            }

            return BatchWorkResult.builder()
                    .isSuccessful(true)
                    .batchSize(canonicalRates.size())
                    .build();
        } catch (Exception ex) {
            spy.obtainErrorData("ERR: " + filenamePrepender.prependFilename(
                    fileStorageItem.getOriginalFileName(), "could not process evergreen rates file"), ex);
            return BatchWorkResult.failure();
        }
    }

    private List<CanonicalRate> getCanonicalRates(FileStorageItem fileStorageItem, Spy spy) {
        try {
            spy.obtainDebugData("File download: " + fileStorageItem);
            String ratesXml = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());
            Rates rates = xmlMapper.readValue(ratesXml, Rates.class);
            return rates.getRateItem().stream().map(rateToCanonicalMapper).collect(Collectors.toList());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

}
