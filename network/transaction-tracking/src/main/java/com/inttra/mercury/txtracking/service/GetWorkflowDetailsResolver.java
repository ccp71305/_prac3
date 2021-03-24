package com.inttra.mercury.txtracking.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.Annotations;
import com.inttra.mercury.txtracking.model.Component;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.KeyValue;
import com.inttra.mercury.txtracking.support.Json;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class GetWorkflowDetailsResolver {
    private S3SignatureService s3SignatureService;
    private static final String TOKEN_inboundS3FileName = "inboundS3FileName";
    private static final String TOKEN_s3DeliveryFileName = "s3DeliveryFileName";


    @Inject
    public GetWorkflowDetailsResolver(S3SignatureService s3SignatureService) {
        this.s3SignatureService = s3SignatureService;
    }

    private static String read(InputStream input) throws IOException {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        }
    }

    public SearchSourceBuilder buildESRequestToGetWorkflowDetails(GetWorkflowDetailsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(1000);
        searchSourceBuilder.fetchSource(new String[]{
                EventStoreConstants.EVENT_ID,
                EventStoreConstants.RUN_ID,
                EventStoreConstants.WORKFLOW_ID,
                EventStoreConstants.COMPONENT,
                EventStoreConstants.START_TIMESTAMP,
                EventStoreConstants.END_TIMESTAMP,
                EventStoreConstants.TYPE,
                EventStoreConstants.META_DATA_EXIT_STATUS,
                EventStoreConstants.META_DATA_BUCKET,
                EventStoreConstants.META_DATA_FILENAME,
                EventStoreConstants.TOKENS
        }, new String[]{});
        BoolQueryBuilder b = QueryBuilders.boolQuery();
        b.must(QueryBuilders.matchQuery(EventStoreConstants.WORKFLOW_ID,
                request.getWorkflowId()));
        searchSourceBuilder.query(b);
        return searchSourceBuilder;
    }

    public List<Component> buildGetWorkflowDetails(SearchResult result) {
        List<Component> returnList = new ArrayList<>();
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        for (SearchResult.Hit<Map, Void> hit : hits) {
            String type = (String) hit.source.get(EventStoreConstants.TYPE);
            if (EventStoreConstants.START_RUN_VAL.equals(type)) {
                updateStartRun(returnList, hit);
            } else if (EventStoreConstants.CLOSE_RUN_VAL.equals(type)) {
                updateCloseRun(returnList, hit);
            } else {
                log.info("unknown type");
            }
        }
        returnList.sort(new ComponentComparator());
        return returnList;
    }

    private void updateStartRun(List<Component> returnList, SearchResult.Hit<Map, Void> hit) {
        String runId = (String) hit.source.get(EventStoreConstants.RUN_ID);
        Component det = matchRun(returnList, runId);
        det.setStartTimestamp((String) hit.source
                .get(EventStoreConstants.START_TIMESTAMP));
        det.setRunId((String) hit.source.get(EventStoreConstants.RUN_ID));
        det.setName((String) hit.source.get(EventStoreConstants.COMPONENT));
        det.setStartRunEventId((String) hit.source.get(EventStoreConstants.EVENT_ID));
        Map<String, String> maps = (Map) hit.source.get(EventStoreConstants.TOKENS);
        if (maps != null) {
            for (Map.Entry<String, String> entry : maps.entrySet()) {
                det.addTokens(new KeyValue(entry.getKey(), entry.getValue()));
            }
        }
    }

    private void updateCloseRun(List<Component> returnList, SearchResult.Hit<Map, Void> hit) {
        String runId = (String) hit.source.get(EventStoreConstants.RUN_ID);
        Component det = matchRun(returnList, runId);
        if(hit.source.get(EventStoreConstants.START_TIMESTAMP) != null) {
            det.setStartTimestamp((String) hit.source
                    .get(EventStoreConstants.START_TIMESTAMP));
        }
        det.setEndTimestamp((String) hit.source.get(EventStoreConstants.END_TIMESTAMP));
        det.setName((String) hit.source.get(EventStoreConstants.COMPONENT));
        det.setRunId((String) hit.source.get(EventStoreConstants.RUN_ID));
        det.setEndRunEventId((String) hit.source.get(EventStoreConstants.EVENT_ID));
        Map<String, String> maps = (Map) hit.source.get(EventStoreConstants.TOKENS);
        String fileName = null;
        if (maps != null) {
            for (Map.Entry<String, String> entry : maps.entrySet()) {
                if (TOKEN_s3DeliveryFileName.equals(entry.getKey())
                        || TOKEN_inboundS3FileName.equals(entry.getKey())) {
                    fileName = entry.getValue();
                }
                
                det.addTokens(new KeyValue(entry.getKey(), entry.getValue()));
            }
        }

        Map map = (Map) hit.source.get(EventStoreConstants.META_DATA);
        if (map == null) {
            det.setExitStatus(EventStoreConstants.SUCCESS_EXIT_STATUS);
        } else {
            det.setExitStatus((String) map.get("exitStatus"));
            String preSignedUrl = "";
            try {
                preSignedUrl = s3SignatureService.getPresignedUrl((String) map.get("bucket"), (String) map.get("fileName"), fileName);
            } catch (Exception ex) {
                log.error("Exception in S3 URL Signature " + ex);
            }
            det.setWorkspaceFileUrl(preSignedUrl);
        }

        if ("failure".equals(det.getExitStatus())) {
            try {
                String error = getContent((String) map.get("bucket"), (String) map.get("fileName"));
                Annotations annotations = Json.fromJsonString(error, Annotations.class);
                det.setExceptions(annotations.getAnnotations());
            } catch (IOException | RuntimeException ex) {
                log.error("Error retrieving failure file.", ex);
            }
        }
    }

    private Component matchRun(List<Component> list, String runId) {
        return list.stream()
                .filter(component -> runId.equals(component.getRunId()))
                .findFirst()
                .orElseGet(() -> {
                    Component component = new Component();
                    list.add(component);
                    return component;
                });
    }

    private String getContent(String bucket, String fileName) throws IOException {
        final AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();
        S3Object s3object = s3Client.getObject(new GetObjectRequest(
                bucket, fileName));
        return read(s3object.getObjectContent());
    }
}