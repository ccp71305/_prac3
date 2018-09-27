package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;

@Singleton
public class PermitsCalculator {
    private static final double MINIMUM_PERMITS = 1.0;
    private final PodConfiguration podConfiguration;

    @Inject
    PermitsCalculator(PodConfiguration podConfiguration) {
        this.podConfiguration = podConfiguration;
    }

    double fromProvisionedWriteCapacity(int provisionedWriteCapacity) {
        double permits = ((double) provisionedWriteCapacity) / podConfiguration.getNumberOfApplicationInstances();
        return Math.max(MINIMUM_PERMITS, permits);
    }
}
