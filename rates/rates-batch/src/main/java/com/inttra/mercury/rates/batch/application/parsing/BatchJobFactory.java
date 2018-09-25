package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class BatchJobFactory {
    private final MaerskBatchJob maerskBatchJob;
    private final EvergreenRateBatchJob evergreenRateBatchJob;

    @Inject
    public BatchJobFactory(MaerskBatchJob maerskBatchJob, EvergreenRateBatchJob evergreenRateBatchJob) {
        this.maerskBatchJob = maerskBatchJob;
        this.evergreenRateBatchJob = evergreenRateBatchJob;
    }

    public BatchJob newJob(CarrierSpecificFormat format) {
        switch (format) {
            case MAERSK_CSV:
                log.info("Maersk CSV format of inbound file detected.");
                return maerskBatchJob;
            case EVERGREEN_XML:
                log.info("Evergreen Rates XML format of inbound file detected.");
                return evergreenRateBatchJob;
            case EVERGREEN_ADDON_XML:
                log.info("Evergreen Addons XML format of inbound file detected.");
                break;
            default: {
                log.info("Unsupported format of inbound file.");
            }
        }
        return (fileItem, spy) -> spy.obtainInfoData("Skip job for " + fileItem);
    }
}
