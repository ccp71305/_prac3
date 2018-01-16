package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.config.DynamoDbUtilities;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.AuthClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Split up portName in the Seaport class into locationName, subdivisionName and countryName for existing data.
 */
@Slf4j
public class PortNameSplitMigration implements Migration {
    private final GeographyClient geographyClient;

    public PortNameSplitMigration(@NonNull GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    public static Migration create(@NonNull ContainerAllocationConfig containerAllocationConfig) {
        if (containerAllocationConfig.isSkipAllMigrations()) {
            log.info("Skipping migration of port names.");
            return (client, dynamoDBMapper, config) -> {};
        }
        ServiceLocator serviceLocator = new ServiceLocator(containerAllocationConfig);
        Client client = ClientBuilder.newClient();
        AuthClient authClient = new AuthClient(client, serviceLocator);
        return new PortNameSplitMigration(new GeographyClient(client, serviceLocator, authClient));
    }

    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        log.info("Started migration of forecasts.");
        migrateForecasts(client, dynamoDBMapper, config);
        log.info("Finished migration of forecats.");

        log.info("Started migration of supplies.");
        migrateSupplies(client, dynamoDBMapper, config);
        log.info("Finished migration of supplies.");
    }

    private void migrateForecasts(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        int wcu = DynamoDbUtilities.get90PercentOfWCUFor(Forecast.class, client, config);
        PaginatedScanList<Forecast> scan = dynamoDBMapper.scan(Forecast.class, new DynamoDBScanExpression());
        for (Forecast forecast : scan) {
            try {
                String portOfLoadLocationName = forecast.getDetails().getPortOfLoad().getLocationName();
                String portOfDischargeLocationName = forecast.getDetails().getPortOfDischarge().getLocationName();
                if ((portOfLoadLocationName != null && !portOfLoadLocationName.isEmpty()) &&
                        (portOfDischargeLocationName != null && !portOfDischargeLocationName.isEmpty())) continue;

                log.info("Migrating forecast " + forecast.getUniqueId() + ".");

                updateSeaport(forecast.getDetails().getPortOfLoad());
                updateSeaport(forecast.getDetails().getPortOfDischarge());
                dynamoDBMapper.save(forecast);

                Uninterruptibles.sleepUninterruptibly(1000 / wcu, TimeUnit.MILLISECONDS);
            } catch (RuntimeException e) {
                log.error("Unable to migrate forecast " + forecast.getUniqueId() + ".", e);
            }
        }
    }

    private void migrateSupplies(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        int wcu = DynamoDbUtilities.get90PercentOfWCUFor(Supply.class, client, config);
        PaginatedScanList<Supply> scan = dynamoDBMapper.scan(Supply.class, new DynamoDBScanExpression());
        for (Supply supply : scan) {
            try {
                if (supply.getDetails().getSupplyBy() != SupplyBy.PORT) continue;
                if (supply.getPort().getLocationName() != null && !supply.getPort().getLocationName().isEmpty()) continue;

                log.info("Migrating supply " + supply.getUniqueId() + ".");

                updateSeaport(supply.getPort());
                dynamoDBMapper.save(supply);

                Uninterruptibles.sleepUninterruptibly(1000 / wcu, TimeUnit.MILLISECONDS);
            } catch (RuntimeException e) {
                log.error("Unable to migrate supply " + supply.getUniqueId() + ".", e);
            }
        }
    }

    private void updateSeaport(Seaport seaport) {
        Optional<Geography> geographyOptional = geographyClient.getGeographyById(seaport.getLocationId());
        Geography geography = geographyOptional.orElseThrow(() -> new RuntimeException("Could not locate geography with location id " + seaport.getLocationId() + "."));
        seaport.updateWith(geography);
    }
}
