package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
public class EnumDeserializer extends StdDeserializer {

    private static final String ERROR_333333 = "333333";
    private static final MessageSupport messages = new MessageSupport("ValidationSupport");

    @Getter
    private List<ValidationError> errors;

    public EnumDeserializer(Class<?> clazz, List<ValidationError> errors) {
        super(clazz);
        this.errors = errors;
    }

    @Override
    public Object deserialize(JsonParser parser, DeserializationContext deserializationContext) throws IOException {
        Class<Enum> clazz = (Class<Enum>) _valueClass;
        String input = parser.getValueAsString();
        //Seggregation group requires specific deserialization
        if(_valueClass.getSimpleName().equalsIgnoreCase("SegregationGroup")){
            //to get entire object
             ObjectNode node = parser.readValueAsTree();
             //resolved Enum based on groupcode
            return SegregationGroup.forValues(null,node.get("groupCode").textValue(), null);
        }else {
            if (_valueClass.isEnum()) {
                Enum[] values = clazz.getEnumConstants();
                for (Enum v : values) {
                    if (input != null && input.equals(v.name())) {
                        return v;
                    }
                }
            }
        }
            ValidationError error = ValidationError.builder(messages, ERROR_333333)
                    .invalidFieldName(clazz.getSimpleName())
                    .invalidFieldValue(input)
                    .build();
            error.setMessage(error.calcDefaultMessage());
            errors.add(error);
        return null;
    }
}