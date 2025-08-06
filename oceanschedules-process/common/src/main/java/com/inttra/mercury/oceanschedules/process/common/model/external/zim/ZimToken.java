package com.inttra.mercury.oceanschedules.process.common.model.external.zim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZimToken {
    @JsonProperty("token_type")
    private String tokenType;
    @JsonProperty("expires_in")
    private int expiresIn;
    @JsonProperty("ext_expires_in")
    private int extExpiresIn;
    @JsonProperty("access_token")
    private String accessToken;

    private Instant expirationDateTime;

    public boolean isInValid () {
        return Instant.now().isAfter(getExpirationDateTime());
    }
}
