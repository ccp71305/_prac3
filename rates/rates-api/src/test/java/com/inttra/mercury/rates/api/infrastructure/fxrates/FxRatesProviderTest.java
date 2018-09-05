package com.inttra.mercury.rates.api.infrastructure.fxrates;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import org.assertj.core.data.Offset;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class FxRatesProviderTest {
    private FxRatesProvider fxRatesProvider;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new FxRateModule());
        fxRatesProvider = injector.getInstance(FxRatesProvider.class);
    }

    @Test
    public void shouldReturnOneForBaseCurrency() {
        //given
        //when
        Optional<Double> fxRate = fxRatesProvider.getFxRate(Currency.USD);

        //then
        assertThat(fxRate).isPresent();
        assertThat(fxRate.get()).isEqualTo(1.0);
    }

    @Test
    public void shouldReturnBaseCurrencyPerUnit() {
        //given
        //when
        Optional<Double> fxRate = fxRatesProvider.getFxRate(Currency.EUR);

        //then
        assertThat(fxRate).isPresent();
        assertThat(fxRate.get()).isEqualTo(1.17, Offset.offset(0.001));
    }

    @Test
    public void shouldHandleNull() {
        //given
        //when
        Optional<Double> fxRate = fxRatesProvider.getFxRate(null);

        //then
        assertThat(fxRate).isNotPresent();
    }
}