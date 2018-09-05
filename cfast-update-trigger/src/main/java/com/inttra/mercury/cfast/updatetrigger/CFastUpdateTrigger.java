package com.inttra.mercury.cfast.updatetrigger;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.Record;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cfast.updatetrigger.handler.ContractRecordHandler;
import com.inttra.mercury.cfast.updatetrigger.handler.ForecastRecordHandler;
import com.inttra.mercury.cfast.updatetrigger.handler.StreamRecordHandler;
import com.inttra.mercury.cfast.updatetrigger.handler.repository.CustomerReferenceRepository;
import org.apache.log4j.BasicConfigurator;
import org.apache.log4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

public class CFastUpdateTrigger implements RequestHandler<DynamodbEvent, TriggerResponse> {

    private static final Logger LOG = Logger.getLogger(CFastUpdateTrigger.class);

    private final Map<SourceTable, StreamRecordHandler> handlers;

    public CFastUpdateTrigger(DynamoDBMapper mapper) {
        handlers = ImmutableMap.<SourceTable, StreamRecordHandler>builder()
                .put(SourceTable.CONTRACT, new ContractRecordHandler(new CustomerReferenceRepository(mapper)))
                .put(SourceTable.FORECAST, new ForecastRecordHandler(new CustomerReferenceRepository(mapper)))
                .build();
    }

    public CFastUpdateTrigger() {
        String tableNamePrefix = Optional.ofNullable(System.getenv("dynamoDBPrefix")).orElse("");

        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(tableNamePrefix))
                .build();


        AmazonDynamoDB amazonDynamoDB = AmazonDynamoDBClientBuilder.standard().build();
        DynamoDBMapper mapper = new DynamoDBMapper(amazonDynamoDB, mapperConfig);

        handlers = ImmutableMap.<SourceTable, StreamRecordHandler>builder()
                .put(SourceTable.CONTRACT, new ContractRecordHandler(new CustomerReferenceRepository(mapper)))
                .put(SourceTable.FORECAST, new ForecastRecordHandler(new CustomerReferenceRepository(mapper)))
                .build();
    }

    @Override
    public TriggerResponse handleRequest(DynamodbEvent dbEvent, Context context) {
        BasicConfigurator.configure();

        Map<SourceTable, List<Record>> groupedRecords = groupBySource(dbEvent.getRecords());

        for (SourceTable sourceTable : handlers.keySet()) {
            List<Record> records = groupedRecords.get(sourceTable);
            if (records != null) {
                handlers.get(sourceTable).handle(records);
            }
        }

        return TriggerResponse.builder()
                .setStatusCode(200)
                .setObjectBody(dbEvent)
                .build();
    }

    private Map<SourceTable, List<Record>> groupBySource(List<DynamodbEvent.DynamodbStreamRecord> records) {
        return records.stream()
                .collect(groupingBy(record -> SourceTable.getByARN(record.getEventSourceARN()),
                        mapping(record -> (Record) record, toList())));
    }
}