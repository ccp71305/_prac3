package com.inttra.mercury.cam.core.service.es;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.model.Bucket;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Delete;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Index;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.Aggregation;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
public class ElasticSearchRepository {
    public static final boolean WAIT_UNTIL_COMPLETION = true;
    private final JestClient jestClient;
    private final ObjectMapper objectMapper;

    private final Retryer<JestResult> retryer = RetryerBuilder.<JestResult>newBuilder()
            .retryIfExceptionOfType(IOException.class)
            .retryIfRuntimeException()
            .retryIfResult(Objects::isNull)
            .withWaitStrategy(WaitStrategies.exponentialWait(100, 5, TimeUnit.SECONDS))
            .withStopStrategy(StopStrategies.stopAfterAttempt(3))
            .build();

    @Inject
    public ElasticSearchRepository(JestClient jestClient, ObjectMapper objectMapper) {
        this.jestClient = jestClient;
        this.objectMapper = objectMapper;
    }

    public <T> void submit(String indexName, String indexType, T object) {
        try {
            String json = objectMapper.writeValueAsString(object);
            Index index = new Index.Builder(json)
                    .index(indexName)
                    .type(indexType)
                    .id(Index.getIdFromSource(object))
                    .refresh(WAIT_UNTIL_COMPLETION)
                    .build();

            DocumentResult result = (DocumentResult) retryer.call(() -> jestClient.execute(index));
            if (!result.isSucceeded()) {
                log.error(result.getErrorMessage());
                throw new UnableToIndexDocumentException();
            }
        } catch (IOException e) {
            log.error("Unable to submit document for indexing.", e);
            throw new UnableToIndexDocumentException();
        } catch (RetryException e) {
            log.error("Unable to submit document after several attempts.", e);
            throw new UnableToIndexDocumentException();
        } catch (ExecutionException e) {
            log.error("Exception during retry execution.", e);
            throw new UnableToIndexDocumentException();
        }
    }

    public <T> PaginatedResult<T> search(String indexName, String indexType, String query, Class<T> tClass) {
        Search search = new Search.Builder(query)
                .addIndex(indexName)
                .addType(indexType)
                .build();
        try {
            SearchResult result = (SearchResult) retryer.call(() -> jestClient.execute(search));
            List<String> sourceAsObjectList = result.getSourceAsStringList();
            if (sourceAsObjectList != null) {
                List<T> collection = new ArrayList<>(sourceAsObjectList.size());
                for (String jsonObject : sourceAsObjectList) {
                    collection.add(objectMapper.readValue(jsonObject, tClass));
                }
                return new PaginatedResult<>(collection, result.getTotal());
            } else {
                if (!result.isSucceeded()) {
                    log.error(result.getErrorMessage());
                    throw new UnableToPerformSearchException();
                }
                return PaginatedResult.empty();
            }
        } catch (IOException e) {
            log.error("Unable to perform search", e);
            throw new UnableToPerformSearchException();
        } catch (RetryException e) {
            log.error("Unable to search for documents after several attempts.", e);
            throw new UnableToPerformSearchException();
        } catch (ExecutionException e) {
            log.error("Exception during retry execution.", e);
            throw new UnableToPerformSearchException();
        }
    }

    public Map<String, List<Bucket>> aggregateByTerms(String indexName, String indexType, String query, String... aggregationNames) {
        try {
            Search search = new Search.Builder(query)
                    .addIndex(indexName)
                    .addType(indexType)
                    .build();

            SearchResult result = (SearchResult) retryer.call(() -> jestClient.execute(search));

            if (!result.isSucceeded()) {
                log.error(result.getErrorMessage());
                throw new UnableToPerformSearchException();
            }

            MetricAggregation aggregations = result.getAggregations();
            List<TermsAggregation> termsAggregations = Arrays.stream(aggregationNames)
                    .map(aggregations::getTermsAggregation)
                    .collect(toList());
            return termsAggregations.stream()
                    .collect(Collectors.toMap(Aggregation::getName, e -> e.getBuckets().stream()
                            .map(bucket -> new Bucket(bucket.getKey(), bucket.getCount()))
                            .collect(toList())));
        } catch (RetryException e) {
            log.error("Unable to aggregate by terms after several attempts.", e);
            throw new UnableToPerformSearchException();
        } catch (ExecutionException e) {
            log.error("Exception during retry execution.", e);
            throw new UnableToPerformSearchException();
        }
    }

    public void delete(String indexName, String indexType, String documentId) {
        try {
            Delete index = new Delete.Builder(documentId)
                    .index(indexName)
                    .type(indexType)
                    .refresh(WAIT_UNTIL_COMPLETION)
                    .build();

            DocumentResult result = (DocumentResult) retryer.call(() -> jestClient.execute(index));
            if (!result.isSucceeded()) {
                log.error(result.getErrorMessage());
                throw new UnableToDeleteException(result.getResponseCode());
            }
        } catch (RetryException e) {
            log.error("Unable to delete document after several attempts.", e);
            throw new UnableToDeleteException();
        } catch (ExecutionException e) {
            log.error("Exception during retry execution.", e);
            throw new UnableToDeleteException();
        }
    }

    public static class UnableToIndexDocumentException extends RuntimeException {
    }

    public static class UnableToPerformSearchException extends RuntimeException {
    }

    public static class UnableToDeleteException extends RuntimeException {
        private final int responseCode;

        public UnableToDeleteException() {
            this(0);
        }

        public UnableToDeleteException(int responseCode) {
            this.responseCode = responseCode;
        }

        public int getResponseCode() {
            return responseCode;
        }
    }
}
