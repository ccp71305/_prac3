package com.inttra.mercury.dynamo;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;
import com.amazonaws.services.dynamodbv2.model.*;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.net.ServerSocket;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Run in-memory DynamoDB to support unit tests.
 */
@Slf4j
public class ServerSupport {

    @Getter
    private int dynamoServerPort;

    private DynamoDBProxyServer dynamoServer;

    public ServerSupport() {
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


    void startDynamoServer() throws Exception {
        // see https://stackoverflow.com/questions/26901613/easier-dynamodb-local-testing
        System.setProperty("sqlite4java.library.path", "native-libs");
        dynamoServer = ServerRunner.createServerFromCommandLineArgs(new String[] { "-inMemory", "-port", String.valueOf(dynamoServerPort) });
        dynamoServer.start();
    }

    public void start(List<Class> dynamoTables, DynamoDbConfig dynamoDbConfig) throws Exception {
        startDynamoServer();
        AmazonDynamoDB client = DynamoSupport.newClient(dynamoDbConfig);
        DynamoDBMapper mapper = DynamoSupport.newMapper(client, dynamoDbConfig);
        dynamoTables.forEach(dynamoTable -> createTableIfNotExists(client, mapper, dynamoTable, dynamoDbConfig));
    }

    public void stop() throws Exception {
        if (dynamoServer != null) {
            dynamoServer.stop();
        }
    }

    private boolean createTableIfNotExists(AmazonDynamoDB client, DynamoDBMapper mapper, Class<?> clazz, DynamoDbConfig dynamoDbConfig) {
        ProvisionedThroughput provisionedThroughput = new ProvisionedThroughput(10l, 10l);
        CreateTableRequest createTableReq = mapper.generateCreateTableRequest(clazz).withProvisionedThroughput(provisionedThroughput).withSSESpecification(new SSESpecification().withEnabled(dynamoDbConfig.isSseEnabled()));;
        if (createTableReq.getGlobalSecondaryIndexes() != null) {
            createTableReq.getGlobalSecondaryIndexes().forEach(x -> x.setProvisionedThroughput(provisionedThroughput));
        }
        return TableUtils.createTableIfNotExists(client, createTableReq) || createGlobalSecondaryIndexesIfNotExists(client, createTableReq);

    }

    private boolean createGlobalSecondaryIndexesIfNotExists(AmazonDynamoDB client, CreateTableRequest createTableReq) {
        boolean didUpdate = false;
        String tableName = createTableReq.getTableName();
        ProvisionedThroughput provisionedThroughput = new ProvisionedThroughput(10l, 10l);

        Map<String, GlobalSecondaryIndex> configured = Optional.ofNullable(createTableReq.getGlobalSecondaryIndexes())
                .orElse(Collections.emptyList())
                .stream()
                .collect(Collectors.toMap(x -> x.getIndexName(), y -> y));

        for (Map.Entry<String, GlobalSecondaryIndex> me : configured.entrySet()) {
            String indexName = me.getKey();
            GlobalSecondaryIndex gsi = me.getValue();

            CreateGlobalSecondaryIndexAction create = new CreateGlobalSecondaryIndexAction()
                    .withIndexName(indexName)
                    .withKeySchema(gsi.getKeySchema())
                    .withProvisionedThroughput(provisionedThroughput)
                    .withProjection(gsi.getProjection());

            UpdateTableRequest updateTableRequest = new UpdateTableRequest()
                    .withTableName(tableName)
                    .withAttributeDefinitions(createTableReq.getAttributeDefinitions())
                    .withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate().withCreate(create));

            client.updateTable(updateTableRequest);

            log.info(String.format("Created global secondary index %s on table %s", me.getKey(), tableName));
            didUpdate = true;
        }

        return didUpdate;
    }

    public static final AmazonDynamoDB newClient(String regionEndpoint, String signingRegion) {
        AmazonDynamoDB client;
        if (regionEndpoint != null && !"".equals(regionEndpoint.trim())) {
            client = AmazonDynamoDBClientBuilder.standard()
                    .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(
                            regionEndpoint, signingRegion))
                    .build();
            log.info(String.format("Created client with region endpoint %s and signing region %s", regionEndpoint, signingRegion));
        } else {
            client = AmazonDynamoDBClientBuilder.standard().build();
        }
        return client;
    }

}