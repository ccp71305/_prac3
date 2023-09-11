package com.inttra.mercury.user.model;

import lombok.Getter;

public enum CookieConsentAttributeType {
    Cookie_Consent(Boolean.class),
    Functional_Cookie_Consent(Boolean.class),
    Performance_Cookie_Consent(Boolean.class);

    @Getter
    private Class<?> valueType;

    private CookieConsentAttributeType(Class<?> valueType) {
        this.valueType = valueType;
    }

}
