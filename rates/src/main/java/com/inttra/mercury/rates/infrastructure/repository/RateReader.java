package com.inttra.mercury.rates.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;

import java.util.Optional;

@Singleton
public class RateReader {
    private final RateDao rateDao;

    @Inject
    public RateReader(RateDao rateDao) {
        this.rateDao = rateDao;
    }

    public Optional<CanonicalRate> loadOne(RateOwnerContext context, String hashKey, String rangeKey) {
        return rateDao.findOne(hashKey, rangeKey).filter(context);
    }
}
