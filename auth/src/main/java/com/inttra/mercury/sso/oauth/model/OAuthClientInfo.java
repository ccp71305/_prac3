package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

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
}
