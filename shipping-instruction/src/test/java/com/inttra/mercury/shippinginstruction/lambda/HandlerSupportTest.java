
package com.inttra.mercury.shippinginstruction.lambda;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertTrue;



public class HandlerSupportTest {


    @Test
    @DisplayName("getenv with default returns env value or default")
    public void testGetenvWithDefault() {
        // This test will only pass if SOME_ENV_VAR is set in the environment
        String envKey = System.getenv().keySet().stream().findFirst().orElse(null);
        if (envKey != null) {
            String envValue = System.getenv(envKey);
            String value = HandlerSupport.getenv(envKey, Function.identity(), "default");
            assertEquals(envValue, value);
        }
        int missing = HandlerSupport.getenv("MISSING_ENV", Integer::parseInt, 77);
        assertEquals(77, missing);
    }


    @Test
    @DisplayName("getenv without default throws on missing")
    public void testGetenvWithoutDefault() {
        // This test will only pass if SOME_ENV_VAR is set in the environment
        String envKey = System.getenv().keySet().stream().findFirst().orElse(null);
        if (envKey != null) {
            String envValue = System.getenv(envKey);
            String value = HandlerSupport.getenv(envKey, Function.identity());
            assertEquals(envValue, value);
        }
        try {
            HandlerSupport.getenv("MISSING_ENV", Integer::parseInt);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("is missing"));
        }
    }

    @Test
    @DisplayName("newObjectMapper returns valid ObjectMapper for Date")
    public void testNewObjectMapper() {
        ObjectMapper mapper = HandlerSupport.newObjectMapper();
        assertNotNull(mapper);
        assertTrue(mapper.canDeserialize(mapper.constructType(Date.class)));
    }
}
