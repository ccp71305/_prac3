package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import com.inttra.mercury.rates.commons.infrastructure.retryer.TokenInvalidatingRetryListener;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class RetryerNPByCompanyIdClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private NetworkParticipantByCompanyIdClient npClient;

    @Mock
    private TokenInvalidatingRetryListener tokenInvalidaingListener;

    private RetryerFactory retryerFactory;

    private NetworkParticipantByCompanyIdClient retryerNPClient;

    @Before
    public void setUp() {
        retryerFactory = new RetryerFactory(tokenInvalidaingListener);
        retryerNPClient = new RetryerNPByCompanyIdClient(npClient, retryerFactory);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidNetworkParticipant() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant(1);
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willReturn(networkParticipant);

        // when
        final NetworkParticipant npOpt = retryerNPClient.getNetworkParticipantByInttraCompanyId(1);

        // then
        Assertions.assertThat(npOpt).isEqualTo(networkParticipant);
    }

    @Test
    @SneakyThrows
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerNPClient.getNetworkParticipantByInttraCompanyId(1))
                .isInstanceOf(NetworkParticipantNotFoundException.class);
        verify(npClient, times(3)).getNetworkParticipantByInttraCompanyId(any());
    }

    @Test
    @SneakyThrows
    public void shouldReturnEmptyNetworkParticipant() {
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class)))
                .willThrow(NetworkParticipantNotFoundException.class);

        // when/then
        assertThatThrownBy(() -> retryerNPClient.getNetworkParticipantByInttraCompanyId(1))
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