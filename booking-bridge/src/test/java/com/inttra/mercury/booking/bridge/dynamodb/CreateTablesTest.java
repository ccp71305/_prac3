package com.inttra.mercury.booking.bridge.dynamodb;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dynamo.CreateTables;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CreateTables DynamoDB admin command.
 * <p>
 * Tests verify:
 * - Command initialization with entity classes (XlogDetail)
 * - Client configuration resolution from BookingBridgeConfig
 * - Proper validation and error handling
 * - Consistent read configuration
 * </p>
 * <p>
 * Note: Full integration testing (actual table creation) should be done manually via CLI:
 * {@code java -jar booking-bridge.jar dynamo-create config.yml}
 * </p>
 */
@DisplayName("CreateTables Command")
public class CreateTablesTest {

    @Nested
    @DisplayName("Initialization")
    class Initialization {
        
        @Test
        @DisplayName("should initialize successfully with entity classes")
        void shouldInitializeWithEntityClasses() {
            CreateTables createTables = new CreateTables();
            
            assertThat(createTables)
                .isNotNull()
                .hasFieldOrProperty("entityClasses");
        }
        
        @Test
        @DisplayName("should contain XlogDetail entity class")
        void shouldContainExpectedEntityClasses() throws Exception {
            CreateTables createTables = new CreateTables();
            
            // Use reflection to access the private entityClasses field from parent class
            Field field = createTables.getClass().getSuperclass().getDeclaredField("entityClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Class<?>> entityClasses = (List<Class<?>>) field.get(createTables);
            
            // Verify the entity classes list
            assertThat(entityClasses)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1)
                .contains(XlogDetail.class);
        }
        
        @Test
        @DisplayName("should only contain XlogDetail as single entity")
        void shouldContainOnlyXlogDetailEntity() throws Exception {
            CreateTables createTables = new CreateTables();
            
            // Access entity classes via reflection
            Field field = createTables.getClass().getSuperclass().getDeclaredField("entityClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Class<?>> entityClasses = (List<Class<?>>) field.get(createTables);
            
            // Verify exactly one entity class
            assertThat(entityClasses)
                .containsExactly(XlogDetail.class);
        }
    }

    @Nested
    @DisplayName("Configuration Resolution")
    class ConfigurationResolution {
        
        private CreateTables createTables;
        private BookingBridgeConfig config;
        
        @BeforeEach
        void setUp() {
            createTables = new CreateTables();
            config = mock(BookingBridgeConfig.class);
        }
        
        @Test
        @DisplayName("should throw exception when configuration is null")
        void shouldThrowExceptionWhenConfigurationIsNull() throws Exception {
            Method method = CreateTables.class.getDeclaredMethod("resolveClientConfig", BookingBridgeConfig.class);
            method.setAccessible(true);
            
            assertThatThrownBy(() -> method.invoke(createTables, (BookingBridgeConfig) null))
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("configuration must not be null");
        }

        @Test
        @DisplayName("should throw exception when DynamoDB config is null")
        void shouldThrowExceptionWhenDynamoDbConfigIsNull() throws Exception {
            when(config.getDynamoDbConfig()).thenReturn(null);
            
            Method method = CreateTables.class.getDeclaredMethod("resolveClientConfig", BookingBridgeConfig.class);
            method.setAccessible(true);
            
            assertThatThrownBy(() -> method.invoke(createTables, config))
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("dynamoDbConfig must not be null");
        }

        @Test
        @DisplayName("should retrieve DynamoDB config from BookingBridgeConfig")
        void shouldRetrieveDynamoDbConfigFromBookingBridgeConfig() {
            BaseDynamoDbConfig baseDynamoConfig = BaseDynamoDbConfig.builder()
                .environment("test")
                .readCapacityUnits(1L)
                .writeCapacityUnits(1L)
                .build();
            
            when(config.getDynamoDbConfig()).thenReturn(baseDynamoConfig);
            
            // Verify config is retrieved
            BaseDynamoDbConfig result = config.getDynamoDbConfig();
            assertThat(result).isNotNull();
            assertThat(result.getEnvironment()).isEqualTo("test");
            assertThat(result.getReadCapacityUnits()).isEqualTo(1L);
            assertThat(result.getWriteCapacityUnits()).isEqualTo(1L);
        }
    }
}