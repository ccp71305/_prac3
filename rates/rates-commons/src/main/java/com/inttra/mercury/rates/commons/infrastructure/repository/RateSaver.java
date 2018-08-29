package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

@Singleton
public class RateSaver {
    private final RateDao rateDao;
    private final RateKeyFactory rateKeyFactory;

    @Inject
    public RateSaver(RateDao rateDao, RateKeyFactory rateKeyFactory) {
        this.rateDao = rateDao;
        this.rateKeyFactory = rateKeyFactory;
    }

    public CanonicalRate save(CanonicalRate rate) {
        rate.setHashKey(rateKeyFactory.createHashKey(rate));
        rate.setSearchHashKey(rateKeyFactory.createSearchHashKey(rate));
        rate.setSearchRangeKey(rateKeyFactory.createSearchRangeKey(rate));
        return rateDao.save(rate);
    }
}
