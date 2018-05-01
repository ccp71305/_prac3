package com.inttra.mercury.oceanschedules.process.common.dynamo;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBStreams;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.local.embedded.DynamoDBEmbedded;
import com.amazonaws.services.dynamodbv2.local.shared.access.AmazonDynamoDBLocal;
import org.junit.rules.ExternalResource;

public class LocalDynamoDBCreationRule extends ExternalResource {

    private AmazonDynamoDBLocal amazonDynamoDBLocal;

    private DynamoDB dynamoDB;

    public LocalDynamoDBCreationRule() {
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "native-libs");
    }

    public void start() {
        try {
            amazonDynamoDBLocal = DynamoDBEmbedded.create();
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }

    public void stop() {
        if (amazonDynamoDBLocal != null) {
            try{
                amazonDynamoDBLocal.shutdown();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        after();
    }

    public AmazonDynamoDB getAmazonDynamoDB() {
        return amazonDynamoDBLocal.amazonDynamoDB();
    }

    public DynamoDB getDynamoDB() {
        if (dynamoDB == null) {
            dynamoDB = new DynamoDB(this.getAmazonDynamoDB());
        }
        return dynamoDB;
    }

    public AmazonDynamoDBStreams getAmazonDynamoDBStreams() {
        return amazonDynamoDBLocal.amazonDynamoDBStreams();
    }
}

