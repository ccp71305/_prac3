package com.inttra.mercury.vas.common;

import com.google.common.base.Charsets;
import com.google.common.io.CharStreams;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class SharedUtil {
    public static final String SLASH = "/";
    private static final Pattern PREFIX_REPLACE = Pattern.compile(SLASH + "+$");
    private static final Pattern SUFFIX_REPLACE = Pattern.compile("^" + SLASH + "+");

    /**
     * Join two strings together separated by a slash "/"
     * Ensuring that only one slash exists between the two strings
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
     * @param source Map with K as key type and V as value type
     * @param <K> Key generic type
     * @param <V> Value generic type
     * @return MultivaluedHashMap with Key as type K and Value as type V
     */
    public static <K, V> MultivaluedMap<K, V> convertMapToMultivaluedMap(Map<K, V> source) {
        if (source != null && source.size() > 0) {
            return new MultivaluedHashMap<>(source);
        } else {
            return null;
        }
    }

    /**
     * Convenience method for mapping an Object (expected to be from a failed API request) to a String
     * If the object is an instance of InputStream, reads InputStream to String using UTF-8 encoding
     * @param obj Input object to be converted to a String
     * @return String representing the input Object
     */
    public static String convertFailedResponseToString(Object obj) {
        if (obj instanceof InputStream) {
            try {
                return CharStreams.toString(new InputStreamReader((InputStream) obj, Charsets.UTF_8));
            } catch (IOException e) {
                return "<Error Reading Response>";
            }
        }
        return Objects.toString(obj, "<No Response>");
    }

}
