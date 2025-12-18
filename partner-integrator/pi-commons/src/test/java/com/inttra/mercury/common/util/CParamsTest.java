package com.inttra.mercury.common.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CParams - optimized for 100% coverage
 */
class CParamsTest {

    private TestCParams params;

    private static class TestCParams extends CParams {
        private final Map<String, Object> storage = new HashMap<>();

        @Override
        protected Object read(String name) {
            return storage.get(name);
        }

        @Override
        protected void write(String name, Object value) {
            storage.put(name, value);
        }

        @Override
        public int size() {
            return storage.size();
        }

        @Override
        public void clear() {
            storage.clear();
        }

        @Override
        public CParams clone() {
            TestCParams cloned = new TestCParams();
            cloned.storage.putAll(this.storage);
            return cloned;
        }

        @Override
        public Iterator<String> names() {
            return storage.keySet().iterator();
        }
    }

    @BeforeEach
    void setUp() {
        params = new TestCParams();
    }

    @Test
    void testAbstractMethods() {
        assertEquals(0, params.size());
        params.write("key1", "value1");
        assertEquals(1, params.size());

        CParams cloned = params.clone();
        assertNotSame(params, cloned);
        assertEquals("value1", cloned.get("key1", null));

        params.clear();
        assertEquals(0, params.size());

        params.write("k1", "v1");
        params.write("k2", "v2");
        Iterator<String> names = params.names();
        assertTrue(names.hasNext());
    }

    @Test
    void testExists() {
        assertFalse(params.exists("nonExistent"));
        params.write("key", "value");
        assertTrue(params.exists("key"));
        params.write("nullKey", null);
        assertFalse(params.exists("nullKey"));
    }

    @Test
    void testGet() throws EInvalidParameter {
        params.write("key", "value");
        assertEquals("value", params.get("key"));

        assertThrows(EInvalidParameter.class, () -> params.get("nonExistent"));
    }

    @Test
    void testGetWithDefault() {
        params.write("key", "value");
        assertEquals("value", params.get("key", "default"));
        assertEquals("default", params.get("nonExistent", "default"));

        params.write("nullKey", null);
        assertEquals("default", params.get("nullKey", "default"));
    }

    @Test
    void testGetString() throws EInvalidParameter {
        params.write("key", "stringValue");
        assertEquals("stringValue", params.getString("key"));

        params.write("intKey", 123);
        assertEquals("123", params.getString("intKey"));

        assertThrows(EInvalidParameter.class, () -> params.getString("nonExistent"));
    }

    @Test
    void testGetStringWithDefault() {
        params.write("key", "value");
        assertEquals("value", params.getString("key", "default"));
        assertEquals("default", params.getString("nonExistent", "default"));
    }

    @Test
    void testGetInt() throws EInvalidParameter {
        params.write("intKey", "123");
        assertEquals(123, params.getInt("intKey"));

        params.write("invalidKey", "notAnInteger");
        EInvalidParameter exception = assertThrows(EInvalidParameter.class,
                () -> params.getInt("invalidKey"));
        assertTrue(exception.getMessage().contains("can not be converted to integer value"));

        assertThrows(EInvalidParameter.class, () -> params.getInt("nonExistent"));
    }

    @Test
    void testGetIntWithDefault() throws EInvalidParameter {
        params.write("intKey", "789");
        assertEquals(789, params.getInt("intKey", 999));

        assertEquals(999, params.getInt("nonExistent", 999));

        params.write("nullKey", null);
        assertEquals(999, params.getInt("nullKey", 999));

        params.write("invalidKey", "notAnInteger");
        assertThrows(EInvalidParameter.class, () -> params.getInt("invalidKey", 999));
    }

    @Test
    void testGetLong() throws EInvalidParameter {
        params.write("longKey", "123456789");
        assertEquals(123456789L, params.getLong("longKey"));

        params.write("invalidKey", "notALong");
        assertThrows(EInvalidParameter.class, () -> params.getLong("invalidKey"));

        assertThrows(EInvalidParameter.class, () -> params.getLong("nonExistent"));
    }

    @Test
    void testGetLongWithDefault() {
        params.write("longKey", "123456789");
        assertEquals(123456789L, params.getLong("longKey", 999L));

        assertEquals(999L, params.getLong("nonExistent", 999L));

        params.write("invalidKey", "notALong");
        assertEquals(999L, params.getLong("invalidKey", 999L));
    }

    @Test
    void testGetBoolean() throws EInvalidParameter {
        params.write("boolKey", "true");
        assertTrue(params.getBoolean("boolKey"));

        params.write("boolKey", "FALSE");
        assertFalse(params.getBoolean("boolKey"));

        params.write("boolKey", "0");
        assertFalse(params.getBoolean("boolKey"));

        params.write("boolKey", "1");
        assertTrue(params.getBoolean("boolKey"));

        assertThrows(EInvalidParameter.class, () -> params.getBoolean("nonExistent"));
    }

    @Test
    void testGetBooleanWithDefault() {
        params.write("boolKey", "true");
        assertTrue(params.getBoolean("boolKey", false));

        assertTrue(params.getBoolean("nonExistent", true));

        params.write("nullKey", null);
        assertTrue(params.getBoolean("nullKey", true));
    }

    @Test
    void testGetFolderName() throws EInvalidParameter {
        String folderWithSeparator = "C:\\test\\folder" + File.separator;
        params.write("folderKey", folderWithSeparator);
        assertEquals("C:\\test\\folder", params.getFolderName("folderKey"));

        params.write("folderKey", "C:\\test\\folder");
        assertEquals("C:\\test\\folder", params.getFolderName("folderKey"));

        assertThrows(EInvalidParameter.class, () -> params.getFolderName("nonExistent"));
    }

    @Test
    void testGetInterval() throws EInvalidParameter {
        params.write("intervalKey", "5S");
        assertEquals(5000L, params.getInterval("intervalKey"));

        assertThrows(EInvalidParameter.class, () -> params.getInterval("nonExistent"));
    }

    @Test
    void testGetIntervalWithDefault() {
        params.write("intervalKey", "10S");
        assertEquals(10000L, params.getInterval("intervalKey", 999L));

        assertEquals(999L, params.getInterval("nonExistent", 999L));
    }

    @Test
    void testSetString() {
        params.setString("key", "value");
        assertEquals("value", params.get("key", null));
    }

    @Test
    void testSetObject() {
        Object obj = new Object();
        params.setObject("objKey", obj);
        assertEquals(obj, params.get("objKey", null));
    }

    @Test
    void testSetLong() {
        params.setLong("longKey", 123456789L);
        assertEquals("123456789", params.getString("longKey", null));
    }

    @Test
    void testSetInt() {
        params.setInt("intKey", 456);
        assertEquals("456", params.getString("intKey", null));
    }

    @Test
    void testMerge() {
        params.write("key1", "value1");
        params.write("key2", "value2");

        TestCParams other = new TestCParams();
        other.write("key2", "newValue2");
        other.write("key3", "value3");

        params.merge(other, false);
        assertEquals("value2", params.get("key2", null)); // Not overwritten

        params.merge(other, true);
        assertEquals("newValue2", params.get("key2", null)); // Overwritten
    }

    @Test
    void testToString() {
        assertEquals("", params.toString());

        params.write("key1", "value1");
        String result = params.toString();
        assertTrue(result.contains("key1=value1"));
    }
}

