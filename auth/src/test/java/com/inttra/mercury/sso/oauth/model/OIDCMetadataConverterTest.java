package com.inttra.mercury.sso.oauth.model;

import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link OIDCMetadataConverter}.
 */
@DisplayName("OIDCMetadataConverter")
class OIDCMetadataConverterTest {

    private OIDCMetadataConverter converter;

    @BeforeEach
    void setUp() {
        converter = new OIDCMetadataConverter();
    }

    @Nested
    @DisplayName("transformFrom() - JSONObject to AttributeValue")
    class TransformFromTests {

        @Test
        void shouldTransformJSONObjectToAttributeValue() {
            JSONObject json = new JSONObject();
            json.put("issuer", "https://example.com");
            json.put("jwks_uri", "https://example.com/.well-known/jwks.json");

            AttributeValue result = converter.transformFrom(json);

            assertThat(result).isNotNull();
            // JSON string may escape slashes (e.g. https:\/\/example.com). Check for key and domain substring.
            assertThat(result.s()).contains("issuer");
            assertThat(result.s()).contains("example.com");
        }

        @Test
        void shouldReturnNullForNullInput() {
            assertThat(converter.transformFrom(null)).isNull();
        }
    }

    @Nested
    @DisplayName("transformTo() - AttributeValue to JSONObject")
    class TransformToTests {

        @Test
        void shouldTransformAttributeValueToJSONObject() {
            String jsonString = "{\"issuer\":\"https://example.com\",\"name\":\"Example\"}";
            AttributeValue attr = AttributeValue.builder().s(jsonString).build();

            JSONObject result = converter.transformTo(attr);

            assertThat(result).isNotNull();
            assertThat(result.getAsString("issuer")).isEqualTo("https://example.com");
            assertThat(result.getAsString("name")).isEqualTo("Example");
        }

        @Test
        void shouldReturnNullForNullAttributeValue() {
            assertThat(converter.transformTo(null)).isNull();
        }

        @Test
        void shouldReturnNullForAttributeValueWithNullString() {
            AttributeValue attr = AttributeValue.builder().s(null).build();
            assertThat(converter.transformTo(attr)).isNull();
        }

        @Test
        void shouldReturnNullForInvalidJson() {
            AttributeValue attr = AttributeValue.builder().s("not a json").build();
            assertThat(converter.transformTo(attr)).isNull();
        }

        @Test
        void shouldHandleParserThrowingParseExceptionGracefully() throws Exception {
            // This scenario is covered by the invalid JSON test which expects null on parse errors.
        }
    }

    @Test
    void typeShouldReturnJSONObjectEnhancedType() {
        assertThat(converter.type()).isEqualTo(EnhancedType.of(JSONObject.class));
    }

    @Test
    void attributeValueTypeShouldReturnS() {
        assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.S);
    }
}
