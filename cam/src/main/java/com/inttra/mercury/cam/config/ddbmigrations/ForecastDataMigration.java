package com.inttra.mercury.cam.config.ddbmigrations;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.google.common.util.concurrent.Uninterruptibles;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastOld;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
public class ForecastDataMigration implements Migration {
    @Override
    public void migrate(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, DynamoDbConfig config) {
        final PaginatedScanList<Forecast> newTableScan = dynamoDBMapper.scan(Forecast.class, new DynamoDBScanExpression());
        if (newTableScan.size() > 0) {
            log.error("Found {} items in new table. The migration script should not trigger in new table that already have data", newTableScan.size());
            return;
        }

        final PaginatedScanList<ForecastOld> scan = dynamoDBMapper.scan(ForecastOld.class, new DynamoDBScanExpression());

        scan.loadAllResults();
        log.info("Found items.", scan.size());

        for (ForecastOld oldForecast : scan) {
            Forecast migratedForecast = Forecast.builder()
                .uniqueId(oldForecast.getUniqueId())
                .distinguishedName(TypedEntity.MAIN_ENTITY_TYPE)
                .entityType(TypedEntity.MAIN_ENTITY_TYPE)
                .globalParticipantId(oldForecast.getGlobalParticipantId())
                .yearAndWeek(oldForecast.getYearAndWeek())
                .quantity(oldForecast.getQuantity())
                .teuQuantity(oldForecast.getTeuQuantity())
                .details(oldForecast.getDetails())
                .audit(oldForecast.getAudit())
                .version(oldForecast.getVersion())
                .build();

            dynamoDBMapper.save(migratedForecast, DynamoDBMapperConfig.SaveBehavior.CLOBBER.config());
            log.info("Done migrate forecast {}", oldForecast.getUniqueId());

            if (oldForecast.getAllocations() != null) {
                for (Allocation allocation : oldForecast.getAllocations()) {
                    // add missing fields
                    allocation.setForecastId(oldForecast.getUniqueId());
                    allocation.setGlobalParticipantId(oldForecast.getGlobalParticipantId());
                    allocation.setYearAndWeek(oldForecast.getYearAndWeek());
                    allocation.setAudit(oldForecast.getAudit());
                    dynamoDBMapper.save(allocation);
                    log.info("Done migrate allocation {} in forecast {}", allocation.getAllocationId(), oldForecast.getUniqueId());
                }
            }

            Uninterruptibles.sleepUninterruptibly(500, TimeUnit.MILLISECONDS);
        }
        log.info("Done migration from the old table 'forecasts' to new table 'forecast_allocations'.");
    }
}
