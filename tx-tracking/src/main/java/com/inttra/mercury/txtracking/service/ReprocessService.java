package com.inttra.mercury.txtracking.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.PurgeQueueRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.inttra.mercury.txtracking.config.ReprocessConfig;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.model.MetaData;
import com.inttra.mercury.txtracking.model.PurgeResponse;
import com.inttra.mercury.txtracking.model.ReprocessData;
import com.inttra.mercury.txtracking.model.ReprocessResponse;
import com.inttra.mercury.txtracking.service.elasticsearch.ContainerEventModuleSearch;
import com.inttra.mercury.txtracking.support.Json;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Index;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.Update;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
public class ReprocessService {
    private static final int MAX_RETRIES = 20;
    private static final String TX_TRACKING_EVENT_INDEX = "txtrack-event";
    private static final String TX_TRACKING_AGG_INDEX = "txtrack-agg";
    private static final String EVENT_STORE_TYPE = "event";
    private static final String AGGREGATE_TYPE = "aggregate";
    private final JestClient client;
    private final ReprocessResolver reprocessResolver;
    private final AmazonSQS sqsClient;
    private final ReprocessConfig reprocessConfig;
    private final S3SignatureService s3SignatureService;
    private TxTrackingConfig config;

    @Inject
    public ReprocessService(ReprocessConfig reprocessConfig,
                            JestClient client,
                            AmazonSQS sqsClient,
                            ReprocessResolver reprocessResolver,
                            S3SignatureService s3SignatureService,
                            TxTrackingConfig config
    ) {
        this.reprocessConfig = reprocessConfig;
        this.client = client;
        this.sqsClient = sqsClient;
        this.reprocessResolver = reprocessResolver;
        this.s3SignatureService = s3SignatureService;
        this.config = config;
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String index, String type) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(index)
                .addType(type)
                .build();
        try {
            return client.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    private String getEventIndexNamePattern() {
        return TX_TRACKING_EVENT_INDEX + "-*";
    }

    private String getAggIndexNamePattern() {
        return TX_TRACKING_AGG_INDEX + "-*";
    }

    private ReprocessData getContentAndQueueName(String workflowId, String runId) {
        SearchSourceBuilder searchSourceBuilder = reprocessResolver.buildCloseRunRequest(workflowId, runId);
        SearchResult results = invoke(searchSourceBuilder, getEventIndexNamePattern(), EVENT_STORE_TYPE);
        return reprocessResolver.buildSQSContentQueueResponse(results);
    }

    private boolean valid(ReprocessData reprocessData) {
        return reprocessData != null &&
                reprocessData.getContent() != null &&
                reprocessData.getQueueName() != null;
    }

    private void sendToPickupQueue(ReprocessData reprocessRequest) {
        sqsClient.sendMessage(reprocessRequest.getQueueName(), reprocessRequest.getContent());
        log.info("Message Reprocessed -> Tracking :{} , Details : {}", reprocessRequest.getTrackingId(),
                reprocessRequest);
    }

    private String getTrackingId() {
        return UUID.randomUUID().toString();
    }

    private ReprocessData buildReprocessRequest(String workflowId, String runId, String trackingId) {
        ReprocessData reprocessRequest = getContentAndQueueName(workflowId, runId);
        reprocessRequest.setWorkflowId(workflowId);
        reprocessRequest.setTrackingId(trackingId);
        return reprocessRequest;
    }

    @Deprecated
    private void reprocessWorkflowFromStartRun(String workflowId, String runId, String trackingId) {
        SearchSourceBuilder searchSourceBuilder = reprocessResolver.buildStartRunRequest(workflowId, runId);
        SearchResult results = invoke(searchSourceBuilder, getEventIndexNamePattern(), EVENT_STORE_TYPE);
        ReprocessData reprocessRequest =  reprocessResolver.buildContentQueueResponse(results);
        reprocessRequest.setWorkflowId(workflowId);
        reprocessRequest.setTrackingId(trackingId);
        if (valid(reprocessRequest)) {
            reprocess(reprocessRequest);
        } else {
            throw new ReprocessException(null, new ReprocessResponse(trackingId, Arrays.asList("Couldn't find Queue/MetaData")));
        }
    }

    private String getWorkflowId(Message msg) {
        String workflowId = null;
        try {
            JsonNode obj = JsonSupport.fromJson(msg.getBody(), JsonNode.class);
            workflowId = obj.get("workflowId").asText();
        } catch (Exception ex) {
            log.debug("Cannot find workflowId - " + ex);
        }
        return workflowId;
    }

    private ReprocessData buildReprocessRequest(String queue, Message msg, String trackingId) {
        return  ReprocessData.builder()
                .trackingId(trackingId)
                .workflowId(getWorkflowId(msg))
                .queueName(queue)
                .content(msg.getBody())
                .build();
    }

    public ReprocessResponse reprocessWorkflow(String workflowId, String runId) {
        String trackingId = getTrackingId();
        ReprocessData reprocessRequest;
        try {
            reprocessRequest = buildReprocessRequest(workflowId, runId, trackingId);
            if (valid(reprocessRequest)) {
                reprocess(reprocessRequest);
            } else {
                //support the old way of reprocess from startRun
                reprocessWorkflowFromStartRun(workflowId, runId, trackingId);
            }
        } catch (ReprocessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ReprocessException(ex, new ReprocessResponse(trackingId, Arrays.asList(ex.getMessage())));
        }
        return new ReprocessResponse(trackingId, Arrays.asList("MetaData sent to " + reprocessRequest.getQueueName()));
    }

    private void reprocess(ReprocessData reprocessRequest) {
        updateWorkflowAggregate(reprocessRequest.getWorkflowId(), reprocessRequest.getTrackingId());
        try {
            final MetaData metaData = Json.fromJsonString(reprocessRequest.getContent(), MetaData.class);
            metaData.getProjections().putIfAbsent(MetaData.Projection.REPROCESS, "true");
            reprocessRequest.setContent(metaData.toJsonString());
        } catch(Exception ignoreException){
            //Possible that the message is not of type metaData.
        }
        sendToPickupQueue(reprocessRequest);
    }

    public ReprocessResponse reprocessAllDLQ() {
        List<String> responses = new ArrayList();
        String trackingId = getTrackingId();
        String[] queues = reprocessConfig.getQueues().split(",");
        for (String queue : queues) {
            log.info("Reprocess - trackingId {}, queue : {}", trackingId, queue);
            ReprocessResponse response = reprocessDLQ(queue, trackingId);
            responses.addAll(response.getMessages());
        }
        return new ReprocessResponse(trackingId, responses);
    }

    public ReprocessResponse reprocessDLQ(String queue,String separator) {
        return reprocessDLQ(queue, getTrackingId(),separator);
    }

    private ReprocessResponse reprocessDLQ(String queue, String trackingId,String separator) {
        int failedRetry = 0;
        int msgCount = 0;
        int count =0;
        try {
            if(StringUtils.isBlank(separator)){
                separator = "_";
            }
            while (failedRetry != 2 && count < MAX_RETRIES) {
                ReceiveMessageRequest receiveMessageRequest = createRequestParams(reprocessConfig.getBaseSQSUrl()
                        + queue + separator + "dlq");
                List<Message> messages = sqsClient.receiveMessage(receiveMessageRequest).getMessages();
                if (messages != null && messages.size() > 0) {
                    msgCount = msgCount + messages.size();
                    messages.forEach(msg -> reprocessDLQMessage(queue, msg, trackingId));
                    failedRetry = 0;
                } else {
                    failedRetry++;
                }
                count++;
            }
        } catch (Exception ex) {
            throw new ReprocessException(ex, new ReprocessResponse(trackingId, Arrays.asList(ex.getMessage())));
        }
        return new ReprocessResponse(trackingId, Arrays.asList("Msg count :" + msgCount + " put to queue :" + queue));
    }

    private void reprocessDLQMessage(String queue, Message msg, String trackingId) {
        ReprocessData reprocessData = buildReprocessRequest(queue, msg, trackingId);
        reprocess(reprocessData);
        sqsClient.deleteMessage(queue + "_dlq", msg.getReceiptHandle());
    }

    private ReceiveMessageRequest createRequestParams(String queue) {
        ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest(queue);
        receiveMessageRequest.setWaitTimeSeconds(5);
        receiveMessageRequest.setMaxNumberOfMessages(8);
        return receiveMessageRequest;
    }

    private void resetFailureStatus(String workflowId, String indexName) throws Exception {
        String str = "{\"script\" : \"ctx._source.remove('status')\"}";
        Action<io.searchbox.core.DocumentResult> request = new Update.Builder(str).index(indexName)
                .type(AGGREGATE_TYPE)
                .id(workflowId)
                .build();
        JestResult result = client.execute(request);
        log.debug(result.getJsonString());
    }

    private void updateReprocessTokens(Map<String, Object> keyValue, String workflow, String indexName) throws Exception {
        String str = "{ \"doc\" : " + Json.toJsonString(keyValue) +
                ", \"doc_as_upsert\" : true}";
        Action<io.searchbox.core.DocumentResult> request = new Update.Builder(str).index(indexName)
                .type(AGGREGATE_TYPE)
                .id(workflow)
                .build();
        JestResult result = client.execute(request);
        log.debug(result.getJsonString());
    }

    private void updateWorkflowAggregate(String workflowId, String trackingId) {
        if (workflowId != null) {
            try {
                String indexName = findIndex(workflowId);
                resetFailureStatus(workflowId, indexName);
                updateReprocessTokens(buildReprocessTokens(trackingId), workflowId, indexName);
            } catch (Exception e) {
                throw new RuntimeException("Error while updating WorkflowAggregate :" + e);
            }
        }
    }

    private String findIndex(String workflowId) {
        SearchSourceBuilder searchSourceBuilder = reprocessResolver.buildRequestForIndex(workflowId);
        SearchResult results = invoke(searchSourceBuilder, getAggIndexNamePattern(), AGGREGATE_TYPE);
        return reprocessResolver.getIndexName(results);
    }

    private Map<String, Object> buildReprocessTokens(String trackingId) {
        return ImmutableMap.of("reprocessTrackingId", trackingId,
                "reprocess", "true",
                "reprocessDateTime",
                LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    public PurgeResponse downloadAndPurgeDLQ(String queue) {
        int failedRetry = 0;
        int msgCount = 0;
        int count =0;
        String presignedUrl = null;
        String fileName = null;
        StringBuilder messages = new StringBuilder();
        try {
            while (failedRetry != 2 && count < MAX_RETRIES) {
                ReceiveMessageRequest receiveMessageRequest = createRequestParams(reprocessConfig.getBaseSQSUrl()
                        + queue);
                List<Message> batch = sqsClient.receiveMessage(receiveMessageRequest).getMessages();
                if (batch != null && batch.size() > 0) {
                    msgCount = msgCount + batch.size();
                    batch.forEach(msg -> {
                        messages.append(msg.getBody()).append(System.lineSeparator());
                        sqsClient.deleteMessage(queue, msg.getReceiptHandle());
                    });
                    failedRetry = 0;
                } else {
                    failedRetry++;
                }
                count++;
            }
        }catch(Exception e){
            log.error("Error while purging DLQ :" , e);
        }

        if(messages.length() > 0){
            try(ByteArrayInputStream inputStream = new ByteArrayInputStream(messages.toString().getBytes())){
                String s3folderName = queue+"_messages";
                 fileName = s3folderName + "/" + "sqs_messages_"+ UUID.randomUUID() +System.currentTimeMillis() + ".txt";
                s3SignatureService.writeToS3(config.gets3WorkspaceConfig().getS3WorkSpaceBucket(), fileName,messages, inputStream);
                presignedUrl = s3SignatureService.getPresignedUrl(config.gets3WorkspaceConfig().getS3WorkSpaceBucket(), fileName, null);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return new PurgeResponse(presignedUrl,fileName, String.valueOf(msgCount));
    }
}
