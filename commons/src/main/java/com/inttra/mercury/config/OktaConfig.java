package com.inttra.mercury.config;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OktaConfig {
    private String oktaUrl;
    private String oktaAccessToken;

    private ParameterStore parameterStore = null;

    public OktaConfig(boolean isOktaEnabled, String oktaUrl, String oktaAccessToken) {
        initializeParameterStore();
        this.oktaUrl = oktaUrl;
        this.oktaAccessToken = oktaAccessToken;
    }

    public OktaConfig() {
        initializeParameterStore();
    }

    private void initializeParameterStore() {
        try {
            parameterStore = new ParameterStore();
        } catch (Exception e) {
            log.error("Parameter Store Load Failed: ", e);
        }
    }

    public String getOktaUrl() {
        return this.oktaUrl;
    }

    public String getOktaAccessToken() {
        return this.oktaAccessToken;
    }

    public void setOktaUrl(String oktaUrl) {
        oktaUrl = parameterStore.fetch(oktaUrl);
        this.oktaUrl = oktaUrl;
    }

    public void setOktaAccessToken(String oktaAccessToken) {
        oktaAccessToken = parameterStore.fetch(oktaAccessToken);
        this.oktaAccessToken = oktaAccessToken;
    }

}
