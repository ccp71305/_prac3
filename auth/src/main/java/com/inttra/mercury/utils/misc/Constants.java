package com.inttra.mercury.utils.misc;

import java.util.Arrays;
import java.util.List;

public class Constants {
    public static final String GLV_ENABLED_SCOPE_VALUE = "GLV";
    public static final String NETWORK_ROLE_TYPE = "new";
    public static final String LEGACY_ROLE_TYPE = "legacy";
    public static final List<String> ACCEPTED_DOMAINS = Arrays.asList(".inttra.com", ".inttra.e2open.com");
    public static final String PROTOCOL_HTTP = "http://";
    public static final String PROTOCOL_HTTPS = "https://";

    public static final String INTTRA_DOMAIN = ".inttra.com";
    public static final String INTTRA_E2OPEN_DOMAIN = ".inttra.e2open.com";
    public static final String LOGIN_WITH_DOMAIN_SYNC_URL_PATTERN = "%s/login?syncdomain=true&authorization=%s&redirectUrl=%s";

    public static final String WT_ENTERPRISE_CODE_KEY = "wt_enterprise_code";
}
