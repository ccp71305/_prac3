package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.util.List;

@Singleton
public class BatchRateSaver {
    private final IRateKeyFactory rateKeyFactory;
    private final RateDao rateDao;

    @Inject
    public BatchRateSaver(IRateKeyFactory rateKeyFactory, RateDao rateDao) {
        this.rateKeyFactory = rateKeyFactory;
        this.rateDao = rateDao;
    }

    List<CanonicalRate> batchSave(List<CanonicalRate> rates) {
        rates.forEach(rate -> {
            rate.assignKeys(rateKeyFactory);
            rate.setVersion(1);
        });
        return rateDao.saveAll(rates);
    }
}
