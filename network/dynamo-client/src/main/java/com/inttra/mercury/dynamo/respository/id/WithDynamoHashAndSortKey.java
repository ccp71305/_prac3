package com.inttra.mercury.dynamo.respository.id;

public interface WithDynamoHashAndSortKey<HK, SK> extends DynamoDBId {

    HK getHashKey();

    void setHashKey(HK hashKey);

    SK getSortKey();

    void setSortKey(SK sortKey);
}
