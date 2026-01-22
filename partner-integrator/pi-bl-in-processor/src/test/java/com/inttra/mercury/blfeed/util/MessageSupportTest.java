package com.inttra.mercury.blfeed.util;

import jakarta.el.ELContext;
import jakarta.el.ValueExpression;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.MissingResourceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MessageSupportTest {

    private MessageSupport messageSupport;
    private static final String TEST_BUNDLE = "test-messages";

    @BeforeEach
    public void setUp() {
        // Using a test bundle name - in real scenario, you'd need actual resource bundles
        messageSupport = new MessageSupport(TEST_BUNDLE);
    }

    @Test
    public void testConstructor_Success() {
        // Act
        MessageSupport support = new MessageSupport("test-bundle");

        // Assert
        assertNotNull(support);
    }

    @Test
    public void testConstructor_WithNullBundleName() {
        // Act
        MessageSupport support = new MessageSupport(null);

        // Assert
        assertNotNull(support);
    }

    @Test
    public void testGetString_WithKey() {
        // Arrange
        String key = "test.key";

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.getString(key));
    }

    @Test
    public void testGetString_WithKeyAndLocale() {
        // Arrange
        String key = "test.key";
        Locale locale = Locale.US;

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.getString(key, locale));
    }

    @Test
    public void testGetString_WithNullKey() {
        // Arrange
        Locale locale = Locale.US;

        // Act & Assert
        assertThrows(Exception.class, () -> messageSupport.getString(null, locale));
    }

    @Test
    public void testGetString_WithNullLocale() {
        // Arrange
        String key = "test.key";

        // Act & Assert
        assertThrows(NullPointerException.class, () -> messageSupport.getString(key, null));
    }

    @Test
    public void testGetString_WithIfMissingParameter() {
        // Arrange
        String key = "nonexistent.key";
        Locale locale = Locale.US;
        String ifMissing = "Custom missing message";

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.getString(key, locale, ifMissing));
    }

    @Test
    public void testGetString_WithNullIfMissing() {
        // Arrange
        String key = "test.key";
        Locale locale = Locale.US;

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.getString(key, locale, null));
    }

    @Test
    public void testResolveMessage_WithKeyAndContext() {
        // Arrange
        String key = "test.key";
        ELContext context = MessageSupport.newELContext("name", "John");

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.resolveMessage(key, context));
    }

    @Test
    public void testResolveMessage_WithKeyContextAndLocale() {
        // Arrange
        String key = "test.key";
        ELContext context = MessageSupport.newELContext("name", "John", "age", 30);
        Locale locale = Locale.FRENCH;

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.resolveMessage(key, context, locale));
    }

    @Test
    public void testResolveMessage_WithEmptyContext() {
        // Arrange
        String key = "test.key";
        ELContext context = MessageSupport.newELContext();

        // Act & Assert
        // Since bundle doesn't exist, expect MissingResourceException
        assertThrows(MissingResourceException.class, () -> messageSupport.resolveMessage(key, context));
    }

    @Test
    public void testNewELContext_WithMultipleKeyValuePairs() {
        // Act
        ELContext context = MessageSupport.newELContext("key1", "value1", "key2", "value2", "key3", 123);

        // Assert
        assertNotNull(context);
        assertNotNull(context.getELResolver());
        assertNotNull(context.getFunctionMapper());
        assertNotNull(context.getVariableMapper());
    }

    @Test
    public void testNewELContext_WithNoParameters() {
        // Act
        ELContext context = MessageSupport.newELContext();

        // Assert
        assertNotNull(context);
        assertNotNull(context.getELResolver());
        assertNotNull(context.getFunctionMapper());
        assertNotNull(context.getVariableMapper());
    }

    @Test
    public void testNewELContext_WithNullValues() {
        // Act
        ELContext context = MessageSupport.newELContext("key1", null, "key2", "value2");

        // Assert
        assertNotNull(context);
        assertNotNull(context.getELResolver());
    }

    @Test
    public void testNewELContext_ResolverOperations() {
        // Arrange
        ELContext context = MessageSupport.newELContext("name", "Alice", "age", 25);

        // Act
        Object nameValue = context.getELResolver().getValue(context, null, "name");
        Object ageValue = context.getELResolver().getValue(context, null, "age");

        // Assert
        assertEquals("Alice", nameValue);
        assertEquals(25, ageValue);
    }

    @Test
    public void testNewELContext_SetValue() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key", "oldValue");

        // Act & Assert
        // MapELResolver is read-only, so setValue should throw exception
        assertThrows(jakarta.el.PropertyNotWritableException.class, 
                     () -> context.getELResolver().setValue(context, null, "key", "newValue"));
    }

    @Test
    public void testNewELContext_IsReadOnly() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key", "value");

        // Act
        boolean readOnly = context.getELResolver().isReadOnly(context, null, "key");

        // Assert
        // MapELResolver is created with readOnly=true
        assertTrue(readOnly);
    }

    @Test
    public void testNewELContext_GetType() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key", "value");

        // Act
        Class<?> type = context.getELResolver().getType(context, null, "key");

        // Assert
        assertNotNull(type);
    }

    @Test
    public void testNewELContext_GetCommonPropertyType() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key", "value");

        // Act
        Class<?> commonType = context.getELResolver().getCommonPropertyType(context, null);

        // Assert
        assertNotNull(commonType);
    }

    @Test
    public void testNewELContext_GetFeatureDescriptors() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key", "value");

        // Act
        var descriptors = context.getELResolver().getFeatureDescriptors(context, null);

        // Assert
        assertNotNull(descriptors);
    }

    // VariableMapperImpl Tests

    @Test
    public void testVariableMapper_SetAndResolveVariable() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        ValueExpression expression = new TestValueExpression("testValue");

        // Act
        context.getVariableMapper().setVariable("testVar", expression);
        ValueExpression result = context.getVariableMapper().resolveVariable("testVar");

        // Assert
        assertNotNull(result);
        assertEquals(expression, result);
    }

    @Test
    public void testVariableMapper_ResolveNonExistentVariable() {
        // Arrange
        ELContext context = MessageSupport.newELContext();

        // Act
        ValueExpression result = context.getVariableMapper().resolveVariable("nonexistent");

        // Assert
        assertNull(result);
    }

    @Test
    public void testVariableMapper_OverwriteVariable() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        ValueExpression expression1 = new TestValueExpression("value1");
        ValueExpression expression2 = new TestValueExpression("value2");

        // Act
        context.getVariableMapper().setVariable("testVar", expression1);
        ValueExpression oldExpression = context.getVariableMapper().setVariable("testVar", expression2);
        ValueExpression currentExpression = context.getVariableMapper().resolveVariable("testVar");

        // Assert
        assertEquals(expression1, oldExpression);
        assertEquals(expression2, currentExpression);
    }

    // FunctionMapperImpl Tests

    @Test
    public void testFunctionMapper_ResolveTruncFunction() {
        // Arrange
        MessageSupport.FunctionMapperImpl functionMapper = new MessageSupport.FunctionMapperImpl();

        // Act
        Method method = functionMapper.resolveFunction(MessageSupport.FunctionMapperImpl.PREFIX, 
                                                       MessageSupport.FunctionMapperImpl.TRUNC_LOCAL_NAME);

        // Assert
        assertNotNull(method);
        assertEquals("trunc", method.getName());
    }

    @Test
    public void testFunctionMapper_ResolveWithInvalidPrefix() {
        // Arrange
        MessageSupport.FunctionMapperImpl functionMapper = new MessageSupport.FunctionMapperImpl();

        // Act
        Method method = functionMapper.resolveFunction("invalid", MessageSupport.FunctionMapperImpl.TRUNC_LOCAL_NAME);

        // Assert
        assertNull(method);
    }

    @Test
    public void testFunctionMapper_ResolveWithInvalidLocalName() {
        // Arrange
        MessageSupport.FunctionMapperImpl functionMapper = new MessageSupport.FunctionMapperImpl();

        // Act
        Method method = functionMapper.resolveFunction(MessageSupport.FunctionMapperImpl.PREFIX, "invalidFunction");

        // Assert
        assertNull(method);
    }

    @Test
    public void testTruncFunction_WithShortString() {
        // Arrange
        String input = "Short text";

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(input);

        // Assert
        assertEquals(input, result);
    }

    @Test
    public void testTruncFunction_WithLongString() {
        // Arrange
        String input = "This is a very long string that exceeds twenty-five characters";

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(input);

        // Assert
        assertEquals(25 + 3, result.length()); // 25 chars + "..."
        assertTrue(result.endsWith("..."));
        assertEquals("This is a very long strin...", result);
    }

    @Test
    public void testTruncFunction_WithExactly25Characters() {
        // Arrange
        String input = "1234567890123456789012345"; // Exactly 25 characters

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(input);

        // Assert
        assertEquals(input, result);
        assertFalse(result.endsWith("..."));
    }

    @Test
    public void testTruncFunction_With26Characters() {
        // Arrange
        String input = "12345678901234567890123456"; // 26 characters

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(input);

        // Assert
        assertEquals("1234567890123456789012345...", result);
        assertTrue(result.endsWith("..."));
    }

    @Test
    public void testTruncFunction_WithNull() {
        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(null);

        // Assert
        assertEquals("null", result);
    }

    @Test
    public void testTruncFunction_WithInteger() {
        // Arrange
        Integer input = 12345;

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(input);

        // Assert
        assertEquals("12345", result);
    }

    @Test
    public void testTruncFunction_WithEmptyString() {
        // Arrange
        String input = "";

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(input);

        // Assert
        assertEquals("", result);
    }

    @Test
    public void testTruncFunction_WithObject() {
        // Arrange
        Object obj = new Object() {
            @Override
            public String toString() {
                return "Custom object with a very long toString representation that needs truncation";
            }
        };

        // Act
        String result = MessageSupport.FunctionMapperImpl.trunc(obj);

        // Assert
        assertTrue(result.endsWith("..."));
        assertEquals(28, result.length());
    }

    // ELResolverImpl Tests (through ELContext)

    @Test
    public void testELResolver_GetValueWithNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key1", "value1");

        // Act
        Object value = context.getELResolver().getValue(context, null, "key1");

        // Assert
        assertEquals("value1", value);
    }

    @Test
    public void testELResolver_GetValueWithNonNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("nestedKey", "nestedValue");

        // Act
        Object value = context.getELResolver().getValue(context, map, "nestedKey");

        // Assert
        assertEquals("nestedValue", value);
    }

    @Test
    public void testELResolver_SetValueWithNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key1", "oldValue");

        // Act & Assert
        // MapELResolver is read-only, expect exception
        assertThrows(jakarta.el.PropertyNotWritableException.class,
                     () -> context.getELResolver().setValue(context, null, "key1", "newValue"));
    }

    @Test
    public void testELResolver_SetValueWithNonNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        java.util.Map<String, Object> map = new java.util.HashMap<>();

        // Act & Assert
        // MapELResolver is read-only, expect exception
        assertThrows(jakarta.el.PropertyNotWritableException.class,
                     () -> context.getELResolver().setValue(context, map, "newKey", "newValue"));
    }

    @Test
    public void testELResolver_GetTypeWithNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key1", "value1");

        // Act
        Class<?> type = context.getELResolver().getType(context, null, "key1");

        // Assert
        assertNotNull(type);
    }

    @Test
    public void testELResolver_GetTypeWithNonNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("key", "value");

        // Act
        Class<?> type = context.getELResolver().getType(context, map, "key");

        // Assert
        assertNotNull(type);
    }

    @Test
    public void testELResolver_IsReadOnlyWithNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key1", "value1");

        // Act
        boolean readOnly = context.getELResolver().isReadOnly(context, null, "key1");

        // Assert
        // MapELResolver is read-only
        assertTrue(readOnly);
    }

    @Test
    public void testELResolver_IsReadOnlyWithNonNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("key", "value");

        // Act
        boolean readOnly = context.getELResolver().isReadOnly(context, map, "key");

        // Assert
        // MapELResolver is read-only
        assertTrue(readOnly);
    }

    @Test
    public void testELResolver_GetCommonPropertyTypeWithNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key1", "value1");

        // Act
        Class<?> commonType = context.getELResolver().getCommonPropertyType(context, null);

        // Assert
        assertNotNull(commonType);
    }

    @Test
    public void testELResolver_GetCommonPropertyTypeWithNonNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        java.util.Map<String, Object> map = new java.util.HashMap<>();

        // Act
        Class<?> commonType = context.getELResolver().getCommonPropertyType(context, map);

        // Assert
        assertNotNull(commonType);
    }

    @Test
    public void testELResolver_GetFeatureDescriptorsWithNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext("key1", "value1");

        // Act
        var descriptors = context.getELResolver().getFeatureDescriptors(context, null);

        // Assert
        assertNotNull(descriptors);
    }

    @Test
    public void testELResolver_GetFeatureDescriptorsWithNonNullBase() {
        // Arrange
        ELContext context = MessageSupport.newELContext();
        java.util.Map<String, Object> map = new java.util.HashMap<>();

        // Act
        var descriptors = context.getELResolver().getFeatureDescriptors(context, map);

        // Assert
        assertNotNull(descriptors);
    }

    // Integration Tests

    @Test
    public void testIntegration_ELContextWithVariableMapper() {
        // Arrange
        ELContext context = MessageSupport.newELContext("name", "Bob");
        ValueExpression expression = new TestValueExpression("Custom Value");

        // Act
        context.getVariableMapper().setVariable("customVar", expression);
        Object rootValue = context.getELResolver().getValue(context, null, "name");
        ValueExpression customVar = context.getVariableMapper().resolveVariable("customVar");

        // Assert
        assertEquals("Bob", rootValue);
        assertNotNull(customVar);
        assertEquals(expression, customVar);
    }

    @Test
    public void testIntegration_MultipleLocales() {
        // Arrange
        MessageSupport support = new MessageSupport("test");
        String key = "greeting";

        // Act & Assert
        // Since bundles don't exist, expect exceptions
        assertThrows(MissingResourceException.class, () -> support.getString(key, Locale.US));
        assertThrows(MissingResourceException.class, () -> support.getString(key, Locale.FRENCH));
        assertThrows(MissingResourceException.class, () -> support.getString(key, Locale.GERMAN));
    }

    @Test
    public void testConstructor_BundleNameFormatting() {
        // Arrange & Act
        MessageSupport support = new MessageSupport("my-bundle");
        
        // Assert
        // The bundle name should be prefixed with "i18n/"
        // Since bundle doesn't exist, expect exception when trying to get string
        assertThrows(MissingResourceException.class, () -> support.getString("any.key"));
    }

    // Helper class for testing VariableMapper
    private static class TestValueExpression extends ValueExpression {
        private final Object value;

        public TestValueExpression(Object value) {
            this.value = value;
        }

        @Override
        public Object getValue(ELContext context) {
            return value;
        }

        @Override
        public void setValue(ELContext context, Object value) {
        }

        @Override
        public boolean isReadOnly(ELContext context) {
            return false;
        }

        @Override
        public Class<?> getType(ELContext context) {
            return value != null ? value.getClass() : Object.class;
        }

        @Override
        public Class<?> getExpectedType() {
            return Object.class;
        }

        @Override
        public String getExpressionString() {
            return String.valueOf(value);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TestValueExpression)) return false;
            TestValueExpression other = (TestValueExpression) obj;
            return value != null ? value.equals(other.value) : other.value == null;
        }

        @Override
        public int hashCode() {
            return value != null ? value.hashCode() : 0;
        }

        @Override
        public boolean isLiteralText() {
            return false;
        }
    }
}
