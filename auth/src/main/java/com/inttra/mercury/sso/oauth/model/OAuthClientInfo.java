package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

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
}
