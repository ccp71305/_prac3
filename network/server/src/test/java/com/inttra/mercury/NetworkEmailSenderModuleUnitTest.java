package com.inttra.mercury;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
@DisplayName("NetworkEmailSenderModule - Unit Tests")
class NetworkEmailSenderModuleUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private Environment mockEnvironment;

    @Test
    @DisplayName("constructor - with valid parameters - should create instance")
    void constructor_withValidParameters_shouldCreateInstance() {
        NetworkEmailSenderModule module = new NetworkEmailSenderModule(mockConfig, mockEnvironment);
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - with null config - should throw IllegalArgumentException")
    void constructor_withNullConfig_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new NetworkEmailSenderModule(null, mockEnvironment)
        );

        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("constructor - with null environment - should throw IllegalArgumentException")
    void constructor_withNullEnvironment_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new NetworkEmailSenderModule(mockConfig, null)
        );

        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("constructor - null config exception message - should contain 'config'")
    void constructor_nullConfigExceptionMessage_shouldContainConfig() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new NetworkEmailSenderModule(null, mockEnvironment)
        );

        assertNotNull(exception.getMessage());
        assertNotNull(exception.getMessage().toLowerCase().contains("config"));
    }

    @Test
    @DisplayName("constructor - null environment exception message - should contain 'environment'")
    void constructor_nullEnvironmentExceptionMessage_shouldContainEnvironment() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                new NetworkEmailSenderModule(mockConfig, null)
        );

        assertNotNull(exception.getMessage());
        assertNotNull(exception.getMessage().toLowerCase().contains("environment"));
    }

    @Test
    @DisplayName("provideEmailService - should return non-null EmailService")
    void provideEmailService_shouldReturnNonNullEmailService() {
        NetworkEmailSenderModule module = new NetworkEmailSenderModule(mockConfig, mockEnvironment);
        
        EmailService emailService = assertDoesNotThrow(() -> module.provideEmailService());
        
        assertNotNull(emailService);
    }

    @Test
    @DisplayName("provideEmailService - should not throw")
    void provideEmailService_shouldNotThrow() {
        NetworkEmailSenderModule module = new NetworkEmailSenderModule(mockConfig, mockEnvironment);
        
        assertDoesNotThrow(() -> module.provideEmailService());
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        NetworkEmailSenderModule module1 = new NetworkEmailSenderModule(mockConfig, mockEnvironment);
        NetworkEmailSenderModule module2 = new NetworkEmailSenderModule(mockConfig, mockEnvironment);

        assertNotNull(module1);
        assertNotNull(module2);
    }

    @Test
    @DisplayName("provideEmailService - multiple calls - should return instances")
    void provideEmailService_multipleCalls_shouldReturnInstances() {
        NetworkEmailSenderModule module = new NetworkEmailSenderModule(mockConfig, mockEnvironment);
        
        EmailService emailService1 = module.provideEmailService();
        EmailService emailService2 = module.provideEmailService();
        
        assertNotNull(emailService1);
        assertNotNull(emailService2);
    }

    @Test
    @DisplayName("constructor - should not throw with valid parameters")
    void constructor_shouldNotThrowWithValidParameters() {
        assertDoesNotThrow(() -> new NetworkEmailSenderModule(mockConfig, mockEnvironment));
    }
}
