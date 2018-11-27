package com.inttra.mercury.cam.core.rules;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;
import com.inttra.mercury.cam.core.SocketUtils;
import org.junit.rules.ExternalResource;

import java.util.function.Consumer;

public class LocalDynamoDBServerRule extends ExternalResource {
    private final Consumer<AmazonDynamoDB> onDynamoDbReady;
    private DynamoDBProxyServer server;
    private String port;
    private String serviceEndpoint;
    private String signingRegion;

    public LocalDynamoDBServerRule(Consumer<AmazonDynamoDB> onDynamoDbReady) {
        this.onDynamoDbReady = onDynamoDbReady;
        port = String.valueOf(SocketUtils.findFreePort());
        serviceEndpoint = "http://127.0.0.1:" + port;
        signingRegion = "us-east-1";
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "target/native-libs");
    }

    @Override
    protected void before() {
        try {
            final String[] localArgs = {"-inMemory", "-sharedDb", "-port", port};
            server = ServerRunner.createServerFromCommandLineArgs(localArgs);
            server.start();

            AmazonDynamoDB amazonDynamoDB = AmazonDynamoDBClientBuilder.standard()
                    .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(serviceEndpoint, signingRegion))
                    .withCredentials(new DefaultAWSCredentialsProviderChain())
                    .build();
            onDynamoDbReady.accept(amazonDynamoDB);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void after() {
        if (server != null) {
            try {
                server.stop();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public String getPort() {
        return port;
    }

    public String getServiceEndpoint() {
        return serviceEndpoint;
    }

    public String getSigningRegion() {
        return signingRegion;
    }
}
