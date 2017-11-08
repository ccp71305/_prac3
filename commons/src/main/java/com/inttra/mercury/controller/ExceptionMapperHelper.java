package com.inttra.mercury.controller;

import com.inttra.mercury.resources.util.HttpHeaderEnum;
import com.inttra.mercury.resources.util.LanguageMapper;
import java.util.Locale;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;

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
        Object xRequestIdHeaderAttribute = httpServletRequest.getAttribute(
                HttpHeaderEnum.X_REQUEST_ID.getAttribute());
        if (xRequestIdHeaderAttribute == null) {
            xRequestIdHeaderAttribute = UUID.randomUUID();
        }
        return xRequestIdHeaderAttribute.toString();
    }
}
