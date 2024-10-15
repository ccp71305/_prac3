package com.inttra.mercury.utils.sso;

import com.google.common.base.Strings;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import static com.inttra.mercury.sso.common.model.Constants.HOST_WWW;
import static com.inttra.mercury.sso.common.model.Constants.HTTP;
import static com.inttra.mercury.sso.common.model.Constants.HTTPS;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_DOMAIN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_DOMAIN_E2OPEN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_EXPIRY_IN_SECONDS;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_DOMAIN_SWITCH;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SCOPE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_PATH;

@Slf4j
public class SSOHelper {

    public static String getHost(String hostUrl) {
        String host = null;
        if(!Strings.isNullOrEmpty(hostUrl)) {
            hostUrl = hostUrl.toLowerCase();
            try {
                URL url = new URL(hostUrl);
                host = url.getHost();
            } catch (MalformedURLException e) {

                // Prep manually
                hostUrl = hostUrl.replace(HTTP, "")
                        .replace(HTTPS, "")
                        .replace(HOST_WWW, "");
                host = hostUrl.contains("/") ? hostUrl.split("/")[0] : hostUrl;
            }catch (Exception ex) {
                log.error("Invalid host url: " + hostUrl, ex);
            }
        }
        return Strings.nullToEmpty(host);
    }

    public static URI getURI(HttpServletRequest request) throws URISyntaxException {
        StringBuilder requestURL = new StringBuilder(request.getRequestURL().toString());
        String queryString = request.getQueryString();

        if (queryString == null) {
            return new URI(requestURL.toString());
        } else {
            return new URI(requestURL.append('?').append(queryString).toString());
        }
    }

    public static Cookie getTokenCookie(String tokenString,boolean domainSwitchFlag) {
        log.info("SSOHelper : getTokenCookie domainSwitchFlag {} ",domainSwitchFlag);
        Cookie cookie = new Cookie(COOKIE_NAME_TOKEN, tokenString);
        cookie.setDomain(domainSwitchFlag?COOKIE_DOMAIN_E2OPEN:COOKIE_DOMAIN);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }

    public static Cookie getScopeCookie(String scope,boolean domainSwitchFlag) {
        log.info("SSOHelper : getScopeCookie domainSwitchFlag {} ",domainSwitchFlag);
        Cookie cookie = new Cookie(COOKIE_NAME_SCOPE, " " + scope + " ");  // Adding leading and trailing space due to double quotes.
        cookie.setDomain(domainSwitchFlag?COOKIE_DOMAIN_E2OPEN:COOKIE_DOMAIN);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }

    public static Cookie getDomainSwitchCookie(boolean domainSwitchFlag) {
        Cookie cookie = new Cookie(COOKIE_NAME_DOMAIN_SWITCH, String.valueOf(domainSwitchFlag));  // Adding leading and trailing space due to double quotes.
        cookie.setDomain(domainSwitchFlag?COOKIE_DOMAIN_E2OPEN:COOKIE_DOMAIN);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }


    public static Cookie getDomainSwitchCookieOldDomain(boolean domainSwitchFlag) {
        Cookie cookie = new Cookie(COOKIE_NAME_DOMAIN_SWITCH, String.valueOf(domainSwitchFlag));  // Adding leading and trailing space due to double quotes.
        cookie.setDomain(COOKIE_DOMAIN);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        cookie.setVersion(0);
        return cookie;
    }
}

