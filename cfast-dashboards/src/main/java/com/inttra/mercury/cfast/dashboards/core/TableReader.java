package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ReturnConsumedCapacity;
import com.amazonaws.services.dynamodbv2.model.ScanRequest;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class TableReader implements Runnable {
    private final Subscriber<Map<String, AttributeValue>> subscriber;
    private final AmazonDynamoDB dynamoDbClient;
    private final String tableName;
    private final IRateLimiterFactory rateLimiterFactory;

    private int currentItemCount;
    private int currentPageLimit;
    private int provisionedRCU;

    public TableReader(AmazonDynamoDB dynamoDbClient,
                       String tableName,
                       Subscriber<Map<String, AttributeValue>> subscriber,
                       IRateLimiterFactory rateLimiterFactory) {
        this.tableName = tableName;
        this.subscriber = subscriber;
        this.dynamoDbClient = dynamoDbClient;
        this.rateLimiterFactory = rateLimiterFactory;
    }

    @Override
    public void run() {
        try {
            read();
        } catch (Exception e) {
            log.error(String.format("The records from %s table could not be read.", tableName), e);
            throw e;
        }
    }

    private void read() {
        log.info(String.format("Started scanning %s.", tableName));

        provisionedRCU = retrieveProvisionedRCU();
        RateLimiter rateLimiter = rateLimiterFactory.createRateLimiter(provisionedRCU);

        currentPageLimit = 2 * provisionedRCU;
        int permitsToConsume = 1;
        Map<String, AttributeValue> exclusiveStartKey = null;

        do {
            double waitTimeInSeconds = rateLimiter.acquire(permitsToConsume);
            log.info(String.format("Waited for %s seconds to not increase RCU of %s.", waitTimeInSeconds, tableName));

            ScanRequest scanRequest = new ScanRequest().withTableName(tableName)
                    .withLimit(currentPageLimit)
                    .withReturnConsumedCapacity(ReturnConsumedCapacity.TOTAL)
                    .withExclusiveStartKey(exclusiveStartKey);
            ScanResult scanResult = dynamoDbClient.scan(scanRequest);

            log.info(String.format("Scanned %s items from %s.", scanResult.getScannedCount(), tableName));
            currentItemCount += scanResult.getCount();
            scanResult.getItems().forEach(subscriber::onAdd);

            exclusiveStartKey = scanResult.getLastEvaluatedKey();

            double consumedCapacity = getCapacityUnits(scanResult);

            permitsToConsume = (int) consumedCapacity;
            log.info(String.format("Consumed %s read units of %s with a rate of %s qps.",
                    consumedCapacity, tableName, rateLimiter.getRate()));
            if (permitsToConsume <= 0) {
                permitsToConsume = 1;
            }

            currentPageLimit = calculatePageLimit(consumedCapacity, provisionedRCU, currentPageLimit);
        } while (exclusiveStartKey != null);

        log.info(String.format("Done scanning %s, total items: %d.", tableName, currentItemCount));
    }

    private double getCapacityUnits(ScanResult scanResult) {
        if (scanResult.getConsumedCapacity() == null) {
            return 0d;
        }
        return scanResult.getConsumedCapacity().getCapacityUnits();
    }

    private int retrieveProvisionedRCU() {
        return dynamoDbClient.describeTable(tableName)
                .getTable()
                .getProvisionedThroughput()
                .getReadCapacityUnits().intValue();
    }

    private int calculatePageLimit(double consumedRCU, int provisionedRCU, int pageLimit) {
        if (consumedRCU == 0) {
            return pageLimit;
        }
        double ratio = consumedRCU / provisionedRCU;
        return (int) (pageLimit / ratio);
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
}
