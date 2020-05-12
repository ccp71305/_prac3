package com.inttra.mercury.vas.common;

public class SharedUtil {
    public static final String SLASH = "/";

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
            suffix = suffix.substring(1);
        }
        return (prefix.endsWith(SLASH))
                ? prefix + suffix
                : prefix + SLASH + suffix;
    }

}
