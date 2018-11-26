package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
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
public class RetryerNPByScacClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private NetworkParticipantByScacClient npClient;

    private RetryerFactory retryerFactory;

    @Mock
    private TokenInvalidatingRetryListener tokenInvalidaingListener;

    private NetworkParticipantByScacClient retryerNPClient;

    @Before
    public void setUp() {
        retryerFactory = new RetryerFactory(tokenInvalidaingListener);
        retryerNPClient = new RetryerNPByScacClient(npClient, retryerFactory);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidNetworkParticipant() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        given(npClient.getNetworkParticipantByScac(any(String.class))).willReturn(networkParticipant);

        // when
        final NetworkParticipant participant = retryerNPClient.getNetworkParticipantByScac("SCAC");

        // then
        Assertions.assertThat(participant).isEqualTo(networkParticipant);
    }

    @Test
    @SneakyThrows
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(npClient.getNetworkParticipantByScac(any(String.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerNPClient.getNetworkParticipantByScac("SCAC"))
                .isInstanceOf(NetworkParticipantNotFoundException.class);
        verify(npClient, times(3)).getNetworkParticipantByScac(any());
    }

    @Test
    @SneakyThrows
    public void shouldThrowOnEmptyNetworkParticipant() {
        given(npClient.getNetworkParticipantByScac(any(String.class)))
                .willThrow(NetworkParticipantNotFoundException.class);

        // when
        assertThatThrownBy(() -> retryerNPClient.getNetworkParticipantByScac("SCAC"))
                .isInstanceOf(NetworkParticipantNotFoundException.class);
    }

    private NetworkParticipant createNetworkParticipant(String scac) {
        return NetworkParticipant.builder()
                .scacCode(scac)
                .name("NP" + scac)
                .alias("NP" + scac)
                .build();
    }
}