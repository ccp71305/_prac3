package com.inttra.mercury.reportbridge;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Scanner;

public class TestSupport {

    public static final String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = TestSupport.class.getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream,  Charset.defaultCharset().name()).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }
}
