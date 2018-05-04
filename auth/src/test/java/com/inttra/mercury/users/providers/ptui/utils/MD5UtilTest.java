package com.inttra.mercury.users.providers.ptui.utils;

import org.junit.Assert;
import org.junit.Test;

import static org.junit.Assert.*;

public class MD5UtilTest {

    @Test
    public void generateDigest() throws Exception {
        Assert.assertTrue(MD5Util.generateDigest("password").equals("5f4dcc3b5aa765d61d8327deb882cf99"));
        Assert.assertFalse(MD5Util.generateDigest("passworsd").equals("5f4dcc3b5aa765d61d8327deb882cf99"));
    }
}