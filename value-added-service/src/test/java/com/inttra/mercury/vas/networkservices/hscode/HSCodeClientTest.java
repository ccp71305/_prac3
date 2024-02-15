package com.inttra.mercury.vas.networkservices.hscode;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.hscode.model.HSCode;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;

import static com.inttra.mercury.vas.TestUtil.createHSCode;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class HSCodeClientTest {
    @Mocked
    private NetworkClient networkClient;

    private HSCodeClient hsCodeClient;

    @Before
    public void setUp() throws Exception {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        hsCodeClient = new HSCodeClient(serviceDefinition, networkClient);
    }

    @Test
    public void getHSCode() {
        String hs = "hs";
        HSCode hsCode = createHSCode(hs);
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = Arrays.asList(hsCode);
        }};
        HSCode actualHsCode = hsCodeClient.getHSCode(hs);
        assertEquals(hsCode, actualHsCode);
    }

    @Test
    public void getHSCodeNotFound() {
        String hs = "hs";
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = null;
        }};
        HSCode actualHsCode = hsCodeClient.getHSCode(hs);
        assertNull(actualHsCode);
    }

    @Test
    public void getHSCodeNullCode() {
        HSCode actualHsCode = hsCodeClient.getHSCode(null);
        assertNull(actualHsCode);
    }

    @Test
    public void getHSCodeEmptyCode() {
        HSCode actualHsCode = hsCodeClient.getHSCode("");
        assertNull(actualHsCode);
    }

    @Test(expected = Exception.class)
    public void getHSCodeWithNetworkFail() {
        String hs = "hs";
        HSCode hsCode = createHSCode(hs);
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = new WebApplicationException("mock error");
        }};
        HSCode actualHsCode = hsCodeClient.getHSCode(hs);
    }
}