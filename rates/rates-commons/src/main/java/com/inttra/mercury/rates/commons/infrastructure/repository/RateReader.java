package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;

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
