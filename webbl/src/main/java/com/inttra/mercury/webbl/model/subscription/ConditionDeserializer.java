package com.inttra.mercury.webbl.model.subscription;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.condition.Condition;
import com.inttra.mercury.condition.Operator;

import java.io.IOException;
import java.util.List;

public class ConditionDeserializer extends JsonDeserializer<Condition<?, ?>> {

    @Override
    public Condition<?, ?> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        ObjectMapper mapper = (ObjectMapper) p.getCodec();
        JsonNode node = mapper.readTree(p);

        // Resolve the targetType and valueType dynamically
        TargetType targetType = mapper.treeToValue(node.get("targetType"), TargetType.class);
        ValueType valueType = mapper.treeToValue(node.get("valueType"), ValueType.class);
        Operator operator = mapper.treeToValue(node.get("operator"), Operator.class);
        List<String> values = mapper.treeToValue(node.get("values"), List.class);

        // Create and return the Condition object
        Condition<TargetType, ValueType> condition = new Condition<>();
        condition.setTargetType(targetType);
        condition.setValueType(valueType);
        condition.setOperator(operator);
        condition.setValues(values);

        return condition;
    }
}
