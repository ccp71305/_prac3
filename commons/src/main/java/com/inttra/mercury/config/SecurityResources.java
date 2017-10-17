package com.inttra.mercury.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SecurityResources {

    /**
     * By default mock set to true if property missing
     */
    private boolean securityContextMocked = true;

    private String ptuiAuthenticationUri;

    private String oauthTokenValidationUri;

    private String userInfoUri;

    private String userPrincipalUri;

    private OktaConfig oktaConfig;

    public SecurityResources() {
    }

    public SecurityResources(boolean securityContextMocked, String ptuiAuthenticationUri, String oauthTokenValidationUri,
                             String userInfoUri, String userPrincipalUri, OktaConfig oktaConfig) {
        this.securityContextMocked = securityContextMocked;
        this.ptuiAuthenticationUri = ptuiAuthenticationUri;
        this.oauthTokenValidationUri = oauthTokenValidationUri;
        this.userInfoUri = userInfoUri;
        this.userPrincipalUri = userPrincipalUri;
        this.oktaConfig = oktaConfig;
    }

    @JsonProperty
    public boolean isSecurityContextMocked() {
        return securityContextMocked;
    }

    @JsonProperty
    public void setSecurityContextMocked(boolean securityContextMocked) {
        this.securityContextMocked = securityContextMocked;
    }

    @JsonProperty
    public String getPtuiAuthenticationUri() {
         return ptuiAuthenticationUri;
    }

    @JsonProperty
    public void setPtuiAuthenticationUri(String ptuiAuthenticationUri) {
        this.ptuiAuthenticationUri = ptuiAuthenticationUri;
    }

    @JsonProperty
    public String getOauthTokenValidationUri() {
        return oauthTokenValidationUri;
    }

    @JsonProperty
    public void setOauthTokenValidationUri(String oauthTokenValidationUri) {
        this.oauthTokenValidationUri = oauthTokenValidationUri;
    }

    @JsonProperty
    public String getUserInfoUri() {
        return userInfoUri;
    }

    @JsonProperty
    public void setUserInfoUri(String getUserInfoUri) {
        this.userInfoUri = getUserInfoUri;
    }

    @JsonProperty
    public OktaConfig getOktaConfig() {
        return oktaConfig;
    }

    @JsonProperty
    public void setOktaConfig(OktaConfig oktaConfig) {
        this.oktaConfig = oktaConfig;
    }

    @JsonProperty
    public String getUserPrincipalUri() {
        return userPrincipalUri;
    }

    @JsonProperty
    public void setUserPrincipalUri(String userPrincipalUri) {
        this.userPrincipalUri = userPrincipalUri;
    }
}
