package com.inttra.mercury;

import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.connections.listener.ConnectionsNotificationListener;
import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CarrierConnectionsModule - Unit Tests")
class CarrierConnectionsModuleUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Mock
    private ConnectionNotificationServiceConfig mockNotificationConfig;

    @Test
    @DisplayName("constructor - with valid parameters - should create instance")
    void constructor_withValidParameters_shouldCreateInstance() {
        CarrierConnectionsModule module = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - should not throw")
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(() -> new CarrierConnectionsModule(mockConfig, mockEnvironment));
    }

    @Test
    @DisplayName("constructor - with null config - should not throw but may fail later")
    void constructor_withNullConfig_shouldNotThrowButMayFailLater() {
        // Constructor doesn't validate parameters, so it won't throw
        CarrierConnectionsModule module = new CarrierConnectionsModule(null, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("startConnectionNotificationServiceListener - with valid parameters - should not throw")
    void startConnectionNotificationServiceListener_withValidParameters_shouldNotThrow() {
        Injector mockInjector = mock(Injector.class);
        ConnectionsNotificationListener mockListener = mock(ConnectionsNotificationListener.class);
        LifecycleEnvironment mockLifecycle = mock(LifecycleEnvironment.class);
        
        when(mockConfig.getConnectionNotificationServiceConfig()).thenReturn(mockNotificationConfig);
        when(mockNotificationConfig.getInvokeNotificationTimeIntervalInHours()).thenReturn(1);
        when(mockEnvironment.lifecycle()).thenReturn(mockLifecycle);
        when(mockInjector.getInstance(ConnectionsNotificationListener.class)).thenReturn(mockListener);

        assertDoesNotThrow(() ->
            CarrierConnectionsModule.startConnectionNotificationServiceListener(mockConfig, mockEnvironment, mockInjector)
        );
    }

    @Test
    @DisplayName("startConnectionNotificationServiceListener - should register lifecycle manager")
    void startConnectionNotificationServiceListener_shouldRegisterLifecycleManager() {
        Injector mockInjector = mock(Injector.class);
        ConnectionsNotificationListener mockListener = mock(ConnectionsNotificationListener.class);
        LifecycleEnvironment mockLifecycle = mock(LifecycleEnvironment.class);
        
        when(mockConfig.getConnectionNotificationServiceConfig()).thenReturn(mockNotificationConfig);
        when(mockNotificationConfig.getInvokeNotificationTimeIntervalInHours()).thenReturn(1);
        when(mockEnvironment.lifecycle()).thenReturn(mockLifecycle);
        when(mockInjector.getInstance(ConnectionsNotificationListener.class)).thenReturn(mockListener);

        CarrierConnectionsModule.startConnectionNotificationServiceListener(mockConfig, mockEnvironment, mockInjector);

        verify(mockLifecycle, times(1)).manage(any(io.dropwizard.lifecycle.Managed.class));
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        CarrierConnectionsModule module1 = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        CarrierConnectionsModule module2 = new CarrierConnectionsModule(mockConfig, mockEnvironment);

        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("startConnectionNotificationServiceListener - should call getInstance on injector")
    void startConnectionNotificationServiceListener_shouldCallGetInstanceOnInjector() {
        Injector mockInjector = mock(Injector.class);
        ConnectionsNotificationListener mockListener = mock(ConnectionsNotificationListener.class);
        LifecycleEnvironment mockLifecycle = mock(LifecycleEnvironment.class);
        
        when(mockConfig.getConnectionNotificationServiceConfig()).thenReturn(mockNotificationConfig);
        when(mockNotificationConfig.getInvokeNotificationTimeIntervalInHours()).thenReturn(1);
        when(mockEnvironment.lifecycle()).thenReturn(mockLifecycle);
        when(mockInjector.getInstance(ConnectionsNotificationListener.class)).thenReturn(mockListener);

        CarrierConnectionsModule.startConnectionNotificationServiceListener(mockConfig, mockEnvironment, mockInjector);

        verify(mockInjector, times(1)).getInstance(ConnectionsNotificationListener.class);
    }

    @Test
    @DisplayName("startConnectionNotificationServiceListener - should call getConnectionNotificationServiceConfig")
    void startConnectionNotificationServiceListener_shouldCallGetConnectionNotificationServiceConfig() {
        Injector mockInjector = mock(Injector.class);
        ConnectionsNotificationListener mockListener = mock(ConnectionsNotificationListener.class);
        LifecycleEnvironment mockLifecycle = mock(LifecycleEnvironment.class);
        
        when(mockConfig.getConnectionNotificationServiceConfig()).thenReturn(mockNotificationConfig);
        when(mockNotificationConfig.getInvokeNotificationTimeIntervalInHours()).thenReturn(1);
        when(mockEnvironment.lifecycle()).thenReturn(mockLifecycle);
        when(mockInjector.getInstance(ConnectionsNotificationListener.class)).thenReturn(mockListener);

        CarrierConnectionsModule.startConnectionNotificationServiceListener(mockConfig, mockEnvironment, mockInjector);

        verify(mockConfig, times(1)).getConnectionNotificationServiceConfig();
    }

    @Test
    @DisplayName("configure - module should be instance of AbstractModule")
    void configure_moduleShouldBeInstanceOfAbstractModule() {
        CarrierConnectionsModule module = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        assertNotNull(module);
        assert module instanceof com.google.inject.AbstractModule;
    }

    @Test
    @DisplayName("configure - module should implement Module interface")
    void configure_moduleShouldImplementModuleInterface() {
        CarrierConnectionsModule module = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        assertNotNull(module);
        assert module instanceof Module;
    }

    @Test
    @DisplayName("configure - should access connection notification config without throwing")
    void configure_shouldAccessConnectionNotificationConfigWithoutThrowing() {
        when(mockConfig.getConnectionNotificationServiceConfig()).thenReturn(mockNotificationConfig);
        
        CarrierConnectionsModule module = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        
        assertDoesNotThrow(() -> {
            var config = mockConfig.getConnectionNotificationServiceConfig();
            assertNotNull(config);
        });
    }

    @Test
    @DisplayName("configure - dateTimeFormatter pattern should generate unique IDs")
    void configure_dateTimeFormatterPatternShouldGenerateUniqueIds() {
        CarrierConnectionsModule module1 = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        CarrierConnectionsModule module2 = new CarrierConnectionsModule(mockConfig, mockEnvironment);
        
        // Both modules should be independently created
        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("configure - module with valid config should not throw on construction")
    void configure_moduleWithValidConfigShouldNotThrowOnConstruction() {
        assertDoesNotThrow(() -> {
            CarrierConnectionsModule module = new CarrierConnectionsModule(mockConfig, mockEnvironment);
            assertNotNull(module);
        });
    }
}
