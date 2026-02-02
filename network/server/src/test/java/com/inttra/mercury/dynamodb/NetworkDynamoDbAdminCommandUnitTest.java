package com.inttra.mercury.dynamodb;

import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("NetworkDynamoDbAdminCommand - Unit Tests")
class NetworkDynamoDbAdminCommandUnitTest {

    @Mock
    private NetworkServicesConfig mockConfig;

    @Mock
    private BaseDynamoDbConfig mockDynamoConfig;

    @Test
    @DisplayName("constructor - should initialize with entity classes")
    void constructor_shouldInitializeWithEntityClasses() {
        assertDoesNotThrow(() -> new NetworkDynamoDbAdminCommand());
    }

    @Test
    @DisplayName("constructor - should not throw")
    void constructor_shouldNotThrow() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();
        assertNotNull(command);
    }

    @Test
    @DisplayName("resolveClientConfig - with null configuration - should throw IllegalArgumentException")
    void resolveClientConfig_withNullConfiguration_shouldThrowIllegalArgumentException() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                command.resolveClientConfig(null)
        );

        assertEquals("configuration must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("resolveClientConfig - with null dynamoDbConfig - should throw IllegalArgumentException")
    void resolveClientConfig_withNullDynamoDbConfig_shouldThrowIllegalArgumentException() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();
        when(mockConfig.getDynamoDbConfig()).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                command.resolveClientConfig(mockConfig)
        );

        assertEquals("dynamoDbConfig must not be null", exception.getMessage());
        verify(mockConfig, times(1)).getDynamoDbConfig();
    }

    @Test
    @DisplayName("resolveClientConfig - null configuration exception message - should be correct")
    void resolveClientConfig_nullConfigurationExceptionMessage_shouldBeCorrect() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                command.resolveClientConfig(null)
        );

        assertEquals("configuration must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("resolveClientConfig - null dynamoDbConfig exception message - should be correct")
    void resolveClientConfig_nullDynamoDbConfigExceptionMessage_shouldBeCorrect() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();
        when(mockConfig.getDynamoDbConfig()).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                command.resolveClientConfig(mockConfig)
        );

        assertEquals("dynamoDbConfig must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("constructor - multiple instances - should create independently")
    void constructor_multipleInstances_shouldCreateIndependently() {
        NetworkDynamoDbAdminCommand command1 = new NetworkDynamoDbAdminCommand();
        NetworkDynamoDbAdminCommand command2 = new NetworkDynamoDbAdminCommand();

        assertNotNull(command1);
        assertNotNull(command2);
    }

    @Test
    @DisplayName("resolveClientConfig - should call getDynamoDbConfig")
    void resolveClientConfig_shouldCallGetDynamoDbConfig() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();
        when(mockConfig.getDynamoDbConfig()).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                command.resolveClientConfig(mockConfig)
        );

        verify(mockConfig, times(1)).getDynamoDbConfig();
    }

    @Test
    @DisplayName("constructor - should create non-null instance")
    void constructor_shouldCreateNonNullInstance() {
        NetworkDynamoDbAdminCommand command = new NetworkDynamoDbAdminCommand();
        
        assertNotNull(command);
    }
}
