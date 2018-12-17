package com.inttra.mercury.bouncebackemail;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Scanner;

public class TestSupport {
    public static final String getResourceAsString(String resource, Charset charset) throws IOException {
        try (InputStream inputStream = TestSupport.class.getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream, charset.name()).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    public static final InputStream getResource(String resource) {
        return TestSupport.class.getClassLoader().getResourceAsStream(resource);
    }

    public static final String getResourceAsString(String resource) throws IOException {
        return getResourceAsString(resource, Charset.defaultCharset());
    }
}
