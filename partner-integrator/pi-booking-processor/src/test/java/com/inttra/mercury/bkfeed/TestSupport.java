package com.inttra.mercury.bkfeed;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Scanner;

import com.inttra.mercury.common.util.XmlSupport;

import jakarta.xml.bind.JAXBException;

public class TestSupport {

    public static final String getResourceAsString(String resource, Charset charset) throws IOException {
        try (InputStream inputStream = TestSupport.class.getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream, charset.name()).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    public static final String getResourceAsString(String resource) throws IOException {
        return getResourceAsString(resource, Charset.defaultCharset());
    }

    public static final <E> E getResourceAsObject(String resource, Class<E> clazz) {
        try {
            return XmlSupport.getAsObject(getResourceAsString(resource), clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }
    }
}
