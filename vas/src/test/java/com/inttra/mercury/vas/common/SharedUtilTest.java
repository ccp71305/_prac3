package com.inttra.mercury.vas.common;

import org.junit.Test;

import static org.junit.Assert.*;

public class SharedUtilTest {

    @Test(expected = IllegalArgumentException.class)
    public void joinWithSlashNullSource() {
        String result = SharedUtil.joinWithSlash(null, "a");
    }

    @Test(expected = IllegalArgumentException.class)
    public void joinWithSlashNullAppendedValue() {
        String result = SharedUtil.joinWithSlash("a", null);
    }

    @Test
    public void joinWithSlash() {
        String expectedResults = "a/b";
        String actualResults = SharedUtil.joinWithSlash("a", "b");
        assertEquals(expectedResults, actualResults);
    }
}