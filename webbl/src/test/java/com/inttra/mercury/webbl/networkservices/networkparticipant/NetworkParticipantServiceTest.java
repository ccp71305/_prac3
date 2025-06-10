package com.inttra.mercury.webbl.networkservices.networkparticipant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.ParticipantAlias;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NetworkParticipantServiceTest {

    private NetworkServiceClient client;
    private ServiceDefinition npDef;
    private ServiceDefinition aliasDef;
    private NetworkParticipantService service;

    @BeforeEach
    void setUp() {
        client = mock(NetworkServiceClient.class);
        npDef = mock(ServiceDefinition.class);
        aliasDef = mock(ServiceDefinition.class);
        when(npDef.getUri()).thenReturn("http://np");
        when(aliasDef.getUri()).thenReturn("http://alias/");
        service = new NetworkParticipantService(npDef, aliasDef, client);
    }

    @Test
    void getNetworkParticipantByCompanyId_returnsParticipant_whenPresent() {
        NetworkParticipant participant = mock(NetworkParticipant.class);
        doReturn(Optional.of(List.of(participant))).when(client).get(eq("http://np/?inttraCompanyId=COMP1"),
                any(MultivaluedMap.class),
                any(GenericType.class));
        Optional<NetworkParticipant> result = service.getNetworkParticipantByCompanyId("COMP1");

        assertThat(result).isPresent().contains(participant);
    }

    @Test
    void getNetworkParticipantByCompanyId_returnsEmpty_whenNotPresent() {
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        Optional<NetworkParticipant> result = service.getNetworkParticipantByCompanyId("UNKNOWN");

        assertThat(result).isEmpty();
    }

    @Test
    void getNetworkParticipantBySCACCode_returnsParticipant_whenPresent() {
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(client.get(eq("http://np/?scacCode=SCAC1"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(List.of(participant)));

        Optional<NetworkParticipant> result = service.getNetworkParticipantBySCACCode("SCAC1");

        assertThat(result).isPresent().contains(participant);
    }

    @Test
    void getNetworkParticipantBySCACCode_returnsEmpty_whenNotPresent() {
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        Optional<NetworkParticipant> result = service.getNetworkParticipantBySCACCode("UNKNOWN");

        assertThat(result).isEmpty();
    }

    @Test
    void getNetworkParticipantByAlias_returnsParticipant_whenActiveAliasPresent() {
        ParticipantAlias alias = mock(ParticipantAlias.class);
        when(alias.isActive()).thenReturn(true);
        when(alias.getRefInttraCompanyId()).thenReturn(123);
        NetworkParticipant participant = mock(NetworkParticipant.class);

        when(client.get(eq("http://alias/ALIAS"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Optional.of(List.of(alias))));
        when(client.get(eq("http://np/?inttraCompanyId=123"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(List.of(participant)));

        Optional<NetworkParticipant> result = service.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());

        assertThat(result).isPresent().contains(participant);
    }

    @Test
    void getNetworkParticipantByAlias_returnsEmpty_whenNoActiveAlias() {
        ParticipantAlias alias = mock(ParticipantAlias.class);
        when(alias.isActive()).thenReturn(false);

        when(client.get(eq("http://alias/ALIAS"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Optional.of(List.of(alias))));

        Optional<NetworkParticipant> result = service.getNetworkParticipantByAlias( AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());

        assertThat(result).isEmpty();
    }

    @Test
    void getNetworkParticipantByAlias_returnsEmpty_whenNoAliases() {
        when(client.get(eq("http://alias/ALIAS"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Optional.of(Collections.emptyList())));

        Optional<NetworkParticipant> result = service.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());

        assertThat(result).isEmpty();
    }
}