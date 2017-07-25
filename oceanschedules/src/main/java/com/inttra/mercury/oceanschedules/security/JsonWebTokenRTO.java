package com.inttra.mercury.oceanschedules.security;

import lombok.Data;

/**
 * rest contract object for holding json web token required attributes
 *
 */
@Data
public class JsonWebTokenRTO {

    private String jti;
    private String issuer;
    private String iat;
    private String expiration;
    private String audience;

    private String access;
    private String principalId;
    private String tokenType;
    private String token;

}
