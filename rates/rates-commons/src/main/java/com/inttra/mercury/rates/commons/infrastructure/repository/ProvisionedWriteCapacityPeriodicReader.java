package com.inttra.mercury.rates.commons.infrastructure.repository;

public class ProvisionedWriteCapacityPeriodicReader {
    private final Timer timer;
    private final ProvisionedWriteCapacityReader provisionedWriteCapacityReader;

    ProvisionedWriteCapacityPeriodicReader(
            Timer timer,
            ProvisionedWriteCapacityReader provisionedWriteCapacityReader) {
        this.timer = timer;
        this.provisionedWriteCapacityReader = provisionedWriteCapacityReader;
    }

    boolean hasChanged() {
        if (timer.hasExpired()) {
            timer.reset();
            return provisionedWriteCapacityReader.hasChanged();
        }
        return false;
    }

    int provisionedWriteCapacity() {
        return provisionedWriteCapacityReader.provisionedWriteCapacity();
    }
}
