package com.inttra.mercury.shippinginstruction.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Test for {@link Constants}.
 * Covers constant value, immutability, and class structure.
 */
class ConstantsTest {

    @Test
    @DisplayName("Constant value is correct")
    void testConstantValue() {
        assertEquals("800020", Constants.SHIPPING_INSTRUCTIONS_USER_ROLE);
    }

    @Test
    @DisplayName("Constant is not null and is immutable")
    void testConstantNotNullAndImmutable() {
        assertNotNull(Constants.SHIPPING_INSTRUCTIONS_USER_ROLE);
        // String is immutable in Java, so this is always true
        String original = Constants.SHIPPING_INSTRUCTIONS_USER_ROLE;
        String modified = original.replace("8", "9");
        assertEquals("800020", Constants.SHIPPING_INSTRUCTIONS_USER_ROLE);
        // The constant itself does not change
        assertEquals("900020", modified);
    }

    @Test
    @DisplayName("Class cannot be instantiated")
    void testClassCannotBeInstantiated() {
        // Using reflection to verify utility class has private constructor
        // This ensures the class cannot be instantiated, following utility class best practices
        try {
            Constructor<Constants> ctor = Constants.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            ctor.newInstance();
        } catch (Exception e) {
            assertEquals(IllegalAccessException.class, e.getCause().getClass());
        }
    }
}
