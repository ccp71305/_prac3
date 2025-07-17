package com.inttra.mercury.oceanschedules.collector.client.external.msc.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.Instant;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MscToken {
    private String token_type;
    private int expires_in;
    private int ext_expires_in;
    private String access_token;
    private Instant expirationDateTime;

    public void setExpires_in(int expires_in) {
        this.expirationDateTime = Instant.now().plusSeconds(expires_in);
    }

    public boolean isInValid() {
        return Instant.now().isAfter(getExpirationDateTime());
    }

}
