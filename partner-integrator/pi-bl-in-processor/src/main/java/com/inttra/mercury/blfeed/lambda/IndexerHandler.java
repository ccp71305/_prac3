package com.inttra.mercury.blfeed.lambda;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.blfeed.dao.BLDynamoDao;
import com.inttra.mercury.blfeed.elasticsearch.IndexedBL;
import com.inttra.mercury.blfeed.elasticsearch.Indexer;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.BLVersion;
import com.inttra.mercury.module.JestModule;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.function.Function;

@Slf4j
public class IndexerHandler {

    static {
        HandlerSupport.configureLogging();
    }

    public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";

    public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";

    public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";

    public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";

    public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";

    private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();

    private Indexer indexer;

    private BLDynamoDao blDao;

    private int maxRetries = 5;

    public IndexerHandler() {
        this(HandlerSupport.newBLDao(), new Indexer(newJestClient()));
    }

    public IndexerHandler(BLDynamoDao blDao, Indexer indexer) {
        this.blDao = blDao;
        this.indexer = indexer;
        this.maxRetries = HandlerSupport.getenv(HandlerSupport.MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
    }

    static final JestClient newJestClient() {
        String endpointUrl = HandlerSupport.getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY, x -> x);
        String region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
        int connTimeoutMillis = HandlerSupport.getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000);
        int readTimeoutMillis = HandlerSupport.getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000);
        return JestModule.newAwsSigningClient(endpointUrl, region, "es", connTimeoutMillis, readTimeoutMillis, null);
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
            DynamodbStreamRecord dynamodbStreamRecord = HandlerSupport.extractDynamoDbStreamRecord(objectMapper, sns);

            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            if (!keys.keySet().contains("id")) {
                throw new RuntimeException("id key not found.");
            }
            try {
                log.info("Id -> " + keys.get("id").getS());
                log.info("SequenceNumber -> " + keys.get("sequenceNumber").getS());
                switch (OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    case INSERT:
                    case MODIFY:
                        BLVersion blVersion = blDao.load(keys.get("id").getS(), keys.get("sequenceNumber").getS());
                        final BLContract blContract = objectMapper.readValue(blVersion.getMessage(), BLContract.class);
                        new Retry<BLContract, IndexedBL>(maxRetries, new Function<BLContract, IndexedBL>() {
                            public IndexedBL apply(BLContract si) {
                                return indexer.index(blContract, blVersion.getId());
                            }
                        }).apply(blContract);
                        break;
                    case REMOVE:
                        String inttraReference = indexer.findInttraRefBySiId(keys.get("id").getS());
                        log.info("Delete inttraReference -> " + inttraReference);
                        new Retry<String, Boolean>(maxRetries, new Function<String, Boolean>() {
                            public Boolean apply(String inttraReferenceNumber) {
                                indexer.delete(inttraReferenceNumber);
                                return true;
                            }
                        }).apply(inttraReference);
                        break;
                }
            } catch (Exception ex) {
                log.error("Error in IndexerHandler, Keys - " + keys.get("id").getS()
                        + ", SequenceNumber - " + keys.get("sequenceNumber").getS(), ex);
            }
        }
        return true;
    }
}