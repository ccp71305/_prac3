package com.inttra.mercury.dynamo.respository;

public interface DynamoCompositeId<K> extends DynamoDBId {

    K getHashKey();

    void setHashKey(K hashKey);

    K getSortKey();

    void setSortKey(K sortKey);
}
