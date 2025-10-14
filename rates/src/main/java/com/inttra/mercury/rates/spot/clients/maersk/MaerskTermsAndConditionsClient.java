package com.inttra.mercury.rates.spot.clients.maersk;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MaerskTermsAndConditionsClient {
    private static final String SERVICE_NAME = "maersk-terms-and-conditions";
    private final ExternalServiceDefinition termsDefinition;
    private final Map<String, String> languageTermsAndConditions;
        private static final String CHINESE_SUFFIX = "-chinese";
    @Inject
    public MaerskTermsAndConditionsClient(@Named(SERVICE_NAME) final ExternalServiceDefinition termsDefinition) {
        this.termsDefinition = termsDefinition;

        this.languageTermsAndConditions = new HashMap<>();
        String uri = Objects.toString(termsDefinition.getUri()).trim();
        languageTermsAndConditions.put("en", uri);
        languageTermsAndConditions.put("es", uri + "-spanish");
        languageTermsAndConditions.put("pt", uri + "-portuguese");
        languageTermsAndConditions.put("zh-cn", uri + CHINESE_SUFFIX);
        languageTermsAndConditions.put("zh-hk", uri + CHINESE_SUFFIX);
        languageTermsAndConditions.put("zh-tw", uri + CHINESE_SUFFIX);
        languageTermsAndConditions.put("zh_cn", uri + CHINESE_SUFFIX);
        languageTermsAndConditions.put("zh_hk", uri + CHINESE_SUFFIX);
        languageTermsAndConditions.put("zh_tw", uri + CHINESE_SUFFIX);
    }

    public String getUrl() {
        return termsDefinition.getUri();
    }

    public String getLanguageSpecificUrl(String language) {
        return languageTermsAndConditions.getOrDefault(Objects.toString(language).toLowerCase(), termsDefinition.getUri());
    }
}
