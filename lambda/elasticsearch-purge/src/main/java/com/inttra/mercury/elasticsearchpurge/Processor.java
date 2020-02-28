package com.inttra.mercury.elasticsearchpurge;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.http.AWSRequestSigningApacheInterceptor;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import org.apache.http.HttpHost;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.action.search.SearchType;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.FetchSourceContext;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Processor {

    private static final String ELASTIC_SEARCH_ENDPOINT_URL = "elasticsearchendpointurl";
    private static final String AWS_REGION = "awsregion";
    private static final String ELASTIC_SEARCH_SERVICE_NAME = "elasticsearchservicename";
    private static final String MAX_TTL_IN_DAYS = "maxttlindays";
    private static final String MAX_BATCH_SIZE = "maxbatchsize";
    private static final String MAX_NUMBER_OF_BATCHES = "maxnumberofbatches";
    private static final String BOOKING_INDICES = "booking";
    private static final String BOOKING_TYPES = "Booking";
    private static ObjectMapper objectMapper = new ObjectMapper();


    private static final String CREATED_DATE_UTC_FIELD = "createdDateUtc";

    public void handleRequest(Context context) {

        String elasticSearchEndpointUrl = getenv(ELASTIC_SEARCH_ENDPOINT_URL, x -> x);
        String awsRegion = getenv(AWS_REGION, x -> x, "us-east-1");
        String elasticSearchServiceName = getenv(ELASTIC_SEARCH_SERVICE_NAME, x -> x, "es");
        int maxTTL = getenv(MAX_TTL_IN_DAYS, x -> Integer.parseInt(x), 400);
        int maxBatchSize = getenv(MAX_BATCH_SIZE, x -> Integer.parseInt(x), 500);
        int maxNumberOfBatches = getenv(MAX_NUMBER_OF_BATCHES, x -> Integer.parseInt(x), 5);
        LambdaLogger logger = context.getLogger();


        AWSCredentialsProvider credentialsProvider = new DefaultAWSCredentialsProviderChain();
        AWS4Signer signer = new AWS4Signer();
        signer.setServiceName(elasticSearchServiceName);
        signer.setRegionName(awsRegion);
        SearchScrollRequest scrollRequest;

        try (RestHighLevelClient esClient = new RestHighLevelClient(RestClient.builder(HttpHost.create(elasticSearchEndpointUrl))
                .setHttpClientConfigCallback(hacb ->
                        hacb.addInterceptorLast(new AWSRequestSigningApacheInterceptor(elasticSearchServiceName, signer, credentialsProvider))));) {

            final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
            OffsetDateTime dateTimeUpperLimt = OffsetDateTime.now().minusDays(maxTTL);
            logger.log("Delete older entries before: " + dateTimeUpperLimt);

            SearchRequest searchRequest = getSearchRequest(maxBatchSize, dateTimeUpperLimt, scroll);
            SearchResponse response = esClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] searchHits = response.getHits().getHits();
            String scrollId = response.getScrollId();
            logger.log("total hits: " + response.getHits().totalHits);

            int counter = 1;
            while (searchHits != null && searchHits.length > 0 && counter <= maxNumberOfBatches) {

                Set<String> idSet = getIdSetFromSearchHits(searchHits, dateTimeUpperLimt, logger);
                logger.log("Deleting from search: count: " + idSet.size());
                if (!idSet.isEmpty()) {
                    BulkResponse bulkDeleteItemResponses = esClient.bulk(getBulkDeleteRequest(idSet), RequestOptions.DEFAULT);
                    List<DeleteResponse> deleteResponseList = Arrays.stream(bulkDeleteItemResponses.getItems())
                            .map(bulkItemResponse -> (DeleteResponse) bulkItemResponse.getResponse()).collect(Collectors.toList());
                    long deletedCount = deleteResponseList.stream().filter(deleteResponse -> DocWriteResponse.Result.DELETED.equals(deleteResponse.getResult()))
                            .count();
                    long notFoundCount = deleteResponseList.stream().filter(deleteResponse -> DocWriteResponse.Result.NOT_FOUND.equals(deleteResponse.getResult()))
                            .count();
                    logger.log(LocalDateTime.now() + ": DeletedCount: " + deletedCount + " NotFound: " + notFoundCount);
                }

                scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(scroll);
                response = esClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                scrollId = response.getScrollId();
                searchHits = response.getHits().getHits();
            }

            ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
            clearScrollRequest.addScrollId(scrollId);
            ClearScrollResponse clearScrollResponse = esClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
            boolean succeeded = clearScrollResponse.isSucceeded();
            logger.log("Closing scroll :" + succeeded);


        } catch (Exception ex) {
            logger.log("Error during processing: " + ex.toString());
        }
    }

    private BulkRequest getBulkDeleteRequest(Set<String> idSet) {
        BulkRequest bulkDeleteRequest = new BulkRequest();
        idSet.forEach(indexId -> bulkDeleteRequest.add(new DeleteRequest(BOOKING_INDICES, "_doc", indexId)));
        return bulkDeleteRequest;
    }

    private Set<String> getIdSetFromSearchHits(SearchHit[] searchHits, OffsetDateTime dateTimeUpperLimt, LambdaLogger logger) throws IOException {
        Set<String> idSet = new HashSet<>();
        if (searchHits != null) {
            for (SearchHit hit: searchHits) {
                JsonNode jsonNode = objectMapper.readValue(hit.toString(), JsonNode.class);
                String id = jsonNode.get("_id").asText();
                String created = jsonNode.get("_source").get(CREATED_DATE_UTC_FIELD).asText();
                try {
                    OffsetDateTime createdDateTime = OffsetDateTime.parse(created);
                    if(createdDateTime.isBefore(dateTimeUpperLimt)) {
                        idSet.add(id);
                    }

                } catch (DateTimeParseException dte) {
                    logger.log("Error while parsing created date: "+ created);
                }
            }
        }
        return idSet;
    }


    private SearchRequest getSearchRequest(int batchSize, OffsetDateTime dateTime, Scroll scroll) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .query(QueryBuilders.rangeQuery(CREATED_DATE_UTC_FIELD).gte(null).lte(dateTime))
                .explain(false)
                .fetchSource(new FetchSourceContext(true, new String[] {CREATED_DATE_UTC_FIELD}, new String[]{}))
                .size(batchSize);
        return new SearchRequest()
                .searchType(SearchType.DFS_QUERY_THEN_FETCH)
                .source(searchSourceBuilder)
                .indices(BOOKING_INDICES)
                .types(BOOKING_TYPES)
                .scroll(scroll);
    }




    /**
     * Get an environment property and convert it to the desired type, with a
     * default value if the property is not set.
     */
    public <T> T getenv(String key, Function<String, T> convert, T ifMissing) {
        String value = System.getenv(key);
        if (!Strings.isNullOrEmpty(value)) {
            return convert.apply(value);
        } else {
            return ifMissing;
        }
    }

    /**
     * Get an environment property and convert it to the desired type. Will raise
     * an IllegalArgumentException if the property is not set.
     */
    public <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (!Strings.isNullOrEmpty(value)) {
            return convert.apply(value);
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }
}
