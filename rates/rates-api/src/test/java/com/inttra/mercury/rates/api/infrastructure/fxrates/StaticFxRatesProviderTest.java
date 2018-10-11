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
}