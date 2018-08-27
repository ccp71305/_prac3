package com.inttra.mercury.rates.api.application.validation.validators;

import com.inttra.mercury.rates.api.application.validation.Result;
import com.inttra.mercury.rates.api.domain.model.Money;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class MoneyValidatorTest {
    @Test
    public void shouldInvalidateEmptyCost() {
        //given
        MoneyValidator moneyValidator = new MoneyValidator();

        //when
        Result<Void> result = moneyValidator.validate(null);

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("Cost cannot be empty");
    }

    @Test
    public void shouldInvalidateNegativePrice() {
        //given
        MoneyValidator moneyValidator = new MoneyValidator();

        //when
        Result<Void> result = moneyValidator.validate(Money.builder()
                .amount(-1000)
                .build());

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("Cost cannot be negative");
    }

    @Test
    public void shouldInvalidateBlankCurrency() {
        //given
        MoneyValidator moneyValidator = new MoneyValidator();

        //when
        Result<Void> result = moneyValidator.validate(Money.builder()
                .amount(0)
                .currency("")
                .build());

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("Currency cannot be blank");
    }

    @Test
    public void shouldInvalidateUnknownCurrency() {
        //given
        MoneyValidator moneyValidator = new MoneyValidator();

        //when
        Result<Void> result = moneyValidator.validate(Money.builder()
                .amount(0)
                .currency("Zloty")
                .build());

        //then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).contains("Invalid currency Zloty");
    }

    @Test
    public void shouldAcceptValidCost() {
        //given
        MoneyValidator moneyValidator = new MoneyValidator();

        //when
        Result<Void> result = moneyValidator.validate(Money.builder()
                .amount(0)
                .currency("PLN")
                .build());

        //then
        assertThat(result.isSuccess()).isTrue();
    }
}