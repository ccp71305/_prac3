package com.inttra.mercury.rates.commons.infrastructure.external.countryideintifier;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CachedCountryClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.Country;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CachedCountryClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private CountryClient countryClient;

    private CountryClient cachedCountryClient;

    @Before
    public void setUp() {
        CachingConfig config = new CachingConfig("CachingConfig", 5, 60);
        CacheMetrics metrics = new CacheMetrics(() -> Collections.singletonList(config), new MetricRegistry());
        cachedCountryClient = new CachedCountryClient(metrics, countryClient, config);
    }

    @Test
    public void shouldReturnValidCountry() {
        // given
        final Country country = createCountry(1, "USA");
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(Optional.of(country));

        // when
        final Optional<Country> countryOpt = cachedCountryClient.getByCountryId(1);

        // then
        Assertions.assertThat(countryOpt).isPresent().hasValue(country);
    }

    @Test
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final Country country = createCountry(1, "USA");
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(Optional.of(country));

        //when//then
        cachedCountryClient.getByCountryId(1);
        cachedCountryClient.getByCountryId(1);
        cachedCountryClient.getByCountryId(1);
        verify(countryClient, times(1)).getByCountryId(any());
    }

    @Test
    public void shouldReturnEmptyCountry() {
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(Optional.empty());

        // when
        final Optional<Country> countryOpt = countryClient.getByCountryId(1);

        // then
        Assertions.assertThat(countryOpt).isNotPresent();
    }

    private Country createCountry(int id, String countryName) {
        return Country.builder()
                .id(id)
                .standardName(countryName)
                .build();
    }
}