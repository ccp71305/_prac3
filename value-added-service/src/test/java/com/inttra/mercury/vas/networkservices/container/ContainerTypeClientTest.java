package com.inttra.mercury.vas.networkservices.container;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static com.inttra.mercury.vas.TestUtil.createContainerType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ContainerTypeClientTest {
    @Mock
    private NetworkClient networkClient;

    private ContainerTypeClient containerTypeClient;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        containerTypeClient = new ContainerTypeClient(serviceDefinition, networkClient);
    }

    @Test
    public void getContainerType() {
        String isoCode = "iso";
        ContainerType containerType = createContainerType(isoCode);
        Mockito.when(
            networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenReturn(Arrays.asList(containerType));
        ContainerType actualContainerType = containerTypeClient.getContainerType(isoCode);
        assertEquals(containerType, actualContainerType);
    }

    @Test
    public void getContainerTypeNotFound() {
        String isoCode = "iso";
        Mockito.when(
                        networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenReturn(null);
        ContainerType actualContainerType = containerTypeClient.getContainerType(isoCode);
        assertNull(actualContainerType);
    }

    @Test
    public void getContainerTypeNullType() {
        ContainerType actualContainerType = containerTypeClient.getContainerType(null);
        assertNull(actualContainerType);
    }

    @Test
    public void getContainerTypeEmptyType() {
        ContainerType actualContainerType = containerTypeClient.getContainerType("");
        assertNull(actualContainerType);
    }

    @Test
    public void getContainerTypeWithNetworkFail() {
        String isoCode = "iso";
        Mockito.when(
                networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenThrow(new WebApplicationException("mock error"));
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () -> {
            containerTypeClient.getContainerType(isoCode);
        });
    }

}