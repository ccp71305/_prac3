package com.inttra.mercury.rates.application;

import com.inttra.mercury.rates.api.v1.Rate;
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
public class RateApplicationService {
    private final RateRepository rateRepository;
    private final RateToCanonicalMapper rateToCanonicalMapper;

    @Inject
    public RateApplicationService(RateRepository rateRepository, RateToCanonicalMapper rateToCanonicalMapper) {
        this.rateRepository = rateRepository;
        this.rateToCanonicalMapper = rateToCanonicalMapper;
    }

    public List<CanonicalRate> saveRates(RateOwnerContext context, List<Rate> rates) {
        List<CanonicalRate> canonicalRates = rates.stream()
                .map(rate -> rateToCanonicalMapper.apply(context, rate))
                .distinct().collect(Collectors.toList());
        return rateRepository.saveBatch(canonicalRates);
    }
}
