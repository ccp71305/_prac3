package com.inttra.mercury.rates.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import com.inttra.mercury.rates.batch.application.format.detection.CompositeFormatDetector;
import com.inttra.mercury.rates.batch.application.parsing.BatchJobFactory;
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

    public void process(FileStorageItem fileStorageItem, Spy spy) {
        CarrierSpecificFormat format = formatDetector.detect(fileStorageItem);
        spy.obtainInfoData("Format detected: " + format);

        spy.obtainDebugData("File processing started");
        batchJobFactory.newJob(format).start(fileStorageItem, spy);
    }
}
