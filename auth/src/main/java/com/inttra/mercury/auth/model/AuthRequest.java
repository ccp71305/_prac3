package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
public class AuthRequest {

    String username;

    String password;

    String code;

    @JsonProperty("callbackUrl")
    String callbackUrl;

    @JsonProperty("client_id")
    String clientId;

    @JsonProperty("client_secret")
    String clientSecret;

    String scope;

    String state;

    @JsonProperty("grant_type")
    String grantType;


    public AuthRequest() {
    }

    public AuthRequest(String username, String password, String code, String callbackUrl,
                       String clientId, String clientSecret, String scope, String state,
                       String grantType) {
        this.username = username;
        this.password = password;
        this.code = code;
        this.callbackUrl = callbackUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.scope = scope;
        this.state = state;
        this.grantType = grantType;
    }
}
