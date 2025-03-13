package com.inttra.mercury.sso.common.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.utils.sso.Constants;
import lombok.extern.slf4j.Slf4j;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import static com.inttra.mercury.sso.cache.SSOCacheModule.SSO_URL_MAPPER_CACHE;
import static com.inttra.mercury.sso.common.services.UrlBuilder.KEY_APP_NAME;
import static com.inttra.mercury.sso.common.services.UrlBuilder.KEY_FUNCTION;

@Slf4j
public class UrlMappingService {
    private static final String URL_MAPPING_CACHE_KEY = "DEFAULT_URL_MAPPING_CACHE_KEY";
    private static final String DEFAULT_COMPONENT = "Dashboard";
    private static final String DEFAULT_APP_NAME = "dashboard";
    private static final Map<String, String> DEFAULT_PARAM_MAP = getDefaultParamMap();

    private ServiceCache<String, List<UrlDetail>> urlMappingCache;

    private UIConfigurationService uiConfigurationService;

    @Inject
    public UrlMappingService(@Named(SSO_URL_MAPPER_CACHE) ServiceCache<String, List<UrlDetail>> urlMappingCache,UIConfigurationService uiConfigurationService) {
        this.urlMappingCache = urlMappingCache;
        this.uiConfigurationService=uiConfigurationService;
    }

    public String getMappedUrl(String urlParamsBase64Encoded) {
        log.info("getMappedUrl: urlParamsBase64Encoded {} ",urlParamsBase64Encoded);
        Map<String, String> urlParamMap = null;
        String mappedUrl = null;
        try{
            urlParamMap = getUrlParams(urlParamsBase64Encoded);
            String appName = getAppName(urlParamMap);
            String function = getFunction(urlParamMap);
            UrlBuilder urlBuilder = UrlBuilder.builder()
                    .urlParams(urlParamMap)
                    .urlDetail(getUrlDetail(appName, function))
                    .build();
            mappedUrl = urlBuilder.buildUrl();
            if(uiConfigurationService.getDomainSwitchFlag() && !mappedUrl.contains(Constants.COOKIE_DOMAIN_E2OPEN) ){
                log.info("DomainSwitchFlag true. replacing domain");
                mappedUrl= mappedUrl.replace(Constants.COOKIE_DOMAIN,Constants.COOKIE_DOMAIN_E2OPEN);
            }
            log.info(String.format("Mapped Url for appName: %s & function: %s is %s", appName, function, mappedUrl));
        }
        catch (Exception ex) {
            log.error("Error while mapping url with params:  " + urlParamsBase64Encoded, ex);
            mappedUrl = getDefaultMappedUrl();
            if(uiConfigurationService.getDomainSwitchFlag() && !mappedUrl.contains(com.inttra.mercury.utils.sso.Constants.COOKIE_DOMAIN_E2OPEN) ){
                mappedUrl= mappedUrl.replace(Constants.COOKIE_DOMAIN,Constants.COOKIE_DOMAIN_E2OPEN);
            }
            log.error("Mapped default url: " + mappedUrl);
        }
        return mappedUrl;
    }


    private Map<String, String> getUrlParams(String urlParamsBase64Encoded) {
        try {
            String urlParamsDecoded = new String(Base64.getDecoder().decode(urlParamsBase64Encoded));
            return JsonSupport.fromJson(urlParamsDecoded, Map.class);
        }catch (Exception ex) {
            throw new IllegalArgumentException("Error while parsing Url params." + urlParamsBase64Encoded, ex);
        }
    }

    public String getDefaultMappedUrl() {
        UrlBuilder urlBuilder = UrlBuilder.builder()
                .urlDetail(getDefaultUrlDetail())
                .urlParams(DEFAULT_PARAM_MAP)
                .build();
        return urlBuilder.buildUrl();
    }

    private UrlDetail getDefaultUrlDetail() {
        return getUrlDetailList().stream()
                .filter(ud -> DEFAULT_COMPONENT.equalsIgnoreCase(ud.getComponent()) &&
                DEFAULT_APP_NAME.equalsIgnoreCase(ud.getAppName()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Default Url Mapping (dashboard)"));
    }

    private UrlDetail getUrlDetail(String appName, String function) {
        Predicate<UrlDetail> appNamePredicate = urlDetail -> appName.equalsIgnoreCase(urlDetail.getAppName());
        Predicate<UrlDetail> funcPredicate = urlDetail -> Strings.nullToEmpty(function).equalsIgnoreCase(Strings.nullToEmpty(urlDetail.getFunction()));
        return getUrlDetailList().stream()
                .filter(Objects::nonNull)
                .filter(appNamePredicate)
                .filter(funcPredicate)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("No Url details found for appName %s and func %s", appName, function)));
    }

    private List<UrlDetail> getUrlDetailList() {
        Optional<List<UrlDetail>> urlDetailList = urlMappingCache.getValue(URL_MAPPING_CACHE_KEY);
        if(!urlDetailList.isPresent() || urlDetailList.get().isEmpty()) {
            throw new IllegalStateException("Url Mapping cannot be null or empty");
        }
        return urlDetailList.get();
    }

    private static Map<String, String> getDefaultParamMap() {
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put(KEY_APP_NAME, DEFAULT_APP_NAME);
        return hashMap;
    }

    private String getAppName(Map<String, String> urlParamMap) {
        String appNameFromQuery = getNamedValue(urlParamMap, KEY_APP_NAME);
        if(Strings.isNullOrEmpty(appNameFromQuery)) {
            throw new IllegalArgumentException("Query Parameter '"+ KEY_APP_NAME + "' is required.");
        }
        return appNameFromQuery;
    }

    private String getFunction(Map<String, String> urlParamMap) {
        return getNamedValue(urlParamMap, KEY_FUNCTION);
    }

    private String getNamedValue(Map<String, String> urlParamMap, String keyName) {
        return urlParamMap != null ? urlParamMap.getOrDefault(keyName, null): null;
    }
}

