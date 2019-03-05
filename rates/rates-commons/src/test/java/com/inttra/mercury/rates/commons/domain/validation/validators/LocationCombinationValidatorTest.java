package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import org.junit.Test;

import static org.assertj.core.api.Java6Assertions.assertThat;

public class LocationCombinationValidatorTest {
    private final LocationCombinationValidator locationCombinationValidator
            = new LocationCombinationValidator();

    @Test
    public void shouldValidateRateWithAllDifferentLocations() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEZEE"))
                .portOfDischarge(location("USPIT"))
                .destination(location("USNYC"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldValidateRateWithSameOriginAndPortOfLoad() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEANR"))
                .portOfDischarge(location("USPIT"))
                .destination(location("USNYC"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldValidateRateWithSameDestinationAndPortOfDischarge() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEANR"))
                .portOfDischarge(location("USPIT"))
                .destination(location("USPIT"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldValidateRateWithNullPortOfLoad() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfDischarge(location("USPIT"))
                .destination(location("USPIT"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldValidateRateWithNullPortOfDischarge() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .destination(location("USPIT"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    public void shouldNotValidateRateWithSameOriginAndPortOfDischarge() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEZEE"))
                .portOfDischarge(location("BEANR"))
                .destination(location("USNYC"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    public void shouldNotValidateRateWithSameOriginAndDestination() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEZEE"))
                .portOfDischarge(location("USPIT"))
                .destination(location("BEANR"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    public void shouldNotValidateRateWithSamePortOfLoadAndPortOfDischarge() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEZEE"))
                .portOfDischarge(location("BEZEE"))
                .destination(location("USNYC"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    public void shouldNotValidateRateWithSamePortOfLoadAndDestination() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .origin(location("BEANR"))
                .portOfLoad(location("BEZEE"))
                .portOfDischarge(location("USPIT"))
                .destination(location("BEZEE"))
                .build();

        //when
        Result<Void> result = locationCombinationValidator.validate(rate);

        //then
        assertThat(result.isSuccess()).isFalse();
    }

    private CanonicalLocation location(String unLoCode) {
        return CanonicalLocation.builder().unloCode(unLoCode).build();
    }
}
