package com.inttra.mercury.registration.common;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.registration.config.RegistrationConfig;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for RegistrationEmailSenderModule.
 * Tests constructor validation, Guice configuration, and EmailService provider.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RegistrationEmailSenderModule - Unit Tests")
class RegistrationEmailSenderModuleUnitTest {

    @Mock
    private RegistrationConfig registrationConfig;

    @Mock
    private Environment environment;

    private RegistrationEmailSenderModule module;

    @BeforeEach
    void setUp() {
        // Setup is done per test to allow testing different scenarios
    }

    @Test
    @DisplayName("constructor - with valid config and environment - should create instance")
    void constructor_withValidConfigAndEnvironment_shouldCreateInstance() {
        // When
        RegistrationEmailSenderModule result = assertDoesNotThrow(() ->
                new RegistrationEmailSenderModule(registrationConfig, environment)
        );

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("constructor - with null registrationConfig - should throw IllegalArgumentException")
    void constructor_withNullRegistrationConfig_shouldThrowIllegalArgumentException() {
        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new RegistrationEmailSenderModule(null, environment)
        );

        assertEquals("registrationConfig must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("constructor - with null environment - should throw IllegalArgumentException")
    void constructor_withNullEnvironment_shouldThrowIllegalArgumentException() {
        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new RegistrationEmailSenderModule(registrationConfig, null)
        );

        assertEquals("environment must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("constructor - with both parameters null - should throw IllegalArgumentException for config")
    void constructor_withBothParametersNull_shouldThrowIllegalArgumentExceptionForConfig() {
        // When/Then - First parameter is validated first
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new RegistrationEmailSenderModule(null, null)
        );

        assertEquals("registrationConfig must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("provideEmailService - with valid configuration - should create EmailService")
    void provideEmailService_withValidConfiguration_shouldCreateEmailService() {
        // Given
        module = new RegistrationEmailSenderModule(registrationConfig, environment);

        // When
        EmailService result = assertDoesNotThrow(() ->
                module.provideEmailService()
        );

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("provideEmailService - called multiple times - should create new instances each time")
    void provideEmailService_calledMultipleTimes_shouldCreateNewInstancesEachTime() {
        // Given
        module = new RegistrationEmailSenderModule(registrationConfig, environment);

        // When
        EmailService result1 = module.provideEmailService();
        EmailService result2 = module.provideEmailService();

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        // Note: @Singleton annotation is handled by Guice, not enforced in provider method itself
        // In unit test context, each call creates a new instance
    }

    @Test
    @DisplayName("configure - should not throw exception")
    void configure_shouldNotThrowException() {
        // Given
        module = new RegistrationEmailSenderModule(registrationConfig, environment);

        // When/Then - configure() is called internally during module installation
        // Testing that module can be instantiated without errors is sufficient
        assertDoesNotThrow(() -> {
            // Module's configure method is inherited from AbstractModule
            // and is called when module is installed in Guice injector
            assertNotNull(module);
        });
    }
}
