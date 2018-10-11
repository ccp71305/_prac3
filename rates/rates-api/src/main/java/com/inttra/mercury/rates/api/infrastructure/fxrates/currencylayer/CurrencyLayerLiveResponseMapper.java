package com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer;

import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRate;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Slf4j
public class CurrencyLayerLiveResponseMapper {
    private static final int LENGTH_CURRENCY_CODE = 3;

    public FxRatesConfig mapToFxRatesConfig(CurrencyLayerLiveResponse response) {
        List<FxRate> fxRates = response.getQuotes().entrySet().stream()
                .map(this::fxRateFromQuote)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(toList());

        if (mruCurrencyIsMissing(fxRates)) {
            fxRates = tryReplaceMROWithMRU(fxRates);
        }

        return FxRatesConfig.builder()
                .baseCurrency(Currency.valueOf(response.getSource().toUpperCase()))
                .timestamp(LocalDateTime.ofEpochSecond(response.getTimestamp(), 0, ZoneOffset.UTC))
                .fxRates(fxRates)
                .build();
    }

    private Optional<FxRate> fxRateFromQuote(Map.Entry<String, Double> quote) {
        String currencyCode = quote.getKey().substring(LENGTH_CURRENCY_CODE);
        Optional<Currency> currencyOrEmpty = currencyFrom(currencyCode);
        return currencyOrEmpty
                .map(currency ->
                        FxRate.builder()
                                .currency(currency)
                                .unitsPerUsd(quote.getValue())
                                .usdPerUnit(1.0 / quote.getValue())
                                .build()
                );
    }

    private Optional<Currency> currencyFrom(String currencyCode) {
        try {
            return Optional.of(Currency.valueOf(currencyCode.toUpperCase()));
        } catch (IllegalArgumentException ex) {
            log.info("Currency code " + currencyCode + " not recognized.");
            return Optional.empty();
        }
    }

    private boolean mruCurrencyIsMissing(List<FxRate> fxRates) {
        return fxRates.stream()
                .noneMatch(fxRate -> fxRate.getCurrency() == Currency.MRU);
    }

    private List<FxRate> tryReplaceMROWithMRU(List<FxRate> fxRates) {
        Optional<FxRate> mroFxRateOrEmpty = fxRates.stream()
                .filter(fxRate -> fxRate.getCurrency() == Currency.MRO).findFirst();
        if (!mroFxRateOrEmpty.isPresent()) {
            log.warn("MRU currency is not supported.");
            return fxRates;
        }

        log.info("MRU currency supported by using the fx rate of MRO.");
        FxRate mruFxRate = FxRate.builder()
                .currency(Currency.MRU)
                .unitsPerUsd(mroFxRateOrEmpty.get().getUnitsPerUsd())
                .usdPerUnit(mroFxRateOrEmpty.get().getUsdPerUnit())
                .build();
        return Stream.concat(fxRates.stream(), Stream.of(mruFxRate))
                .collect(toList());
    }
}
