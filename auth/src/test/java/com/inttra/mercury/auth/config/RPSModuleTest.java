package com.inttra.mercury.auth.config;

import com.google.inject.Binder;
import com.google.inject.CreationException;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import io.dropwizard.client.JerseyClientConfiguration;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("RPSModule Tests")
class RPSModuleTest {

    @Mock
    private AuthServiceConfig authServiceConfig;
    
    @Mock
    private Environment environment;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("should create RPSModule with valid parameters")
        void shouldCreateRPSModuleWithValidParameters() {
            // When
            RPSModule module = new RPSModule(authServiceConfig, environment);

            // Then
            assertThat(module).isNotNull();
        }

        @Test
        @DisplayName("should create RPSModule with null authServiceConfig")
        void shouldCreateRPSModuleWithNullAuthServiceConfig() {
            // When
            RPSModule module = new RPSModule(null, environment);

            // Then
            assertThat(module).isNotNull();
        }

        @Test
        @DisplayName("should create RPSModule with null environment")
        void shouldCreateRPSModuleWithNullEnvironment() {
            // When
            RPSModule module = new RPSModule(authServiceConfig, null);

            // Then
            assertThat(module).isNotNull();
        }

        @Test
        @DisplayName("should create RPSModule with both parameters null")
        void shouldCreateRPSModuleWithBothParametersNull() {
            // When
            RPSModule module = new RPSModule(null, null);

            // Then
            assertThat(module).isNotNull();
        }
    }

    @Nested
    @DisplayName("configure() Tests")
    class ConfigureTests {

        @Test
        @DisplayName("should configure successfully with valid ACCUITY OfacCheckType")
        void shouldConfigureSuccessfullyWithValidAccuityOfacCheckType() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("ACCUITY");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then - Should not throw exception
            Injector injector = Guice.createInjector(module);
            assertThat(injector).isNotNull();
        }

        @Test
        @DisplayName("should configure successfully with valid RPS OfacCheckType")
        void shouldConfigureSuccessfullyWithValidRPSOfacCheckType() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("RPS");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then - Should not throw exception
            Injector injector = Guice.createInjector(module);
            assertThat(injector).isNotNull();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when OfacCheckType is invalid")
        void shouldThrowExceptionWhenOfacCheckTypeIsInvalid() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("INVALID_TYPE");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then - valueOf throws IllegalArgumentException for invalid enum value
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class)
                    .hasRootCauseInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should throw exception when OfacCheckType is null")
        void shouldThrowExceptionWhenOfacCheckTypeIsNull() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn(null);
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class);
        }

        @Test
        @DisplayName("should throw exception when OfacCheckType is empty string")
        void shouldThrowExceptionWhenOfacCheckTypeIsEmpty() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class);
        }

        @Test
        @DisplayName("should throw exception when OfacCheckType has wrong case")
        void shouldThrowExceptionWhenOfacCheckTypeHasWrongCase() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("accuity");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class);
        }

        @Test
        @DisplayName("should not bind RestrictedPartyScreeningService when rpsServiceDefinition is null")
        void shouldNotBindServiceWhenRpsServiceDefinitionIsNull() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("ACCUITY");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When
            Injector injector = Guice.createInjector(module);

            // Then - Service should not be bound, attempting to get it should fail
            assertThatThrownBy(() -> injector.getInstance(RestrictedPartyScreeningService.class))
                    .isInstanceOf(com.google.inject.ConfigurationException.class);
        }

        @Test
        @DisplayName("should handle multiple module configurations")
        void shouldHandleMultipleModuleConfigurations() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("RPS");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module1 = new RPSModule(authServiceConfig, environment);
            RPSModule module2 = new RPSModule(authServiceConfig, environment);

            // When/Then - Both should configure successfully
            Injector injector1 = Guice.createInjector(module1);
            Injector injector2 = Guice.createInjector(module2);
            
            assertThat(injector1).isNotNull();
            assertThat(injector2).isNotNull();
        }

        @Test
        @DisplayName("should validate OfacCheckType even when rpsServiceDefinition is provided")
        void shouldValidateOfacCheckTypeEvenWithServiceDefinition() {
            // Given - Invalid type but with service definition
            ServiceDefinition serviceDefinition = createServiceDefinition();
            JerseyClientConfiguration jerseyConfig = mock(JerseyClientConfiguration.class);
            
            when(authServiceConfig.getOfacCheckType()).thenReturn("INVALID");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(serviceDefinition);
            when(authServiceConfig.getJerseyClientConfiguration()).thenReturn(jerseyConfig);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then - Should fail validation before attempting to bind service
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class)
                    .hasRootCauseInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("should handle whitespace in OfacCheckType")
        void shouldHandleWhitespaceInOfacCheckType() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn(" RPS ");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then - Should throw exception as whitespace is not trimmed
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class);
        }

        @Test
        @DisplayName("should handle special characters in OfacCheckType")
        void shouldHandleSpecialCharactersInOfacCheckType() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("RPS@#$");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class);
        }

        @Test
        @DisplayName("should handle numeric OfacCheckType")
        void shouldHandleNumericOfacCheckType() {
            // Given
            when(authServiceConfig.getOfacCheckType()).thenReturn("123");
            when(authServiceConfig.getRpsServiceDefinition()).thenReturn(null);

            RPSModule module = new RPSModule(authServiceConfig, environment);

            // When/Then
            assertThatThrownBy(() -> Guice.createInjector(module))
                    .isInstanceOf(CreationException.class);
        }
    }

    // Helper method
    private ServiceDefinition createServiceDefinition() {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("rps-service");
        serviceDefinition.setUri("http://localhost:8080/rps");
        serviceDefinition.setClientId("test-client");
        serviceDefinition.setClientSecret("test-secret");
        return serviceDefinition;
    }
}
