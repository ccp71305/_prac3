package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class Token {

    public static final String INACTIVITY_TIMEOUT = "InactivityTimeout";
    public static final String FIXED_TIMEOUT = "FixedTimeout";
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

    @JsonProperty("scope")
    private String scope;

    @JsonProperty("token_expiry_type")
    private String tokenExpiryType;

    @JsonProperty("token_ttl")
    private int tokenTtl;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date tokenGeneratedUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date tokenLastAccessUtc;

    public Token() {}

    private static ZonedDateTime addSeconds(Date date, Integer seconds) {
        return ZonedDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC)
            .plus(seconds, ChronoUnit.SECONDS);
    }

    public boolean isValid() {
        Date tokenDate = null;
        if (INACTIVITY_TIMEOUT.equals(tokenExpiryType)) {
            tokenDate = tokenLastAccessUtc;
        } else if (FIXED_TIMEOUT.equals(tokenExpiryType)) {
            tokenDate = tokenGeneratedUtc;
        }
        return Optional.ofNullable(tokenDate)
            .map(this::isValid)
            .orElse(false);
    }

    private boolean isValid(final Date tokenDate) {
        return ZonedDateTime.now(ZoneOffset.UTC)
            .isBefore(addSeconds(tokenDate, tokenTtl));
    }


    public int getUserId() {
        return userId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public Date getTokenGeneratedUtc() {
        return tokenGeneratedUtc;
    }

    public String getClientId() {
        return clientId;
    }

    public int getTokenTtl() {
        return tokenTtl;
    }

    public String getGrantType() {
        return grantType;
    }

    public String getScope() {
        return scope;
    }

    public String getTokenExpiryType() {
        return tokenExpiryType;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Date getTokenLastAccessUtc() {
        return tokenLastAccessUtc;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public void setGrantType(String grantType) {
        this.grantType = grantType;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public void setTokenExpiryType(String tokenExpiryType) {
        this.tokenExpiryType = tokenExpiryType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setTokenGeneratedUtc(Date tokenGeneratedUtc) {
        this.tokenGeneratedUtc = tokenGeneratedUtc;
    }

    public void setTokenTtl(int tokenTtl) {
        this.tokenTtl = tokenTtl;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setTokenLastAccessUtc(Date tokenLastAccessUtc) {
        this.tokenLastAccessUtc = tokenLastAccessUtc;
    }
}

