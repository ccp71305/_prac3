package com.inttra.mercury.webbl.model.subscription;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.condition.Condition;
import com.inttra.mercury.condition.Operator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

class ConditionDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Condition.class, new ConditionDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    void deserializeValidCondition() throws IOException {
        String json = """
                {
                    "targetType": "CONTEXT_CODE",
                    "valueType": "CONTEXT_CODE",
                    "operator": "EQ",
                    "values": ["value1", "value2"]
                }
                """;

        Condition<?, ?> condition = objectMapper.readValue(json, Condition.class);

        Assertions.assertNotNull(condition);
        Assertions.assertEquals(TargetType.CONTEXT_CODE, condition.getTargetType());
        Assertions.assertEquals(ValueType.CONTEXT_CODE, condition.getValueType());
        Assertions.assertEquals(Operator.EQ, condition.getOperator());
        Assertions.assertEquals(List.of("value1", "value2"), condition.getValues());
    }

    @Test
    void deserializeConditionWithUnknownTargetType() throws IOException {
        String json = """
                {
                    "targetType": "UNKNOWN_TYPE",
                    "valueType": "CONTEXT_CODE",
                    "operator": "EQ",
                    "values": ["value1", "value2"]
                }
                """;

        Assertions.assertThrows(Exception.class, () -> {
            objectMapper.readValue(json, Condition.class);
        });
    }

    @Test
    void deserializeConditionWithMissingFields() throws IOException {
        String json = """
                {
                    "targetType": "CONTEXT_CODE"
                }
                """;

        Condition<?, ?> condition = objectMapper.readValue(json, Condition.class);

        Assertions.assertNotNull(condition);
        Assertions.assertEquals(TargetType.CONTEXT_CODE, condition.getTargetType());
        Assertions.assertNull(condition.getValueType());
        Assertions.assertNull(condition.getOperator());
        Assertions.assertNull(condition.getValues());
    }

    @Test
    void deserializeConditionWithEmptyValues() throws IOException {
        String json = """
                {
                    "targetType": "CONTEXT_CODE",
                    "valueType": "CONTEXT_CODE",
                    "operator": "EQ",
                    "values": []
                }
                """;

        Condition<?, ?> condition = objectMapper.readValue(json, Condition.class);

        Assertions.assertNotNull(condition);
        Assertions.assertEquals(TargetType.CONTEXT_CODE, condition.getTargetType());
        Assertions.assertEquals(ValueType.CONTEXT_CODE, condition.getValueType());
        Assertions.assertEquals(Operator.EQ, condition.getOperator());
        Assertions.assertTrue(condition.getValues().isEmpty());
    }
}