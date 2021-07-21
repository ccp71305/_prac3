package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.google.common.base.Strings;
import com.nimbusds.jose.JWSAlgorithm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode
@Builder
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
}
