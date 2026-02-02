package com.inttra.mercury;

import com.google.inject.Binder;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
@DisplayName("MonitoringModule - Unit Tests")
class MonitoringModuleUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Test
    @DisplayName("constructor - with valid parameters - should create instance")
    void constructor_withValidParameters_shouldCreateInstance() {
        MonitoringModule module = new MonitoringModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - should not throw")
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(() -> new MonitoringModule(mockConfig, mockEnvironment));
    }

    @Test
    @DisplayName("configure - should not throw")
    void configure_shouldNotThrow() {
        MonitoringModule module = new MonitoringModule(mockConfig, mockEnvironment);
        
        assertDoesNotThrow(() -> {
            Binder mockBinder = mock(Binder.class);
            module.configure(mockBinder);
        });
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        MonitoringModule module1 = new MonitoringModule(mockConfig, mockEnvironment);
        MonitoringModule module2 = new MonitoringModule(mockConfig, mockEnvironment);

        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("configure - with empty implementation - should not throw")
    void configure_withEmptyImplementation_shouldNotThrow() {
        MonitoringModule module = new MonitoringModule(mockConfig, mockEnvironment);
        Binder mockBinder = mock(Binder.class);
        
        assertDoesNotThrow(() -> module.configure(mockBinder));
    }

    @Test
    @DisplayName("constructor - should create non-null instance")
    void constructor_shouldCreateNonNullInstance() {
        MonitoringModule module = new MonitoringModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }
}
