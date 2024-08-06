package com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.Instant;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HapagLloydToken {
    private String token;
    private Instant expirationDateTime;

    public boolean isInvalid () {
        return Instant.now().isAfter(getExpirationDateTime());
    }
}
