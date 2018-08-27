package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.application.parsing.CarrierSpecificFormat;
import com.inttra.mercury.rates.api.application.parsing.CompositeFormatDetector;
import com.inttra.mercury.rates.api.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class RatesFileProcessor {
    private final CompositeFormatDetector formatDetector;

    @Inject
    public RatesFileProcessor(CompositeFormatDetector formatDetector) {
        this.formatDetector = formatDetector;
    }

    public void process(FileStorageItem fileStorageItem) {
        CarrierSpecificFormat format = formatDetector.detect(fileStorageItem);
        switch (format) {
            case MAERSK_CSV:
                log.info("Maersk CSV format of inbound file detected: {}", fileStorageItem);
                break;
            case EVERGREEN_XML:
                log.info("Evergreen XML format of inbound file detected: {}", fileStorageItem);
                break;
            default: {
                log.info("Unsupported format of inbound file: {}", fileStorageItem);
            }
        }
    }
}
