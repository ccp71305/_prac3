package com.inttra.mercury.booking;

import com.inttra.mercury.utils.localdynamodb.LocalDynamoDBServer;
import com.inttra.mercury.utils.localelasticsearch.LocalElasticSearchServer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.net.ServerSocket;

/**
 * Run in-memory DynamoDB and Elasticsearch servers to support unit tests.
 */
@Slf4j
public class ServerSupport {

	@Getter
	private int elasticsearchHttpPort;

	private int elasticsearchTransportPort;

	@Getter
	private int dynamoServerPort;

	private LocalDynamoDBServer dynamoServer;

	private LocalElasticSearchServer elasticsearchServer;

	public ServerSupport() {
		elasticsearchServer = LocalElasticSearchServer.builder()
				.clusterName("AbstractIntegrationTest")
				.version("6.8.20")
				.httpPort(getAvailablePort())
				.transportTcpPort(getAvailablePort())
				.build();

		elasticsearchHttpPort = elasticsearchServer.getHttpPort();
		elasticsearchTransportPort = elasticsearchServer.getTransportTcpPort();

		dynamoServer =  new LocalDynamoDBServer(getAvailablePort());
		dynamoServerPort = dynamoServer.getPort();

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
		System.out.println("Elastic server starting with port: " + String.valueOf(elasticsearchHttpPort));
		elasticsearchServer.start();

	}

	void startDynamoServer() throws Exception {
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