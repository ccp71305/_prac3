package com.inttra.mercury.registration.common;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.config.RegistrationDynamoConfig;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RegistrationDynamoModule - Unit Tests")
class RegistrationDynamoModuleUnitTest {

    @Mock
    private RegistrationConfig registrationConfig;

    @Mock
    private Environment environment;

    @Mock
    private EnhancedDynamoRepository<RegistrationDetail, DefaultPartitionKey<String>> enhancedRepository;

    @Mock
    private DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> databaseRepository;

    private RegistrationDynamoModule module;
    private RegistrationDynamoConfig dynamoConfig;

    @BeforeEach
    void setUp() {
        // Setup default DynamoDB configuration with valid environment
        dynamoConfig = RegistrationDynamoConfig.builder()
                .environment("_prod")
                .readCapacityUnits(5L)
                .writeCapacityUnits(5L)
                .region("us-east-1")
                .build();

        when(registrationConfig.getDynamoDbConfig()).thenReturn(dynamoConfig);
    }

    @Test
    @DisplayName("constructor - with valid config and environment - should create instance")
    void constructor_withValidConfigAndEnvironment_shouldCreateInstance() {
        // When
        RegistrationDynamoModule result = assertDoesNotThrow(() ->
                new RegistrationDynamoModule(registrationConfig, environment)
        );

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("constructor - with null config - should create instance")
    void constructor_withNullConfig_shouldCreateInstance() {
        // When
        RegistrationDynamoModule result = assertDoesNotThrow(() ->
                new RegistrationDynamoModule(null, environment)
        );

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("constructor - with null environment - should create instance")
    void constructor_withNullEnvironment_shouldCreateInstance() {
        // When
        RegistrationDynamoModule result = assertDoesNotThrow(() ->
                new RegistrationDynamoModule(registrationConfig, null)
        );

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("configure - with valid config - should bind configurations")
    void configure_withValidConfig_shouldBindConfigurations() {
        // Given
        module = new RegistrationDynamoModule(registrationConfig, environment);

        // When
        Injector injector = assertDoesNotThrow(() ->
                Guice.createInjector(module)
        );

        // Then
        assertNotNull(injector);
        RegistrationConfig boundConfig = injector.getInstance(RegistrationConfig.class);
        assertNotNull(boundConfig);
        assertEquals(registrationConfig, boundConfig);

        DynamoRepositoryConfig repoConfig = injector.getInstance(DynamoRepositoryConfig.class);
        assertNotNull(repoConfig);
        assertEquals(RegistrationDetail.class, repoConfig.getDomainType());
    }


    @Test
    @DisplayName("provideDynamoDbClientConfig - with invalid endpoint override - should throw exception")
    void provideDynamoDbClientConfig_withInvalidEndpointOverride_shouldThrowException() {
        // Given
        module = new RegistrationDynamoModule(registrationConfig, environment);
        dynamoConfig.setEndpointOverride("invalid-uri");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                module.provideDynamoDbClientConfig(registrationConfig)
        );
    }



    @Test
    @DisplayName("provideDatabaseRepository - with enhanced repository - should return repository")
    void provideDatabaseRepository_withEnhancedRepository_shouldReturnRepository() {
        // Given
        module = new RegistrationDynamoModule(registrationConfig, environment);

        // When
        DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> result = assertDoesNotThrow(() ->
                module.provideDatabaseRepository(enhancedRepository)
        );

        // Then
        assertNotNull(result);
        assertEquals(enhancedRepository, result);
    }

    @Test
    @DisplayName("provideDatabaseRepository - with null enhanced repository - should not throw")
    void provideDatabaseRepository_withNullEnhancedRepository_shouldNotThrow() {
        // Given
        module = new RegistrationDynamoModule(registrationConfig, environment);

        // When & Then
        DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> result = assertDoesNotThrow(() ->
                module.provideDatabaseRepository(null)
        );
    }

    @Test
    @DisplayName("provideRegistrationDao - with valid repository - should create DAO")
    void provideRegistrationDao_withValidRepository_shouldCreateDao() {
        // Given
        module = new RegistrationDynamoModule(registrationConfig, environment);

        // When
        RegistrationDao result = assertDoesNotThrow(() ->
                module.provideRegistrationDao(databaseRepository)
        );

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("provideRegistrationDao - with null repository - should not throw during creation")
    void provideRegistrationDao_withNullRepository_shouldNotThrowDuringCreation() {
        // Given
        module = new RegistrationDynamoModule(registrationConfig, environment);

        // When & Then
        assertDoesNotThrow(() ->
                module.provideRegistrationDao(null)
        );
    }

}
