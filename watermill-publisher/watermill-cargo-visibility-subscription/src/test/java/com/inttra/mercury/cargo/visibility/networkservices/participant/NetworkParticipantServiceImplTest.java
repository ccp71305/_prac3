package com.inttra.mercury.cargo.visibility.networkservices.participant;

import com.inttra.mercury.cargo.visibility.networkservices.NetworkServiceClient;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.ModuleType;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.SubModuleEntitlement;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NetworkParticipantServiceImplTest {
    @Mock
    private ServiceDefinition serviceDefinition;
    @Mock
    private NetworkServiceClient client;
    @Spy
    private MultivaluedHashMap<String, Object> params;

    private NetworkParticipantServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(serviceDefinition.getUri()).thenReturn("http://test-uri");
        service = new NetworkParticipantServiceImpl(serviceDefinition, client);
    }

    @Test
    void getCompanySubmoduleEntitlements_returnsList_whenClientReturnsPresentOptional() {
        List<SubModuleEntitlement> expected = List.of(mock(SubModuleEntitlement.class));
        String expectedUri = "http://test-uri/ContainerEvent/submoduleentitlement?fromParent=true&inttraCompanyId=123";
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expected));
        List<SubModuleEntitlement> result = service.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, "123", true);
        assertEquals(expected, result);
    }

    @Test
    void getCompanySubmoduleEntitlements_returnsEmptyList_whenClientReturnsEmptyOptional() {
        String expectedUri = "http://test-uri/ContainerEvent/submoduleentitlement?fromParent=false&inttraCompanyId=456";
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());
        List<SubModuleEntitlement> result = service.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, "456", false);
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    void getCompanySubmoduleEntitlements_buildsCorrectUri_forDifferentModuleTypeAndParentFlag() {
        String expectedUri = "http://test-uri/Network/submoduleentitlement?fromParent=true&inttraCompanyId=789";
        when(client.get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());
        service.getCompanySubmoduleEntitlements(ModuleType.Network, "789", true);
        verify(client).get(eq(expectedUri), any(MultivaluedHashMap.class), any(GenericType.class));
    }
}
