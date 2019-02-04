package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.file.CsvCurrencyReader;
import com.inttra.mercury.rates.api.infrastructure.fxrates.file.StaticFxRatesProviderFactory;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import org.assertj.core.data.Offset;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class StaticFxRatesProviderTest {
    private FxRatesProvider fxRatesProvider = new StaticFxRatesProviderFactory(new CsvCurrencyReader()).get();

    @Test
    public void shouldReturnOneForBaseCurrency() {
        //given
        //when
        Optional<Double> fxRate = fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.getFxRate(Currency.USD));

        //then
        assertThat(fxRate).isPresent();
        assertThat(fxRate.get()).isEqualTo(1.0);
    }

    @Test
    public void shouldReturnBaseCurrencyPerUnit() {
        //given
        //when
        Optional<Double> fxRate = fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.getFxRate(Currency.EUR));

        //then
        assertThat(fxRate).isPresent();
        assertThat(fxRate.get()).isEqualTo(1.148, Offset.offset(0.001));
    }

    @Test
    public void shouldHandleNull() {
        //given
        //when
        Optional<Double> fxRate = fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.getFxRate(null));

        //then
        assertThat(fxRate).isNotPresent();
    }

    @Test
    public void shouldHandleCurrencyToCurrencyConversion() {
        Optional<Double> converted = fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.fxConvert(50, Currency.UAH, Currency.EUR));
        Optional<Double> fxRateEUR = fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.getFxRate(Currency.EUR));
        Optional<Double> fxRateUAH = fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.getFxRate(Currency.UAH));

        assertThat(fxRateEUR).hasValue(1.148429963);
        assertThat(fxRateUAH).hasValue(0.0356779657);
        assertThat(converted).hasValue(50 * 0.0356779657 / 1.148429963);
    }
}