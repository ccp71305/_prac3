package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.PutItemRequest;
import com.amazonaws.services.dynamodbv2.model.PutItemResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.ScheduleSourceType;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.*;

@Slf4j
public class DynamoService {

    private DynamoDB dynamoDB;
    private AmazonDynamoDB dynamoClient;
    PortPairGeneratorConfig config;
    private ObjectMapper objectMapper;
    @Inject
    public DynamoService(AmazonDynamoDB dynamoClient,PortPairGeneratorConfig config){
        this.dynamoClient =dynamoClient;
        this.dynamoDB =new DynamoDB(dynamoClient);
        this.config = config;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }



    public void sendToDynamoDatastore(Set<InttraSchedule> inttraSchedules, ExternalAPIResponse externalAPIResponse) throws JsonProcessingException {
        String portPairIndicator = externalAPIResponse.getOriginUnLoc() + "-" + externalAPIResponse.getDestinationUnLoc() + "-" + externalAPIResponse.getDateIndicator();
        Map<String, AttributeValue> dynamoValuesMap = new HashMap<>();
        dynamoValuesMap.put("scac", new AttributeValue(externalAPIResponse.getScac()));
        dynamoValuesMap.put("portPairIndicator", new AttributeValue(portPairIndicator));
        dynamoValuesMap.put("scheduleSource", new AttributeValue(ScheduleSourceType.API.getScheduleSource()));
        dynamoValuesMap.put("scheduleJson", new AttributeValue(objectMapper.writer().without(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT).writeValueAsString(inttraSchedules)));
        long unixTimestamp = Instant.now().getEpochSecond();
        dynamoValuesMap.put("lastUpdated", new AttributeValue().withN(String.valueOf(unixTimestamp)));
        long expiryTimeStamp = Instant.now().plusSeconds(400L * 24 * 60 * 60).getEpochSecond();
        dynamoValuesMap.put("expiresOn", new AttributeValue().withN(String.valueOf(expiryTimeStamp)));
        PutItemRequest putItemRequest = new PutItemRequest().withTableName(config.getDynamoConfig().getDynamoTable()).withItem(dynamoValuesMap);

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                PutItemResult putItemResult = dynamoClient.putItem(putItemRequest);
                log.info("Dynamo upsert completed for scac: {}, portPairIndicator: {}, result: {}",
                        externalAPIResponse.getScac(), portPairIndicator, putItemResult.getSdkHttpMetadata().getHttpStatusCode());
                break;
            } catch (Exception e) {
                log.warn("PutItem attempt {} failed: {}", attempt, e.getMessage());
                if(e.getMessage().contains("Item size has exceeded the maximum allowed size")) {
                    Map<String, AttributeValue> reducedSizeMap = reduceApiScheduleSize(dynamoValuesMap, inttraSchedules);
                    putItemRequest = new PutItemRequest().withTableName(config.getDynamoConfig().getDynamoTable()).withItem(reducedSizeMap);
                }
                if (attempt == maxRetries) {
                    log.error("PutItem for {} failed after {} attempts", externalAPIResponse.getScac() + "-" + portPairIndicator, maxRetries, e);
                    throw e;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", ie);
                }
            }
        }

    }

    private Map<String, AttributeValue> reduceApiScheduleSize(Map<String, AttributeValue> dynamoValuesMap, Set<InttraSchedule> inttraSchedules) throws JsonProcessingException {
        List<InttraSchedule> reducedScheduleList = new ArrayList<>(inttraSchedules);
        Map<String, AttributeValue> reducedSizeMap = new HashMap<>(dynamoValuesMap);
        String itemJson = objectMapper.writeValueAsString(reducedSizeMap);
        int itemSizeBytes = itemJson.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        while (itemSizeBytes > 400 * 1024) {
            if (!reducedScheduleList.isEmpty()) {
                reducedScheduleList.remove(reducedScheduleList.size() - 1);
            }
            reducedSizeMap.remove("scheduleJson");
            reducedSizeMap.put("scheduleJson", new AttributeValue(objectMapper.writer().without(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT).writeValueAsString(new HashSet<>(reducedScheduleList))));
            String reducedItemJson = objectMapper.writeValueAsString(reducedSizeMap);
            itemSizeBytes = reducedItemJson.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;

        }
        log.info("Reduced item size to {} bytes. Initial schedule count {} . Reduced schedule count {}   ", itemSizeBytes,
                inttraSchedules.size(), reducedScheduleList.size());

        return reducedSizeMap;
    }
}
