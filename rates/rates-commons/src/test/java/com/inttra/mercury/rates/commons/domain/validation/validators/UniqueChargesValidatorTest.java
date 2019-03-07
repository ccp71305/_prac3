package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import org.junit.Test;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class UniqueChargesValidatorTest {
    private UniqueChargesValidator validator = new UniqueChargesValidator();

    @Test
    public void shouldValidateRateWithoutDuplicateCharges() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .charges(asList(canonicalCharge("BAS"), canonicalCharge("XBC")))
                .build();

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldNotValidateRateWithDuplicateCharges() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .charges(asList(canonicalCharge("BAS"), canonicalCharge("XBC"), canonicalCharge("BAS")))
                .build();

        //when
        Result<Void> result = validator.validate(rate);

        //then
        assertThat(result.isSuccess()).isFalse();
    }

    private CanonicalCharge canonicalCharge(String code) {
        return CanonicalCharge.builder()
                .code(code)
                .build();
    }
}
