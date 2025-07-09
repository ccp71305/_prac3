package networkservice.uiconfiguration;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.contains;

public class UIConfigurationServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private UIConfigurationService uiConfigurationService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        uiConfigurationService = new UIConfigurationService(serviceDefinition, client);
    }

    @Test
    public void testGetCarrierConnectionsV2Configuration_Enabled() {
        Map<String, String> response = new HashMap<>();
        response.put("carrierConnectionsV2Enabled", "true");
        when(client.get(anyString(), isNull(), eq(Map.class))).thenReturn(Optional.of(response));

        boolean result = uiConfigurationService.getCarrierConnectionsV2Configuration();

        assertTrue(result);
        verify(client).get(contains("/carrierconnections-v2-config"), isNull(), eq(Map.class));
    }

    @Test
    public void testGetCarrierConnectionsV2Configuration_Disabled() {
        Map<String, String> response = new HashMap<>();
        response.put("carrierConnectionsV2Enabled", "false");
        when(client.get(anyString(), isNull(), eq(Map.class))).thenReturn(Optional.of(response));

        boolean result = uiConfigurationService.getCarrierConnectionsV2Configuration();

        assertFalse(result);
    }

    @Test
    public void testGetCarrierConnectionsV2Configuration_NullResponse() {
        when(client.get(anyString(), isNull(), eq(Map.class))).thenReturn(Optional.empty());

        boolean result = uiConfigurationService.getCarrierConnectionsV2Configuration();

        assertFalse(result);
    }

    @Test
    public void testGetE2ProxyFlagEnabled_True() {
        Map<String, String> response = new HashMap<>();
        response.put("e2ProxyEnabled", "true");
        when(client.get(anyString(), isNull(), eq(Map.class))).thenReturn(Optional.of(response));

        boolean result = uiConfigurationService.getE2ProxyFlagEnabled();

        assertTrue(result);
        verify(client).get(contains("?name=e2ProxyEnabled"), isNull(), eq(Map.class));
    }

    @Test
    public void testGetE2ProxyFlagEnabled_False() {
        Map<String, String> response = new HashMap<>();
        response.put("e2ProxyEnabled", "false");
        when(client.get(anyString(), isNull(), eq(Map.class))).thenReturn(Optional.of(response));

        boolean result = uiConfigurationService.getE2ProxyFlagEnabled();

        assertFalse(result);
    }

    @Test
    public void testGetE2ProxyFlagEnabled_EmptyMap() {
        when(client.get(anyString(), isNull(), eq(Map.class))).thenReturn(Optional.of(Collections.emptyMap()));

        boolean result = uiConfigurationService.getE2ProxyFlagEnabled();

        assertFalse(result);
    }
}
