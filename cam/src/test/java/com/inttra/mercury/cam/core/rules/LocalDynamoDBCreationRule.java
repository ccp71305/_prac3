package com.inttra.mercury.cam.core.rules;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBStreams;
import com.amazonaws.services.dynamodbv2.local.embedded.DynamoDBEmbedded;
import com.amazonaws.services.dynamodbv2.local.shared.access.AmazonDynamoDBLocal;
import org.junit.rules.ExternalResource;

public class LocalDynamoDBCreationRule extends ExternalResource {
    
    private AmazonDynamoDBLocal amazonDynamoDBLocal;

    public LocalDynamoDBCreationRule() {
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "native-libs");
    }

    public void start() {
        try {
            before();
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }

    public void stop() {
        after();
    }

    @Override
    protected void before() throws Throwable {
        try {
            amazonDynamoDBLocal = DynamoDBEmbedded.create();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void after() {
        if (amazonDynamoDBLocal != null) {
            try{
                amazonDynamoDBLocal.shutdown();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public AmazonDynamoDB getAmazonDynamoDB() {
        return amazonDynamoDBLocal.amazonDynamoDB();
    }

    public AmazonDynamoDBStreams getAmazonDynamoDBStreams() {
        return amazonDynamoDBLocal.amazonDynamoDBStreams();
    }
}
