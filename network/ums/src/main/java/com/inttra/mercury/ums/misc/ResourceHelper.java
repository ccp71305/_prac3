package com.inttra.mercury.ums.misc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Charsets;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ResourceHelper {
    public static String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = ResourceHelper.class.getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    public static List<String> getAllFileNames(String sourcePath) throws IOException {
        List<String> fileNames = IOUtils.readLines(ResourceHelper.class.getClassLoader().getResourceAsStream(sourcePath), Charsets.UTF_8);
        return fileNames.stream().map(fileName -> sourcePath + fileName).collect(Collectors.toList());
    }

    public static  <T> T getResourceAsObject(String resource, Class<T> type) throws IOException {
        return new ObjectMapper().readValue(getResourceAsString(resource), type);
    }

    public static  <T> T getResourceAsObject(String resource, TypeReference<T> type) throws IOException {
        return new ObjectMapper().readValue(getResourceAsString(resource), type);
    }
}
