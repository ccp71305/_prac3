package com.inttra.mercury.utils.misc;

import com.google.common.base.Strings;
import com.google.common.net.InternetDomainName;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import static com.inttra.mercury.utils.misc.Constants.ACCEPTED_DOMAINS;
import static com.inttra.mercury.utils.misc.Constants.INTTRA_DOMAIN;
import static com.inttra.mercury.utils.misc.Constants.INTTRA_E2OPEN_DOMAIN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_EXPIRY_IN_SECONDS;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_HEADER_KEY_SET_COOKIE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_DOMAIN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_HTTP_ONLY;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_MAX_AGE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_ONLY_FORMAT;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_PATH;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_SAME_SITE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_SECURE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_VALUE_FORMAT;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_DOMAIN_SWITCH;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_LANG_PREF;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SCOPE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SESSION_KEY;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_PATH;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_VALUE_SAME_SITE_NONE;

@Slf4j
public class AuthHelper {

    private static List<String> STATIC_DOMAINS = Arrays.asList("https://www.inttra.com");

    public static void addTokenCookie(HttpServletResponse response, String value, String domain) {
        response.addHeader(COOKIE_HEADER_KEY_SET_COOKIE, buildTokenCookieString(COOKIE_NAME_TOKEN, value, domain));
        response.addHeader(COOKIE_HEADER_KEY_SET_COOKIE, buildSessionKeyCookieString(COOKIE_NAME_SESSION_KEY, value, domain));
    }

    public static String buildTokenCookieString(String name, String value, String domain) {
        StringBuilder tokeCookieBuilder = new StringBuilder();
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, name, value));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_MAX_AGE, COOKIE_EXPIRY_IN_SECONDS));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_DOMAIN, domain));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_PATH, COOKIE_PATH));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_ONLY_FORMAT, COOKIE_KEY_HTTP_ONLY));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_ONLY_FORMAT,COOKIE_KEY_SECURE));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_SAME_SITE, COOKIE_VALUE_SAME_SITE_NONE));
        return tokeCookieBuilder.toString();
    }

    public static String buildSessionKeyCookieString(String name, String value, String domain) {
        StringBuilder tokeCookieBuilder = new StringBuilder();
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, name, value));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_MAX_AGE, COOKIE_EXPIRY_IN_SECONDS));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_DOMAIN, domain));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_VALUE_FORMAT, COOKIE_KEY_PATH, COOKIE_PATH));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_ONLY_FORMAT, COOKIE_KEY_HTTP_ONLY));
        tokeCookieBuilder.append(String.format(COOKIE_KEY_ONLY_FORMAT, COOKIE_KEY_SECURE));
        return tokeCookieBuilder.toString();
    }

    public static Cookie buildScopeCookie(String scope, String domain) {
        Cookie cookie = new Cookie(COOKIE_NAME_SCOPE, " " + scope + " ");  // Adding leading and trailing space due to double quotes.
        cookie.setDomain(domain);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }


    public static Cookie buildInttraWorksCookie(String iwToken) {
        Cookie cookie = new Cookie("INTTRASESSIONKEY", iwToken);
      //Inttraworks cookie is set for inttra.com domains irrespective of the domain switch/e2proxy flag.
        cookie.setDomain(".inttra.com");
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }

    public static Cookie buildDomainSwitchCookie(boolean switchValue, String domain) {
        Cookie cookie = new Cookie(COOKIE_NAME_DOMAIN_SWITCH, String.valueOf(switchValue));  // Adding leading and trailing space due to double quotes.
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

    public static String getDomainForLinksWithPlaceHolders(String urlStr) {
        try {
            String rootDomain = InternetDomainName.from(new URL(urlStr).getHost()).topPrivateDomain().toString().toLowerCase();
            rootDomain = rootDomain.startsWith("inttra") ? rootDomain : "inttra." + rootDomain;
            return "." + rootDomain  ;
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }

    public static String validateAndGetRedirectUrl(String redirectUrlEncoded, @NotNull @NotEmpty List<String> allowedDomains) {
        String redirectUrl = "";
        if(!Strings.isNullOrEmpty(redirectUrlEncoded)) {
            // catching Illegal base64 character Exception and returning empty redirect URL,
            // which redirect default Shipment Portal in AuthResource.
            try {
                //Adding a URL decode before Base64 Decode to handle the browser added url encoding
                redirectUrl = new String(Base64.getDecoder().decode(URLDecoder.decode(redirectUrlEncoded)));
            } catch (Exception e) {
                log.error("Not able to decode redirect Url {} , Exception {}  ", redirectUrlEncoded, e.getMessage());
                return redirectUrl;
            }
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

    public static String prepUrlForDomainSwitch(String url, boolean domainSwitch) {
        if(!Strings.isNullOrEmpty(url)) {

            // ignore for static marketing urls.
            if(STATIC_DOMAINS.stream().anyMatch(sDomain -> url.toLowerCase().startsWith(sDomain.toLowerCase()))) {
                return url;
            }

            String primaryDomain = getDomainForLinksWithPlaceHolders(url);
            if(!ACCEPTED_DOMAINS.stream().anyMatch(domain -> domain.equalsIgnoreCase(primaryDomain)))  {
                // return the original value is the domain does not belong to inttra.com  or inttra.e2open.com
                return url;
            }
            String secondaryDomain = INTTRA_DOMAIN.equalsIgnoreCase(primaryDomain) ? INTTRA_E2OPEN_DOMAIN : INTTRA_DOMAIN;
            /**
             * if primary domain is .inttra.com and switchdomain flag = true, replace inttra.com with inttra.e2open.com
             * if primary domain is .inttra.e2open.com and switch-flag == false, replace inttra.e2open.com with inttra.com
             * else
             * return original
             */
            if((INTTRA_DOMAIN.equalsIgnoreCase(primaryDomain) && domainSwitch) ||  (INTTRA_E2OPEN_DOMAIN.equalsIgnoreCase(primaryDomain) &&  !domainSwitch)) {
                return url.replace(primaryDomain, secondaryDomain);
            }
            return url;
        }
        return url;
    }
}
