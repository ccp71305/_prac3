package com.inttra.mercury.oceanschedules.portpair.generator.util;

import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.Charset;

public class TestUtil {
    public static String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = TestUtil.class.getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }
}
