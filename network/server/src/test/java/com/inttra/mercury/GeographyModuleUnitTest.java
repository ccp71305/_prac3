package com.inttra.mercury;

import com.inttra.mercury.manage.geography.model.GeographyManagementConfig;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
@DisplayName("GeographyModule - Unit Tests")
class GeographyModuleUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Mock
    private GeographyManagementConfig mockGeographyConfig;

    @Test
    @DisplayName("constructor - with valid parameters - should create instance")
    void constructor_withValidParameters_shouldCreateInstance() {
        GeographyModule module = new GeographyModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - should not throw")
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(() -> new GeographyModule(mockConfig, mockEnvironment));
    }

    @Test
    @DisplayName("constructor - with null config - should not throw but may fail later")
    void constructor_withNullConfig_shouldNotThrowButMayFailLater() {
        // Constructor doesn't validate parameters, so it won't throw
        GeographyModule module = new GeographyModule(null, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        GeographyModule module1 = new GeographyModule(mockConfig, mockEnvironment);
        GeographyModule module2 = new GeographyModule(mockConfig, mockEnvironment);

        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("constructor - should create non-null instance")
    void constructor_shouldCreateNonNullInstance() {
        GeographyModule module = new GeographyModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }
}
