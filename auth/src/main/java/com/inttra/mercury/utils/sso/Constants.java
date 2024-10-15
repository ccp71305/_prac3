package com.inttra.mercury.utils.sso;

public class Constants {
    public static final int COOKIE_EXPIRY_IN_SECONDS = 6 * 60 * 60; // 6 hrs
    public static final String COOKIE_DOMAIN = ".inttra.com";
    public static final String COOKIE_DOMAIN_E2OPEN = ".inttra.e2open.com";

    public static final String COOKIE_PATH = "/";
    public static final String COOKIE_NAME_TOKEN = "TOKEN";
    public static final String COOKIE_NAME_SESSION_KEY = "SESSION_KEY";
    public static final String COOKIE_NAME_SCOPE = "SCOPE";
    public static final String COOKIE_NAME_DOMAIN_SWITCH = "DOMAIN_SWITCH";
    public static final String COOKIE_NAME_LANG_PREF = "locale_pref";
    public static final String COOKIE_KEY_DOMAIN = "Domain";
    public static final String COOKIE_KEY_PATH = "Path";
    public static final String COOKIE_KEY_SAME_SITE = "SameSite";
    public static final String COOKIE_VALUE_SAME_SITE_NONE = "None";
    public static final String COOKIE_KEY_SECURE = "Secure";
    public static final String COOKIE_KEY_HTTP_ONLY = "HttpOnly";
    public static final String COOKIE_KEY_MAX_AGE = "Max-Age";
    public static final String COOKIE_KEY_COMMENT = "Comment";
    public static final String COOKIE_HEADER_KEY_SET_COOKIE = "Set-Cookie";
    public static final String COOKIE_KEY_VALUE_FORMAT = "%s=%s; ";
    public static final String COOKIE_KEY_ONLY_FORMAT = "%s; ";
}

