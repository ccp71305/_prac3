package com.inttra.mercury.rates.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;

import java.time.LocalDate;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class UnexpiredRateFinder {
    private final RateDao rateDao;
    private final RateKeyFactory rateKeyFactory;

    @Inject
    public UnexpiredRateFinder(RateDao rateDao, RateKeyFactory rateKeyFactory) {
        this.rateDao = rateDao;
        this.rateKeyFactory = rateKeyFactory;
    }

    public List<CanonicalRate> findUnexpiredRates(RateOwnerContext context, RateKeyFactory.ValidityMarker validityMarker,
                                                  int originLocationId, int destinationLocationId, LocalDate sinceDate) {
        String hashKey = rateKeyFactory.createHashKey(validityMarker, context.getGlobalRateOwnerId(), originLocationId, destinationLocationId);
        return rateDao.findUpperRange(hashKey, new RangeKeyStartFrom(sinceDate))
                .stream().filter(context).collect(toList());
    }
}
