package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.Country;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CountryIdentifier;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CountryIdentifierType;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CanonicalLocationValidatorTest {
    @Mock
    private GeographyClient geoClient;

    @Mock
    private CountryClient countryClient;

    private LocationValidator validation;
    private Geography geography;

    @Before
    @SneakyThrows
    public void setUp() {
        geography = Geography.builder()
                .countryId(123)
                .countryName("US")
                .locationId(321)
                .unLocode("USNYC")
                .build();
        validation = new LocationValidator(geoClient, countryClient);
        given(geoClient.getByUnlocCode(anyString())).willReturn(Optional.of(geography));
        given(countryClient.getByCountryId(123)).willReturn(Optional.of(Country.builder()
                .identifiers(Collections.singletonList(CountryIdentifier.builder()
                        .type(CountryIdentifierType.ISOAlpha2)
                        .value("US")
                        .build()))
                .build()));
    }

    @Test
    public void shouldValidateGeography() {
        CanonicalLocation location = CanonicalLocation.builder().unloCode("USNYC").build();
        Result<Geography> geographyResult = validation.validate(location);

        assertThat(geographyResult.isSuccess()).isTrue();
        assertThat(geographyResult.get()).isEqualTo(geography);
        assertThat(geographyResult.get().getCountryCode()).isEqualTo("US");
    }
}
