package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExternalClientFactoryTest {

    private ExternalClientFactory factory;
    private Set<ExternalClient> clients;

    @Mock
    private ExternalClient client1;

    @Mock
    private ExternalClient client2;

    @Mock
    private ExternalServiceDefinition serviceDefinition1;

    @Mock
    private ExternalServiceDefinition serviceDefinition2;

    @BeforeEach
    public void setUp() {
        clients = new HashSet<>();
    }

    @Test
    public void testFactory_WithValidClients() {
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(java.util.List.of("MSCU", "CMDU"));
        
        when(client2.getExternalServiceDefinition()).thenReturn(serviceDefinition2);
        when(serviceDefinition2.getScacs()).thenReturn(java.util.List.of("HLCU"));

        clients.add(client1);
        clients.add(client2);

        factory = new ExternalClientFactory(clients);

        assertNotNull(factory.getExternalClient("MSCU"));
        assertNotNull(factory.getExternalClient("CMDU"));
        assertNotNull(factory.getExternalClient("HLCU"));
        assertEquals(client1, factory.getExternalClient("MSCU"));
        assertEquals(client1, factory.getExternalClient("CMDU"));
        assertEquals(client2, factory.getExternalClient("HLCU"));
    }

    @Test
    public void testFactory_ContainsScac() {
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        clients.add(client1);
        factory = new ExternalClientFactory(clients);

        assertTrue(factory.containsScac("MSCU"));
        assertFalse(factory.containsScac("UNKNOWN"));
    }

    @Test
    public void testFactory_WithNullServiceDefinition() {
        when(client1.getExternalServiceDefinition()).thenReturn(null);

        clients.add(client1);
        factory = new ExternalClientFactory(clients);

        assertNull(factory.getExternalClient("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithNullScacs() {
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(null);

        clients.add(client1);
        factory = new ExternalClientFactory(clients);

        assertNull(factory.getExternalClient("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithEmptySet() {
        factory = new ExternalClientFactory(new HashSet<>());

        assertNull(factory.getExternalClient("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithNullSet() {
        factory = new ExternalClientFactory(null);

        assertNull(factory.getExternalClient("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithNullClient() {
        clients.add(null);
        clients.add(client1);
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        factory = new ExternalClientFactory(clients);

        assertNotNull(factory.getExternalClient("MSCU"));
        assertEquals(client1, factory.getExternalClient("MSCU"));
    }

    @Test
    public void testFactory_CaseInsensitiveScac() {
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(java.util.List.of("mscu"));

        clients.add(client1);
        factory = new ExternalClientFactory(clients);

        assertNotNull(factory.getExternalClient("MSCU"));
        assertEquals(client1, factory.getExternalClient("MSCU"));
        assertTrue(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithMultipleScacsPerClient() {
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(java.util.List.of("MSCU", "CMDU", "ANNU", "CHNL"));

        clients.add(client1);
        factory = new ExternalClientFactory(clients);

        assertEquals(client1, factory.getExternalClient("MSCU"));
        assertEquals(client1, factory.getExternalClient("CMDU"));
        assertEquals(client1, factory.getExternalClient("ANNU"));
        assertEquals(client1, factory.getExternalClient("CHNL"));
        assertTrue(factory.containsScac("MSCU"));
        assertTrue(factory.containsScac("CMDU"));
        assertTrue(factory.containsScac("ANNU"));
        assertTrue(factory.containsScac("CHNL"));
    }

    @Test
    public void testGetExternalClient_WithUnknownScac() {
        when(client1.getExternalServiceDefinition()).thenReturn(serviceDefinition1);
        when(serviceDefinition1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        clients.add(client1);
        factory = new ExternalClientFactory(clients);

        assertNull(factory.getExternalClient("UNKNOWN"));
    }
}
