package com.inttra.mercury.sso.oauth.model;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ClientAuthenticationMethodType {
    SECRET_POST("client_secret_post"),
    SECRET_BASIC("client_secret_basic");

    private final String value;

    // map to aid reverse lookup
    private static final Map<String, ClientAuthenticationMethodType> lookup =
            Arrays.stream(ClientAuthenticationMethodType.values())
            .collect(Collectors.toMap(clientAuthenticationMethodType -> clientAuthenticationMethodType.getValue(),
                    Function.identity()));

    ClientAuthenticationMethodType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ClientAuthenticationMethodType getByValue(String value) {
        return lookup.get(value);
    }
}
