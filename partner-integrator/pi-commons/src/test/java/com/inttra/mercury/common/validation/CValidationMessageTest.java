package com.inttra.mercury.common.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for CValidationMessage class
 * Achieves 100% code coverage
 */
class CValidationMessageTest {

    @Test
    void testConstructorWithKey() {
        Integer key = 100;
        CValidationMessage message = new CValidationMessage(key);

        assertNotNull(message);
        assertEquals(key, message.getKey());
        assertNull(message.getFormattedMessage());
        assertNull(message.getParameters());
        assertNull(message.getSeverity());
    }

    @Test
    void testConstructorWithKeyNull() {
        CValidationMessage message = new CValidationMessage((Integer) null);

        assertNotNull(message);
        assertNull(message.getKey());
    }

    @Test
    void testConstructorWithMessage() {
        String msg = "Validation failed";
        CValidationMessage message = new CValidationMessage(msg);

        assertNotNull(message);
        assertEquals(msg, message.getFormattedMessage());
        assertNull(message.getKey());
        assertNull(message.getParameters());
        assertNull(message.getSeverity());
    }

    @Test
    void testConstructorWithMessageNull() {
        CValidationMessage message = new CValidationMessage((String) null);

        assertNotNull(message);
        assertNull(message.getFormattedMessage());
    }

    @Test
    void testConstructorWithAllParameters() {
        String msg = "Field {0} has invalid value {1}";
        Integer key = 200;
        NXLogSeverity severity = NXLogSeverity.Error;
        String[] params = {"field1", "value1", "field2", "value2"};

        CValidationMessage message = new CValidationMessage(msg, key, severity, params);

        assertNotNull(message);
        assertEquals(msg, message.getFormattedMessage());
        assertEquals(key, message.getKey());
        assertEquals(severity, message.getSeverity());
        assertArrayEquals(params, message.getParameters());
    }

    @Test
    void testConstructorWithAllParametersNoParams() {
        String msg = "Simple error message";
        Integer key = 300;
        NXLogSeverity severity = NXLogSeverity.Warning;

        CValidationMessage message = new CValidationMessage(msg, key, severity);

        assertNotNull(message);
        assertEquals(msg, message.getFormattedMessage());
        assertEquals(key, message.getKey());
        assertEquals(severity, message.getSeverity());
        assertNotNull(message.getParameters());
        assertEquals(0, message.getParameters().length);
    }

