package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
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
public class RetryerNPByCompanyIdClientTest {

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Mock
    private NetworkParticipantByCompanyIdClient npClient;

    private NetworkParticipantByCompanyIdClient retryerNPClient;

    @Before
    public void setUp() {
        retryerNPClient = new RetryerNPByCompanyIdClient(npClient);
    }

    @Test
    public void shouldReturnValidNetworkParticipant() {
        // given
        final NetworkParticipant networkParticipant = createNetworkParticipant(1);
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willReturn(Optional.of(networkParticipant));

        // when
        final Optional<NetworkParticipant> npOpt = retryerNPClient.getNetworkParticipantByInttraCompanyId(1);

        // then
        Assertions.assertThat(npOpt).isPresent().hasValue(networkParticipant);
    }

    @Test
    public void shouldReThrowExceptionAfterRetry() {
        // given
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willThrow(RuntimeException.class);

        //when//then
        assertThatThrownBy(() -> retryerNPClient.getNetworkParticipantByInttraCompanyId(1))
                .isInstanceOf(RuntimeException.class);
        verify(npClient, times(3)).getNetworkParticipantByInttraCompanyId(any());
    }

    @Test
    public void shouldReturnEmptyNetworkParticipant() {
        given(npClient.getNetworkParticipantByInttraCompanyId(any(Integer.class))).willReturn(Optional.empty());

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantByInttraCompanyId(1);

        // then
        Assertions.assertThat(npOpt).isNotPresent();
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