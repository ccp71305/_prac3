package com.inttra.mercury.rates.api.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.rates.api.domain.model.CanonicalRate;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesBootstrapModule;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<RatesApplicationConfig> {

    public DynamoTableCommand() {
        super("dynamo-create", "Create DynamoDb resources.");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }


    @Override
    protected void run(Bootstrap<RatesApplicationConfig> bootstrap,
                       Namespace namespace, RatesApplicationConfig config) {
        createResources(new RatesBootstrapModule(config, null), new DynamoDbModule());
    }

    public static Injector createResources(Module... modules) {
        Injector injector = Guice.createInjector(modules);
        DynamoDBMapper dynamoDBMapper = injector.getInstance(DynamoDBMapper.class);
        AmazonDynamoDB dynamoDB = injector.getInstance(AmazonDynamoDB.class);

        ProvisionedThroughput throughput = new ProvisionedThroughput(5L, 5L);

        List<CreateTableRequest> creationRequests = new ArrayList<>();
        creationRequests.add(createTableRequest(dynamoDBMapper, throughput, CanonicalRate.class, true));

        Map<String, Boolean> tableNameToCreated = creationRequests.parallelStream()
                .map(createTableRequest -> {
                    boolean created = TableUtils.createTableIfNotExists(dynamoDB, createTableRequest);
                    String tableName = createTableRequest.getTableName();

                    if (created) {
                        if (waitTableReady(dynamoDB, tableName)) {
                            log.info(tableName + " created.");
                        }
                    }
                    return new ImmutablePair<>(tableName, created);
                })
                .collect(toMap(ImmutablePair::getLeft, ImmutablePair::getRight));

        log.info("Create table results: " + tableNameToCreated);

        return injector;
    }


    private static boolean waitTableReady(AmazonDynamoDB client, String tableName) {
        try {
            TableUtils.waitUntilExists(client, tableName);
            TableUtils.waitUntilActive(client, tableName);
        } catch (InterruptedException e) {
            log.error(tableName + " - Unable to wait for table creation", e);
            return false;
        }
        return true;
    }

    private static CreateTableRequest createTableRequest(DynamoDBMapper dynamoDBMapper, ProvisionedThroughput throughput, Class model, boolean streamed) {
        CreateTableRequest createTableRequest = dynamoDBMapper.generateCreateTableRequest(model);
        createTableRequest.setProvisionedThroughput(throughput);

        if (createTableRequest.getGlobalSecondaryIndexes() != null) {
            for (final GlobalSecondaryIndex gsi : createTableRequest.getGlobalSecondaryIndexes()) {
                gsi.setProvisionedThroughput(throughput);
            }
        }

        return createTableRequest;
    }
}
