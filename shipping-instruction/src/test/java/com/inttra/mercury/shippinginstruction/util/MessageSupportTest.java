package com.inttra.mercury.shippinginstruction.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
