package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class BatchJobFactory {
    private final MaerskBatchJob maerskBatchJob;

    @Inject
    public BatchJobFactory(MaerskBatchJob maerskBatchJob) {
        this.maerskBatchJob = maerskBatchJob;
    }

    public BatchJob newJob(CarrierSpecificFormat format) {
        switch (format) {
            case MAERSK_CSV:
                log.info("Maersk CSV format of inbound file detected.");
                return maerskBatchJob;
            case EVERGREEN_XML:
                log.info("Evergreen XML format of inbound file detected.");
                break;
            default: {
                log.info("Unsupported format of inbound file.");
            }
        }
        return (fileItem, logger) -> logger.addInfoLog("Skip job for " + fileItem);
    }
}
