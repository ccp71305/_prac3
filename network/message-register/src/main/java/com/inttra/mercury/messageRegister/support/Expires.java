package com.inttra.mercury.messageRegister.support;

import java.util.Date;

/**
 * Exposes a property that can be used by DynamoDB to enforce a TTL policy.
 */
public interface Expires {

    public static final String EXPIRES_ON_ATTRIBUTE_NAME = "expirationTime";

    public Date getExpirationTime();

}
