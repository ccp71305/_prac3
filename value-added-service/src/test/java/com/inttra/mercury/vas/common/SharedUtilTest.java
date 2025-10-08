package com.inttra.mercury.vas.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.HashMap;
import java.util.Map;

// ...existing code...

public class SharedUtilTest {

    @Test
    public void joinWithSlashwithNullPrefix() {
        String prefix = null;
        String suffix = "b";
        assertThrows(IllegalArgumentException.class, () -> SharedUtil.joinWithSlash(prefix, suffix));
    }

    @Test
    public void joinWithSlashNullSuffix() {
        String prefix = "a";
        String suffix = null;
        assertThrows(IllegalArgumentException.class, () -> SharedUtil.joinWithSlash(prefix, suffix));
    }

    @Test
    public void joinWithSlashPrefixEndsWithSlash() {
        String prefix = "a/";
        String suffix = "b";
        String expectedResults = "a/b";
        String actualResults = SharedUtil.joinWithSlash(prefix, suffix);
    assertEquals(expectedResults, actualResults);
    }

    @Test
    public void joinWithSlashSuffixStartsWithSlash() {
        String prefix = "a";
        String suffix = "/b";
        String expectedResults = "a/b";
        String actualResults = SharedUtil.joinWithSlash(prefix, suffix);
    assertEquals(expectedResults, actualResults);
    }

    @Test
    public void joinWithSlashPrefixEndsWithSlashSuffixStartsWithSlash() {
        String prefix = "a/";
        String suffix = "/b";
        String expectedResults = "a/b";
        String actualResults = SharedUtil.joinWithSlash(prefix, suffix);
    assertEquals(expectedResults, actualResults);
    }

    @Test
    public void joinWithSlash() {
        String prefix = "a";
        String suffix = "b";
        String expectedResults = "a/b";
        String actualResults = SharedUtil.joinWithSlash(prefix, suffix);
    assertEquals(expectedResults, actualResults);
    }

    @Test
    public void convertMapToMultivaluedMapNullMap() {
        Map<String, String> nullMap = null;
        MultivaluedMap<String, String> multivaluedMap = SharedUtil.convertMapToMultivaluedMap(nullMap);
    assertNull(multivaluedMap);
    }

    @Test
    public void convertMapToMultivaluedMapEmptyMap() {
        Map<String, String> emptyMap = new HashMap<>();
        MultivaluedMap<String, String> multivaluedMap = SharedUtil.convertMapToMultivaluedMap(emptyMap);
    assertNull(multivaluedMap);
    }

    @Test
    public void convertMapToMultivaluedMapStringMap() {
        String key = "key";
        String value = "value";
        Map<String, String> emptyMap = Map.of(key, value);
        MultivaluedMap<String, String> multivaluedMap = SharedUtil.convertMapToMultivaluedMap(emptyMap);
    assertEquals(multivaluedMap.getFirst(key), value);
    }

}
