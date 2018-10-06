package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.validation.Result;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class EffectiveLocalDateValidatorTest {
    private EffectiveLocalDateValidator validator;

    @Before
    public void setUp() {
        validator = new EffectiveLocalDateValidator();
    }

    @Test
    public void shouldValidateNotNullValue() {
        Result<Void> validationResult = validator.validate(LocalDate.now());

        assertThat(validationResult.isSuccess()).isTrue();
    }

    @Test
    public void shouldNotValidateNullValue() {
        Result<Void> validationResult = validator.validate(null);

        assertThat(validationResult.isFailure()).isTrue();
    }
}
