package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CachedNPByCompanyIdClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private NetworkParticipantByCompanyIdClient npClient;

    private NetworkParticipantByCompanyIdClient cachedNPClient;

    @Before
    public void setUp() {
        CachingConfig config = new CachingConfig("CachingConfig", 5, 60);
        CacheMetrics metrics = new CacheMetrics(() -> Collections.singletonList(config), new MetricRegistry());
        cachedNPClient = new CachedNPByCompanyIdClient(metrics, npClient, config);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidNetworkParticipant() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant(1);
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willReturn(networkParticipant);

        // when
        final NetworkParticipant npOpt = cachedNPClient.getNetworkParticipantByInttraCompanyId(1);

        // then
        Assertions.assertThat(npOpt).isEqualTo(networkParticipant);
    }

    @Test
    @SneakyThrows
    public void shouldUseCachedValuesForNextCalls() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant(1);
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willReturn(networkParticipant);

        //when//then
        cachedNPClient.getNetworkParticipantByInttraCompanyId(1);
        cachedNPClient.getNetworkParticipantByInttraCompanyId(1);
        cachedNPClient.getNetworkParticipantByInttraCompanyId(1);
        verify(npClient, times(1)).getNetworkParticipantByInttraCompanyId(any());
    }

    @Test
    @SneakyThrows
    public void shouldReturnEmptyNetworkParticipant() {
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class)))
                .willThrow(NetworkParticipantNotFoundException.class);

        // when
        Assertions.assertThatThrownBy(() -> npClient.getNetworkParticipantByInttraCompanyId(1))
                .isInstanceOf(NetworkParticipantNotFoundException.class);
    }

    private NetworkParticipant createNetworkParticipant(int id) {
        return NetworkParticipant.builder()
                .id(id)
                .globalParentId(id)
                .name("NP" + id)
                .alias("NP" + id)
                .build();
    }
}