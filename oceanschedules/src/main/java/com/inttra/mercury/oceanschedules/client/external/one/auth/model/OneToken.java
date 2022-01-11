package com.inttra.mercury.oceanschedules.client.external.one.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.Instant;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OneToken {
    private String refresh_token_expires_in;
    private String api_product_list;
    private String[] api_product_list_json;
    private String organization_name;
    private String token_type;
    private String issued_at;
    private String client_id;
    private String access_token;
    private String application_name;
    private String scope;
    private String expires_in;
    private String refresh_count;
    private String status;

    private Instant expirationDateTime;

    public void setExpires_in(String expires_in) {
        this.expirationDateTime = Instant.now().plusSeconds(Long.parseLong(expires_in));
    }

    public boolean isInValid() {
        return Instant.now().isAfter(getExpirationDateTime());
    }
}
