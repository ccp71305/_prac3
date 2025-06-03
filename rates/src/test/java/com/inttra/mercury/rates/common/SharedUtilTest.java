package com.inttra.mercury.rates.common;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SharedUtilTest {

    @Test
    void testJoinWithSlash_SourceEndsWithSlash() {
        String result = SharedUtil.joinWithSlash("source/", "appendedValue");
        assertEquals("source/appendedValue", result);
    }

    @Test
    void testJoinWithSlash_SourceDoesNotEndWithSlash() {
        String result = SharedUtil.joinWithSlash("source", "appendedValue");
        assertEquals("source/appendedValue", result);
    }

    @Test
    void testGetResourceAsString_ValidResource() {
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        InputStream mockInputStream = new ByteArrayInputStream("mockResourceContent".getBytes());
        when(mockClassLoader.getResourceAsStream("mockResource")).thenReturn(mockInputStream);

        String result = SharedUtil.getResourceAsString(mockClassLoader, "mockResource");
        assertEquals("mockResourceContent", result);
    }

    @Test
    void testGetResourceAsString_EmptyResource() {
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        InputStream mockInputStream = new ByteArrayInputStream("".getBytes());
        when(mockClassLoader.getResourceAsStream("mockResource")).thenReturn(mockInputStream);

        String result = SharedUtil.getResourceAsString(mockClassLoader, "mockResource");
        assertEquals("", result);
    }

}