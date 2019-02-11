package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.atlantida.network.country.CountryClient;
import com.inttra.atlantida.network.country.CountryIdentifierType;
import com.inttra.atlantida.network.country.SimpleCountry;
import com.inttra.atlantida.network.country.SimpleCountryIdentifier;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.geography.GeographyClient;
import com.inttra.atlantida.network.geography.SimpleGeography;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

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
        geography = SimpleGeography.builder()
                .countryId(123)
                .countryName("US")
                .locationId(321)
                .unLocode("USNYC")
                .build();
        validation = new LocationValidator(geoClient, countryClient);
        given(geoClient.getByUnloCode(anyString())).willReturn(geography);
        given(countryClient.getByCountryId(123)).willReturn(SimpleCountry.builder()
                .identifiers(Collections.singletonList(SimpleCountryIdentifier.builder()
                        .type(CountryIdentifierType.ISOAlpha2)
                        .value("US")
                        .build()))
                .build());
    }

    @Test
    public void shouldValidateGeography() {
        CanonicalLocation location = CanonicalLocation.builder().unloCode("USNYC").build();
        Result<Geography> geographyResult = validation.validate(location);

        assertThat(geographyResult.isSuccess()).isTrue();
        Geography geography = geographyResult.get();
        assertThat(geography.getLocationId()).isEqualTo(this.geography.getLocationId());
        assertThat(geography.getLocationName()).isEqualTo(this.geography.getLocationName());
        assertThat(geography.getUnLocode()).isEqualTo(this.geography.getUnLocode());
        assertThat(geography.getCountryId()).isEqualTo(this.geography.getCountryId());
        assertThat(geography.getCountryName()).isEqualTo(this.geography.getCountryName());
        assertThat(geography.getSubdivisionName()).isEqualTo(this.geography.getSubdivisionName());
        assertThat(geography.getCountryCode()).isEqualTo("US");
    }
}
