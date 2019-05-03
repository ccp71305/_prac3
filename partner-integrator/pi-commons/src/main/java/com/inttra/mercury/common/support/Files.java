package com.inttra.mercury.common.support;

import com.google.common.base.Charsets;
import com.google.common.io.CharStreams;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;


public final class Files {

    /**
     * Get resource as string
     */
    public static String resourceAsString(String resource) {
        try {
            return CharStreams.toString(new InputStreamReader(resourceAsStream(resource), Charsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected exception while reading a resource '" + resource + "'. Details: " + e.getClass().getName() + ", " + e.getMessage(), e);
        }
    }

    /**
     * @param resource path
     * @return InputStream instance
     * @throws RuntimeException thrown if resource not found
     */
    public static InputStream resourceAsStream(String resource) {
        InputStream resourceAsStream = Files.class.getClassLoader().getResourceAsStream(resource);
        if (resourceAsStream == null) {
            throw new RuntimeException("Resource cannot be found " + resource);
        }
        return resourceAsStream;
    }
}