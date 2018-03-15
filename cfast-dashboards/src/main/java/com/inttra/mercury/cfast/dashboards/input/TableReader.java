package com.inttra.mercury.cfast.dashboards.input;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ReturnConsumedCapacity;
import com.amazonaws.services.dynamodbv2.model.ScanRequest;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.cfast.dashboards.framework.EventConsumer;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class TableReader implements Runnable {
    private final EventConsumer<Map<String, AttributeValue>> eventConsumer;
    private final AmazonDynamoDB dynamoDbClient;
    private final String tableName;

    private int currentItemCount;
    private int currentPageLimit;
    private int provisionedRCU;

    public TableReader(AmazonDynamoDB dynamoDbClient,
                       String tableName,
                       EventConsumer<Map<String, AttributeValue>> eventConsumer) {
        this.tableName = tableName;
        this.eventConsumer = eventConsumer;
        this.dynamoDbClient = dynamoDbClient;
    }

    @Override
    public void run() {
        log.info(String.format("Started scanning %s.", tableName));

        provisionedRCU = retrieveProvisionedRCU();
        RateLimiter rateLimiter = createRateLimiter(provisionedRCU);

        currentPageLimit = 2 * provisionedRCU;
        int permitsToConsume = 1;
        Map<String, AttributeValue> exclusiveStartKey = null;

        do {
            double waitTimeInSeconds = rateLimiter.acquire(permitsToConsume);
            log.info(String.format("Waiting for %s seconds to not increase RCU.", waitTimeInSeconds));

            ScanRequest scanRequest = new ScanRequest().withTableName(tableName)
                    .withLimit(currentPageLimit)
                    .withReturnConsumedCapacity(ReturnConsumedCapacity.TOTAL)
                    .withExclusiveStartKey(exclusiveStartKey);
            ScanResult scanResult = dynamoDbClient.scan(scanRequest);

            log.info(String.format("Scanned %s items from %s.", scanResult.getScannedCount(), tableName));
            currentItemCount += scanResult.getCount();
            scanResult.getItems().forEach(eventConsumer::onAdd);

            exclusiveStartKey = scanResult.getLastEvaluatedKey();

            double consumedCapacity = scanResult.getConsumedCapacity().getCapacityUnits();

            permitsToConsume = (int) consumedCapacity;
            log.info(String.format("Consumed %s read units with a rate of %s qps.", consumedCapacity, rateLimiter.getRate()));
            if (permitsToConsume <= 0) {
                permitsToConsume = 1;
            }

            currentPageLimit = calculatePageLimit(consumedCapacity, provisionedRCU, currentPageLimit);
        } while (exclusiveStartKey != null);

        log.info(String.format("Done scanning %s, total items: %d.", tableName, currentItemCount));
    }

    public int getCurrentItemCount() {
        return currentItemCount;
    }

    public int getCurrentPageLimit() {
        return currentPageLimit;
    }

    public int getProvisionedRCU() {
        return provisionedRCU;
    }

    RateLimiter createRateLimiter(int provisionedRCU) {
        return RateLimiter.create(provisionedRCU);
    }

    private int retrieveProvisionedRCU() {
        return dynamoDbClient.describeTable(tableName)
                .getTable()
                .getProvisionedThroughput()
                .getReadCapacityUnits().intValue();
    }

    private int calculatePageLimit(double consumedRCU, int provisionedRCU, int pageLimit) {
        if (consumedRCU == 0) return pageLimit;
        double ratio = consumedRCU / provisionedRCU;
        return (int) (pageLimit / ratio);
    }
}
