package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.ReprocessData;
import com.inttra.mercury.txtracking.support.Json;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.util.Map;

public class ReprocessResolver {
    private final String EVENT_CONTENT = "eventContent";
    private final String MESSAGES = "messages";
    private final String TOKENS = "tokens";
    private final String PICKUP_QUEUE = "pickupQueue";
    private final String TOKENS_PICKUP_QUEUE = "tokens.pickupQueue";
    private final String RUN_ID = "runId";
    private final String TYPE = "type";
    private final String TYPE_STARTRUN = "startRun";
    private final String TYPE_CLOSERUN = "closeRun";


    public SearchSourceBuilder buildCloseRunRequest(String workflowId, String runId) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{
                MESSAGES,
                TOKENS_PICKUP_QUEUE
        }, new String[]{});
        BoolQueryBuilder b = QueryBuilders.boolQuery();
        b.must(QueryBuilders.matchQuery(EventStoreConstants.WORKFLOW_ID,
                workflowId));
        b.must(QueryBuilders.matchQuery(RUN_ID, runId));
        b.must(QueryBuilders.matchQuery(TYPE, TYPE_CLOSERUN));
        return searchSourceBuilder.query(b);
    }

    @Deprecated
    public SearchSourceBuilder buildStartRunRequest(String workflowId, String runId) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{
                EVENT_CONTENT,
                TOKENS_PICKUP_QUEUE
        }, new String[]{});
        BoolQueryBuilder b = QueryBuilders.boolQuery();
        b.must(QueryBuilders.matchQuery(EventStoreConstants.WORKFLOW_ID,
                workflowId));
        b.must(QueryBuilders.matchQuery(RUN_ID, runId));
        b.must(QueryBuilders.matchQuery(TYPE, TYPE_STARTRUN));
        return searchSourceBuilder.query(b);
    }

    public SearchSourceBuilder buildRequestForIndex(String workflowId) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{
                EventStoreConstants.WORKFLOW_ID
        }, new String[]{});
        BoolQueryBuilder b = QueryBuilders.boolQuery();
        b.must(QueryBuilders.matchQuery(EventStoreConstants.WORKFLOW_ID,
                workflowId));
        return searchSourceBuilder.query(b);
    }

    public String getIndexName(SearchResult searchResult) {
        String indexName = "";
        if (searchResult.getHits(Map.class).size() > 0) {
            return searchResult.getHits(Map.class).get(0).index;
        }
        return indexName;
    }

    public ReprocessData buildSQSContentQueueResponse(SearchResult searchResult) {
        ReprocessData reprocessData = ReprocessData.builder().build();
        if (searchResult.getHits(Map.class).size() > 0 &&
                searchResult.getHits(Map.class).get(0).source.get(MESSAGES) != null &&
                searchResult.getHits(Map.class).get(0).source.get(TOKENS) != null) {
            Map messages = (Map) searchResult.getHits(Map.class).get(0).source.get(MESSAGES);
            String eventContent = (String) messages.get("pickUpMessage");
            reprocessData.setContent(eventContent);
            Map tokens = (Map) searchResult.getHits(Map.class).get(0).source.get(TOKENS);
            String sqs = (String) tokens.get(PICKUP_QUEUE);
            if (tokens.get(PICKUP_QUEUE) != null) {
                reprocessData.setQueueName(sqs);
            }
        }
        return reprocessData;
    }

    @Deprecated
    public ReprocessData buildContentQueueResponse(SearchResult searchResult) {
        ReprocessData reprocessData = ReprocessData.builder().build();
        if (searchResult.getHits(Map.class).size() > 0 &&
                searchResult.getHits(Map.class).get(0).source.get(EVENT_CONTENT) != null &&
                searchResult.getHits(Map.class).get(0).source.get(TOKENS) != null) {
            String eventContent = Json.toJsonStringPretty(searchResult.getHits(Map.class).get(0).source.get(EVENT_CONTENT));
            reprocessData.setContent(eventContent);
            Map map = (Map) searchResult.getHits(Map.class).get(0).source.get(TOKENS);
            String sqs = (String) map.get(PICKUP_QUEUE);
            if (map.get(PICKUP_QUEUE) != null) {
                reprocessData.setQueueName(sqs);
            }
        }
        return reprocessData;
    }
}
