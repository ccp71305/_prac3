package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class NetworkParticipantServiceTest {
    private static final int INTTRA_COMPANY_ID = 100;
    @Mock
    private NetworkParticipantDao networkParticipantDao;

    @InjectMocks
    private NetworkParticipantService networkParticipantService;

    @Captor
    private ArgumentCaptor<NetworkParticipant> npCaptor;

    @Test
    public void shouldSearchByInttraCompanyId() throws ClientNotFoundException {
        given(networkParticipantDao.getNetworkParticipant(any()))
                .willReturn(Collections.singletonList(new NetworkParticipant()));

        networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID);
        verify(networkParticipantDao, only()).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());
    }

    @Test
    public void shouldThrowClientNotFoundException() {
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(Collections.emptyList());

        assertThatThrownBy(() -> networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .isInstanceOf(ClientNotFoundException.class)
                .hasMessageContaining(ClientNotFoundException.MESSAGE);
    }

    @Test
    public void shouldReturnIdAsGlobalParentForGlobals() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(1);
        assertThat(NetworkParticipantService.getGlobalParentId(np)).isEqualTo(1);
    }

    @Test
    public void shouldReturnGlobalParentId() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(1);
        np.setGlobalParentId(2);
        assertThat(NetworkParticipantService.getGlobalParentId(np)).isEqualTo(2);
    }

    private void assertIdentifier(final NetworkParticipant networkParticipant) {
        final Identifier<NetworkParticipantIdentifierType> identifier = networkParticipant.getIdentifier().get(0);
        assertThat(identifier.getType()).isEqualTo(NetworkParticipantIdentifierType.inttraCompanyId);
        assertThat(identifier.getValue()).isEqualTo(String.valueOf(INTTRA_COMPANY_ID));
    }
}
