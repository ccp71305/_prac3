package com.inttra.mercury.vas.networkservices.hscode;

import com.inttra.mercury.config.ServiceDefinition;
import static com.inttra.mercury.vas.TestUtil.createHSCode;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.hscode.model.HSCode;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

public class HSCodeClientTest implements AutoCloseable {
    @Mock
    private NetworkClient networkClient;

    private HSCodeClient hsCodeClient;
    private AutoCloseable mocks;

    @BeforeEach
    public void setUp() throws Exception {
        mocks = MockitoAnnotations.openMocks(this);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        hsCodeClient = new HSCodeClient(serviceDefinition, networkClient);
       
    }

     @Override
        public void close() throws Exception {
            if (mocks != null) {
                mocks.close();
            }
        }

    @Test
    public void getHSCode() {
        String hs = "hs";
        HSCode hsCode = createHSCode(hs);
    Mockito.when(
        networkClient.get(
            Mockito.anyString(),
            Mockito.<MultivaluedHashMap<String, Object>>any(),
            Mockito.<GenericType<Object>>any())
    ).thenReturn(Arrays.asList(hsCode));
        HSCode actualHsCode = hsCodeClient.getHSCode(hs);
        assertEquals(hsCode, actualHsCode);
    }

    @Test
    public void getHSCodeNotFound() {
        String hs = "hs";
    Mockito.when(
        networkClient.get(
            Mockito.anyString(),
            Mockito.<MultivaluedHashMap<String, Object>>any(),
            Mockito.<GenericType<Object>>any())
    ).thenReturn(null);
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
   
}