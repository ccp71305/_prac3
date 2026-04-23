package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.util.MetaData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MetaDataConverter")
class MetaDataConverterTest {

    private MetaDataConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MetaDataConverter();
    }

    @Nested
    @DisplayName("transformFrom")
    class TransformFrom {

        @Test
        @DisplayName("should return null attribute for null input")
        void nullInput() {
            AttributeValue result = converter.transformFrom(null);
            assertThat(result.nul()).isTrue();
        }

        @Test
        @DisplayName("should serialize MetaData to DynamoDB Map")
        void validMetaData() {
            MetaData metaData = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .bucket("test-bucket")
                    .fileName("test-file.json")
                    .component("booking")
                    .exitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .projections(Map.of("contextCode", "RAC"))
                    .build();

            AttributeValue result = converter.transformFrom(metaData);

            assertThat(result.hasM()).isTrue();
            assertThat(result.m().get("messageId").s()).isEqualTo("msg-001");
            assertThat(result.m().get("workflowId").s()).isEqualTo("wf-001");
            assertThat(result.m().get("bucket").s()).isEqualTo("test-bucket");
        }
    }

    @Nested
    @DisplayName("transformTo")
    class TransformTo {

        @Test
        @DisplayName("should return null for null attribute")
        void nullAttribute() {
            assertThat(converter.transformTo(null)).isNull();
        }

        @Test
        @DisplayName("should return null for nul attribute")
        void nulAttribute() {
            AttributeValue av = AttributeValue.builder().nul(true).build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should return null for empty string")
        void emptyString() {
            AttributeValue av = AttributeValue.builder().s("").build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should return null for non-S non-M attribute type")
        void nonStringNonMapAttribute() {
            AttributeValue av = AttributeValue.builder().n("123").build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for invalid JSON string")
        void invalidJsonString() {
            AttributeValue av = AttributeValue.builder().s("{invalid json}").build();
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> converter.transformTo(av))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Failed to deserialize MetaData from JSON")
                    .hasCauseInstanceOf(com.fasterxml.jackson.core.JsonProcessingException.class);
        }

        @Test
        @DisplayName("should deserialize JSON to MetaData")
        void validJson() {
            String json = "{\"messageId\":\"msg-001\",\"workflowId\":\"wf-001\",\"bucket\":\"test-bucket\"}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            MetaData result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getMessageId()).isEqualTo("msg-001");
            assertThat(result.getWorkflowId()).isEqualTo("wf-001");
            assertThat(result.getBucket()).isEqualTo("test-bucket");
        }

        @Test
        @DisplayName("should ignore unknown properties")
        void unknownProperties() {
            String json = "{\"messageId\":\"msg-001\",\"unknownField\":\"value\"}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            MetaData result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getMessageId()).isEqualTo("msg-001");
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve data through serialize/deserialize cycle")
        void roundTrip() {
            MetaData original = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .rootWorkflowId("root-wf")
                    .parentWorkflowId("parent-wf")
                    .bucket("test-bucket")
                    .fileName("test-file.json")
                    .component("booking")
                    .exitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .projection("contextCode", "RAC")
                    .build();

            AttributeValue av = converter.transformFrom(original);
            MetaData restored = converter.transformTo(av);

            assertThat(restored.getMessageId()).isEqualTo(original.getMessageId());
            assertThat(restored.getWorkflowId()).isEqualTo(original.getWorkflowId());
            assertThat(restored.getRootWorkflowId()).isEqualTo(original.getRootWorkflowId());
            assertThat(restored.getBucket()).isEqualTo(original.getBucket());
            assertThat(restored.getFileName()).isEqualTo(original.getFileName());
            assertThat(restored.getExitStatus()).isEqualTo(original.getExitStatus());
            assertThat(restored.getProjections()).containsEntry("contextCode", "RAC");
        }

        @Test
        @DisplayName("should preserve timestamp through serialize/deserialize cycle")
        void roundTripWithTimestamp() {
            LocalDateTime timestamp = LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780000000);
            MetaData original = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .timestamp(timestamp)
                    .build();

            AttributeValue av = converter.transformFrom(original);
            MetaData restored = converter.transformTo(av);

            assertThat(restored.getTimestamp()).isEqualTo(original.getTimestamp());
            assertThat(restored.getMessageId()).isEqualTo(original.getMessageId());
        }

        @Test
        @DisplayName("should serialize timestamp with ISO T-separator format for backward compatibility")
        void timestampSerializationFormat() {
            LocalDateTime timestamp = LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780000000);
            MetaData metaData = MetaData.builder()
                    .messageId("msg-001")
                    .timestamp(timestamp)
                    .build();

            AttributeValue av = converter.transformFrom(metaData);

            assertThat(av.hasM()).isTrue();
            String timestampStr = av.m().get("timestamp").s();
            assertThat(timestampStr).contains("T");
            assertThat(timestampStr).doesNotContain(" ");
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return MetaData enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.of(MetaData.class));
        }

        @Test
        @DisplayName("should return Map attribute value type")
        void attributeValueType() {
            assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.M);
        }
    }

    @Nested
    @DisplayName("legacy DynamoDB Document (Map) format backward compatibility")
    class LegacyMapFormat {

        @Test
        @DisplayName("should deserialize legacy Map format from old @DynamoDBDocument")
        void legacyMapFormat() {
            // Simulate old SDK v1: MetaData stored as DynamoDB Map (M) via @DynamoDBDocument
            Map<String, AttributeValue> legacyMap = Map.of(
                "messageId", AttributeValue.builder().s("legacy-msg-001").build(),
                "workflowId", AttributeValue.builder().s("legacy-wf-001").build(),
                "bucket", AttributeValue.builder().s("legacy-bucket").build(),
                "fileName", AttributeValue.builder().s("legacy-file.json").build(),
                "component", AttributeValue.builder().s("booking").build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            MetaData result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getMessageId()).isEqualTo("legacy-msg-001");
            assertThat(result.getWorkflowId()).isEqualTo("legacy-wf-001");
            assertThat(result.getBucket()).isEqualTo("legacy-bucket");
            assertThat(result.getFileName()).isEqualTo("legacy-file.json");
            assertThat(result.getComponent()).isEqualTo("booking");
        }

        @Test
        @DisplayName("should handle legacy Map with projections as nested Map")
        void legacyMapWithProjections() {
            Map<String, AttributeValue> projectionsMap = Map.of(
                "contextCode", AttributeValue.builder().s("RAC").build()
            );
            Map<String, AttributeValue> legacyMap = Map.of(
                "messageId", AttributeValue.builder().s("msg-001").build(),
                "projections", AttributeValue.builder().m(projectionsMap).build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            MetaData result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getMessageId()).isEqualTo("msg-001");
            assertThat(result.getProjections()).containsEntry("contextCode", "RAC");
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "2020-04-14T10:21:53.78",      // ISO format with T separator (old pre-upgrade format)
            "2020-04-14 10:21:53.78",       // space-separated format (interim upgrade format)
            "2020-04-14T10:21:53",          // ISO without fractional seconds
            "2020-04-14T10:21:53.780",      // ISO with 3 fractional digits
            "2020-04-14T10:21:53.7",        // ISO with 1 fractional digit
            "2026-03-27T09:29:31.15"        // exact format from reported bug
        })
        @DisplayName("should deserialize legacy Map with various timestamp formats")
        void legacyMapWithVariousTimestampFormats(String timestampStr) {
            Map<String, AttributeValue> legacyMap = Map.of(
                "messageId", AttributeValue.builder().s("msg-001").build(),
                "timestamp", AttributeValue.builder().s(timestampStr).build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            MetaData result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getTimestamp()).isNotNull();
            assertThat(result.getMessageId()).isEqualTo("msg-001");
        }
    }
}
