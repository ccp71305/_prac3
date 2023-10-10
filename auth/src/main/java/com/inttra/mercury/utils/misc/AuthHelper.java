package com.inttra.mercury.utils.misc;

import com.google.common.base.Strings;
import com.google.common.net.InternetDomainName;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Base64;
import java.util.List;

import static com.inttra.mercury.utils.misc.Constants.ACCEPTED_DOMAINS;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_EXPIRY_IN_SECONDS;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_LANG_PREF;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SCOPE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_PATH;

public class AuthHelper {

    public static Cookie buildTokenCookie(String value, String domain) {
        Cookie cookie = new Cookie(COOKIE_NAME_TOKEN, value);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setDomain(domain);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setHttpOnly(true);
        cookie.setVersion(0);
        cookie.setValue(value);
        return cookie;
    }

    public static Cookie buildScopeCookie(String scope, String domain) {
        Cookie cookie = new Cookie(COOKIE_NAME_SCOPE, " " + scope + " ");  // Adding leading and trailing space due to double quotes.
        cookie.setDomain(domain);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }

    public static Cookie buildLanguagePreferenceCookie(String langPref, String domain) {
        Cookie cookie = new Cookie(COOKIE_NAME_LANG_PREF, langPref);  // Adding leading and trailing space due to double quotes.
        cookie.setDomain(domain);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }

    public static String getDomain(HttpServletRequest httpServletRequest) {
        return getDomain(httpServletRequest.getRequestURL().toString());
    }

    public static String getDomain(String urlStr) {
        try {
            String rootDomain = InternetDomainName.from(new URI(urlStr).getHost()).topPrivateDomain().toString().toLowerCase();
            rootDomain = rootDomain.startsWith("inttra") ? rootDomain : "inttra." + rootDomain;
            return "." + rootDomain  ;
        } catch (URISyntaxException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public static String validateAndGetRedirectUrl(String redirectUrlEncoded, @NotNull @NotEmpty List<String> allowedDomains) {
        String redirectUrl = "";
        if(!Strings.isNullOrEmpty(redirectUrlEncoded)) {
            redirectUrl = new String(Base64.getUrlDecoder().decode(redirectUrlEncoded));
            String domain = getDomain(redirectUrl);
            allowedDomains.stream()
                    .filter(allowedDomain -> allowedDomain.equalsIgnoreCase(domain))
                    .findAny().orElseThrow(() ->
                    new IllegalArgumentException("Invalid Domain, allowed domains are - " + String.join(", ", allowedDomains)));
        }
        return redirectUrl;
    }

    public static String getOtherDomain(String currentDomain) {

        // match the current domain
        ACCEPTED_DOMAINS.stream().filter(domain -> domain.equalsIgnoreCase(currentDomain))
                .findAny().orElseThrow(() ->
                new IllegalArgumentException("Invalid domain. Only domains allowed are " + String.join(", ", ACCEPTED_DOMAINS)));
        return ACCEPTED_DOMAINS.stream().filter(domain -> !domain.equalsIgnoreCase(currentDomain))
                .findFirst().orElseThrow(() -> new IllegalStateException("No alternate domain found."));
    }
}
