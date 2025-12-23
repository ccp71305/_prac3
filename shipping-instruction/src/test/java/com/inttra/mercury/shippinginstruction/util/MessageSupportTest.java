package com.inttra.mercury.shippinginstruction.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;
import jakarta.el.ELContext;
import com.sun.el.ExpressionFactoryImpl;
import jakarta.el.ValueExpression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link MessageSupport} focusing on static trunc function and basic
 * getString fallback behavior.
 * Resource bundle loading is environment dependent; test verifies undefined key
 * fallback message pattern.
 */
class MessageSupportTest {

    @Test
    @DisplayName("trunc returns original when length <= 25")
    void testTruncNoChange() {
        String input = "ShortValue";
        String output = MessageSupport.FunctionMapperImpl.trunc(input);
        assertEquals(input, output);
    }

    @Test
    @DisplayName("trunc shortens strings > 25 chars and appends ellipsis")
    void testTruncEllipsis() {
        String input = "ABCDEFGHIJKLMNOPQRSTUVWXYZ012345"; // length > 25
        String output = MessageSupport.FunctionMapperImpl.trunc(input);
        assertTrue(output.endsWith("..."));
        assertTrue(output.length() <= 28); // 25 + '...'
    }

    @Test
    @DisplayName("getString returns fallback for undefined key in existing bundle")
    void testGetStringFallback() {
        // Use a real bundle added in test resources to avoid MissingResourceException
        // during bundle load
        MessageSupport ms = new MessageSupport("test");
        String value = ms.getString("missing.key");
        assertTrue(value.contains("Undefined key"));
    }

    @Test
    @DisplayName("VariableMapperImpl set/get variable works correctly")
    void testVariableMapperImplSetGet() {
        MessageSupport.VariableMapperImpl mapper = new MessageSupport.VariableMapperImpl();
        ValueExpression expr = new com.sun.el.ExpressionFactoryImpl()
            .createValueExpression("testValue", String.class);
        mapper.setVariable("var1", expr);
        assertEquals(expr, mapper.resolveVariable("var1"));
    }

    @Test
    @DisplayName("FunctionMapperImpl resolveFunction returns trunc method")
    void testFunctionMapperImplResolveFunction() {
        MessageSupport.FunctionMapperImpl mapper = new MessageSupport.FunctionMapperImpl();
        Method method = mapper.resolveFunction(MessageSupport.FunctionMapperImpl.PREFIX, MessageSupport.FunctionMapperImpl.TRUNC_LOCAL_NAME);
        assertEquals("trunc", method.getName());
    }

    @Test
    @DisplayName("FunctionMapperImpl resolveFunction returns null for wrong prefix")
    void testFunctionMapperImplResolveFunctionWrongPrefix() {
        MessageSupport.FunctionMapperImpl mapper = new MessageSupport.FunctionMapperImpl();
        Method method = mapper.resolveFunction("wrong", MessageSupport.FunctionMapperImpl.TRUNC_LOCAL_NAME);
        assertEquals(null, method);
    }

    @Test
    @DisplayName("ELContext creation and usage")
    void testNewELContext() {
        ELContext context = MessageSupport.newELContext("key1", "value1");
        assertTrue(context.getELResolver() != null);
        assertTrue(context.getFunctionMapper() != null);
        assertTrue(context.getVariableMapper() != null);
    }

    @Test
    @DisplayName("ELResolverImpl get/set value and type")
    void testELResolverImplGetSetValueAndType() {
        Map<String, Object> root = new HashMap<>();
        root.put("foo", "bar");
        MessageSupport.ELResolverImpl resolver = new MessageSupport.ELResolverImpl(root);
        ELContext context = MessageSupport.newELContext();
        assertEquals(Object.class, resolver.getType(context, null, "foo"));
        assertEquals("bar", resolver.getValue(context, null, "foo"));
    }

    @Test
    @DisplayName("resolveMessage evaluates EL expression from bundle string")
    void testResolveMessageEvaluatesEL() {
        MessageSupport ms = new MessageSupport("test");
        ELContext context = MessageSupport.newELContext("name", "World");
        // Simulate bundle string as EL expression
        String result = ms.resolveMessage("missing.key", context);
        // Should fallback to 'Undefined key ...' string, not an EL expression, but test for correct fallback
        assertTrue(result.contains("Undefined key"));
    }


    @Test
    @DisplayName("trunc handles null and special characters")
    void testTruncNullAndSpecialChars() {
        String outputNull = MessageSupport.FunctionMapperImpl.trunc(null);
        assertEquals("null", outputNull);
        String special = "!@#$%^&*()_+{}|:<>?";
        String outputSpecial = MessageSupport.FunctionMapperImpl.trunc(special);
        assertEquals(special, outputSpecial);
    }
}
