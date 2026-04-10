package com.inttra.mercury.booking;

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;
import com.inttra.mercury.cloudsdk.database.util.DynamoDbAdminUtil;
import com.inttra.mercury.cloudsdk.database.util.EntityTableMetadata;
import com.inttra.mercury.utils.localelasticsearch.LocalElasticSearchServer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

import java.net.ServerSocket;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Run in-memory DynamoDB and Elasticsearch servers to support integration tests.
 * <p>
 * DynamoDB tables are created directly on the local server using
 * {@link EntityTableMetadata} from cloud-sdk-aws — the same annotation-driven
 * metadata used by {@code DynamoDbAdminCommand}. This avoids running the
 * Dropwizard {@code dynamo-create} command (which requires AWS credential
 * resolution) and follows the same direct-client pattern used by the
 * {@code dynamo-integration-test} framework ({@code DynamoDbExtension}).
 */
@Slf4j
public class ServerSupport {

	/** Fake credentials accepted by DynamoDB Local (format-validated in 2.0.0). */
	private static final String LOCAL_ACCESS_KEY = "AKIAIOSFODNN7EXAMPLE";
	private static final String LOCAL_SECRET_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";
	private static final String LOCAL_REGION = "us-west-2";

	@Getter
	private int elasticsearchHttpPort;

	private int elasticsearchTransportPort;

	@Getter
	private int dynamoServerPort;

