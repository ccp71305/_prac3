package com.inttra.mercury.config;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

public class SecurityResources {

    public static final String PTUI_AUTH_URI_PROPERTY_NAME = "ptuiAuthenticationUri";

    @Getter
    @Setter
    private Map<String, String> resourceUri;

    public String getResourceURI(String propertyName) {
        return resourceUri.get(propertyName);
    }
}
