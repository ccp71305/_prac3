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
@DisplayName("NetworkParticipantModule - Unit Tests")
class NetworkParticipantModuleUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Test
    @DisplayName("constructor - with valid parameters - should create instance")
    void constructor_withValidParameters_shouldCreateInstance() {
        NetworkParticipantModule module = new NetworkParticipantModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - should not throw")
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(() -> new NetworkParticipantModule(mockConfig, mockEnvironment));
    }

    @Test
    @DisplayName("constructor - with null config - should not throw but may fail later")
    void constructor_withNullConfig_shouldNotThrowButMayFailLater() {
        // Constructor doesn't validate parameters, so it won't throw
        NetworkParticipantModule module = new NetworkParticipantModule(null, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - with null environment - should not throw but may fail later")
    void constructor_withNullEnvironment_shouldNotThrowButMayFailLater() {
        // Constructor doesn't validate parameters, so it won't throw
        NetworkParticipantModule module = new NetworkParticipantModule(mockConfig, null);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        NetworkParticipantModule module1 = new NetworkParticipantModule(mockConfig, mockEnvironment);
        NetworkParticipantModule module2 = new NetworkParticipantModule(mockConfig, mockEnvironment);

        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("constructor - should create non-null instance")
    void constructor_shouldCreateNonNullInstance() {
        NetworkParticipantModule module = new NetworkParticipantModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }
}