	private DynamoDBProxyServer dynamoServer;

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
		System.out.println("Elastic server starting with port: " + String.valueOf(elasticsearchHttpPort));
		elasticsearchServer.start();

	}

	void startDynamoServer() throws Exception {
		// Start DynamoDB Local directly (without -disableTelemetry which is
		// unsupported in DynamoDBLocal 2.0.0). The old local-dynamodb library's
		// LocalDynamoDBServer hardcodes that flag, so we bypass it.
		//
		// -sharedDb: Required because table creation uses static fake credentials
		// (AKIAIOSFODNN7EXAMPLE) while the Dropwizard server uses real SSO
		// credentials. DynamoDB Local 2.0.0 isolates tables per access key by
		// default; -sharedDb makes all credentials share the same database.
		String[] args = {"-inMemory", "-sharedDb", "-port", String.valueOf(dynamoServerPort)};
		dynamoServer = ServerRunner.createServerFromCommandLineArgs(args);
		dynamoServer.start();
		log.info("DynamoDB Local started on port {} (sharedDb mode)", dynamoServerPort);
	}

	/**
	 * Creates DynamoDB tables on the local server using entity class metadata.
	 * <p>
	 * Uses the same {@link EntityTableMetadata#fromEntityClass} extraction that
	 * {@code DynamoDbAdminCommand} uses, but creates tables via a direct
	 * {@link DynamoDbClient} with {@link StaticCredentialsProvider} — identical
	 * to the approach in the {@code dynamo-integration-test} framework.
	 * <p>
	 * This avoids the Dropwizard command lifecycle and its AWS credential
	 * resolution chain, which would fail without valid SSO/production credentials.
	 *
	 * @param tablePrefix   the table name prefix (e.g. {@code "inttra_test_"})
	 * @param entityClasses the entity classes annotated with DynamoDB metadata
	 */
	void createDynamoTables(String tablePrefix, List<Class<?>> entityClasses) {
		DynamoDbClient client = DynamoDbClient.builder()
				.endpointOverride(URI.create("http://localhost:" + dynamoServerPort))
				.region(Region.of(LOCAL_REGION))
				.credentialsProvider(StaticCredentialsProvider.create(
						AwsBasicCredentials.create(LOCAL_ACCESS_KEY, LOCAL_SECRET_KEY)))
				.build();

		try {
			for (Class<?> entityClass : entityClasses) {
				EntityTableMetadata metadata = EntityTableMetadata.fromEntityClass(entityClass);
				String tableName = tablePrefix + metadata.getTableName();
				createTableFromMetadata(client, tableName, metadata);
			}
			log.info("All DynamoDB tables created on local server (prefix='{}')", tablePrefix);
		} finally {
			client.close();
		}
	}

	private void createTableFromMetadata(DynamoDbClient client, String tableName, EntityTableMetadata metadata) {
		// Check if table already exists
		try {
			client.describeTable(b -> b.tableName(tableName));
			log.info("Table already exists: {}", tableName);
			return;
		} catch (ResourceNotFoundException e) {
			// Table doesn't exist — create it
		}

		CreateTableRequest.Builder requestBuilder = CreateTableRequest.builder()
				.tableName(tableName)
				.keySchema(metadata.getKeySchema())
				.attributeDefinitions(metadata.getAttributeDefinitions());

		if (metadata.isOnDemandMode()) {
			requestBuilder.billingMode(BillingMode.PAY_PER_REQUEST);
		} else {
			requestBuilder.billingMode(BillingMode.PROVISIONED)
					.provisionedThroughput(metadata.getProvisionedThroughput() != null
							? metadata.getProvisionedThroughput()
							: ProvisionedThroughput.builder()
									.readCapacityUnits(5L)
									.writeCapacityUnits(5L)
									.build());
		}

		// Add GSIs if present
		if (!metadata.getGlobalSecondaryIndexes().isEmpty()) {
			List<GlobalSecondaryIndex> gsiList = metadata.getGlobalSecondaryIndexes().stream()
					.map(gsi -> buildGsi(gsi, metadata.isOnDemandMode()))
					.collect(Collectors.toList());
			requestBuilder.globalSecondaryIndexes(gsiList);
		}

		client.createTable(requestBuilder.build());
		DynamoDbAdminUtil.waitForTableActive(client, tableName);

		// Enable TTL if configured
		metadata.getTtlAttributeName().ifPresent(ttlAttr ->
				DynamoDbAdminUtil.enableTimeToLive(client, tableName, ttlAttr));

		// Enable Streams if configured
		metadata.getStreamViewType().ifPresent(viewType ->
				DynamoDbAdminUtil.enableStreams(client, tableName, viewType));

		log.info("Created DynamoDB table: {}", tableName);
	}

	private GlobalSecondaryIndex buildGsi(EntityTableMetadata.GsiMetadata gsi, boolean onDemandMode) {
		List<KeySchemaElement> keySchema = new ArrayList<>();
		keySchema.add(KeySchemaElement.builder()
				.attributeName(gsi.getPartitionKey())
				.keyType(KeyType.HASH)
				.build());
		if (gsi.getSortKey() != null) {
			keySchema.add(KeySchemaElement.builder()
					.attributeName(gsi.getSortKey())
					.keyType(KeyType.RANGE)
					.build());
		}

		ProjectionType projectionType;
		String proj = gsi.getProjectionType();
		if (proj == null) {
			projectionType = ProjectionType.KEYS_ONLY;
		} else {
			switch (proj.toUpperCase()) {
				case "INCLUDE": projectionType = ProjectionType.INCLUDE; break;
				case "ALL":     projectionType = ProjectionType.ALL;     break;
				default:        projectionType = ProjectionType.KEYS_ONLY; break;
			}
		}

		Projection.Builder projBuilder = Projection.builder().projectionType(projectionType);
		if (projectionType == ProjectionType.INCLUDE && !gsi.getNonKeyAttributes().isEmpty()) {
			projBuilder.nonKeyAttributes(gsi.getNonKeyAttributes());
		}

		GlobalSecondaryIndex.Builder gsiBuilder = GlobalSecondaryIndex.builder()
				.indexName(gsi.getIndexName())
				.keySchema(keySchema)
				.projection(projBuilder.build());

		if (!onDemandMode) {
			long read = gsi.getReadCapacity() > 0 ? gsi.getReadCapacity() : 5L;
			long write = gsi.getWriteCapacity() > 0 ? gsi.getWriteCapacity() : 5L;
			gsiBuilder.provisionedThroughput(ProvisionedThroughput.builder()
					.readCapacityUnits(read)
					.writeCapacityUnits(write)
					.build());
		}

		return gsiBuilder.build();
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