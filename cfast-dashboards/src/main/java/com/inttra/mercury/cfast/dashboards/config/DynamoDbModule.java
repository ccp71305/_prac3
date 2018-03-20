package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.ConversionSchemas;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperTableModel;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverterFactory;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.health.TableHealthCheck;
import com.inttra.mercury.cfast.ddbmodel.Allocation;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import io.dropwizard.setup.Environment;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDbModule extends AbstractModule {
    private final CfastDashboardsConfig config;
    private final Environment environment;

    public DynamoDbModule(CfastDashboardsConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        DefaultAWSCredentialsProviderChain credentialsProvider = new DefaultAWSCredentialsProviderChain();
        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(credentialsProvider)
                .build();

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTypeConverterFactory(DynamoDBTypeConverterFactory.standard())
                .withTableNameOverride(withTableNamePrefix(prefix))
                .withConversionSchema(ConversionSchemas.V2_COMPATIBLE)
                .build();

        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        // Reuse mapper for ORM as documented in aws
        bind(DynamoDBMapper.class)
                .toInstance(new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig, credentialsProvider));
        bind(AmazonDynamoDB.class).toInstance(dynamoDbClient);
        bind(DynamoDB.class).toInstance(new DynamoDB(dynamoDbClient));

        registerTableHealthCheck(dynamoDbClient, dynamoDBMapperConfig, Contract.class);
        registerTableHealthCheck(dynamoDbClient, dynamoDBMapperConfig, Supply.class);
        registerTableHealthCheck(dynamoDbClient, dynamoDBMapperConfig, Forecast.class);
    }

    private void registerTableHealthCheck(AmazonDynamoDB amazonDynamoDB, DynamoDBMapperConfig dynamoDBMapperConfig, Class<?> table) {
        final String tableName = DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(table, dynamoDBMapperConfig);
        environment.healthChecks().register(table.getSimpleName().toLowerCase() + "TableHealth", new TableHealthCheck(amazonDynamoDB, tableName));
    }

    @Provides
    @Singleton
    DynamoDBMapperTableModel<Contract> contractTableModel(DynamoDBMapper mapper, DynamoDBMapperConfig mapperConfig) {
        return mapper.getTableModel(Contract.class, mapperConfig);
    }

    @Provides
    @Singleton
    DynamoDBMapperTableModel<Supply> supplyTableModel(DynamoDBMapper mapper, DynamoDBMapperConfig mapperConfig) {
        return mapper.getTableModel(Supply.class, mapperConfig);
    }

    @Provides
    @Singleton
    DynamoDBMapperTableModel<Allocation> allocationTableModel(DynamoDBMapper mapper, DynamoDBMapperConfig mapperConfig) {
        return mapper.getTableModel(Allocation.class, mapperConfig);
    }

    @Provides
    @Singleton
    DynamoDBMapperTableModel<Forecast> forecastTableModel(DynamoDBMapper mapper, DynamoDBMapperConfig mapperConfig) {
        return mapper.getTableModel(Forecast.class, mapperConfig);
    }
}
