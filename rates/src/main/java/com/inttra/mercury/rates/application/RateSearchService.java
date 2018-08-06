package com.inttra.mercury.rates.application;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import com.inttra.mercury.rates.infrastructure.utils.CanonicalRateGenerator;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class RateSearchService {
    private final RateRepository rateRepository;

    @Inject
    public RateSearchService(RateRepository rateRepository) {
        this.rateRepository = rateRepository;
    }

    public List<CanonicalRate> search(
            Integer originLocationId,
            Integer destinationLocationId,
            String anEffectiveDate,
            String anExpirationDate) {

        return CanonicalRateGenerator.generateListOfRates(5);
    }
}