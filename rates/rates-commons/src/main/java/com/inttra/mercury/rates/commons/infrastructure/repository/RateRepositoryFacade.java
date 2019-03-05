package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Singleton
public class RateRepositoryFacade implements RateRepository {
    private final RateSaver rateSaver;
    private final BatchRateSaver batchRateSaver;
    private final ThrottledRateSaver throttledRateSaver;
    private final RateReader rateReader;
    private final UnexpiredRateFinder unexpiredRateFinder;

    @Inject
    public RateRepositoryFacade(RateSaver rateSaver, BatchRateSaver batchRateSaver, ThrottledRateSaver throttledRateSaver,
                                RateReader rateReader, UnexpiredRateFinder unexpiredRateFinder) {
        this.rateSaver = rateSaver;
        this.batchRateSaver = batchRateSaver;
        this.throttledRateSaver = throttledRateSaver;
        this.rateReader = rateReader;
        this.unexpiredRateFinder = unexpiredRateFinder;
    }

    @Override
    public void saveThrottled(CanonicalRate rate) {
        throttledRateSaver.save(rate);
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
    public Optional<CanonicalRate> loadOne(RateOwnerContext context, String hashKey) {
        return rateReader.loadOne(context, hashKey);
    }

    @Override
    public List<CanonicalRate> findUnexpired(RateOwnerContext context,
                                             String originUnloc,
                                             String destinationUnloc,
                                             LocalDate sinceDate) {
        return unexpiredRateFinder.findUnexpiredRates(context, originUnloc, destinationUnloc, sinceDate);
    }

    @Override
    public List<CanonicalRate> findEvergreenUnexpired(RateOwnerContext context,
                                                      String originUnloc,
                                                      String destinationUnloc,
                                                      LocalDate sinceDate) {
        return unexpiredRateFinder.findEvergreenUnexpiredRates(context, originUnloc, destinationUnloc, sinceDate);
    }
}
