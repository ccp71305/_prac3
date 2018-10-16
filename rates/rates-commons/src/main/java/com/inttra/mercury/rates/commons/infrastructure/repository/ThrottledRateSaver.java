package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

@Singleton
class ThrottledRateSaver {
    private final IRateKeyFactory rateKeyFactory;
    private final ThrottledWriter<CanonicalRate> throttledRateWriter;

    @Inject
    ThrottledRateSaver(IRateKeyFactory rateKeyFactory, ThrottledWriter<CanonicalRate> throttledRateWriter) {
        this.rateKeyFactory = rateKeyFactory;
        this.throttledRateWriter = throttledRateWriter;
    }

    void save(CanonicalRate canonicalRate) {
        canonicalRate.assignKeys(rateKeyFactory);
        throttledRateWriter.write(canonicalRate);
    }
}
