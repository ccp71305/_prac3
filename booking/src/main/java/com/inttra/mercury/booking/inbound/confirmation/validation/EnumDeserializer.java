package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
        /*
public class CustomDeserialization {

        JsonFactory factory = new JsonFactory();

@Test
        public void test() throws IOException {
            ObjectMapper mapper = new ObjectMapper();
            SimpleModule simpleModule = new SimpleModule();
            List<String> errors = new ArrayList();

            simpleModule.setDeserializerModifier(
                    new BeanDeserializerModifier() {
                        @Override
                        public JsonDeserializer<?> modifyEnumDeserializer(
                                DeserializationConfig config, JavaType type, BeanDescription beanDesc, JsonDeserializer<?> deserializer) {

                            return new EnumDeserializer(beanDesc.getBeanClass());
                        }

                    });
            mapper.registerModule(simpleModule);

            JsonParser parser = factory.createParser("{\"bookingState\":\"CONFIRMM\", " +
                    "\"cargoControlledEnvironmentIndicator\": \"true\"," +
                    "\"aa\": \"1\"}");

            ConfirmPendingMessage c = mapper.readValue(parser, ConfirmPendingMessage.class);

            log.info(c.toString());
        }
    } */

@Slf4j
public class EnumDeserializer extends StdDeserializer {

    static final String ERROR_333333 = "333333";
    static final String ERROR_444444 = "444444";
    private static final MessageSupport messages = new MessageSupport("ValidationSupport");

    @Getter
    private List<ValidationError> errors;

    public EnumDeserializer(Class<?> clazz, List<ValidationError> errors) {
        super(clazz);
        this.errors = errors;
    }

    @Override
    public Object deserialize(JsonParser parser, DeserializationContext deserializationContext) throws IOException {
        String input = parser.getValueAsString();
        if (_valueClass.isEnum()) {
            Class<Enum> clazz = (Class<Enum>) _valueClass;
            Enum[] values = clazz.getEnumConstants();
            for (Enum v : values) {
                if (input != null && input.equals(v.toString())) {
                    return v;
                }
            }
            errors.add(ValidationError.builder(messages, ERROR_333333)
                    .invalidFieldName(clazz.toString())
                    .invalidFieldValue(input)
                    .build());
        }
        return null;
    }
}