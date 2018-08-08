package com.inttra.mercury.rates.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.RateRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Singleton
public class RateRepositoryFacade implements RateRepository {
    private final RateSaver rateSaver;
    private final BatchRateSaver batchRateSaver;
    private final RateReader rateReader;
    private final UnexpiredRateFinder unexpiredRateFinder;

    @Inject
    public RateRepositoryFacade(RateSaver rateSaver, BatchRateSaver batchRateSaver, RateReader rateReader, UnexpiredRateFinder unexpiredRateFinder) {
        this.rateSaver = rateSaver;
        this.batchRateSaver = batchRateSaver;
        this.rateReader = rateReader;
        this.unexpiredRateFinder = unexpiredRateFinder;
    }

    @Override
    public CanonicalRate save(CanonicalRate rate) {
        return rateSaver.save(rate);
    }

    @Override
    public List<CanonicalRate> saveBatch(List<CanonicalRate> rates) {
        return batchRateSaver.batchSave(rates);
    }

    @Override
    public Optional<CanonicalRate> loadOne(RateOwnerContext context, String hashKey, String rangeKey) {
        return rateReader.loadOne(context, hashKey, rangeKey);
    }

    @Override
    public List<CanonicalRate> findUnexpired(RateOwnerContext context,
                                             RateKeyFactory.ValidityMarker validityMarker,
                                             int originLocationId,
                                             int destinationLocationId,
                                             LocalDate sinceDate) {
        return unexpiredRateFinder.findUnexpiredRates(context, validityMarker,
                originLocationId, destinationLocationId, sinceDate);
    }
}
