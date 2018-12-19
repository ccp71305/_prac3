package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@RunWith(MockitoJUnitRunner.class)
public class ChargeValidatorTest {
    @Mock
    private MoneyValidator moneyValidator;

    @Mock
    private RateBasisValidator rateBasisValidator;

    private ChargeValidator chargeValidator;

    @Before
    public void setUp() {
        chargeValidator = new ChargeValidator(moneyValidator, rateBasisValidator);
    }

    @Test
    public void shouldFailNoCostForNotIncludedCharge() {
        //given
        given(moneyValidator.validate(any())).willReturn(Result.failure());
        given(rateBasisValidator.validate(anyString())).willReturn(Result.success());

        //when
        Result<Void> result = chargeValidator.validate(buildChargeWithNoCost(false));

        //then
        assertTrue(result.isFailure());
    }

    @Test
    public void shouldSuccessCostPresentsForNonIncludedCharge() {
        //given
        given(moneyValidator.validate(any(Money.class))).willReturn(Result.success());
        given(rateBasisValidator.validate(anyString())).willReturn(Result.success());

        //when
        Result<Void> result = chargeValidator.validate(buildChargeWithCost(false));

        //then
        assertTrue(result.isSuccess());
    }

    @Test
    public void shouldSuccessNoCostForIncludedCharge() {
        //given
        given(rateBasisValidator.validate(anyString())).willReturn(Result.success());

        //when
        Result<Void> result = chargeValidator.validate(buildChargeWithNoCost(true));

        //then
        assertTrue(result.isSuccess());
    }

    @Test
    public void shouldSuccessCostPresentsForIncludedCharge() {
        //given
        given(moneyValidator.validate(any(Money.class))).willReturn(Result.success());
        given(rateBasisValidator.validate(anyString())).willReturn(Result.success());

        //when
        Result<Void> result = chargeValidator.validate(buildChargeWithCost(false));

        //then
        assertTrue(result.isSuccess());
    }

    @Test
    public void shouldNotCallMoneyValidatorForIncludedCharges() {
        //given
        given(rateBasisValidator.validate(anyString())).willReturn(Result.success());

        //when
        Result<Void> result = chargeValidator.validate(buildChargeWithCost(true));

        //then
        assertTrue(result.isSuccess());
        verify(moneyValidator, times(0)).validate(any());
    }

    @Test
    public void shouldCallMoneyValidatorForNotIncludedCharges() {
        //given
        given(moneyValidator.validate(any(Money.class))).willReturn(Result.success());
        given(rateBasisValidator.validate(anyString())).willReturn(Result.success());

        //when
        Result<Void> result = chargeValidator.validate(buildChargeWithCost(false));

        //then
        assertTrue(result.isSuccess());
        verify(moneyValidator, times(1)).validate(any());
    }


    private CanonicalCharge buildChargeWithCost(boolean included) {
        CanonicalCharge charge = buildChargeWithNoCost(included);
        charge.setCost(Money.builder().build());

        return charge;
    }

    private CanonicalCharge buildChargeWithNoCost(boolean included) {
        CanonicalCharge charge = CanonicalCharge.builder()
                .rateBasis("")
                .isIncluded(included)
                .build();

        return charge;
    }
}