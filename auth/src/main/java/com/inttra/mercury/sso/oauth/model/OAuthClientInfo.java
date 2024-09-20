package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.nimbusds.jose.JWSAlgorithm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode
@Builder
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class OAuthClientInfo {

    @DynamoDBAttribute
    @NotBlank
    private String clientId;

    @DynamoDBAttribute
    @NotBlank
    private String clientSecret;

    @DynamoDBAttribute
    @NotBlank
    private String redirectUri;

    @DynamoDBAttribute
    @NotBlank
    private String scope;

    @DynamoDBTypeConvertedEnum
    @NotNull
    private ClientAuthenticationMethodType authenticationMethodType;

    @NotNull
    @DynamoDBAttribute
    private String idTokenSigningAlgorithmSupported;

    @DynamoDBAttribute
    private String userIdentifierKeyName;


    @DynamoDBIgnore
    @JsonIgnore
    public JWSAlgorithm getIdTokenSigningAlgorithm() {
        return !Strings.isNullOrEmpty(idTokenSigningAlgorithmSupported) ?
                JWSAlgorithm.parse(idTokenSigningAlgorithmSupported) : null;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public List<String> getScopes() {
        if(!Strings.isNullOrEmpty(this.scope)) {
            return Arrays.stream(scope.split(",")).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
