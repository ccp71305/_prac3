package com.inttra.mercury.selfservicereportsengine.engine.common;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import jakarta.validation.Valid;


public class ProcessorConfiguration {

    @Valid
    @Getter
    @Setter
    private int reportRequestPollingIntervalInSeconds = 30;

    @Valid
    @Getter
    @NonNull
    @Setter
    private int processingQueueSize = 15;

    @Valid
    @NonNull
    @Getter
    @Setter
    private int numberOfThreadsMin;

    @Valid
    @NonNull
    @Getter
    @Setter
    private int numberOfThreadsMax;

    @Valid
    @NonNull
    @Getter
    @Setter
    private int numberOfRecordsPerBatch = 50;

    @Valid
    @Getter
    @Setter
    private int deleteFileAfterIntervalInSeconds = 600;


    @Valid
    @Getter
    @Setter
    private int deleteFileProcessIntervalInSeconds = 60;
}
