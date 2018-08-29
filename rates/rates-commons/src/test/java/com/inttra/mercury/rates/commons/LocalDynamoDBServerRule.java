package com.inttra.mercury.rates.commons;

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;
import com.google.inject.Injector;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.BootstrapModule;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator;
import org.junit.rules.ExternalResource;

public class LocalDynamoDBServerRule extends ExternalResource {
    private DynamoDBProxyServer server;
    private String port;
    private String serviceEndpoint;
    private String signingRegion;
    private Injector injector;

    public LocalDynamoDBServerRule() {
        this.port = String.valueOf(SocketUtils.findFreePort());
        this.serviceEndpoint = "http://127.0.0.1:" + port;
        this.signingRegion = "us-east-x";
        // This one should be copied during test-compile time. If project's basedir does not contains a folder
        // named 'native-libs' please try '$ mvn clean install' from command line first
        System.setProperty("sqlite4java.library.path", "native-libs");
    }

    @Override
    protected void before() {
        try {
            final String[] localArgs = {"-inMemory", "-sharedDb", "-port", port};
            server = ServerRunner.createServerFromCommandLineArgs(localArgs);
            server.start();

            DynamoDbOptions dynamoDbOptions = DynamoDbOptions.builder()
                    .tablesPrefix("test_")
                    .serviceEndpoint(serviceEndpoint)
                    .signingRegion(signingRegion)
                    .build();

            injector = new DynamoResourceCreator().createResources(
                    new BootstrapModule(dynamoDbOptions, null),
                    new DynamoDbModule());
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

    public Injector getInjector() {
        return injector;
    }
}
