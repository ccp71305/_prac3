package com.inttra.mercury.blfeed.elasticsearch;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Delete;
import io.searchbox.core.Index;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.io.RuntimeIOException;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
public class Indexer {
    private static final Logger logger = LoggerFactory.getLogger(Indexer.class);
    private JestClient jestClient;

    @Inject
    public Indexer(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    @Timed
    public IndexedBL index(BLContract bl, String blId) {
        IndexedBL indexedBL = new IndexedBL(bl, blId);
        String json = JsonSupport.toJson(indexedBL);
        try {
            JestResult result = jestClient.execute(new Index.Builder(json)
                    .index(ElasticsearchSupport.INDEX_NAME)
                    .type(ElasticsearchSupport.TYPE_NAME)
                    .id(bl.getInttraReference())
                    .build());
            if(!result.isSucceeded())
                logger.error("Error in BL ES Insert :" + result.getJsonString());
        } catch (IOException e) {
            throw new RuntimeIOException(e);
        }

        logger.info(String.format("Indexed bl %s", indexedBL.getId()));
        return indexedBL;
    }

    public void delete(String id) {
        try {
            if (id != null) {
                JestResult result = jestClient.execute(new Delete.Builder(id)
                        .index(ElasticsearchSupport.INDEX_NAME)
                        .type(ElasticsearchSupport.TYPE_NAME)
                        .build());
                if(!result.isSucceeded())
                    logger.error("Error in BL ES Delete :" + result.getJsonString());
            }
        } catch (IOException e) {
            throw new RuntimeIOException(e);
        }

    }

    public String findInttraRefBySiId(String siId) {
        SearchSourceBuilder searchSourceBuilder = buildSearchSourceBuilder(siId);
        SearchResult results = null;
        try {
            results = jestClient.execute(new Search.Builder(searchSourceBuilder.toString())
                    .addIndex(ElasticsearchSupport.INDEX_NAME)
                    .addType(ElasticsearchSupport.TYPE_NAME)
                    .build());
        } catch (IOException e) {
            throw new RuntimeIOException(e);
        }
        return getInttraReference(results);
    }

    private SearchSourceBuilder buildSearchSourceBuilder(String siId){
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("siId", siId));
        return SearchSourceBuilder.searchSource().query(queryBuilder);
    }

    private String getInttraReference(SearchResult results){
        List<SearchResult.Hit<Map, Void>> hits = results.getHits(Map.class);
        String type = null;
        for (SearchResult.Hit<Map, Void> hit : hits) {
            type = (String) hit.source.get("inttraReferenceNumber");
            return type;
        }
        return type;
    }
}
