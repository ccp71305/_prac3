package com.inttra.mercury.booking.dynamodb;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("FlexibleLocalDateTimeDeserializer")
class FlexibleLocalDateTimeDeserializerTest {

    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
        mapper.registerModule(module);
    }

    @Nested
    @DisplayName("ISO format with T separator")
    class IsoFormat {

        @Test
        @DisplayName("should parse ISO format with 2 fractional digits")
        void twoFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14T10:21:53.78\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780000000));
        }

        @Test
        @DisplayName("should parse ISO format with 3 fractional digits")
        void threeFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14T10:21:53.780\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780000000));
        }

        @Test
        @DisplayName("should parse ISO format with no fractional digits")
        void noFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14T10:21:53\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53));
        }

        @Test
        @DisplayName("should parse ISO format with 1 fractional digit")
        void oneFractionDigit() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14T10:21:53.7\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 700000000));
        }

        @Test
        @DisplayName("should parse ISO format with 6 fractional digits (microseconds)")
        void sixFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14T10:21:53.123456\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 123456000));
        }

        @Test
        @DisplayName("should parse exact format from reported bug")
        void reportedBugFormat() throws Exception {
            LocalDateTime result = mapper.readValue("\"2026-03-27T09:29:31.15\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2026, 3, 27, 9, 29, 31, 150000000));
        }
    }

    @Nested
    @DisplayName("space-separated format")
    class SpaceFormat {

        @Test
        @DisplayName("should parse space-separated format with 2 fractional digits")
        void twoFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14 10:21:53.78\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780000000));
        }

        @Test
        @DisplayName("should parse space-separated format with 3 fractional digits")
        void threeFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14 10:21:53.780\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53, 780000000));
        }

        @Test
        @DisplayName("should parse space-separated format with no fractional digits")
        void noFractionDigits() throws Exception {
            LocalDateTime result = mapper.readValue("\"2020-04-14 10:21:53\"", LocalDateTime.class);
            assertThat(result).isEqualTo(LocalDateTime.of(2020, 4, 14, 10, 21, 53));
        }
    }

    @Nested
    @DisplayName("edge cases")
    class EdgeCases {

        @Test
        @DisplayName("should return null for null input")
        void nullInput() throws Exception {
            LocalDateTime result = mapper.readValue("null", LocalDateTime.class);
            assertThat(result).isNull();
        }

        @ParameterizedTest
        @ValueSource(strings = {"\"not-a-date\"", "\"2020/04/14 10:21:53\""})
        @DisplayName("should throw for unparseable dates")
        void unparseableDate(String input) {
            assertThatThrownBy(() -> mapper.readValue(input, LocalDateTime.class))
                    .isInstanceOf(Exception.class);
        }
    }
}