    @Test
    void testConstructorWithOddNumberOfParameters() {
        String msg = "Error message";
        Integer key = 400;
        NXLogSeverity severity = NXLogSeverity.Fatal;
        String[] params = {"field1", "value1", "field2"}; // Odd number

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            new CValidationMessage(msg, key, severity, params);
        });

        assertEquals("CValidationMessage constructor error !!! Parameters should be key, value pair",
                     exception.getMessage());
    }

    @Test
    void testConstructorWithOddNumberOfParametersSingleParam() {
        String msg = "Error message";
        Integer key = 500;
        NXLogSeverity severity = NXLogSeverity.Info;
        String[] params = {"single"}; // Odd number

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            new CValidationMessage(msg, key, severity, params);
        });

        assertTrue(exception.getMessage().contains("Parameters should be key, value pair"));
    }

    @Test
    void testConstructorWithEvenParametersTwoParams() {
        String msg = "Error with params";
        Integer key = 600;
        NXLogSeverity severity = NXLogSeverity.Warning;
        String[] params = {"key1", "value1"};

        CValidationMessage message = new CValidationMessage(msg, key, severity, params);

        assertNotNull(message);
        assertEquals(2, message.getParameters().length);
        assertEquals("key1", message.getParameters()[0]);
        assertEquals("value1", message.getParameters()[1]);
    }

    @Test
    void testConstructorWithSixParameters() {
        String msg = "Multiple parameters";
        Integer key = 700;
        NXLogSeverity severity = NXLogSeverity.Error;
        String[] params = {"k1", "v1", "k2", "v2", "k3", "v3"};

        CValidationMessage message = new CValidationMessage(msg, key, severity, params);

        assertNotNull(message);
        assertEquals(6, message.getParameters().length);
        assertArrayEquals(params, message.getParameters());
    }

    @Test
    void testGetSeverityInfo() {
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Info);
        assertEquals(NXLogSeverity.Info, message.getSeverity());
    }

    @Test
    void testGetSeverityWarning() {
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Warning);
        assertEquals(NXLogSeverity.Warning, message.getSeverity());
    }

    @Test
    void testGetSeverityError() {
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Error);
        assertEquals(NXLogSeverity.Error, message.getSeverity());
    }

    @Test
    void testGetSeverityFatal() {
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Fatal);
        assertEquals(NXLogSeverity.Fatal, message.getSeverity());
    }

    @Test
    void testGetSeverityNull() {
        CValidationMessage message = new CValidationMessage(100);
        assertNull(message.getSeverity());
    }

    @Test
    void testSetKey() {
        CValidationMessage message = new CValidationMessage(100);
        assertEquals(100, message.getKey());

        message.setKey(200);
        assertEquals(200, message.getKey());
    }

    @Test
    void testSetKeyToNull() {
        CValidationMessage message = new CValidationMessage(100);
        message.setKey(null);
        assertNull(message.getKey());
    }

    @Test
    void testSetKeyFromNull() {
        CValidationMessage message = new CValidationMessage((Integer) null);
        assertNull(message.getKey());

        message.setKey(999);
        assertEquals(999, message.getKey());
    }

    @Test
    void testGetParameters() {
        String[] params = {"name", "John", "age", "30"};
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Info, params);

        String[] retrieved = message.getParameters();
        assertNotNull(retrieved);
        assertEquals(4, retrieved.length);
        assertSame(params, retrieved); // Should be the same reference
    }

    @Test
    void testGetParametersNull() {
        CValidationMessage message = new CValidationMessage("Simple message");
        assertNull(message.getParameters());
    }

    @Test
    void testGetFormattedMessage() {
        String expectedMessage = "This is a formatted message";
        CValidationMessage message = new CValidationMessage(expectedMessage);

        assertEquals(expectedMessage, message.getFormattedMessage());
    }

    @Test
    void testGetFormattedMessageWithParameters() {
        String msg = "Error: {0} is invalid for {1}";
        CValidationMessage message = new CValidationMessage(msg, 1, NXLogSeverity.Error, "field", "value");

        assertEquals(msg, message.getFormattedMessage());
    }

    @Test
    void testGetFormattedMessageNull() {
        CValidationMessage message = new CValidationMessage(100);
        assertNull(message.getFormattedMessage());
    }

    @Test
    void testGetKey() {
        Integer expectedKey = 12345;
        CValidationMessage message = new CValidationMessage(expectedKey);

        assertEquals(expectedKey, message.getKey());
    }

    @Test
    void testGetKeyNull() {
        CValidationMessage message = new CValidationMessage("message");
        assertNull(message.getKey());
    }

    @Test
    void testAllGettersWithFullConstructor() {
        String msg = "Test message";
        Integer key = 777;
        NXLogSeverity severity = NXLogSeverity.Fatal;
        String[] params = {"p1", "v1", "p2", "v2"};

        CValidationMessage message = new CValidationMessage(msg, key, severity, params);

        assertEquals(msg, message.getFormattedMessage());
        assertEquals(key, message.getKey());
        assertEquals(severity, message.getSeverity());
        assertArrayEquals(params, message.getParameters());
    }

    @Test
    void testConstructorWithNullMessage() {
        CValidationMessage message = new CValidationMessage(null, 1, NXLogSeverity.Info);

        assertNull(message.getFormattedMessage());
        assertEquals(1, message.getKey());
        assertEquals(NXLogSeverity.Info, message.getSeverity());
    }

    @Test
    void testConstructorWithNullSeverity() {
        CValidationMessage message = new CValidationMessage("msg", 1, null);

        assertEquals("msg", message.getFormattedMessage());
        assertEquals(1, message.getKey());
        assertNull(message.getSeverity());
    }

    @Test
    void testConstructorCallsOtherConstructor() {
        // The full constructor calls this(nKey), which should set the key
        CValidationMessage message = new CValidationMessage("msg", 999, NXLogSeverity.Warning, "k", "v");

        assertEquals(999, message.getKey()); // Verifies this(nKey) was called
        assertEquals("msg", message.getFormattedMessage());
    }

    @Test
    void testParametersLengthModulo() {
        // Test with 0 parameters (0 % 2 == 0) - should not throw
        assertDoesNotThrow(() -> {
            new CValidationMessage("msg", 1, NXLogSeverity.Info);
        });

        // Test with 2 parameters (2 % 2 == 0) - should not throw
        assertDoesNotThrow(() -> {
            new CValidationMessage("msg", 1, NXLogSeverity.Info, "k1", "v1");
        });

        // Test with 4 parameters (4 % 2 == 0) - should not throw
        assertDoesNotThrow(() -> {
            new CValidationMessage("msg", 1, NXLogSeverity.Info, "k1", "v1", "k2", "v2");
        });

        // Test with 1 parameter (1 % 2 != 0) - should throw
        assertThrows(RuntimeException.class, () -> {
            new CValidationMessage("msg", 1, NXLogSeverity.Info, "k1");
        });

        // Test with 3 parameters (3 % 2 != 0) - should throw
        assertThrows(RuntimeException.class, () -> {
            new CValidationMessage("msg", 1, NXLogSeverity.Info, "k1", "v1", "k2");
        });

        // Test with 5 parameters (5 % 2 != 0) - should throw
        assertThrows(RuntimeException.class, () -> {
            new CValidationMessage("msg", 1, NXLogSeverity.Info, "k1", "v1", "k2", "v2", "k3");
        });
    }

    @Test
    void testEmptyStringParameters() {
        String[] params = {"", "", "", ""};
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Error, params);

        assertEquals(4, message.getParameters().length);
        assertEquals("", message.getParameters()[0]);
    }

    @Test
    void testNullElementsInParameters() {
        String[] params = {null, null, null, null};
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Warning, params);

        assertEquals(4, message.getParameters().length);
        assertNull(message.getParameters()[0]);
    }

    @Test
    void testMixedParameterValues() {
        String[] params = {"key1", null, null, "value2", "", ""};
        CValidationMessage message = new CValidationMessage("msg", 1, NXLogSeverity.Info, params);

        assertEquals(6, message.getParameters().length);
        assertEquals("key1", message.getParameters()[0]);
        assertNull(message.getParameters()[1]);
        assertNull(message.getParameters()[2]);
        assertEquals("value2", message.getParameters()[3]);
    }

    @Test
    void testLargeKey() {
        Integer largeKey = Integer.MAX_VALUE;
        CValidationMessage message = new CValidationMessage(largeKey);

        assertEquals(largeKey, message.getKey());
    }

    @Test
    void testNegativeKey() {
        Integer negativeKey = -100;
        CValidationMessage message = new CValidationMessage(negativeKey);

        assertEquals(negativeKey, message.getKey());
    }

    @Test
    void testZeroKey() {
        Integer zeroKey = 0;
        CValidationMessage message = new CValidationMessage(zeroKey);

        assertEquals(zeroKey, message.getKey());
    }
}

