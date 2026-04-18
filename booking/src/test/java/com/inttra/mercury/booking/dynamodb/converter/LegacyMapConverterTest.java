package com.inttra.mercury.booking.dynamodb.converter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LegacyMapConverter")
class LegacyMapConverterTest {

    @Nested
    @DisplayName("toSimpleValue")
    class ToSimpleValue {

        @Test
        @DisplayName("should convert S type to String")
        void stringType() {
            AttributeValue av = AttributeValue.builder().s("hello").build();
            assertThat(LegacyMapConverter.toSimpleValue(av)).isEqualTo("hello");
        }

        @Test
        @DisplayName("should convert N type integer to Java Integer")
        void integerNumberType() {
            AttributeValue av = AttributeValue.builder().n("42").build();
            assertThat(LegacyMapConverter.toSimpleValue(av)).isEqualTo(42);
        }

        @Test
        @DisplayName("should convert N type large number to Java Long")
        void longNumberType() {
            AttributeValue av = AttributeValue.builder().n(String.valueOf(Long.MAX_VALUE)).build();
            assertThat(LegacyMapConverter.toSimpleValue(av)).isEqualTo(Long.MAX_VALUE);
        }

        @Test
        @DisplayName("should convert N type decimal to Java Double")
        void decimalNumberType() {
            AttributeValue av = AttributeValue.builder().n("1.5").build();
            assertThat(LegacyMapConverter.toSimpleValue(av)).isEqualTo(1.5);
        }

        @Test
        @DisplayName("should convert N type 1 to Integer 1 (enables Jackson int→boolean coercion)")
        void booleanAsNumberOne() {
            AttributeValue av = AttributeValue.builder().n("1").build();
            Object result = LegacyMapConverter.toSimpleValue(av);
            assertThat(result).isEqualTo(1);
            assertThat(result).isInstanceOf(Integer.class);
        }

        @Test
        @DisplayName("should convert N type 0 to Integer 0")
        void booleanAsNumberZero() {
            AttributeValue av = AttributeValue.builder().n("0").build();
            Object result = LegacyMapConverter.toSimpleValue(av);
            assertThat(result).isEqualTo(0);
            assertThat(result).isInstanceOf(Integer.class);
        }

        @Test
        @DisplayName("should convert BOOL type to Boolean")
        void boolType() {
            AttributeValue av = AttributeValue.builder().bool(true).build();
            assertThat(LegacyMapConverter.toSimpleValue(av)).isEqualTo(true);
        }

        @Test
        @DisplayName("should convert NUL type to null")
        void nulType() {
            AttributeValue av = AttributeValue.builder().nul(true).build();
            assertThat(LegacyMapConverter.toSimpleValue(av)).isNull();
        }

        @Test
        @DisplayName("should return null for null input")
        void nullInput() {
            assertThat(LegacyMapConverter.toSimpleValue(null)).isNull();
        }
    }

    @Nested
    @DisplayName("toSimpleMap")
    class ToSimpleMap {

        @Test
        @DisplayName("should convert DynamoDB Map to simple Java Map")
        void simpleMap() {
            Map<String, AttributeValue> dynamoMap = Map.of(
                "name", AttributeValue.builder().s("John").build(),
                "age", AttributeValue.builder().n("30").build(),
                "active", AttributeValue.builder().bool(true).build()
            );

            Map<String, Object> result = LegacyMapConverter.toSimpleMap(dynamoMap);

            assertThat(result).hasSize(3);
            assertThat(result.get("name")).isEqualTo("John");
            assertThat(result.get("age")).isEqualTo(30);
            assertThat(result.get("active")).isEqualTo(true);
        }

        @Test
        @DisplayName("should handle nested Map")
        void nestedMap() {
            Map<String, AttributeValue> innerMap = Map.of(
                "city", AttributeValue.builder().s("NYC").build()
            );
            Map<String, AttributeValue> dynamoMap = Map.of(
                "address", AttributeValue.builder().m(innerMap).build()
            );

            Map<String, Object> result = LegacyMapConverter.toSimpleMap(dynamoMap);

            assertThat(result).hasSize(1);
            @SuppressWarnings("unchecked")
            Map<String, Object> addressMap = (Map<String, Object>) result.get("address");
            assertThat(addressMap.get("city")).isEqualTo("NYC");
        }
    }

    @Nested
    @DisplayName("toSimpleList")
    class ToSimpleList {

        @Test
        @DisplayName("should convert DynamoDB List to simple Java List")
        void simpleList() {
            List<AttributeValue> dynamoList = List.of(
                AttributeValue.builder().s("a").build(),
                AttributeValue.builder().s("b").build()
            );

            List<Object> result = LegacyMapConverter.toSimpleList(dynamoList);

            assertThat(result).containsExactly("a", "b");
        }

        @Test
        @DisplayName("should handle List of Maps (DynamoDB Document list)")
        void listOfMaps() {
            Map<String, AttributeValue> item1 = Map.of(
                "key", AttributeValue.builder().s("value1").build()
            );
            Map<String, AttributeValue> item2 = Map.of(
                "key", AttributeValue.builder().s("value2").build()
            );
            List<AttributeValue> dynamoList = List.of(
                AttributeValue.builder().m(item1).build(),
                AttributeValue.builder().m(item2).build()
            );

            List<Object> result = LegacyMapConverter.toSimpleList(dynamoList);

            assertThat(result).hasSize(2);
            @SuppressWarnings("unchecked")
            Map<String, Object> first = (Map<String, Object>) result.get(0);
            assertThat(first.get("key")).isEqualTo("value1");
        }
    }
}
