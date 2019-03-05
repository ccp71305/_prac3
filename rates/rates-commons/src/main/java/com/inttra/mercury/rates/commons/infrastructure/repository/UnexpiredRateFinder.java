package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;

import java.time.LocalDate;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class UnexpiredRateFinder {
    private final RateDao rateDao;
    private final IRateKeyFactory rateKeyFactory;

    @Inject
    public UnexpiredRateFinder(RateDao rateDao, IRateKeyFactory rateKeyFactory) {
        this.rateDao = rateDao;
        this.rateKeyFactory = rateKeyFactory;
    }

    public List<CanonicalRate> findUnexpiredRates(RateOwnerContext context,
                                                  String originUnloc,
                                                  String destinationUnloc,
                                                  LocalDate sinceDate) {
        String hashKey = rateKeyFactory.createSearchHashKey(context.getGlobalRateOwnerId(), originUnloc, destinationUnloc);
        return rateDao.findUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate))
                .stream().filter(context).collect(toList());
    }

    public List<CanonicalRate> findEvergreenUnexpiredRates(RateOwnerContext context,
                                                           String originUnloc,
                                                           String destinationUnloc,
                                                           LocalDate sinceDate) {
        String hashKey = rateKeyFactory.createEvergreenSearchHashKey(context.getGlobalRateOwnerId(), originUnloc, destinationUnloc);
        return rateDao.findEvergreenUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate))
                .stream().filter(context).collect(toList());
    }
}
