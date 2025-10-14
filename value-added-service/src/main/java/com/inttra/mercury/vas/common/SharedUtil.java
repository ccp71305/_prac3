package com.inttra.mercury.vas.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class SharedUtil {
    public static final String SLASH = "/";
    private static final Pattern PREFIX_REPLACE = Pattern.compile(SLASH + "+$");
    private static final Pattern SUFFIX_REPLACE = Pattern.compile("^" + SLASH + "+");
    private static final String EMPTY_OBJ = "{}";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final ObjectWriter writer = objectMapper.writer();
    private SharedUtil(){
        throw new IllegalStateException("Utility class");
    }
    /**
     * Join two strings together separated by a slash "/"
     * Ensuring that only one slash exists between the two strings
     *
     * @param prefix Prefix of string
     * @param suffix Suffix to be appended after slash
     * @return String - Concatenated value prefix + / + suffix
     */
    public static String joinWithSlash(String prefix, String suffix) {
        if (prefix == null) {
            throw new IllegalArgumentException("Prefix cannot be null");
        }
        if (suffix == null) {
            throw new IllegalArgumentException("Suffix cannot be null");
        }
        if (suffix.startsWith(SLASH)) {
            suffix = SUFFIX_REPLACE.matcher(suffix).replaceAll("");
        }
        if (prefix.endsWith(SLASH)) {
            prefix = PREFIX_REPLACE.matcher(prefix).replaceAll("");
        }
        return String.join(SLASH, prefix, suffix);
    }

    /**
     * Convert Map<K, V> to a MultivaluedMap<K, V>
     *
     * @param source Map with K as key type and V as value type
     * @param <K>    Key generic type
     * @param <V>    Value generic type
     * @return MultivaluedHashMap with Key as type K and Value as type V
     */
    public static <K, V> MultivaluedMap<K, V> convertMapToMultivaluedMap(Map<K, V> source) {
        if (source != null && source.size() > 0) {
            return new MultivaluedHashMap<>(source);
        } else {
            return null;
        }
    }

    public static String toJsonString(Object object) {

        if (Objects.isNull(object)) {
            return EMPTY_OBJ;
        }

        try {
            return writer.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

}
