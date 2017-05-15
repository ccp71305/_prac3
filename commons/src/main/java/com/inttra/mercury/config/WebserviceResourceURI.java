package com.inttra.mercury.config;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

public class WebserviceResourceURI {

    public static final String PTUI_AUTH_URI_PROPERTY_NAME = "ptuiAuthenticationUri";

    @Getter
    @Setter
    private Map<String, String> resourcesUriMap;

    public String getResourceURI(String propertyName) {
        return resourcesUriMap.get(propertyName);
    }
}
