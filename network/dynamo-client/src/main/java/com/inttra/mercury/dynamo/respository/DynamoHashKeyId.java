package com.inttra.mercury.dynamo.respository;

public interface DynamoHashKeyId<K> extends DynamoDBId {

    K getHashKey();

    void setHashKey(K hashKey);

}
