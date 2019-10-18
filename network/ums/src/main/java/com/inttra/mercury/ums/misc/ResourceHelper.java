package com.inttra.mercury.ums.misc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generic resource helper
 */
public class ResourceHelper {

    private static final Charset CHARSET_UTF_8 = Charset.forName("UTF-8");
    private static final ObjectMapper om = new ObjectMapper();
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

    /**
     * Get all resource file name under the given path
     * @param sourcePath
     * @return Set<String>
     * @throws IOException
     */
    public static Set<String> getAllFileNames(String sourcePath) throws IOException {
        List<String> fileNames = IOUtils.readLines(ResourceHelper.class.getClassLoader().getResourceAsStream(sourcePath),CHARSET_UTF_8);
        return fileNames.stream().map(fileName -> sourcePath + fileName).collect(Collectors.toSet());
    }

    /**
     * Get Resource content as object (Class object)
     * @param resource
     * @param type
     * @param <T>
     * @return  Class Object
     * @throws IOException
     */
    public static  <T> T getResourceAsObject(String resource, Class<T> type) throws IOException {
        return om.readValue(getResourceAsString(resource), type);
    }

    /**
     * Get Resource content as object (Generic object)
     * @param resource
     * @param type
     * @param <T>
     * @return Generic object
     * @throws IOException
     */
    public static  <T> T getResourceAsObject(String resource, TypeReference<T> type) throws IOException {
        return new ObjectMapper().readValue(getResourceAsString(resource), type);
    }

    public static  <T> T getResourceAsObject(String resource, TypeReference<T> type) throws IOException {
        return new ObjectMapper().readValue(getResourceAsString(resource), type);
    }
}
