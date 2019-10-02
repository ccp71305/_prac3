package com.inttra.mercury.auth.model;

/**
 *  Interface to implement Time to live.
 */
public interface DynamoTTL {
    public static final String TTL_ON_ATTRIBUTE_NAME = "ttl";

    public Long getTtlInEpochSeconds();
}
