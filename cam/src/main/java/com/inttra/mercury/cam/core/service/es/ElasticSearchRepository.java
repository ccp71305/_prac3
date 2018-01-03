package com.inttra.mercury.cam.core.service.es;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import io.searchbox.client.JestClient;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Index;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Slf4j
public class ElasticSearchRepository {
    private final JestClient jestClient;
    private final ObjectMapper objectMapper;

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
                    .build();
            DocumentResult result = jestClient.execute(index);
            if (!result.isSucceeded()) {
                log.error(result.getErrorMessage());
                throw new UnableToIndexDocumentException();
            }
        } catch (IOException e) {
            log.error("Unable to submit document for indexing", e);
            throw new UnableToIndexDocumentException();
        }
    }

    public <T> PaginatedResult<T> search(String indexName, String indexType, String query, Class<T> tClass) {
        Search search = new Search.Builder(query)
                .addIndex(indexName)
                .addType(indexType)
                .build();
        try {
            SearchResult result = jestClient.execute(search);
            List<String> sourceAsObjectList = result.getSourceAsStringList();
            if (sourceAsObjectList != null) {
                List<T> collection = sourceAsObjectList.stream()
                        .flatMap(json -> readObject(tClass, json))
                        .collect(toList());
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
        }
    }

    private <T> Stream<T> readObject(Class<T> tClass, String json) {
        try {
            return Stream.of(objectMapper.readValue(json, tClass));
        } catch (IOException e) {
            log.error("Unable to read object", e);
        }
        return Stream.empty();
    }

    private static class UnableToIndexDocumentException extends RuntimeException {
    }

    private static class UnableToPerformSearchException extends RuntimeException {
    }
}
