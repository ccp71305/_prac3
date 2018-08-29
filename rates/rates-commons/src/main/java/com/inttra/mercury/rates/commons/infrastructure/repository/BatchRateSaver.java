package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.util.List;

@Singleton
public class BatchRateSaver {
    private final RateKeyFactory rateKeyFactory;
    private final RateDao rateDao;

    @Inject
    public BatchRateSaver(RateKeyFactory rateKeyFactory, RateDao rateDao) {
        this.rateKeyFactory = rateKeyFactory;
        this.rateDao = rateDao;
    }

    public List<CanonicalRate> batchSave(List<CanonicalRate> rates) {
        rates.forEach(rate -> {
            rate.setHashKey(rateKeyFactory.createHashKey(rate));
            rate.setSearchHashKey(rateKeyFactory.createSearchHashKey(rate));
            rate.setSearchRangeKey(rateKeyFactory.createSearchRangeKey(rate));
            rate.setVersion(1);
        });
        return rateDao.saveAll(rates);
    }
}
