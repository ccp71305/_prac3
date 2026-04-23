package com.inttra.mercury.booking.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MetaData SQS serialization format")
class MetaDataSerializationTest {

    /**
     * The booking module's Json utility uses this ObjectMapper configuration
     * for serializing MetaData to SQS messages.
     */
    private final ObjectMapper sqsObjectMapper = createSqsObjectMapper();

    private static ObjectMapper createSqsObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(
                LocalDateTime.class,
                new LocalDateTimeDeserializer(Json.DATE_FORMATTER));
        mapper.registerModule(javaTimeModule);
        return mapper;
    }

    @Nested
    @DisplayName("SQS message timestamp format — must use space separator for transformer/distributor/bridge compat")
    class SqsTimestampFormat {

        @Test
        @DisplayName("should serialize timestamp with space separator for SQS messages (not ISO T)")
        void shouldSerializeWithSpaceSeparator() throws Exception {
            MetaData metaData = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .timestamp(LocalDateTime.of(2026, 4, 21, 14, 30, 18, 660000000))
                    .build();

            String json = sqsObjectMapper.writeValueAsString(metaData);

            assertThat(json).contains("\"timestamp\":\"2026-04-21 14:30:18.66\"");
            assertThat(json).doesNotContain("2026-04-21T14:30:18");
        }

        @Test
        @DisplayName("should match production SQS format: yyyy-MM-dd HH:mm:ss.SS")
        void shouldMatchProductionFormat() throws Exception {
            MetaData metaData = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .timestamp(LocalDateTime.of(2026, 4, 22, 18, 32, 37, 650000000))
                    .build();

            String json = sqsObjectMapper.writeValueAsString(metaData);

            // Production format: "timestamp": "2026-04-22 18:32:37.65"
            assertThat(json).contains("\"timestamp\":\"2026-04-22 18:32:37.65\"");
        }

        @Test
        @DisplayName("should produce format parseable by transformer's LocalDateTimeDeserializer")
        void shouldBeParseableByTransformer() throws Exception {
            MetaData original = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .timestamp(LocalDateTime.of(2026, 4, 21, 14, 30, 18, 660000000))
                    .build();

            // Serialize with booking's ObjectMapper
            String json = sqsObjectMapper.writeValueAsString(original);

            // Simulate transformer/distributor/bridge reading
            // They use LocalDateTimeDeserializer("yyyy-MM-dd HH:mm:ss.SS")
            ObjectMapper transformerMapper = new ObjectMapper();
            JavaTimeModule module = new JavaTimeModule();
            module.addDeserializer(LocalDateTime.class,
                    new LocalDateTimeDeserializer(Json.DATE_FORMATTER));
            transformerMapper.registerModule(module);

            MetaData deserialized = transformerMapper.readValue(json, MetaData.class);
            assertThat(deserialized.getTimestamp()).isEqualTo(original.getTimestamp());
        }
    }

    @Nested
    @DisplayName("Json.toJsonString serialization")
    class JsonToJsonString {

        @Test
        @DisplayName("Json.toJsonString should produce space-separated timestamp")
        void jsonToJsonStringShouldUseSpaceFormat() {
            MetaData metaData = MetaData.builder()
                    .messageId("msg-001")
                    .workflowId("wf-001")
                    .timestamp(LocalDateTime.of(2026, 4, 21, 14, 30, 18, 660000000))
                    .build();

            String json = Json.toJsonString(metaData);

            assertThat(json).contains("2026-04-21 14:30:18.66");
            assertThat(json).doesNotContain("2026-04-21T14:30:18");
        }
    }
}
