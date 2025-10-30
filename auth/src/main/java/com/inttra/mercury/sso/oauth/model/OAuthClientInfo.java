package com.inttra.mercury.sso.oauth.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.nimbusds.jose.JWSAlgorithm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OAuth client configuration information.
 * <p>
 * Uses AWS SDK v2 annotations for DynamoDB mapping.
 * </p>
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode
@Builder
@DynamoDbBean
@JsonIgnoreProperties(ignoreUnknown = true)
public class OAuthClientInfo {

    @NotBlank
    private String clientId;

    @NotBlank
    private String clientSecret;

    @NotBlank
    private String redirectUri;

    @NotBlank
    private String scope;

    @NotNull
    private ClientAuthenticationMethodType authenticationMethodType;

    @NotNull
    private String idTokenSigningAlgorithmSupported;

    private String userIdentifierKeyName;

    @DynamoDbIgnore
    @JsonIgnore
    public JWSAlgorithm getIdTokenSigningAlgorithm() {
        return !Strings.isNullOrEmpty(idTokenSigningAlgorithmSupported) ?
                JWSAlgorithm.parse(idTokenSigningAlgorithmSupported) : null;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getScopes() {
        if(!Strings.isNullOrEmpty(this.scope)) {
            return Arrays.stream(scope.split(",")).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
