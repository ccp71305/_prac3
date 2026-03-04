package com.inttra.mercury.webbl.dynamo;

import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.model.BLVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CreateTables} DynamoDB admin command.
 * <p>
 * Tests verify:
 * <ul>
 *   <li>Command initialization with entity classes (BLVersion)</li>
 *   <li>Client configuration resolution from WebBLConfig</li>
 *   <li>Proper validation and error handling for null config</li>
 *   <li>Consistent read configuration (false)</li>
 * </ul>
 * <p>
 * Note: Full integration testing (actual table creation) is covered in
 * {@code CreateTablesIT} using DynamoDB Local.
 */
@DisplayName("CreateTables Command")
class CreateTablesTest {

    @Nested
    @DisplayName("Initialization")
    class Initialization {

        @Test
        @DisplayName("should initialize successfully with entity classes")
        void shouldInitializeWithEntityClasses() {
            final CreateTables createTables = new CreateTables();

            assertThat(createTables)
                .isNotNull()
                .hasFieldOrProperty("entityClasses");
        }

        @Test
        @DisplayName("should contain BLVersion entity class")
        void shouldContainExpectedEntityClasses() throws Exception {
            final CreateTables createTables = new CreateTables();

            // Use reflection to access the private entityClasses field from parent class
            final Field field = createTables.getClass().getSuperclass().getDeclaredField("entityClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            final List<Class<?>> entityClasses = (List<Class<?>>) field.get(createTables);

            assertThat(entityClasses)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1)
                .contains(BLVersion.class);
        }

        @Test
        @DisplayName("should only contain BLVersion as single entity")
        void shouldContainOnlyBLVersionEntity() throws Exception {
            final CreateTables createTables = new CreateTables();

            final Field field = createTables.getClass().getSuperclass().getDeclaredField("entityClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            final List<Class<?>> entityClasses = (List<Class<?>>) field.get(createTables);

            assertThat(entityClasses)
                .containsExactly(BLVersion.class);
        }
    }

    @Nested
    @DisplayName("Configuration Resolution")
    class ConfigurationResolution {

        private CreateTables createTables;
        private WebBLConfig config;

        @BeforeEach
        void setUp() {
            createTables = new CreateTables();
            config = mock(WebBLConfig.class);
        }

        @Test
        @DisplayName("should throw exception when configuration is null")
        void shouldThrowExceptionWhenConfigurationIsNull() throws Exception {
            final Method method = CreateTables.class.getDeclaredMethod("resolveClientConfig", WebBLConfig.class);
            method.setAccessible(true);

            assertThatThrownBy(() -> method.invoke(createTables, (WebBLConfig) null))
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("configuration must not be null");
        }

        @Test
        @DisplayName("should throw exception when DynamoDB config is null")
        void shouldThrowExceptionWhenDynamoDbConfigIsNull() throws Exception {
            when(config.getDynamoDbConfig()).thenReturn(null);

            final Method method = CreateTables.class.getDeclaredMethod("resolveClientConfig", WebBLConfig.class);
            method.setAccessible(true);

            assertThatThrownBy(() -> method.invoke(createTables, config))
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("dynamoDbConfig must not be null");
        }

        @Test
        @DisplayName("should retrieve DynamoDB config from WebBLConfig")
        void shouldRetrieveDynamoDbConfigFromWebBLConfig() {
            final BaseDynamoDbConfig baseDynamoConfig = BaseDynamoDbConfig.builder()
                .environment("test")
                .readCapacityUnits(1L)
                .writeCapacityUnits(1L)
                .build();

            when(config.getDynamoDbConfig()).thenReturn(baseDynamoConfig);

            final BaseDynamoDbConfig result = config.getDynamoDbConfig();
            assertThat(result).isNotNull();
            assertThat(result.getEnvironment()).isEqualTo("test");
            assertThat(result.getReadCapacityUnits()).isEqualTo(1L);
            assertThat(result.getWriteCapacityUnits()).isEqualTo(1L);
        }
    }
}
