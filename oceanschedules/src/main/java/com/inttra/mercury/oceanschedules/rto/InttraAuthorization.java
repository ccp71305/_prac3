package com.inttra.mercury.oceanschedules.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/**
 * json contract object for inttra authorization
 *
 */
@Data
public class InttraAuthorization implements Serializable {

    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;
}
