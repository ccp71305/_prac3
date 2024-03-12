package com.inttra.mercury.webbl.validation;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.io.ObjectStreamClass;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;
import java.util.Arrays;

public class ValidationRuleSerializer extends StdSerializer<ValidationRule> {

    private static final long serialVersionUID = 1L;

    public ValidationRuleSerializer() {
        this(null);
    }

    public ValidationRuleSerializer(Class<ValidationRule> clazz) {
        super(clazz);
    }

    @Override
    public void serialize(ValidationRule value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        try {
            Class<?> cl = value.getClass();
            ObjectStreamClass desc = ObjectStreamClass.lookup(cl);
            Method m = Arrays.stream(desc.getClass().getDeclaredMethods()).filter(x -> "invokeWriteReplace".equals(x.getName())).findFirst().orElseThrow(IOException::new);
            m.setAccessible(true);
            SerializedLambda sl = (SerializedLambda) m.invoke(desc, value);
            gen.writeString(String.format("%s::%s", sl.getImplClass(), sl.getImplMethodName()));
        } catch (Exception e) {
            gen.writeString(String.valueOf(value));
        }
    }

}
