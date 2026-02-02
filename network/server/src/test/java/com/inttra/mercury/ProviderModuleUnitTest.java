package com.inttra.mercury;

import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProviderModule - Unit Tests")
class ProviderModuleUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Test
    @DisplayName("constructor - with valid parameters - should create instance")
    void constructor_withValidParameters_shouldCreateInstance() {
        ProviderModule module = new ProviderModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - should not throw")
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(() -> new ProviderModule(mockConfig, mockEnvironment));
    }

    @Test
    @DisplayName("constructor - with null config - should not throw but may fail later")
    void constructor_withNullConfig_shouldNotThrowButMayFailLater() {
        // Constructor doesn't validate parameters, so it won't throw
        ProviderModule module = new ProviderModule(null, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - with null environment - should not throw but may fail later")
    void constructor_withNullEnvironment_shouldNotThrowButMayFailLater() {
        // Constructor doesn't validate parameters, so it won't throw
        ProviderModule module = new ProviderModule(mockConfig, null);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        ProviderModule module1 = new ProviderModule(mockConfig, mockEnvironment);
        ProviderModule module2 = new ProviderModule(mockConfig, mockEnvironment);

        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("constructor - should create non-null instance")
    void constructor_shouldCreateNonNullInstance() {
        ProviderModule module = new ProviderModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }
}
