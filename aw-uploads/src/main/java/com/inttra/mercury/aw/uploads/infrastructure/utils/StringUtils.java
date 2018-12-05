package com.inttra.mercury.aw.uploads.infrastructure.utils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

public final class StringUtils {
    public static InputStream toInputStream(String content) {
        return new ByteArrayInputStream(content.getBytes(com.amazonaws.util.StringUtils.UTF8));
    }
}
