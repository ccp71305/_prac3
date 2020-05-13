package com.inttra.mercury.vas.common;

import org.junit.Test;

import static org.junit.Assert.*;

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
}