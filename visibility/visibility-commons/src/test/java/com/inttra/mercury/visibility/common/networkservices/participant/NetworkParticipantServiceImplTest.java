package com.inttra.mercury.visibility.common.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.participant.model.SubModuleEntitlement;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NetworkParticipantServiceImplTest {

    @Mock
    NetworkServiceClient client;

    NetworkParticipantServiceImpl service;

    @BeforeEach
    public void setUp(){
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("NetworkParticipantService");
        serviceDefinition.setUri("http://localhost:8080/participant/ ");
        service = new NetworkParticipantServiceImpl(serviceDefinition, client);
    }

    @Test
    void getNetworkParticipants() {
        List<NetworkParticipant> participants = Collections.singletonList(NetworkParticipant.builder().id(123).build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getNetworkParticipants(NetworkParticipantQuery.builder().scacCode("C20").build())).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));

        doReturn(Optional.empty()).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getNetworkParticipants(NetworkParticipantQuery.builder().scacCode("C20").build())).isNotNull().isEmpty();
        verify(client, times(2)).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getByInttraCompanyId() {
        List<NetworkParticipant> participants = Collections.singletonList(NetworkParticipant.builder().id(123).build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getByInttraCompanyId("802435")).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getByScacCode() {
        List<NetworkParticipant> participants = new ArrayList<>(Collections.singletonList(NetworkParticipant.builder().id(123).build()));
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThat(service.getByScacCode("CA20")).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));

        participants.clear();
        participants.add(NetworkParticipant.builder().id(123).build());
        participants.add(NetworkParticipant.builder().id(456).build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
        assertThrows(IllegalStateException.class, () -> service.getByScacCode("CA20"));
    }

    @Test
    void getCompanySubmoduleEntitlements() {
        List<SubModuleEntitlement> entitlements = Collections.singletonList(SubModuleEntitlement.builder().id(123).build());
        doReturn(Optional.of(entitlements)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<SubModuleEntitlement>>() {}));
        assertThat(service.getCompanySubmoduleEntitlements(ModuleType.Network, 802435, true)).isNotNull().isNotEmpty();

        doReturn(Optional.empty()).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<SubModuleEntitlement>>() {}));
        assertThat(service.getCompanySubmoduleEntitlements(ModuleType.Network, 802435, true)).isNotNull().isEmpty();
        verify(client, times(2)).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<SubModuleEntitlement>>() {}));
    }

    @Test
    void getByGlobalId() {
        List<NetworkParticipant> participants = Collections.singletonList(NetworkParticipant.builder().globalId("123").build());
        doReturn(Optional.of(participants)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));

        assertThat(service.getByGlobalId("123")).isNotNull().isNotEmpty();
        verify(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<NetworkParticipant>>() {}));
    }

    @Test
    void getById() {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("NetworkParticipantService");
        serviceDefinition.setUri("http://localhost:8080/participant");
        service = new NetworkParticipantServiceImpl(serviceDefinition, client);
        doReturn(Optional.of(NetworkParticipant.builder().id(123).build())).when(client).get(anyString(), eq(null), eq(NetworkParticipant.class));

        assertThat(service.getById(123)).isNotNull().isNotEmpty();
        verify(client).get(anyString(), eq(null), eq(NetworkParticipant.class));
    }
}