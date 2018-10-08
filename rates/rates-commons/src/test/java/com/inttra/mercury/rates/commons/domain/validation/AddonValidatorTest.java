package com.inttra.mercury.rates.commons.domain.validation;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.validation.validators.ChargeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ContainerTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.EffectiveLocalDateValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.LocationValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AddonValidatorTest {

    private AddonValidator addonValidator;

    @Mock
    private EffectiveLocalDateValidator effectiveLocalDateValidator;

    @Mock
    private LocationValidator locationValidator;

    @Mock
    private ContainerTypeValidator containerTypeValidator;

    @Mock
    private ChargeValidator chargeValidator;

    @Before
    public void setUp() {
        addonValidator = new AddonValidator(effectiveLocalDateValidator, locationValidator, containerTypeValidator, chargeValidator);
    }

    @Test
    public void shouldValidateWhenAllValidatorsValid() {
        given(effectiveLocalDateValidator.validate(any())).willReturn(Result.success());
        given(locationValidator.validate(any())).willReturn(Result.success());
        given(containerTypeValidator.validate(any())).willReturn(Result.success());
        given(chargeValidator.validate(any())).willReturn(Result.success());

        Result<AddonDataValidated> result = addonValidator.validate(createAddon());

        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldFailWhenEffectiveDateValidatorFails() {
        given(effectiveLocalDateValidator.validate(any())).willReturn(Result.failure());
        given(locationValidator.validate(any())).willReturn(Result.success());
        given(containerTypeValidator.validate(any())).willReturn(Result.success());
        given(chargeValidator.validate(any())).willReturn(Result.success());

        Result<AddonDataValidated> result = addonValidator.validate(createAddon());

        assertThat(result.isFailure()).isTrue();
    }

    @Test
    public void shouldFailWhenLocationValidatorFails() {
        given(effectiveLocalDateValidator.validate(any())).willReturn(Result.success());
        given(locationValidator.validate(any())).willReturn(Result.failure());
        given(containerTypeValidator.validate(any())).willReturn(Result.success());
        given(chargeValidator.validate(any())).willReturn(Result.success());

        Result<AddonDataValidated> result = addonValidator.validate(createAddon());

        assertThat(result.isFailure()).isTrue();
    }

    @Test
    public void shouldFailWhenContainerTypeValidatorFails() {
        given(effectiveLocalDateValidator.validate(any())).willReturn(Result.success());
        given(locationValidator.validate(any())).willReturn(Result.success());
        given(containerTypeValidator.validate(any())).willReturn(Result.failure());
        given(chargeValidator.validate(any())).willReturn(Result.success());

        Result<AddonDataValidated> result = addonValidator.validate(createAddon());

        assertThat(result.isFailure()).isTrue();
    }

    @Test
    public void shouldFailWhenChargeValidatorFails() {
        given(effectiveLocalDateValidator.validate(any())).willReturn(Result.success());
        given(locationValidator.validate(any())).willReturn(Result.success());
        given(containerTypeValidator.validate(any())).willReturn(Result.success());
        given(chargeValidator.validate(any())).willReturn(Result.failure());

        Result<AddonDataValidated> result = addonValidator.validate(createAddon());

        assertThat(result.isFailure()).isTrue();
    }

    @Test
    public void shouldFailAllValidatorFail() {
        given(effectiveLocalDateValidator.validate(any())).willReturn(Result.failure());
        given(locationValidator.validate(any())).willReturn(Result.failure());
        given(containerTypeValidator.validate(any())).willReturn(Result.failure());
        given(chargeValidator.validate(any())).willReturn(Result.failure());

        Result<AddonDataValidated> result = addonValidator.validate(createAddon());

        assertThat(result.isFailure()).isTrue();
    }

    private CanonicalAddon createAddon() {
        return CanonicalAddon.builder()
                .charges(ImmutableList.of(CanonicalCharge.builder().build()))
                .build();
    }
}
