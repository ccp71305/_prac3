package com.inttra.mercury.common.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CMapParams - optimized for 100% coverage
 */
class CMapParamsTest {

    private CMapParams params;

    @BeforeEach
    void setUp() {
        params = new CMapParams();
    }

    @Test
    void testDefaultConstructor() {
        CMapParams newParams = new CMapParams();
        assertNotNull(newParams);
        assertNotNull(newParams.getParams());
        assertEquals(0, newParams.size());
        assertTrue(newParams.getParams() instanceof HashMap);
    }

    @Test
    void testMapConstructor() {
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", 123);
        map.put("key3", true);

        CMapParams newParams = new CMapParams(map);

        assertNotNull(newParams);
        assertSame(map, newParams.getParams());
        assertEquals(3, newParams.size());
        assertEquals("value1", newParams.get("key1", null));
        assertEquals(123, newParams.get("key2", null));
        assertEquals(true, newParams.get("key3", null));
    }

    @Test
    void testMapConstructor_EmptyMap() {
        Map<String, Object> map = new HashMap<>();
        CMapParams newParams = new CMapParams(map);

        assertEquals(0, newParams.size());
        assertSame(map, newParams.getParams());
    }

    @Test
    void testCopyConstructor() {
        params.write("name", "John");
        params.write("age", 30);
        params.write("active", true);

        CMapParams copy = new CMapParams(params);

        assertNotNull(copy);
        assertNotSame(params.getParams(), copy.getParams());
        assertEquals(3, copy.size());
        assertEquals("John", copy.get("name", null));
        assertEquals(30, copy.get("age", null));
        assertEquals(true, copy.get("active", null));

        // Verify changes to original don't affect copy
        params.write("name", "Jane");
        assertEquals("Jane", params.get("name", null));
        assertEquals("John", copy.get("name", null));
    }

    @Test
    void testCopyConstructor_EmptyParams() {
        CMapParams copy = new CMapParams(params);

        assertEquals(0, copy.size());
        assertNotSame(params.getParams(), copy.getParams());
    }

    @Test
    void testPropertiesConstructor() {
        Properties props = new Properties();
        props.setProperty("prop1", "value1");
        props.setProperty("prop2", "value2");
        props.setProperty("prop3", "value3");

        CMapParams newParams = new CMapParams(props);

        assertNotNull(newParams);
        assertTrue(newParams.getParams() instanceof Hashtable);
        assertEquals(3, newParams.size());
        assertEquals("value1", newParams.get("prop1", null));
        assertEquals("value2", newParams.get("prop2", null));
        assertEquals("value3", newParams.get("prop3", null));
    }

    @Test
    void testPropertiesConstructor_EmptyProperties() {
        Properties props = new Properties();
        CMapParams newParams = new CMapParams(props);

        assertEquals(0, newParams.size());
        assertTrue(newParams.getParams() instanceof Hashtable);
    }

    @Test
    void testPropertiesConstructor_WithMultipleValues() {
        Properties props = new Properties();
        for (int i = 0; i < 10; i++) {
            props.setProperty("key" + i, "value" + i);
        }

        CMapParams newParams = new CMapParams(props);

        assertEquals(10, newParams.size());
        for (int i = 0; i < 10; i++) {
            assertEquals("value" + i, newParams.get("key" + i, null));
        }
    }

    @Test
    void testClone() {
        params.write("field1", "data1");
        params.write("field2", 42);

        CParams cloned = params.clone();

        assertNotNull(cloned);
        assertTrue(cloned instanceof CMapParams);
        assertNotSame(params, cloned);
        assertNotSame(params.getParams(), ((CMapParams) cloned).getParams());
        assertEquals(2, cloned.size());
        assertEquals("data1", cloned.get("field1", null));
        assertEquals(42, cloned.get("field2", null));

        // Verify changes to original don't affect clone
        params.write("field1", "modified");
        assertEquals("modified", params.get("field1", null));
        assertEquals("data1", cloned.get("field1", null));
    }

    @Test
    void testClone_EmptyParams() {
        CParams cloned = params.clone();

        assertEquals(0, cloned.size());
        assertNotSame(params, cloned);
    }

    @Test
    void testClear() {
        params.write("key1", "value1");
        params.write("key2", "value2");
        params.write("key3", "value3");
        assertEquals(3, params.size());

        params.clear();

        assertEquals(0, params.size());
        assertFalse(params.exists("key1"));
        assertFalse(params.exists("key2"));
        assertFalse(params.exists("key3"));
    }

    @Test
    void testClear_AlreadyEmpty() {
        assertEquals(0, params.size());
        params.clear();
        assertEquals(0, params.size());
    }

