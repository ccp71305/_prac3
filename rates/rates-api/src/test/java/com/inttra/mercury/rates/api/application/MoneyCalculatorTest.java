package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRate;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MoneyCalculatorTest {
    private static final String BASE_CODE = "BAS";
    private static final String OF_CODE = "OF";
    private static final String PER_CONTAINER_BASIS = "PER_CONTAINER";
    private static final String USD_CURRENCY = "USD";
    private static final String EUR_CURRENCY = "EUR";
    private static final String CAD_CURRENCY = "CAD";

    @Mock
    private FxRatesProvider fxRatesProvider;

    private MoneyCalculator calculator;


    @Before
    public void setUp() {
        calculator = new MoneyCalculator(new FxCostChargeEnricher(fxRatesProvider), fxRatesProvider);
        when(fxRatesProvider.getFxRatesConfig()).thenReturn(Optional.of(FxRatesConfig.builder()
                .baseCurrency(Currency.USD)
                .fxRates(Stream.of(
                        FxRate.builder().currency(Currency.USD).unitsPerUsd(1).usdPerUnit(1).build(),
                        FxRate.builder().currency(Currency.CAD).unitsPerUsd(1.25).usdPerUnit(0.8).build()
                ).collect(Collectors.toList()))
                .build()));
    }

    @Test
    public void shouldReturnZeroBaseCurrencyForEmptyCharges() {
        //given
        List<CanonicalCharge> charges = Collections.emptyList();

        //when
        Money money = calculator.calculateTotal(charges);

        //then
        assertThat(money.getAmount()).isEqualTo(0);
        assertThat(money.getCurrency()).isEqualTo(Currency.USD.name());
    }

    @Test
    public void shouldSkipChargeWithNullCost() {
        //given
        List<CanonicalCharge> charges = new ArrayList<CanonicalCharge>() {{
            add(CanonicalCharge.builder().cost(null).build());
            add(buildCharge(buildMoney(100, USD_CURRENCY), BASE_CODE, PER_CONTAINER_BASIS, false, true));
        }};

        //when
        Money money = calculator.calculateTotal(charges);

        //then
        assertThat(money.getAmount()).isEqualTo(100);
        assertThat(money.getCurrency()).isEqualTo(Currency.USD.name());
    }

    @Test
    public void shouldSkipChargeNotInConfig() {
        //given
        List<CanonicalCharge> charges = new ArrayList<CanonicalCharge>() {{
            add(buildCharge(buildMoney(100, EUR_CURRENCY), BASE_CODE, PER_CONTAINER_BASIS, false, true));
        }};

        //when
        Money money = calculator.calculateTotal(charges);

        //then
        assertThat(money.getAmount()).isEqualTo(0);
        assertThat(money.getCurrency()).isEqualTo(Currency.USD.name());
    }

    @Test
    public void shouldCorrectCalculateTotalCostWithDifferentCurrencies() {
        //given
        List<CanonicalCharge> charges = new ArrayList<CanonicalCharge>() {{
            add(CanonicalCharge.builder().cost(null).build());
            add(buildCharge(buildMoney(100, USD_CURRENCY), BASE_CODE, PER_CONTAINER_BASIS, false, true));
            add(buildCharge(buildMoney(100, CAD_CURRENCY), OF_CODE, PER_CONTAINER_BASIS, false, true));
        }};

        //when
        Money money = calculator.calculateTotal(charges);

        //then
        assertThat(money.getAmount()).isEqualTo(180);
        assertThat(money.getCurrency()).isEqualTo(Currency.USD.name());
    }

    private CanonicalCharge buildCharge(Money cost, String code, String basis, boolean included, boolean applicable) {
        return CanonicalCharge.builder()
                .cost(cost)
                .rateBasis(basis)
                .code(code)
                .isIncluded(included)
                .isApplicable(applicable)
                .build();
    }

    private Money buildMoney(double amount, String currency) {
        return Money.builder().amount(amount).currency(currency).build();
    }
}
