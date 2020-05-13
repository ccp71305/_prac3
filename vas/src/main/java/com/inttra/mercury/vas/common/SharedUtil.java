package com.inttra.mercury.vas.common;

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

}
