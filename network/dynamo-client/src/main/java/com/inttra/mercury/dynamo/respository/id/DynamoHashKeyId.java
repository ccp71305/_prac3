package com.inttra.mercury.dynamo.respository.id;

public interface DynamoHashKeyId<K> extends DynamoDBId {

    K getHashKey();

    void setHashKey(K hashKey);

}
