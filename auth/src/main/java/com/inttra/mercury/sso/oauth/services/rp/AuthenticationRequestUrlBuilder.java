package com.inttra.mercury.sso.oauth.services.rp;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.nimbusds.openid.connect.sdk.AuthenticationRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.utils.URIBuilder;

import java.net.URISyntaxException;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class AuthenticationRequestUrlBuilder {

    @Inject
    public AuthenticationRequestUrlBuilder() {

    }

    public String buildAuthRequestUri(String authorizationEndpointUri, AuthenticationRequest authenticationRequest) throws URISyntaxException {
        if(Strings.isNullOrEmpty(authorizationEndpointUri)) {
           throw new IllegalArgumentException("Authorization Endpoint cannot be null");
        }
        // validate authentication request for mandatory values.
        validateAuthenticationRequest(authenticationRequest);

        URIBuilder uriBuilder = new URIBuilder(authorizationEndpointUri);
        Map<String, String> requestParams = buildPlainAuthenticationUriParams(authenticationRequest);
        requestParams.entrySet().forEach(entry -> {
            uriBuilder.addParameter(entry.getKey(), entry.getValue());
        });
        return uriBuilder.build().toString();
    }

    private void validateAuthenticationRequest(AuthenticationRequest authenticationRequest) {

    }

    private Map<String, String> buildPlainAuthenticationUriParams(AuthenticationRequest authenticationRequest) {
        return authenticationRequest.toParameters().entrySet().stream()
                .filter(Objects::nonNull)
                .filter(entry -> entry.getValue() != null && !entry.getValue().isEmpty())
                .collect(Collectors.toMap(entry -> entry.getKey(), entry -> entry.getValue().get(0)));
    }
}
