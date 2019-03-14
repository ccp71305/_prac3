package com.inttra.mercury.rates.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import com.inttra.mercury.rates.batch.application.format.detection.CompositeFormatDetector;
import com.inttra.mercury.rates.batch.application.parsing.BatchJobFactory;
import com.inttra.mercury.rates.batch.application.txtracking.BatchWorkResult;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class RatesFileProcessor {
    private final CompositeFormatDetector formatDetector;
    private final BatchJobFactory batchJobFactory;

    @Inject
    public RatesFileProcessor(CompositeFormatDetector formatDetector, BatchJobFactory batchJobFactory) {
        this.formatDetector = formatDetector;
        this.batchJobFactory = batchJobFactory;
    }

    BatchWorkResult process(FileStorageItem fileStorageItem, Spy spy, MetaData workflow) {
        CarrierSpecificFormat format = formatDetector.detect(fileStorageItem);
        spy.obtainInfoData("Format detected: " + format);

        return batchJobFactory.newJob(format).start(fileStorageItem, spy, workflow);
    }
}
