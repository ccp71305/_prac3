package com.inttra.mercury.rps.service;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

public class ResourceHelper {
    private static final Charset CHARSET_UTF_8 = Charset.forName("UTF-8");

    /**
     * Get Resource as String
     * @param resource
     * @return String
     * @throws IOException
     */
    public static String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = ResourceHelper.class.getClassLoader().getResourceAsStream(resource)) {
            return IOUtils.toString(inputStream, CHARSET_UTF_8);
        }
    }
}
