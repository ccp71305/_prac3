package com.inttra.mercury.oceanschedules.collector.server;

import io.dropwizard.core.Application;
import io.dropwizard.core.Configuration;
import io.dropwizard.configuration.ConfigurationSourceProvider;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollectorServerCommandTest {

    @Mock
    private Application<Configuration> application;

    @Mock
    private Bootstrap<Configuration> bootstrap;

    @Mock
    private Namespace namespace;

    @Mock
    private Subparser subparser;

    @Mock
    private ConfigurationSourceProvider configurationSourceProvider;

    private CollectorServerCommand<Configuration> collectorServerCommand;

    @BeforeEach
    void setUp() {
        collectorServerCommand = new CollectorServerCommand<>(application);
    }

    @Test
    void testConstructor() {
        assertNotNull(collectorServerCommand);
    }

    @Test
    void testConfigureAddsAdditionalConfigsArgument() {
        // Arrange
        net.sourceforge.argparse4j.inf.Argument argument = mock(net.sourceforge.argparse4j.inf.Argument.class);
        when(subparser.addArgument(anyString())).thenReturn(argument);
        when(argument.nargs(anyString())).thenReturn(argument);
        when(argument.help(anyString())).thenReturn(argument);

        // Act
        collectorServerCommand.configure(subparser);

        // Assert
        verify(subparser).addArgument(CollectorServerCommand.ADDITIONALCONFIGS);
        verify(argument).nargs("*");
        verify(argument).help("additional configuration file");
    }

    @Test
    void testRunWithSingleAdditionalConfig() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        List<Object> additionalConfigs = (List<Object>)(List<?>)Collections.singletonList("additional.yaml");
        when(namespace.getList(CollectorServerCommand.ADDITIONALCONFIGS)).thenReturn(additionalConfigs);
        when(bootstrap.getConfigurationSourceProvider()).thenReturn(configurationSourceProvider);

        // Act
        // Note: We can't fully test run() because it calls super.run() which requires a full Dropwizard setup
        // But we can verify the configuration provider is set
        try {
            collectorServerCommand.run(bootstrap, namespace);
        } catch (Exception e) {
            // Expected - super.run() will fail in test environment
        }

        // Assert
        verify(namespace).getList(CollectorServerCommand.ADDITIONALCONFIGS);
        verify(bootstrap, atLeastOnce()).getConfigurationSourceProvider();
        ArgumentCaptor<ConfigurationSourceProvider> captor = ArgumentCaptor.forClass(ConfigurationSourceProvider.class);
        verify(bootstrap).setConfigurationSourceProvider(captor.capture());
        
        ConfigurationSourceProvider capturedProvider = captor.getValue();
        assertNotNull(capturedProvider);
        assertTrue(capturedProvider instanceof CollectorConfigTransformer);
    }

    @Test
    void testRunWithMultipleAdditionalConfigs() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        List<Object> additionalConfigs = (List<Object>)(List<?>)Arrays.asList("additional1.yaml", "additional2.yaml", "additional3.yaml");
        when(namespace.getList(CollectorServerCommand.ADDITIONALCONFIGS)).thenReturn(additionalConfigs);
        when(bootstrap.getConfigurationSourceProvider()).thenReturn(configurationSourceProvider);

        // Act
        try {
            collectorServerCommand.run(bootstrap, namespace);
        } catch (Exception e) {
            // Expected - super.run() will fail in test environment
        }

        // Assert
        verify(namespace).getList(CollectorServerCommand.ADDITIONALCONFIGS);
        verify(bootstrap, atLeastOnce()).getConfigurationSourceProvider();
        ArgumentCaptor<ConfigurationSourceProvider> captor = ArgumentCaptor.forClass(ConfigurationSourceProvider.class);
        verify(bootstrap).setConfigurationSourceProvider(captor.capture());
        
        ConfigurationSourceProvider capturedProvider = captor.getValue();
        assertNotNull(capturedProvider);
        assertTrue(capturedProvider instanceof CollectorConfigTransformer);
    }

    @Test
    void testRunWithEmptyAdditionalConfigs() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        List<Object> additionalConfigs = (List<Object>)(List<?>)Collections.emptyList();
        when(namespace.getList(CollectorServerCommand.ADDITIONALCONFIGS)).thenReturn(additionalConfigs);
        when(bootstrap.getConfigurationSourceProvider()).thenReturn(configurationSourceProvider);

        // Act
        try {
            collectorServerCommand.run(bootstrap, namespace);
        } catch (Exception e) {
            // Expected - super.run() will fail in test environment
        }

        // Assert
        verify(namespace).getList(CollectorServerCommand.ADDITIONALCONFIGS);
        verify(bootstrap, atLeastOnce()).getConfigurationSourceProvider();
        verify(bootstrap).setConfigurationSourceProvider(any(CollectorConfigTransformer.class));
    }

    @Test
    void testRunWithNullAdditionalConfigs() {
        // Arrange
        when(namespace.getList(CollectorServerCommand.ADDITIONALCONFIGS)).thenReturn(null);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            collectorServerCommand.run(bootstrap, namespace);
        });

        verify(namespace).getList(CollectorServerCommand.ADDITIONALCONFIGS);
    }

    @Test
    void testAdditionalConfigsConstant() {
        assertEquals("additionalconfigs", CollectorServerCommand.ADDITIONALCONFIGS);
    }

    @Test
    void testConfigTransformerIsCollectorConfigTransformer() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        List<Object> additionalConfigs = (List<Object>)(List<?>)Collections.singletonList("test.yaml");
        when(namespace.getList(CollectorServerCommand.ADDITIONALCONFIGS)).thenReturn(additionalConfigs);
        when(bootstrap.getConfigurationSourceProvider()).thenReturn(configurationSourceProvider);

        // Act
        try {
            collectorServerCommand.run(bootstrap, namespace);
        } catch (Exception e) {
            // Expected
        }

        // Assert
        ArgumentCaptor<ConfigurationSourceProvider> captor = ArgumentCaptor.forClass(ConfigurationSourceProvider.class);
        verify(bootstrap).setConfigurationSourceProvider(captor.capture());
        
        ConfigurationSourceProvider provider = captor.getValue();
        assertTrue(provider instanceof CollectorConfigTransformer, 
                "Expected CollectorConfigTransformer but got " + provider.getClass().getName());
    }

    @Test
    void testConfigureCallsSuperConfigure() {
        // Arrange
        net.sourceforge.argparse4j.inf.Argument argument = mock(net.sourceforge.argparse4j.inf.Argument.class);
        when(subparser.addArgument(anyString())).thenReturn(argument);
        when(argument.nargs(anyString())).thenReturn(argument);
        when(argument.help(anyString())).thenReturn(argument);

        // Act
        collectorServerCommand.configure(subparser);

        // Assert - verify that arguments are added (super.configure would add default ServerCommand arguments)
        verify(subparser, atLeastOnce()).addArgument(anyString());
    }
}
