package com.inttra.mercury.oceanschedules.client.timezone.auth.model;

import com.fasterxml.jackson.annotation.*;
import lombok.Data;
import java.time.Instant;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Token {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expires_in")
    private int expiresIn;

    @JsonProperty("refresh_expires_in")
    private String refreshExpiresIn;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("not-before-policy")
    private int notBeforePolicy;

    @JsonProperty("session_state")
    private String sessionState;

    private String scope;
    private Instant expirationDateTime;

    public boolean isInvalid() {
        return Instant.now().isAfter(getExpirationDateTime());
    }

}

