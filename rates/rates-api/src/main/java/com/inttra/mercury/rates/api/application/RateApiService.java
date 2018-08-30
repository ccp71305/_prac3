package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.api.v1.Rate;
import com.inttra.mercury.rates.commons.application.RateToCanonicalMapper;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommandHandler;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.domain.validation.RatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class RateApiService {
    private final QueueCommandHandler queueCommandHandler;
    private final RateToCanonicalMapper rateToCanonicalMapper;
    private final RatesValidator ratesValidator;
    private final RateOutboundEnricher outboundEnricher;

    @Inject
    public RateApiService(QueueCommandHandler queueCommandHandler,
                          RateToCanonicalMapper rateToCanonicalMapper,
                          RatesValidator ratesValidator,
                          RateOutboundEnricher outboundEnricher) {
        this.queueCommandHandler = queueCommandHandler;
        this.rateToCanonicalMapper = rateToCanonicalMapper;
        this.ratesValidator = ratesValidator;
        this.outboundEnricher = outboundEnricher;
    }

    public List<CanonicalRate> saveRates(RateOwnerContext context, List<Rate> rates) {
        List<CanonicalRate> canonicalRates = rates.stream()
                .map(rateToCanonicalMapper)
                .distinct().collect(Collectors.toList());

        for (CanonicalRate canonicalRate : canonicalRates) {
            Result<RateDataValidated> validated = ratesValidator.validate(canonicalRate);
            if (validated.isSuccess()) {
                canonicalRate.onRateDataValidated(validated.get());
                saveCanonicalRate(canonicalRate);
                outboundEnricher.enrich(canonicalRate);
            } else {
                canonicalRate.onRateRejected(validated.getErrors());
            }
        }

        return canonicalRates;
    }

    private void saveCanonicalRate(CanonicalRate canonicalRate) {
        QueueCommand.CanonicalRateSaveCommand saveCommand = QueueCommand.CanonicalRateSaveCommand.builder()
                .canonicalRate(canonicalRate)
                .build();
        saveCommand.visit(queueCommandHandler);
    }
}
