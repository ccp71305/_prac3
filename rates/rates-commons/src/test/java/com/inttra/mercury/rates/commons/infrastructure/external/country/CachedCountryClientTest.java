package com.inttra.mercury.rates.commons.infrastructure.external.country;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
    @SneakyThrows
    public void shouldReturnValidCountry() {
        // given
        final Country country = createCountry(1, "USA");
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(country);

        // when
        final Country result = cachedCountryClient.getByCountryId(1);

        // then
        Assertions.assertThat(result).isEqualTo(country);
    }

    @Test
    @SneakyThrows
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final Country country = createCountry(1, "USA");
        given(countryClient.getByCountryId(any(Integer.class))).willReturn(country);

        //when//then
        cachedCountryClient.getByCountryId(1);
        cachedCountryClient.getByCountryId(1);
        cachedCountryClient.getByCountryId(1);
        verify(countryClient, times(1)).getByCountryId(any());
    }

    @Test
    @SneakyThrows
    public void shouldThrowOnEmptyCountry() {
        given(countryClient.getByCountryId(any(Integer.class)))
                .willThrow(CountryNotFoundException.class);

        // when
        assertThatThrownBy(() -> cachedCountryClient.getByCountryId(1))
                .isInstanceOf(CountryNotFoundException.class);
    }

    private Country createCountry(int id, String countryName) {
        return Country.builder()
                .id(id)
                .standardName(countryName)
                .build();
    }
}