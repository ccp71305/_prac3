package com.inttra.mercury.dynamo.respository.id;

public interface WithDynamoHashKey<K> extends DynamoDBId {

    K getHashKey();

    void setHashKey(K hashKey);

}
