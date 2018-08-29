package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.commons.domain.model.Currency;

import java.util.Optional;

/**
 * Returns foreign exchange rate for given currency to base currency.
 * Assuming base currency is USD, then fx rate for EUR is 1.17,
 * meaning for 1 EUR you can buy 1.17 USD
 */
public interface FxRatesProvider {
    /**
     * @param currencyCode - not null currency code
     * @return optional fx rate
     */
    Optional<Double> getFxRate(Currency currencyCode);

    Currency getBaseCurrency();
}
