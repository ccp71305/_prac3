package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.rapidreservation.model.Condition;
import com.inttra.mercury.booking.rapidreservation.model.Operator;
import com.inttra.mercury.booking.rapidreservation.model.TargetType;
import com.inttra.mercury.booking.rapidreservation.model.ValueType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ConditionListAttributeConverter")
class ConditionListAttributeConverterTest {

    private ConditionListAttributeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new ConditionListAttributeConverter();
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
        @DisplayName("should return null attribute for empty list")
        void emptyList() {
            AttributeValue result = converter.transformFrom(Collections.emptyList());
            assertThat(result.nul()).isTrue();
        }

        @Test
        @DisplayName("should serialize condition list to DynamoDB List of Maps")
        void validConditionList() {
            Condition condition = Condition.builder()
                    .targetType(TargetType.PLACE_OF_RECEIPT)
                    .operator(Operator.EQ)
                    .valueType(ValueType.UNLOC)
                    .values(Set.of("USLAX", "USNYC"))
                    .build();

            AttributeValue result = converter.transformFrom(List.of(condition));

            assertThat(result.hasL()).isTrue();
            assertThat(result.l()).hasSize(1);
            assertThat(result.l().get(0).hasM()).isTrue();
            assertThat(result.l().get(0).m()).containsKey("targetType");
        }
    }

    @Nested
    @DisplayName("transformTo")
    class TransformTo {

        @Test
        @DisplayName("should return empty list for null attribute")
        void nullAttribute() {
            List<Condition> result = converter.transformTo(null);
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should return empty list for nul attribute")
        void nulAttribute() {
            AttributeValue av = AttributeValue.builder().nul(true).build();
            List<Condition> result = converter.transformTo(av);
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should return empty list for empty string")
        void emptyString() {
            AttributeValue av = AttributeValue.builder().s("").build();
            List<Condition> result = converter.transformTo(av);
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should deserialize JSON to condition list")
        void validJson() {
            String json = "[{\"targetType\":\"PLACE_OF_RECEIPT\",\"operator\":\"EQ\",\"valueType\":\"UNLOC\",\"values\":[\"USLAX\"]}]";
            AttributeValue av = AttributeValue.builder().s(json).build();

            List<Condition> result = converter.transformTo(av);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTargetType()).isEqualTo(TargetType.PLACE_OF_RECEIPT);
            assertThat(result.get(0).getOperator()).isEqualTo(Operator.EQ);
            assertThat(result.get(0).getValues()).containsExactly("USLAX");
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve data through serialize/deserialize cycle")
        void roundTrip() {
            Condition c1 = Condition.builder()
                    .targetType(TargetType.PLACE_OF_RECEIPT)
                    .operator(Operator.IN)
                    .valueType(ValueType.UNLOC)
                    .values(Set.of("USLAX", "USNYC"))
                    .build();
            Condition c2 = Condition.builder()
                    .targetType(TargetType.BOOKER)
                    .operator(Operator.EQ)
                    .valueType(ValueType.INTTRA_COMPANY_ID)
                    .values(Set.of("12345"))
                    .build();

            AttributeValue av = converter.transformFrom(Arrays.asList(c1, c2));
            List<Condition> restored = converter.transformTo(av);

            assertThat(restored).hasSize(2);
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return list of Condition enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.listOf(Condition.class));
        }

        @Test
        @DisplayName("should return String attribute value type")
        void attributeValueType() {
            assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.L);
        }
    }

    @Nested
    @DisplayName("legacy DynamoDB Document (List of Maps) format backward compatibility")
    class LegacyListFormat {

        @Test
        @DisplayName("should deserialize legacy List of Map format from old @DynamoDBDocument")
        void legacyListOfMaps() {
            // Simulate old SDK v1: List<Condition> stored as L of M types
            Map<String, AttributeValue> conditionMap = Map.of(
                "targetType", AttributeValue.builder().s("PLACE_OF_RECEIPT").build(),
                "operator", AttributeValue.builder().s("EQ").build(),
                "valueType", AttributeValue.builder().s("UNLOC").build(),
                "values", AttributeValue.builder().l(
                    AttributeValue.builder().s("USLAX").build()
                ).build()
            );
            AttributeValue av = AttributeValue.builder()
                .l(AttributeValue.builder().m(conditionMap).build())
                .build();

            List<Condition> result = converter.transformTo(av);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTargetType()).isEqualTo(TargetType.PLACE_OF_RECEIPT);
            assertThat(result.get(0).getOperator()).isEqualTo(Operator.EQ);
            assertThat(result.get(0).getValueType()).isEqualTo(ValueType.UNLOC);
        }
    }
}
