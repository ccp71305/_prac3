package com.inttra.mercury.authentication;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 *
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
public class Token {

    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("user_id")
    private int userId;

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("grant_type")
    private String grantType;

    @JsonProperty("token_expiry_type")
    private String tokenExpiryType;

    @JsonProperty("token_ttl")
    private int tokenTtl;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date tokenGeneratedUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date tokenLastAccessUtc;

    public Token(String clientId, int userId, String accessToken, String tokenType, String grantType, String tokenExpiryType, int tokenTtl, Date tokenGeneratedUtc, Date tokenLastAccessUtc) {
        this.clientId = clientId;
        this.userId = userId;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.grantType = grantType;
        this.tokenExpiryType = tokenExpiryType;
        this.tokenTtl = tokenTtl;
        this.tokenGeneratedUtc = tokenGeneratedUtc;
        this.tokenLastAccessUtc = tokenLastAccessUtc;
    }

    public Token() {
    }
}