    @Test
    void testRead() {
        params.write("testKey", "testValue");

        Object result = params.read("testKey");

        assertEquals("testValue", result);
    }

    @Test
    void testRead_NonExistentKey() {
        Object result = params.read("nonexistent");

        assertNull(result);
    }

    @Test
    void testRead_NullValue() {
        params.write("nullKey", null);

        Object result = params.read("nullKey");

        assertNull(result);
    }

    @Test
    void testGetParams() {
        Map<String, Object> map = params.getParams();

        assertNotNull(map);
        assertTrue(map instanceof HashMap);

        map.put("direct", "value");
        assertEquals("value", params.get("direct", null));
    }

    @Test
    void testSize() {
        assertEquals(0, params.size());

        params.write("key1", "value1");
        assertEquals(1, params.size());

        params.write("key2", "value2");
        assertEquals(2, params.size());

        params.write("key3", "value3");
        assertEquals(3, params.size());

        params.clear();
        assertEquals(0, params.size());
    }

    @Test
    void testWrite() {
        params.write("stringKey", "stringValue");
        params.write("intKey", 100);
        params.write("booleanKey", false);
        params.write("objectKey", new Object());

        assertEquals(4, params.size());
        assertEquals("stringValue", params.get("stringKey", null));
        assertEquals(100, params.get("intKey", null));
        assertEquals(false, params.get("booleanKey", null));
        assertNotNull(params.get("objectKey", null));
    }

    @Test
    void testWrite_OverwriteExisting() {
        params.write("key", "original");
        assertEquals("original", params.get("key", null));

        params.write("key", "updated");
        assertEquals("updated", params.get("key", null));
        assertEquals(1, params.size());
    }

    @Test
    void testWrite_NullValue() {
        params.write("nullKey", null);

        assertEquals(1, params.size());
        // When the value is null, get(key, default) returns the default value
        assertEquals("default", params.get("nullKey", "default"));
        // read() should return null
        assertNull(params.read("nullKey"));
    }

    @Test
    void testNames() {
        params.write("alpha", "a");
        params.write("beta", "b");
        params.write("gamma", "c");

        Iterator<String> iterator = params.names();

        assertNotNull(iterator);

        Set<String> names = new HashSet<>();
        while (iterator.hasNext()) {
            names.add(iterator.next());
        }

        assertEquals(3, names.size());
        assertTrue(names.contains("alpha"));
        assertTrue(names.contains("beta"));
        assertTrue(names.contains("gamma"));
    }

    @Test
    void testNames_EmptyParams() {
        Iterator<String> iterator = params.names();

        assertNotNull(iterator);
        assertFalse(iterator.hasNext());
    }

    @Test
    void testNames_Iteration() {
        params.write("one", 1);
        params.write("two", 2);
        params.write("three", 3);

        Iterator<String> iterator = params.names();
        int count = 0;
        while (iterator.hasNext()) {
            String name = iterator.next();
            assertNotNull(name);
            count++;
        }

        assertEquals(3, count);
    }

    @Test
    void testIntegrationWithInheritedMethods() {
        // Test that inherited CParams methods work correctly
        params.write("testParam", "testValue");

        assertTrue(params.exists("testParam"));
        assertFalse(params.exists("nonexistent"));

        try {
            String value = params.getString("testParam");
            assertEquals("testValue", value);
        } catch (EInvalidParameter e) {
            fail("Should not throw exception");
        }
    }

    @Test
    void testMultipleOperations() {
        // Test a sequence of operations
        CMapParams p = new CMapParams();

        p.write("a", "1");
        p.write("b", "2");
        assertEquals(2, p.size());

        CMapParams clone = new CMapParams(p);
        assertEquals(2, clone.size());

        p.write("c", "3");
        assertEquals(3, p.size());
        assertEquals(2, clone.size());

        p.clear();
        assertEquals(0, p.size());
        assertEquals(2, clone.size());
    }

    @Test
    void testPropertiesConstructor_PreservesTypes() {
        Properties props = new Properties();
        props.setProperty("key", "value");

        CMapParams p = new CMapParams(props);

        // Properties values should be stored as-is
        Object value = p.read("key");
        assertNotNull(value);
        assertEquals("value", value.toString());
    }

    @Test
    void testMapConstructor_SharesReference() {
        Map<String, Object> original = new HashMap<>();
        original.put("shared", "value");

        CMapParams p = new CMapParams(original);

        // Verify the map is shared
        original.put("new", "data");
        assertEquals("data", p.get("new", null));

        p.write("another", "test");
        assertEquals("test", original.get("another"));
    }
}

