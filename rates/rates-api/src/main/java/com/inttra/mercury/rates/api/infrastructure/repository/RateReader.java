package com.inttra.mercury.rates.api.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.CanonicalRate;
import com.inttra.mercury.rates.api.infrastructure.RateOwnerContext;

import java.util.Optional;

@Singleton
public class RateReader {
    private final RateDao rateDao;

    @Inject
    public RateReader(RateDao rateDao) {
        this.rateDao = rateDao;
    }

    public Optional<CanonicalRate> loadOne(RateOwnerContext context, String hashKey) {
        return rateDao.findOne(hashKey).filter(context);
    }
}
