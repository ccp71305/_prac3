package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.dynamodb.FlexibleLocalDateTimeDeserializer;
import com.inttra.mercury.booking.util.MetaData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Tests for {@link MetaDataConverter.MetaDataDynamoDbMixIn}.
 * <p>
 * The MixIn is an abstract inner class used purely for Jackson annotation overrides.
 * It cannot (and should not) be instantiated directly. Instead, these tests exercise
 * the serialization/deserialization behavior it enables on {@link ObjectMapper},
 * covering every annotation on the MixIn:
 * <ul>
 *   <li>{@code @JsonFormat(shape = STRING)} → ISO T-separator serialization</li>
 *   <li>{@code @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)} → flexible format parsing</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)} → unknown fields are silently ignored</li>
 * </ul>
 */
@DisplayName("MetaDataDynamoDbMixIn")
class MetaDataDynamoDbMixInTest {

    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
        mapper.registerModule(javaTimeModule);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.addMixIn(MetaData.class, MetaDataConverter.MetaDataDynamoDbMixIn.class);
    }

    @Test
    @DisplayName("should serialize timestamp with ISO T-separator format (not SQS space format)")
    void shouldSerializeTimestampWithTSeparator() throws JsonProcessingException {
        LocalDateTime ts = LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780_000_000);
        MetaData metaData = MetaData.builder()
                .messageId("msg-001")
                .timestamp(ts)
                .build();

        String json = mapper.writeValueAsString(metaData);

        // MixIn overrides @JsonFormat to shape=STRING → ISO T-separator
        assertThat(json).contains("2020-04-14T10:21:53");
        // Must NOT produce SQS space-separator format
        assertThat(json).doesNotContain("2020-04-14 10:21:53");
    }

    @Test
    @DisplayName("should deserialize timestamp with ISO T-separator via FlexibleLocalDateTimeDeserializer")
    void shouldDeserializeTimestampWithTSeparator() throws JsonProcessingException {
        String json = "{\"timestamp\":\"2020-04-14T10:21:53.78\"}";

        MetaData metaData = mapper.readValue(json, MetaData.class);

        assertThat(metaData.getTimestamp()).isNotNull();
        assertThat(metaData.getTimestamp())
                .isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780_000_000));
    }

    @Test
    @DisplayName("should deserialize timestamp with space-separator via FlexibleLocalDateTimeDeserializer")
    void shouldDeserializeTimestampWithSpaceSeparator() throws JsonProcessingException {
        String json = "{\"timestamp\":\"2020-04-14 10:21:53.78\"}";

        MetaData metaData = mapper.readValue(json, MetaData.class);

        assertThat(metaData.getTimestamp()).isNotNull();
        assertThat(metaData.getTimestamp())
                .isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780_000_000));
    }

    @Test
    @DisplayName("should ignore unknown properties via @JsonIgnoreProperties(ignoreUnknown = true)")
    void shouldIgnoreUnknownProperties() {
        String json = "{\"timestamp\":\"2020-04-14T10:21:53\", \"unknownField\":\"someValue\"}";

        assertThatCode(() -> mapper.readValue(json, MetaData.class))
                .doesNotThrowAnyException();
    }
}
