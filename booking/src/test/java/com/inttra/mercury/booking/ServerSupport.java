package com.inttra.mercury.booking;

import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;

import lombok.Getter;
import pl.allegro.tech.embeddedelasticsearch.EmbeddedElastic;
import pl.allegro.tech.embeddedelasticsearch.PopularProperties;

/**
 * Run in-memory DynamoDB and Elasticsearch servers to support unit tests.
 */
public class ServerSupport {

	@Getter
	private int elasticsearchHttpPort;

	private int elasticsearchTransportPort;
	
	@Getter
	private int dynamoServerPort;
	
    private DynamoDBProxyServer dynamoServer;
    
    private EmbeddedElastic elasticsearchServer;

	public ServerSupport() {
		elasticsearchHttpPort = getAvailablePort();
		elasticsearchTransportPort = getAvailablePort();
		dynamoServerPort = getAvailablePort();
	}

    public static int getAvailablePort() {
        try (final ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        }
    	catch (Exception e) {
    		throw new RuntimeException(e);
    	}
    }
    
    void startElasticsearchServer() throws Exception {
    	elasticsearchServer = EmbeddedElastic.builder()
                .withElasticVersion("6.0.1")
                .withSetting(PopularProperties.HTTP_PORT, elasticsearchHttpPort)
                .withSetting(PopularProperties.TRANSPORT_TCP_PORT, elasticsearchTransportPort)
                .withSetting(PopularProperties.CLUSTER_NAME, "AbstractIntegrationTest")
                .withEsJavaOpts("-Xms128m -Xmx512m")
                .withStartTimeout(1, TimeUnit.MINUTES)
                .build()
                .start();
    }
    
    void startDynamoServer() throws Exception {
    	// see https://stackoverflow.com/questions/26901613/easier-dynamodb-local-testing
    	System.setProperty("sqlite4java.library.path", "native-libs");
    	dynamoServer = ServerRunner.createServerFromCommandLineArgs(new String[] { "-inMemory", "-port", String.valueOf(dynamoServerPort) });
    	dynamoServer.start();
    }
    
    public void start() throws Exception {
    		startDynamoServer();
    		startElasticsearchServer();
    }
    
    public void stop() throws Exception {
	    	try {
	    		if (elasticsearchServer != null) {
	    			elasticsearchServer.stop();
	    		}
	    	}
	    	finally {
	    		if (dynamoServer != null) {
	    			dynamoServer.stop();
	    		}
	    	}
    }

}
