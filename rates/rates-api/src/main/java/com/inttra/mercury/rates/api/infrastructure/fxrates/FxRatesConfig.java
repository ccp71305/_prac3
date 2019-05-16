package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FxRatesConfig {
    private List<FxRate> fxRates;
    private LocalDateTime timestamp;
    private Currency baseCurrency;

    public Optional<Double> getFxRate(Currency currency) {
        if (currency == null) {
            return Optional.empty();
        }

        return fxRates.stream()
                .filter(rate -> rate.getCurrency() == currency)
                .findFirst().map(FxRate::getUsdPerUnit);
    }

    public Optional<Double> fxConvert(double amount, Currency from, Currency to) {
        if (from == null || to == null) {
            return Optional.empty();
        }

        if (amount == 0 || from == to) {
            return Optional.of(amount);
        }

        Optional<Double> fxRateFrom = getFxRate(from);
        Optional<Double> fxRateTo = getFxRate(to);

        if (fxRateFrom.isPresent() && fxRateTo.isPresent()) {
            return Optional.of(amount * fxRateFrom.get() / fxRateTo.get());
        }
        return Optional.empty();
    }

    @JsonIgnore
    public Money getZeroCost() {
        return Money.builder()
                .amount(0)
                .currency(getBaseCurrency().name())
                .build();
    }
}
