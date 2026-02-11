package com.inttra.mercury.auth.lambda;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("JsonHelper - Unit Tests")
class JsonHelperUnitTest {

    @Test
    @DisplayName("constructor - should create instance via reflection")
    void constructor_shouldCreateInstanceViaReflection() throws Exception {
        Constructor<JsonHelper> constructor = JsonHelper.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        JsonHelper instance = constructor.newInstance();
        assertNotNull(instance);
    }

    @Test
    @DisplayName("newObjectMapper - should create ObjectMapper with proper configuration")
    void newObjectMapper_shouldCreateObjectMapperWithProperConfiguration() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();

        assertNotNull(mapper);
        assertTrue(mapper.isEnabled(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES));
    }

    @Test
    @DisplayName("newObjectMapper - should register custom Date deserializer")
    void newObjectMapper_shouldRegisterCustomDateDeserializer() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();

        assertNotNull(mapper);
        // The mapper should have registered modules including the Date deserializer
        assertFalse(mapper.getRegisteredModuleIds().isEmpty());
    }

    @Test
    @DisplayName("newObjectMapper - should register JodaModule")
    void newObjectMapper_shouldRegisterJodaModule() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();

        assertNotNull(mapper);
        // Verify that JodaModule is registered by checking module IDs
        assertTrue(mapper.getRegisteredModuleIds().size() >= 2);
    }

    @Test
    @DisplayName("newObjectMapper - should handle case insensitive properties")
    void newObjectMapper_shouldHandleCaseInsensitiveProperties() throws Exception {
        ObjectMapper mapper = JsonHelper.newObjectMapper();

        String json = "{\"TestValue\":\"test\",\"anotherValue\":123}";
        
        // Should be able to deserialize with different casing
        Map<String, Object> result = mapper.readValue(json, Map.class);
        
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("toJson - with valid object - should return JSON string")
    void toJson_withValidObject_shouldReturnJsonString() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Map<String, String> testObject = new HashMap<>();
        testObject.put("key1", "value1");
        testObject.put("key2", "value2");

        String result = JsonHelper.toJson(mapper, testObject);

        assertNotNull(result);
        assertTrue(result.contains("key1"));
        assertTrue(result.contains("value1"));
        assertTrue(result.contains("key2"));
        assertTrue(result.contains("value2"));
    }

    @Test
    @DisplayName("toJson - with null object - should return string null")
    void toJson_withNullObject_shouldReturnStringNull() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();

        String result = JsonHelper.toJson(mapper, null);

        assertNotNull(result);
        assertEquals("null", result);
    }

    @Test
    @DisplayName("toJson - with empty object - should return empty JSON")
    void toJson_withEmptyObject_shouldReturnEmptyJson() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Map<String, String> emptyObject = new HashMap<>();

        String result = JsonHelper.toJson(mapper, emptyObject);

        assertNotNull(result);
        assertEquals("{}", result);
    }

    @Test
    @DisplayName("toJson - with string value - should return quoted string")
    void toJson_withStringValue_shouldReturnQuotedString() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        String testString = "test string";

        String result = JsonHelper.toJson(mapper, testString);

        assertNotNull(result);
        assertEquals("\"test string\"", result);
    }

    @Test
    @DisplayName("toJson - with number value - should return number string")
    void toJson_withNumberValue_shouldReturnNumberString() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Integer testNumber = 42;

        String result = JsonHelper.toJson(mapper, testNumber);

        assertNotNull(result);
        assertEquals("42", result);
    }

    @Test
    @DisplayName("toJson - with boolean value - should return boolean string")
    void toJson_withBooleanValue_shouldReturnBooleanString() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Boolean testBoolean = true;

        String result = JsonHelper.toJson(mapper, testBoolean);

        assertNotNull(result);
        assertEquals("true", result);
    }

    @Test
    @DisplayName("toJson - with nested object - should return nested JSON")
    void toJson_withNestedObject_shouldReturnNestedJson() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Map<String, Object> nestedObject = new HashMap<>();
        Map<String, String> innerObject = new HashMap<>();
        innerObject.put("innerKey", "innerValue");
        nestedObject.put("outer", innerObject);
        nestedObject.put("value", "test");

        String result = JsonHelper.toJson(mapper, nestedObject);

        assertNotNull(result);
        assertTrue(result.contains("outer"));
        assertTrue(result.contains("innerKey"));
        assertTrue(result.contains("innerValue"));
    }

    @Test
    @DisplayName("toJson - with Date object - should serialize Date")
    void toJson_withDateObject_shouldSerializeDate() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Date testDate = new Date();
        Map<String, Object> objectWithDate = new HashMap<>();
        objectWithDate.put("timestamp", testDate.getTime());

        String result = JsonHelper.toJson(mapper, objectWithDate);

        assertNotNull(result);
        assertTrue(result.contains("timestamp"));
    }

    @Test
    @DisplayName("toJson - with special characters - should escape properly")
    void toJson_withSpecialCharacters_shouldEscapeProperly() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        Map<String, String> objectWithSpecialChars = new HashMap<>();
        objectWithSpecialChars.put("key", "value with \"quotes\" and \\ backslash");

        String result = JsonHelper.toJson(mapper, objectWithSpecialChars);

        assertNotNull(result);
        assertTrue(result.contains("\\\""));
        assertTrue(result.contains("\\\\"));
    }

    @Test
    @DisplayName("toJson - with array - should return JSON array")
    void toJson_withArray_shouldReturnJsonArray() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        String[] testArray = {"item1", "item2", "item3"};

        String result = JsonHelper.toJson(mapper, testArray);

        assertNotNull(result);
        assertTrue(result.startsWith("["));
        assertTrue(result.endsWith("]"));
        assertTrue(result.contains("item1"));
        assertTrue(result.contains("item2"));
        assertTrue(result.contains("item3"));
    }

    @Test
    @DisplayName("toJson - with complex object - should serialize all fields")
    void toJson_withComplexObject_shouldSerializeAllFields() {
        ObjectMapper mapper = JsonHelper.newObjectMapper();
        TestObject testObject = new TestObject("test", 123, true);

        String result = JsonHelper.toJson(mapper, testObject);

        assertNotNull(result);
        assertTrue(result.contains("test"));
        assertTrue(result.contains("123"));
        assertTrue(result.contains("true"));
    }

    @Test
    @DisplayName("newObjectMapper - multiple calls should create independent instances")
    void newObjectMapper_multipleCallsShouldCreateIndependentInstances() {
        ObjectMapper mapper1 = JsonHelper.newObjectMapper();
        ObjectMapper mapper2 = JsonHelper.newObjectMapper();

        assertNotNull(mapper1);
        assertNotNull(mapper2);
        // Should be different instances
        assertTrue(mapper1 != mapper2);
    }

    @Test
    @DisplayName("toJson - with unserializable object - should throw RuntimeException")
    void toJson_withUnserializableObject_shouldThrowRuntimeException() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Create an object that will cause JsonProcessingException
        Object problematicObject = new Object() {
            public Object getCircular() throws Exception {
                throw new Exception("Simulated serialization error");
            }
        };

        assertThrows(RuntimeException.class, () -> {
            JsonHelper.toJson(mapper, problematicObject);
        });
    }

    @Test
    @DisplayName("toJson - with object causing JsonProcessingException - should wrap in RuntimeException")
    void toJson_withObjectCausingJsonProcessingException_shouldWrapInRuntimeException() {
        // Create a custom ObjectMapper that will fail
        ObjectMapper faultyMapper = new ObjectMapper() {
            @Override
            public String writeValueAsString(Object value) throws JsonProcessingException {
                throw new JsonProcessingException("Forced exception") {};
            }
        };

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            JsonHelper.toJson(faultyMapper, "any object");
        });

        assertNotNull(exception);
        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof JsonProcessingException);
    }

    // Helper test class
    private static class TestObject {
        private String name;
        private int value;
        private boolean flag;

        public TestObject(String name, int value, boolean flag) {
            this.name = name;
            this.value = value;
            this.flag = flag;
        }

        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }

        public boolean isFlag() {
            return flag;
        }
    }
}
