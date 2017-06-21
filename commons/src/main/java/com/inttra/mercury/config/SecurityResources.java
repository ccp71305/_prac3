package com.inttra.mercury.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SecurityResources {

    /**
     * By default mock set to true if property missing
     */
    private boolean securityContextMocked = true;

    private String ptuiAuthenticationUri;

    private String oauthTokenValidationUri;

    public SecurityResources() {
    }

    public SecurityResources(boolean securityContextMocked, String ptuiAuthenticationUri) {
        this.securityContextMocked = securityContextMocked;
        this.ptuiAuthenticationUri = ptuiAuthenticationUri;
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
}
