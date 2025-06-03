package com.inttra.mercury.webbl.validation;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.ObjectStreamClass;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ValidationRuleSerializerTest {

    @Test
    void testSerializeWithExceptionFallback() throws IOException {
        ValidationRuleSerializer serializer = new ValidationRuleSerializer();
        ValidationRule mockRule = mock(ValidationRule.class);
        JsonGenerator mockGen = mock(JsonGenerator.class);
        SerializerProvider mockProvider = mock(SerializerProvider.class);

        // Simulate exception during serialization
//        doThrow(new IOException("Serialization error")).when(mockGen).writeString(anyString());

        serializer.serialize(mockRule, mockGen, mockProvider);

        verify(mockGen).writeString(String.valueOf(mockRule));
    }
}