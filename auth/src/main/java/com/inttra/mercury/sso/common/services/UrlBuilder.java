package com.inttra.mercury.sso.common.services;

import com.google.common.base.Strings;
import com.inttra.mercury.sso.common.model.UrlDetail;
import lombok.Builder;
import lombok.NonNull;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Builder
public class UrlBuilder {

    public static final String KEY_APP_NAME = "appName";
    public static final String KEY_FUNCTION = "func";
    private static final String KEY_HASH_PARAM = "hashParam";
    private static final String KEY_PATH_PARAM = "pathParam";
    private static final List<String> NON_QUERY_PARAMETER_KEYS = Arrays.asList(KEY_APP_NAME, KEY_FUNCTION, KEY_HASH_PARAM, KEY_PATH_PARAM);
    private static final String QUERY_PARAM_FORMAT = "%s=%s";
    private static final String URL_PATH_SEPERATOR = "/";

    @NonNull
    private UrlDetail urlDetail;

    @NonNull
    private Map<String, String> urlParams;


    public String buildUrl() {
        String urlPath = Arrays.asList(getAppName(), getFunction(), getPathParam()).stream()
                            .filter(path -> !Strings.isNullOrEmpty(path))
                            .collect(Collectors.joining(URL_PATH_SEPERATOR));
        String resultUrl = urlDetail.getBaseUrl() + URL_PATH_SEPERATOR + urlPath + getHashParam() + getQueryParameters();
        if(urlDetail.isAppendSlashAtEnd()) {
            resultUrl = resultUrl + URL_PATH_SEPERATOR;
        }
        return resultUrl;
    }

    private String getAppName() {
       return getNamedValue(KEY_APP_NAME, urlDetail.isAppNameRequired());
    }

    private String getFunction() {
        return getNamedValue(KEY_FUNCTION, urlDetail.isFunctionRequired());
    }

    private String getPathParam() {
        return urlParams != null ? urlParams.getOrDefault(KEY_PATH_PARAM, null): null;
    }

    private String getNamedValue(String keyName, boolean isRequired) {
        String namedValueFromQuery = null;
        if(isRequired) {
            namedValueFromQuery = urlParams != null ? urlParams.getOrDefault(keyName, null): null;
            if(Strings.isNullOrEmpty(namedValueFromQuery)) {
                throw new IllegalArgumentException("Query Parameter '" + keyName + "' is required.");
            }
        }
        return namedValueFromQuery;
    }

    private String getHashParam() {
        String hashParamFromQuery = urlParams != null ? urlParams.getOrDefault(KEY_HASH_PARAM, null): null;
        if(!Strings.isNullOrEmpty(hashParamFromQuery)) {
            hashParamFromQuery = "#" + hashParamFromQuery;
        }
        return Strings.nullToEmpty(hashParamFromQuery);
    }

    private String getQueryParameters() {
        String queryParameterStr = null;
        if(urlParams != null) {
            queryParameterStr = urlParams.entrySet()
                    .stream().filter(Objects::nonNull)
                    .filter(entry -> !NON_QUERY_PARAMETER_KEYS.contains(entry.getKey()))
                    .map(entry -> String.format(QUERY_PARAM_FORMAT, entry.getKey(), entry.getValue()))
                    .collect(Collectors.joining("&"));
            if(!Strings.isNullOrEmpty(queryParameterStr)) {
                queryParameterStr = "?" + queryParameterStr;
            }
        }
        return Strings.nullToEmpty(queryParameterStr);
    }

}
