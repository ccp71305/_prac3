package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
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
public class CachedGeographyClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private GeographyClient geographyClient;

    private GeographyClient cachedGeographyClient;

    @Before
    public void setUp() {
        CachingConfig config = new CachingConfig("CachingConfig", 5, 60);
        CacheMetrics metrics = new CacheMetrics(() -> Collections.singletonList(config), new MetricRegistry());
        cachedGeographyClient = new CachedGeographyClient(metrics, geographyClient, config);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidGeography() {
        // given
        final Geography geography = createGeography(1, "USNYC");
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(geography);

        // when
        final Geography geographyResult = cachedGeographyClient.getByUnlocCode("USNYC");

        // then
        Assertions.assertThat(geographyResult).isEqualTo(geography);
    }

    @Test
    @SneakyThrows
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final Geography geography = createGeography(1, "USNYC");
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(geography);

        //when//then
        cachedGeographyClient.getByUnlocCode("USNYC");
        cachedGeographyClient.getByUnlocCode("USNYC");
        cachedGeographyClient.getByUnlocCode("USNYC");
        verify(geographyClient, times(1)).getByUnlocCode(any());
    }

    @Test
    @SneakyThrows
    public void shouldNotReturnEmptyGeographyButThrowException() {
        given(geographyClient.getByUnlocCode(any(String.class)))
                .willThrow(GeographyNotFoundException.class);

        // when/then
        assertThatThrownBy(() -> cachedGeographyClient.getByUnlocCode("USNYC"))
                .isInstanceOf(GeographyNotFoundException.class);
    }

    private Geography createGeography(int id, String unlocCode) {
        return Geography.builder()
                .locationId(id)
                .unLocode(unlocCode)
                .build();
    }
}