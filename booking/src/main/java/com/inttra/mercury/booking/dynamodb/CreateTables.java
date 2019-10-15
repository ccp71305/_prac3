package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexUpdate;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.SSESpecification;
import com.amazonaws.services.dynamodbv2.model.StreamSpecification;
import com.amazonaws.services.dynamodbv2.model.TimeToLiveSpecification;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.model.UpdateTimeToLiveRequest;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.util.SequenceId;
import com.inttra.mercury.booking.util.UniqueId;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.dynamo.annotation.DynamoDBStream;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.amazonaws.services.dynamodbv2.util.TableUtils.waitUntilActive;


public class CreateTables extends ConfiguredCommand<BookingConfig> {

    private static final Logger logger = LoggerFactory.getLogger(CreateTables.class);

    private static final Long lowerThroughPutCapacity = 5L;

    public CreateTables() {
        super("create-tables", "Create all of the booking DynamoDB tables");
    }

    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
    	
    	DynamoDbConfig dynamoDbConfig = bookingConfig.getDynamoDbConfig();

        AmazonDynamoDB client = DynamoSupport.newClient(dynamoDbConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, dynamoDbConfig);

        List<Class<?>> tables = CollectionSupport.list(BookingDetail.class, UniqueId.class,
                ContainerTrackingEvent.class, RapidReservation.class, TemplateSummary.class, SequenceId.class, SpotRatesDetail.class, SpotRatesToInttraRefDetail.class);

        for (Class<?> table : tables) {

            // Override default configs to lower limits for Unique Id table
            if (table == UniqueId.class || table == SequenceId.class) {
                dynamoDbConfig.setWriteCapacityUnits(lowerThroughPutCapacity);
                dynamoDbConfig.setReadCapacityUnits(lowerThroughPutCapacity);
            }

        	DynamoDBTableMapper<?, ?, ?> tableMapper = mapper.newTableMapper(table);
            if (createTableIfNotExists(client, mapper, table, dynamoDbConfig)) {
                String tableName = tableMapper.describeTable().getTableName();
                logger.info(String.format("Created %s", tableName));
                waitUntilActive(client,tableName);
                try {
                    if (Expires.class.isAssignableFrom(table)) {
                        UpdateTimeToLiveRequest updateTimeToLiveRequest = new UpdateTimeToLiveRequest();
                        updateTimeToLiveRequest.setTableName(tableName);
                        TimeToLiveSpecification timeToLiveSpecification = new TimeToLiveSpecification();
                        timeToLiveSpecification.setAttributeName(Expires.EXPIRES_ON_ATTRIBUTE_NAME);
                        timeToLiveSpecification.setEnabled(true);
                        updateTimeToLiveRequest.setTimeToLiveSpecification(timeToLiveSpecification);
                        client.updateTimeToLive(updateTimeToLiveRequest);
                        logger.info(String.format("Set TTL on table %s", tableName));
                    }
                } catch (Exception e) {
                    logger.warn(String.format("Unable to set TTL on table %s", tableName));
                }
            } else {
                logger.warn(String.format("Table for class %s already exists, skipping", table));
            }
        }

        logger.info("Created tables");
    }
    
    private boolean createTableIfNotExists(AmazonDynamoDB client, DynamoDBMapper mapper, Class<?> clazz, DynamoDbConfig dynamoDbConfig) {
    	
        ProvisionedThroughput provisionedThroughput = new ProvisionedThroughput(
        		dynamoDbConfig.getReadCapacityUnits(),
                dynamoDbConfig.getWriteCapacityUnits());
        
        CreateTableRequest createTableReq = mapper.generateCreateTableRequest(clazz)
        		.withProvisionedThroughput(provisionedThroughput)
        		.withSSESpecification(new SSESpecification().withEnabled(dynamoDbConfig.isSseEnabled()));
        
        if (clazz.isAnnotationPresent(DynamoDBStream.class)) {
        	DynamoDBStream annotation = clazz.getAnnotation(DynamoDBStream.class);
        	StreamSpecification streamSpec = new StreamSpecification()
        			.withStreamEnabled(true)
        			.withStreamViewType(annotation.value());
        	createTableReq.setStreamSpecification(streamSpec);
        }
        
        if (createTableReq.getGlobalSecondaryIndexes() != null) {
        	createTableReq.getGlobalSecondaryIndexes().forEach(x -> x.setProvisionedThroughput(provisionedThroughput));
        }
        
        return TableUtils.createTableIfNotExists(client, createTableReq) || createGlobalSecondaryIndexesIfNotExists(client, mapper, clazz, createTableReq);

    }
    
    private boolean createGlobalSecondaryIndexesIfNotExists(AmazonDynamoDB client, DynamoDBMapper mapper, Class<?> clazz, CreateTableRequest createTableReq) {

    	boolean didUpdate = false;
    	
    	String tableName = createTableReq.getTableName();
    	
    	DescribeTableResult result = client.describeTable(tableName);
    	
    	Set<String> existing = Optional.ofNullable(result.getTable().getGlobalSecondaryIndexes())
    			.orElse(Collections.emptyList())
    			.stream()
    			.map(y -> y.getIndexName())
    			.collect(Collectors.toSet());
    	
    	Map<String, GlobalSecondaryIndex> configured = Optional.ofNullable(createTableReq.getGlobalSecondaryIndexes())
    			.orElse(Collections.emptyList())
    			.stream()
    			.collect(Collectors.toMap(x -> x.getIndexName(), y -> y));
    	
    	for (Map.Entry<String, GlobalSecondaryIndex> me : configured.entrySet()) {
    		
    		String indexName = me.getKey();
    		GlobalSecondaryIndex gsi = me.getValue();
    		
    		if (!existing.contains(indexName)) {
    			
    			CreateGlobalSecondaryIndexAction create = new CreateGlobalSecondaryIndexAction()
    					.withIndexName(indexName)
    					.withKeySchema(gsi.getKeySchema())
    					.withProjection(gsi.getProjection())
    					.withProvisionedThroughput(gsi.getProvisionedThroughput());
    			
    			UpdateTableRequest updateTableRequest = new UpdateTableRequest()
    					.withTableName(tableName)
    					.withAttributeDefinitions(createTableReq.getAttributeDefinitions())
    					.withGlobalSecondaryIndexUpdates(new GlobalSecondaryIndexUpdate().withCreate(create));
    			
    			client.updateTable(updateTableRequest);
    			
    			logger.info(String.format("Created global secondary index %s on table %s", me.getKey(), tableName));
    			
    			didUpdate = true;
    		}
    	}
    	
    	return didUpdate;
    }

}
