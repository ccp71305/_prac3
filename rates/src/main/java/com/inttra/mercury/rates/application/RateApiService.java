package com.inttra.mercury.rates.application;

import com.inttra.mercury.rates.api.v1.Rate;
import com.inttra.mercury.rates.application.parsing.RateToCanonicalMapper;
import com.inttra.mercury.rates.application.validation.RateDataValidated;
import com.inttra.mercury.rates.application.validation.RatesValidator;
import com.inttra.mercury.rates.application.validation.Result;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class RateApiService {
    private final RateRepository rateRepository;
    private final RateToCanonicalMapper rateToCanonicalMapper;
    private final RatesValidator ratesValidator;

    @Inject
    public RateApiService(RateRepository rateRepository, RateToCanonicalMapper rateToCanonicalMapper, RatesValidator ratesValidator) {
        this.rateRepository = rateRepository;
        this.rateToCanonicalMapper = rateToCanonicalMapper;
        this.ratesValidator = ratesValidator;
    }

    public List<CanonicalRate> saveRates(RateOwnerContext context, List<Rate> rates) {
        List<CanonicalRate> canonicalRates = rates.stream()
                .map(rateToCanonicalMapper)
                .distinct().collect(Collectors.toList());

        for (CanonicalRate canonicalRate : canonicalRates) {
            Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
            if (validated.isSuccess()) {
                canonicalRate.onRateDataValidated(validated.get());
                rateRepository.save(canonicalRate);
            } else  {
                canonicalRate.onRateRejected(validated.getErrors());
            }
        }

        return canonicalRates;
    }
}
