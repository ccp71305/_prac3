package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.inttra.mercury.rates.commons.domain.model.Currency;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Value
@Builder
public class FxRatesConfig {
    private final List<FxRate> fxRates;
    private final LocalDateTime timestamp;
    private final Currency baseCurrency;

    public Optional<Double> getFxRate(Currency currency) {
        if (currency == null) {
            return Optional.empty();
        }

        return fxRates.stream()
                .filter(rate -> rate.getCurrency() == currency)
                .findFirst().map(FxRate::getUsdPerUnit);
    }
}
