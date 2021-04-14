package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import java.util.HashMap;
import java.util.Map;

// Format Structure
public enum StatusEventFormat {
    EDIFACT("IFTSTA"),
    ANSI("315");

    private static final Map<String, StatusEventFormat> FORMAT_LOOKUP = new HashMap<>();
    static {
        for (StatusEventFormat statusEventFormat : values()) {
            FORMAT_LOOKUP.put(statusEventFormat.format, statusEventFormat);
        }
    }
    public static StatusEventFormat getByFormat(String format) {
        return FORMAT_LOOKUP.get(format);
    }

    private final String format;
    StatusEventFormat(String format) {
        this.format = format;
    }

    public String getFormat() {
        return this.format;
    }
}
