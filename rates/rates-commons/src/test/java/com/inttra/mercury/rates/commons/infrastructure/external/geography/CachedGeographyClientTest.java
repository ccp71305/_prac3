package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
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
    public void shouldReturnValidGeography() {
        // given
        final Geography geography = createGeography(1, "USNYC");
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(Optional.of(geography));

        // when
        final Optional<Geography> geographyOpt = cachedGeographyClient.getByUnlocCode("USNYC");

        // then
        Assertions.assertThat(geographyOpt).isPresent().hasValue(geography);
    }

    @Test
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final Geography geography = createGeography(1, "USNYC");
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(Optional.of(geography));

        //when//then
        cachedGeographyClient.getByUnlocCode("USNYC");
        cachedGeographyClient.getByUnlocCode("USNYC");
        cachedGeographyClient.getByUnlocCode("USNYC");
        verify(geographyClient, times(1)).getByUnlocCode(any());
    }

    @Test
    public void shouldReturnEmptyGeography() {
        given(geographyClient.getByUnlocCode(any(String.class))).willReturn(Optional.empty());

        // when
        final Optional<Geography> geographyOpt = geographyClient.getByUnlocCode("USNYC");

        // then
        Assertions.assertThat(geographyOpt).isNotPresent();
    }

    private Geography createGeography(int id, String unlocCode) {
        return Geography.builder()
                .locationId(id)
                .unLocode(unlocCode)
                .build();
    }
}