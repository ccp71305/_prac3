package com.inttra.mercury.oceanschedules.portpair.generator.module;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import io.searchbox.client.JestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JestModuleTest {

    private ElasticSearchServiceConfig mockConfig;

    @BeforeEach
    void setUp() {
        mockConfig = mock(ElasticSearchServiceConfig.class);
        // Set up common mock config values
        when(mockConfig.getEndpointUrl()).thenReturn("http://localhost:9200");
        when(mockConfig.getRegion()).thenReturn("us-east-1");
        when(mockConfig.getService()).thenReturn("es");
        when(mockConfig.getConnTimeoutMillis()).thenReturn(5000);
        when(mockConfig.getReadTimeoutMillis()).thenReturn(5000);
        when(mockConfig.getMaxRetries()).thenReturn(3);
    }

    @Test
    void testModuleConfigureWithAwsSigningClient() {
        // Given: config without username (AWS signing client)
        when(mockConfig.getUsername()).thenReturn(null);

        // When: creating the module
        JestModule jestModule = new JestModule(mockConfig);
        Injector injector = Guice.createInjector(jestModule);

        // Then: JestClient should be bound and retrievable
        JestClient client = injector.getInstance(JestClient.class);
        assertNotNull(client, "JestClient should be bound in the module");
    }

    @Test
    void testModuleConfigureWithUsernamePasswordClient() {
        // Given: config with username and password
        when(mockConfig.getUsername()).thenReturn("elastic");
        when(mockConfig.getPassword()).thenReturn("password123");

        // When: creating the module
        JestModule jestModule = new JestModule(mockConfig);
        Injector injector = Guice.createInjector(jestModule);

        // Then: JestClient should be bound and retrievable
        JestClient client = injector.getInstance(JestClient.class);
        assertNotNull(client, "JestClient should be bound in the module");
    }

    @Test
    void testNewClientWithNullUsername() {
        // Given: config with null username (should use AWS signing)
        when(mockConfig.getUsername()).thenReturn(null);

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created
        assertNotNull(client, "JestClient should be created for AWS signing");
    }

    @Test
    void testNewClientWithEmptyUsername() {
        // Given: config with empty username (should use AWS signing)
        when(mockConfig.getUsername()).thenReturn("");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created
        assertNotNull(client, "JestClient should be created for AWS signing when username is empty");
    }

    @Test
    void testNewClientWithUsername() {
        // Given: config with username and password
        when(mockConfig.getUsername()).thenReturn("elastic");
        when(mockConfig.getPassword()).thenReturn("password123");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created
        assertNotNull(client, "JestClient should be created with username/password authentication");
    }

    @Test
    void testNewClientWithDifferentRegion() {
        // Given: config with different region
        when(mockConfig.getUsername()).thenReturn(null);
        when(mockConfig.getRegion()).thenReturn("eu-west-1");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created
        assertNotNull(client, "JestClient should be created with custom region");
    }

    @Test
    void testNewClientWithNullRegion() {
        // Given: config with null region (should use default)
        when(mockConfig.getUsername()).thenReturn(null);
        when(mockConfig.getRegion()).thenReturn(null);

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created with default region
        assertNotNull(client, "JestClient should be created with default region when null");
    }

    @Test
    void testNewClientWithEmptyRegion() {
        // Given: config with empty region (should use default)
        when(mockConfig.getUsername()).thenReturn(null);
        when(mockConfig.getRegion()).thenReturn("");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created with default region
        assertNotNull(client, "JestClient should be created with default region when empty");
    }

    @Test
    void testNewClientWithCustomTimeouts() {
        // Given: config with custom timeouts
        when(mockConfig.getUsername()).thenReturn("elastic");
        when(mockConfig.getPassword()).thenReturn("password123");
        when(mockConfig.getConnTimeoutMillis()).thenReturn(10000);
        when(mockConfig.getReadTimeoutMillis()).thenReturn(15000);

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created with custom timeouts
        assertNotNull(client, "JestClient should be created with custom timeouts");
    }

    @Test
    void testNewClientWithCustomMaxRetries() {
        // Given: config with custom max retries
        when(mockConfig.getUsername()).thenReturn(null);
        when(mockConfig.getMaxRetries()).thenReturn(5);

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created with custom retry count
        assertNotNull(client, "JestClient should be created with custom max retries");
    }

    @Test
    void testNewClientWithZeroMaxRetries() {
        // Given: config with zero max retries
        when(mockConfig.getUsername()).thenReturn("elastic");
        when(mockConfig.getPassword()).thenReturn("password123");
        when(mockConfig.getMaxRetries()).thenReturn(0);

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created with zero retries
        assertNotNull(client, "JestClient should be created with zero max retries");
    }

    @Test
    void testNewClientWithDifferentService() {
        // Given: config with different service name
        when(mockConfig.getUsername()).thenReturn(null);
        when(mockConfig.getService()).thenReturn("es-custom");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created
        assertNotNull(client, "JestClient should be created with custom service name");
    }

    @Test
    void testNewClientWithHttpsEndpoint() {
        // Given: config with HTTPS endpoint
        when(mockConfig.getUsername()).thenReturn("elastic");
        when(mockConfig.getPassword()).thenReturn("password123");
        when(mockConfig.getEndpointUrl()).thenReturn("https://secure.elastic.com:9200");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created
        assertNotNull(client, "JestClient should be created with HTTPS endpoint");
    }

    @Test
    void testNewClientWithPasswordButNoUsername() {
        // Given: config with password but no username (edge case, should use AWS signing)
        when(mockConfig.getUsername()).thenReturn(null);
        when(mockConfig.getPassword()).thenReturn("password123");

        // When: creating a client
        JestClient client = JestModule.newClient(mockConfig);

        // Then: client should be created using AWS signing path
        assertNotNull(client, "JestClient should be created using AWS signing when username is null");
    }

    @Test
    void testMultipleClientsFromSameConfig() {
        // Given: same config used multiple times
        when(mockConfig.getUsername()).thenReturn("elastic");
        when(mockConfig.getPassword()).thenReturn("password123");

        // When: creating multiple clients
        JestClient client1 = JestModule.newClient(mockConfig);
        JestClient client2 = JestModule.newClient(mockConfig);

        // Then: both clients should be created (but different instances)
        assertNotNull(client1, "First JestClient should be created");
        assertNotNull(client2, "Second JestClient should be created");
        assertNotSame(client1, client2, "Each call should create a new client instance");
    }

    @Test
    void testModuleWithNullConfig() {
        // Given: null config
        // When & Then: constructor should accept null
        assertDoesNotThrow(() -> {
            new JestModule(null);
        }, "Module constructor should accept null config");
    }
}
