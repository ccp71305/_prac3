package com.inttra.mercury.vas.common;

import org.junit.Test;

import javax.ws.rs.core.MultivaluedMap;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class SharedUtilTest {

    @Test(expected = IllegalArgumentException.class)
    public void joinWithSlashwithNullPrefix(){
        String prefix = null;
        String suffix = "b";
        SharedUtil.joinWithSlash(prefix, suffix);
    }

    @Test(expected = IllegalArgumentException.class)
    public void joinWithSlashNullSuffix() {
        String prefix = "a";
        String suffix = null;
        SharedUtil.joinWithSlash(prefix, suffix);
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

    @Test
    public void convertFailedResponseToStringNullInputStream() {
        InputStream inputStream = null;
        String result = SharedUtil.convertFailedResponseToString(inputStream);
        assertEquals(result, "<No Response>");
    }

    @Test
    public void convertFailedResponseToStringEmptyInputStream() {
        byte[] buf = new byte[0];
        InputStream inputStream = new ByteArrayInputStream(buf);
        String result = SharedUtil.convertFailedResponseToString(inputStream);
        assertEquals(result, "");
    }

    @Test
    public void convertFailedResponseToStringInputString() {
        String response = "test";
        InputStream inputStream = new ByteArrayInputStream(response.getBytes());
        String result = SharedUtil.convertFailedResponseToString(inputStream);
        assertEquals(result, response);
    }

    @Test
    public void convertFailedResponseToStringInputObject() {
        String response = "100.001";
        Object input = new BigDecimal(response);
        String result = SharedUtil.convertFailedResponseToString(input);
        assertEquals(result, response);
    }
}
