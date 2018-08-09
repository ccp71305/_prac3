package com.inttra.mercury.rates.infrastructure.validation.location;

import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.infrastructure.external.Geography;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class RatesLocationValidationTest {
    @Mock
    private GeographyClient geoClient;

    private RatesLocationValidation validation;

    @Before
    public void setUp() {
        final Geography geography = Geography.builder()
                .countryId(123)
                .countryName("US")
                .locationId(321)
                .unLocode("USNYC")
                .build();
        validation = new RatesLocationValidation(geoClient);
        given(geoClient.getByUnlocCode(anyString())).willReturn(Optional.of(geography));
    }

    @Test
    public void test() {
        Location location = Location.builder().unloCode("USNYC").build();
        boolean valid = validation.validate(location);

        assertThat(valid).isTrue();
    }
}
