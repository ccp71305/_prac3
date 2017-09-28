package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.resources.util.HttpHeaderEnum;
import com.inttra.mercury.resources.util.LanguageMapper;

import javax.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.UUID;

/**
 * Helper methods for common ExceptionMapper logic
 *
 */
public class ExceptionMapperHelper {

    public static final Locale extractRequestLocale(HttpServletRequest httpServletRequest) {
        String languageHeader = httpServletRequest.getHeader(HttpHeaderEnum.ACCEPT_LANGUAGE.
                getAttribute());
        Locale locale = Locale.ENGLISH;
        if (languageHeader != null) {
            Locale headerLocale = LanguageMapper.getLocale(languageHeader);
            if (null != headerLocale) {
                locale = headerLocale;
            }
        }
        return locale;
    }

    public static final String extractRequestId(HttpServletRequest httpServletRequest) {
        String xRequestIdHeader = httpServletRequest.getHeader(HttpHeaderEnum.X_REQUEST_ID.
                getAttribute());
        if (xRequestIdHeader == null) {
            xRequestIdHeader = UUID.randomUUID().toString();
        }
        return xRequestIdHeader;
    }
}
