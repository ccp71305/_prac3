package com.inttra.mercury.oceanschedules.client.external.msc.auth.model;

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


    public boolean isValid() {
        return Instant.ofEpochSecond(getExpires_in()).isAfter(Instant.now());
    }

}
