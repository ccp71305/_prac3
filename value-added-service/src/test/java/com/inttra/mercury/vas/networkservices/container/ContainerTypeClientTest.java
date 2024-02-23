package com.inttra.mercury.vas.networkservices.container;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;

import static com.inttra.mercury.vas.TestUtil.createContainerType;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ContainerTypeClientTest {
    @Mocked
    private NetworkClient networkClient;

    private ContainerTypeClient containerTypeClient;

    @Before
    public void setUp() throws Exception {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        containerTypeClient = new ContainerTypeClient(serviceDefinition, networkClient);
    }

    @Test
    public void getContainerType() {
        String isoCode = "iso";
        ContainerType containerType = createContainerType(isoCode);
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = Arrays.asList(containerType);
        }};
        ContainerType actualContainerType = containerTypeClient.getContainerType(isoCode);
        assertEquals(containerType, actualContainerType);
    }

    @Test
    public void getContainerTypeNotFound() {
        String isoCode = "iso";
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = null;
        }};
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

    @Test(expected = Exception.class)
    public void getContainerTypeWithNetworkFail() {
        String isoCode = "iso";
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = new WebApplicationException("mock error");
        }};
        ContainerType actualContainerType = containerTypeClient.getContainerType(isoCode);
    }

}