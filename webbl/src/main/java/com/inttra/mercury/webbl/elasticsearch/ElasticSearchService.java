package com.inttra.mercury.webbl.elasticsearch;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.elasticsearch.model.ElasticsearchTypeName;
import com.inttra.mercury.webbl.elasticsearch.model.Hit;
import com.inttra.mercury.webbl.elasticsearch.model.SearchResult;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.util.Json;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ElasticSearchService {

    public static final String SCROLL_TIMEOUT = "1m";
    public static final Map<String, BillOfLadingIndexAttributes> indexAttributesMap = Map.of(ElasticsearchTypeName.bl.name(), BillOfLadingIndexAttributes.getBillOfLadingAttributes());
    public static final int RESULT_SIZE = 10000;
    protected static final Set<String> allSourceFields = indexAttributesMap.values().stream().flatMap(attributes -> attributes.getAttributeNames().stream()).collect(Collectors.toSet());
    private final JestClient jestClient;

    @Inject
    public ElasticSearchService(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    private static boolean isValidReferenceForSearch(Reference reference) {
        return reference != null && Arrays.asList(ReferenceType.BillOfLadingNumber, ReferenceType.BookingNumber).contains(reference.getReferenceType())
                && StringUtils.isNotBlank(reference.getReferenceValue());
    }

    public Optional<BLSearchResult> findBillOfLadingIdByReference(Reference reference, Integer carrierId) {
        if (!isValidReferenceForSearch(reference)) {
            throw new IllegalArgumentException("Reference is invalid " + reference);
        }
        try {
            Search referenceSearch = buildSearch(reference, carrierId);
            JestResult result = getElasticsearchResults(referenceSearch);
            if (result != null) {
                SearchResult searchResult = Json.fromJsonString(result.getJsonString(), SearchResult.class);
                if (searchResult != null && searchResult.getHits() != null &&
                        searchResult.getHits().getHits() != null && !searchResult.getHits().getHits().isEmpty()) {
                    List<Hit> hits = searchResult.getHits().getHits();
                    return hits.stream().map(Hit::getResult).max(Comparator.comparing(BLSearchResult::getLastModifiedDateUtc));
                }
            }
        } catch (Throwable e) {
            log.error("Elastic search look up failed with error :", e);
        }
        return Optional.empty();
    }

    private JestResult getElasticsearchResults(Action<?> request) {
        JestResult result;
        try {
            result = jestClient.execute(request);
            if (result != null) {
                log.debug("Response code = {}, error message = {}, json result = {}", result.getResponseCode(), result.getErrorMessage(), result.getJsonString());
                if (result.getResponseCode() != 200) {
                    if (result.getResponseCode() == 429) {
                        throw new RecoverableException("Elastic search failed due to too many requests", null);
                    } else {
                        throw new Exception(String.format("Elasticsearch request failed with response code %s, %s", result.getResponseCode(), result.getErrorMessage()));
                    }
                }
            } else {
                log.debug("Result is null");
            }
        } catch (RecoverableException e) {
            log.error("Failed to execute search", e);
            throw e;
        } catch (Exception e) {
            log.error("Failed to execute search", e);
            result = null;
        }
        return result;
    }

    private BoolQueryBuilder buildIndexQuery(String indexType, BillOfLadingIndexAttributes indexAttributes, Reference reference, Integer carrierId) {

        BoolQueryBuilder indexQuery = new BoolQueryBuilder();

        // Index name
        indexQuery.must(QueryBuilders.termQuery(BillOfLadingIndexAttributes.TYPE_ATTRIBUTE, indexType));

        // Date Range
        indexQuery.must(QueryBuilders.rangeQuery(indexAttributes.getAttributeName(BillOfLadingIndexAttributes.LAST_MODIFIED_ATTRIBUTE_KEY)).gte("now-365d/d").to("now/d"));
        indexQuery.must(QueryBuilders.termQuery(BillOfLadingIndexAttributes.CARRIER_ID_ATTRIBUTE_KEY, carrierId));
        String attributeName = indexAttributes.getAttributeName(reference.getReferenceType().name());
        if (attributeName != null) {
            indexQuery.should(QueryBuilders.matchPhraseQuery(attributeName, reference.getReferenceValue()));
        }
        // At least one reference must be found
        indexQuery.minimumShouldMatch(1);
        return indexQuery;
    }

    public Search buildSearch(Reference reference, Integer carrierId) {
        if (isValidReferenceForSearch(reference)) {
            Search.Builder searchBuilder = buildSearchCriteria(reference, carrierId);
            searchBuilder.setParameter(Parameters.SCROLL, SCROLL_TIMEOUT);
            return searchBuilder.build();
        } else {
            throw new IllegalArgumentException("Container event is invalid");
        }
    }

    private Search.Builder buildSearchCriteria(Reference reference, Integer carrierId) {
        BoolQueryBuilder combinedQuery = new BoolQueryBuilder();

        // Create query for each searchable index
        indexAttributesMap.forEach((index, attributes) -> combinedQuery.should(buildIndexQuery(index, attributes, reference, carrierId)));

        // At least one index must return a match
        combinedQuery.minimumShouldMatch(1);

        // Convert combined query ro string
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String query = searchSourceBuilder.query(combinedQuery).toString();

        // Limit size and returned fields for Elasticsearch Query
        Search.Builder searchBuilder = new Search.Builder(query).addIndex("_all").setParameter(Parameters.FROM, 0).setParameter(Parameters.SIZE, RESULT_SIZE);
        allSourceFields.forEach(searchBuilder::addSourceIncludePattern);

        return searchBuilder;
    }

}
