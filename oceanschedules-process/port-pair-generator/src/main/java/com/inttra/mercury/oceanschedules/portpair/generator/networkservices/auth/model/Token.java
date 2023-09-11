package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.auth.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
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

    private static ZonedDateTime addSeconds(Date date, Integer seconds) {
        return ZonedDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC)
                .plus(seconds, ChronoUnit.SECONDS);
    }

    @JsonIgnore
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

}
