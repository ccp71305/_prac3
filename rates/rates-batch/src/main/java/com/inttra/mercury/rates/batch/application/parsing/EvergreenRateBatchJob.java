package com.inttra.mercury.rates.batch.application.parsing;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.evergreen.CompanyNameExtractor;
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
    private final CompanyNameExtractor companyNameExtractor;

    @Inject
    public EvergreenRateBatchJob(FileStorage fileStorage, XmlMapper xmlMapper, RateToCanonicalMapper rateToCanonicalMapper,
                                 PostParsingRateHandler postParsingRateHandler, CompanyNameExtractor companyNameExtractor) {
        this.fileStorage = fileStorage;
        this.xmlMapper = xmlMapper;
        this.rateToCanonicalMapper = rateToCanonicalMapper;
        this.postParsingRateHandler = postParsingRateHandler;
        this.companyNameExtractor = companyNameExtractor;
    }

    @Override
    public void start(FileStorageItem fileStorageItem, Spy spy) {
        try {
            List<CanonicalRate> canonicalRates = getCanonicalRates(fileStorageItem, spy);

            for (CanonicalRate canonicalRate : canonicalRates) {
                postParsingRateHandler.handle(canonicalRate, spy, fileStorageItem);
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
            String filename = fileStorageItem.getOriginalFileName();
            return rates.getRateItem().stream()
                    .map(rate -> {
                        rate.getRateOwner().setName(companyNameExtractor.extractCompanyNameFromFileName(filename).orElse(""));
                        return rate;
                    })
                    .map(rateToCanonicalMapper)
                    .collect(Collectors.toList());
        } catch (IOException ex) {
            spy.obtainErrorData("Error reading rates xml", ex);
            throw new UncheckedIOException(ex);
        }
    }

}
