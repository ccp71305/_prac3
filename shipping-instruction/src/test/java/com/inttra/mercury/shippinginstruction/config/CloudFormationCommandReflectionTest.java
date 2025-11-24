package com.inttra.mercury.shippinginstruction.config;

import com.amazonaws.services.cloudformation.model.Parameter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reflection-based tests for private helper methods in
 * {@link CloudFormationCommand} that are pure functions.
 * Avoids hitting AWS endpoints; focuses on buildParameters mapping logic.
 */
class CloudFormationCommandReflectionTest {

    @Test
    @DisplayName("buildParameters returns null when input map is null")
    void testBuildParametersNull() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        Method m = CloudFormationCommand.class.getDeclaredMethod("buildParameters", Map.class);
        m.setAccessible(true);
        Object result = m.invoke(cmd, new Object[] { null });
        assertNull(result);
    }

    @Test
    @DisplayName("buildParameters maps entries to Parameter objects")
    void testBuildParametersMapping() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        Method m = CloudFormationCommand.class.getDeclaredMethod("buildParameters", Map.class);
        m.setAccessible(true);
        Map<String, String> input = Map.of("Key1", "Val1", "Key2", "Val2");
        @SuppressWarnings("unchecked")
        Collection<Parameter> params = (Collection<Parameter>) m.invoke(cmd, input);
        assertEquals(2, params.size());
        assertTrue(params.stream()
                .anyMatch(p -> "Key1".equals(p.getParameterKey()) && "Val1".equals(p.getParameterValue())));
        assertTrue(params.stream()
                .anyMatch(p -> "Key2".equals(p.getParameterKey()) && "Val2".equals(p.getParameterValue())));
    }
}
