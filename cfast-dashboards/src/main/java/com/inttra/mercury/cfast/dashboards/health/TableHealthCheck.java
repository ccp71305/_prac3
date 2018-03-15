package com.inttra.mercury.cfast.dashboards.health;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class TableHealthCheck extends HealthCheck {
    private final AmazonDynamoDB amazonDynamoDB;
    private final String tableName;

    @Inject
    public TableHealthCheck(AmazonDynamoDB amazonDynamoDB, String tableName) {
        this.amazonDynamoDB = amazonDynamoDB;
        this.tableName = tableName;
    }

    @Override
    protected Result check() {
        try {
            Map<String, Object> details = new HashMap<>();

            Optional<String> describeStreamError = canGetStreamArn();
            describeStreamError.ifPresent(error -> details.put("getStreamArn", error));

            Optional<String> describeTableError = canRetrieveProvisionedThroughput();
            describeTableError.ifPresent(error -> details.put("retrieveProvisionedThroughput", error));

            ResultBuilder resultBuilder = Result.builder();
            if (!details.isEmpty()) {
                resultBuilder.withDetail("details", details);
                resultBuilder.unhealthy();
            }
            return resultBuilder.build();
        } catch (Exception e) {
            return Result.unhealthy(e);
        }
    }

    private Optional<String> canGetStreamArn() {
        try {
            DescribeTableResult table = amazonDynamoDB.describeTable(tableName);
            return table != null && table.getTable() != null && StringUtils.isNotBlank(table.getTable().getLatestStreamArn()) ?
                    Optional.empty() :
                    Optional.of("Cannot get the stream arn.");
        } catch (Exception e) {
            return Optional.of(e.getMessage());
        }
    }

    private Optional<String> canRetrieveProvisionedThroughput() {
        try {
            DescribeTableResult table = amazonDynamoDB.describeTable(tableName);
            return table != null && table.getTable() != null && table.getTable().getProvisionedThroughput() != null ?
                    Optional.empty() :
                    Optional.of("Cannot retrieve the provisioned throughput.");
        } catch (Exception e) {
            return Optional.of(e.getMessage());
        }
    }
}
