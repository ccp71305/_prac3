package com.inttra.mercury.dynamo.respository;

public interface DynamoID<K> {

    K getHashKey();

    K getRangeKey();

}
