package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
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
public class CachedNPByScacClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private NetworkParticipantByScacClient npClient;

    private NetworkParticipantByScacClient cachedNPClient;

    @Before
    public void setUp() {
        CachingConfig config = new CachingConfig("CachingConfig", 5, 60);
        CacheMetrics metrics = new CacheMetrics(() -> Collections.singletonList(config), new MetricRegistry());
        cachedNPClient = new CachedNPByScacClient(metrics, npClient, config);
    }

    @Test
    public void shouldReturnValidNetworkParticipant() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        given(npClient.getNetworkParticipantByScac(any(String.class))).willReturn(Optional.of(networkParticipant));

        // when
        final Optional<NetworkParticipant> npOpt = cachedNPClient.getNetworkParticipantByScac("SCAC");

        // then
        Assertions.assertThat(npOpt).isPresent().hasValue(networkParticipant);
    }

    @Test
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        given(npClient.getNetworkParticipantByScac(any(String.class))).willReturn(Optional.of(networkParticipant));

        //when//then
        cachedNPClient.getNetworkParticipantByScac("SCAC");
        cachedNPClient.getNetworkParticipantByScac("SCAC");
        cachedNPClient.getNetworkParticipantByScac("SCAC");
        verify(npClient, times(1)).getNetworkParticipantByScac(any());
    }

    @Test
    public void shouldReturnEmptyNetworkParticipant() {
        given(npClient.getNetworkParticipantByScac(any(String.class))).willReturn(Optional.empty());

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantByScac("SCAC");

        // then
        Assertions.assertThat(npOpt).isNotPresent();
    }

    private NetworkParticipant createNetworkParticipant(String scac) {
        return NetworkParticipant.builder()
                .scacCode(scac)
                .name("NP" + scac)
                .alias("NP" + scac)
                .build();
    }
}