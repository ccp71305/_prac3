package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.GenericType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class NetworkParticipantServiceTest {
    @Mock
    static NetworkServiceClient client;
    
    @Mock
    static ServiceDefinition serviceDefinition;
    
    static NetworkParticipantService service ;
    
    @BeforeAll
    public static void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        service = new NetworkParticipantServiceImpl(serviceDefinition, client);
    }
    
    @Test
    public void getNetworkParticipants_returnsEmptyListWhenNoParticipantsFound() {
        NetworkParticipantQuery query = mock(NetworkParticipantQuery.class);
        when(query.toMap()).thenReturn(Collections.emptyMap());
        when(client.get(any(), any(), any(GenericType.class))).thenReturn(Optional.empty());

        
        List<NetworkParticipant> result = service.getNetworkParticipants(query);

        Assertions.assertThat(result).isEmpty();
    }

    @Test
    public void getByNetworkParticipantId_returnsEmptyOptionalWhenNotFound() {
        when(client.get(anyString(), isNull(), eq(NetworkParticipant.class))).thenThrow(new NotFoundException());

        Optional<NetworkParticipant> result = service.getByNetworkParticipantId(123);

        Assertions.assertThat(result).isEmpty();
    }

    @Test
    public void getByNetworkParticipantId_returnsParticipantWhenFound() {
        NetworkParticipant mockParticipant = mock(NetworkParticipant.class);
        when(client.get(anyString(), isNull(), eq(NetworkParticipant.class))).thenReturn(Optional.of(mockParticipant));

        Optional<NetworkParticipant> result = service.getByNetworkParticipantId(123);

        Assertions.assertThat(result).contains(mockParticipant);
    }

    @Test
    public void getByScacCode_returnsEmptyOptionalWhenNoParticipantsFound() {
        when(client.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(Collections.emptyList()));

        Optional<NetworkParticipant> result = service.getByScacCode("SCAC123");

        Assertions.assertThat(result).isEmpty();
    }

    @Test
    public void getByScacCode_throwsExceptionWhenMultipleParticipantsFound() {
        List<NetworkParticipant> participants = List.of(mock(NetworkParticipant.class), mock(NetworkParticipant.class));
        when(client.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(participants));

        Assertions.assertThatThrownBy(() -> service.getByScacCode("SCAC123"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Found multiple NetworkParticipant objects");
    }

    @Test
    public void getOrganizations_returnsEmptyListWhenNoOrganizationFound() {
        when(client.get(anyString(), any(), any(GenericType.class))).thenReturn(Optional.empty());

        List<NetworkParticipant> result = service.getOrganizations("INTTRA123");

        Assertions.assertThat(result).isEmpty();
    }

    @Test
    public void getOrganizations_returnsOrganizationAndChildrenWhenFound() {
        NetworkParticipant parent = mock(NetworkParticipant.class);
        when(parent.getId()).thenReturn(1);
        List<NetworkParticipant> children = List.of(mock(NetworkParticipant.class));
        when(client.get(any(), any(), eq(NetworkParticipant.class))).thenReturn(Optional.of(parent));
        when(client.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(children));

        List<NetworkParticipant> result = service.getOrganizations("INTTRA123");

        Assertions.assertThat(result.size()==2).isTrue();
    }

    @Test
    public void getAllChildren_returnsEmptyOptionalWhenNoChildrenFound() {
        when(client.get(anyString(), isNull(), any(GenericType.class))).thenReturn(Optional.empty());

        Optional<List<ParticipantHierarchy>> result = service.getAllChildren("INTTRA123");

        Assertions.assertThat(result).isEmpty();
    }

    @Test
    public void getAllChildren_returnsChildrenWhenFound() {
        List<ParticipantHierarchy> children = List.of(mock(ParticipantHierarchy.class));
        when(client.get(anyString(), isNull(), any(GenericType.class))).thenReturn(Optional.of(children));

        Optional<List<ParticipantHierarchy>> result = service.getAllChildren("INTTRA123");

        Assertions.assertThat(result).contains(children);
    }
}
