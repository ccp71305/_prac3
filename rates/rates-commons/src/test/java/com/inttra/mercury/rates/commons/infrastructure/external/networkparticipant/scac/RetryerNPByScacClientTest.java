package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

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

    private NetworkParticipantByScacClient retryerNPClient;

    @Before
    public void setUp() {
        retryerNPClient = new RetryerNPByScacClient(npClient);
    }

    @Test
    public void shouldReturnValidNetworkParticipant() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        given(npClient.getNetworkParticipantByScac(any(String.class))).willReturn(Optional.of(networkParticipant));

        // when
        final Optional<NetworkParticipant> npOpt = retryerNPClient.getNetworkParticipantByScac("SCAC");

        // then
        Assertions.assertThat(npOpt).isPresent().hasValue(networkParticipant);
    }

    @Test
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(npClient.getNetworkParticipantByScac(any(String.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerNPClient.getNetworkParticipantByScac("SCAC"))
                .isInstanceOf(RuntimeException.class);
        verify(npClient, times(3)).getNetworkParticipantByScac(any());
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