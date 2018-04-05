package com.inttra.mercury.emailservice.model;

import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;

public class BlacklistedEmail implements DynamoHashKey<String> {
    @Override
    public String getHashKey() {
        return null;
    }

    @Override
    public void setHashKey(String hashKey) {

    }
}
