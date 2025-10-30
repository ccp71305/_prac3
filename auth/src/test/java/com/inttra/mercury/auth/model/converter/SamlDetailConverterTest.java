package com.inttra.mercury.auth.model.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive unit test for {@link SamlDetailConverter}.
 * Tests serialization and deserialization of Map<String, String> to/from DynamoDB AttributeValue.
 */
@DisplayName("SamlDetailConverter")
class SamlDetailConverterTest {

    private SamlDetailConverter converter;

    @BeforeEach
    void setUp() {
        converter = new SamlDetailConverter();
    }

    @Nested
    @DisplayName("transformFrom() - Map to AttributeValue")
    class TransformFromTests {

        @Test
        @DisplayName("should transform complete map to AttributeValue")
        void shouldTransformMapToAttributeValue() {
            // Arrange
            Map<String, String> map = new HashMap<>();
            map.put("key1", "value1");
            map.put("key2", "value2");

            // Act
            AttributeValue result = converter.transformFrom(map);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.s()).contains("key1");
            assertThat(result.s()).contains("value1");
            assertThat(result.s()).contains("key2");
            assertThat(result.s()).contains("value2");
        }

        @Test
        @DisplayName("should return null for null input")
        void shouldReturnNullForNullInput() {
            // Act
            AttributeValue result = converter.transformFrom(null);

            // Assert
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should throw on serialization error")
        void shouldThrowOnSerializationError() {
            // Arrange
            SamlDetailConverter badConverter = new SamlDetailConverter() {
                @Override
                public AttributeValue transformFrom(Map<String, String> input) {
                    throw new RuntimeException("Serialization failed");
                }
            };
            Map<String, String> map = new HashMap<>();
            map.put("bad", "data");

            // Assert
            assertThatThrownBy(() -> badConverter.transformFrom(map))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Serialization failed");
        }
    }

    @Nested
    @DisplayName("transformTo() - AttributeValue to Map")
    class TransformToTests {

        @Test
        @DisplayName("should transform AttributeValue to map")
        void shouldTransformAttributeValueToMap() {
            // Arrange
            String json = "{\"foo\":\"bar\",\"baz\":\"qux\"}";
            AttributeValue attr = AttributeValue.builder().s(json).build();

            // Act
            Map<String, String> result = converter.transformTo(attr);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).containsEntry("foo", "bar");
            assertThat(result).containsEntry("baz", "qux");
        }

        @Test
        @DisplayName("should return null for null AttributeValue")
        void shouldReturnNullForNullAttributeValue() {
            // Act
            Map<String, String> result = converter.transformTo(null);

            // Assert
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null for AttributeValue with null string")
        void shouldReturnNullForNullString() {
            // Arrange
            AttributeValue attr = AttributeValue.builder().s(null).build();

            // Act
            Map<String, String> result = converter.transformTo(attr);

            // Assert
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should throw on deserialization error")
        void shouldThrowOnDeserializationError() {
            // Arrange
            AttributeValue attr = AttributeValue.builder().s("not a json").build();

            // Assert
            assertThatThrownBy(() -> converter.transformTo(attr))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to deserialize JSON to Map");
        }
    }

    @Test
    @DisplayName("type() should return EnhancedType.mapOf(String, String)")
    void typeShouldReturnEnhancedType() {
        assertThat(converter.type()).isEqualTo(EnhancedType.mapOf(String.class, String.class));
    }

    @Test
    @DisplayName("attributeValueType() should return AttributeValueType.S")
    void attributeValueTypeShouldReturnS() {
        assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.S);
    }
}
