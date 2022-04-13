package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.model.ElasticsearchTypeName;
import io.searchbox.core.MultiSearch;
import io.searchbox.core.Search;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchPhraseQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class TransactionQueryUtil {
    public static final String CARRIER_ID_PARAMETER = "<<carrierId>>";
    public static final String CARRIER_BOOKING_REF_PARAMETER = "<<carrierBkNumList>>";
    public static final String BILL_OF_LADING_REF_PARAMETER = "<<blReferenceList>>";
    public static final int RESULT_SIZE = 10000;
    public static final String SCROLL_TIMEOUT = "1m";
    // Elasticsearch Attributes Per Index
    public static final Map<String, IndexAttributes> indexAttributesMap = Map.of(
            ElasticsearchTypeName.bl.name(), IndexAttributes.getBillOfLadingAttributes(),
            ElasticsearchTypeName.si.name(), IndexAttributes.getShippingInstructionsAttributes(),
            ElasticsearchTypeName.Booking.name(), IndexAttributes.getBookingAttributes()
    );
    // Merged set of source fields from all Elasticsearch indices
    public static final Set<String> allSourceFields = indexAttributesMap
            .values()
            .stream()
            .flatMap(attributes -> attributes.getAttributeNames().stream())
            .collect(Collectors.toSet());


    @Inject
    public TransactionQueryUtil() {
    }

    /**
     * Build index specific query for given Container event
     * @param indexAttributes - Attribute names for an index
     * @param containerEvent - Inbound message
     * @return BoolQueryBuilder - An Elasticsearch Boolean Query for a specific index
     */
    private BoolQueryBuilder buildIndexQuery(String indexType, IndexAttributes indexAttributes, ContainerEvent containerEvent) {
        BoolQueryBuilder indexQuery = new BoolQueryBuilder();

        // Index name
        indexQuery.must(QueryBuilders.termQuery(IndexAttributes.TYPE_ATTRIBUTE, indexType));

        // Date Range
        indexQuery.must(QueryBuilders
                .rangeQuery(indexAttributes.getAttributeName(IndexAttributes.LAST_MODIFIED_ATTRIBUTE_KEY))
                .gte("now-400d/d")
                .to("now/d"));

        // Carrier
        indexQuery.must(QueryBuilders
                .matchPhraseQuery(indexAttributes.getAttributeName(IndexAttributes.CARRIER_ID_ATTRIBUTE_KEY),
                        containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getInttraCompanyId()));

        // References
        containerEvent.getContainerEventSubmission()
                .getReferences()
                .stream()
                .filter(reference -> !reference.isIgnoreForOutbound() && Strings.isNotBlank(reference.getReferenceValue()))
                .forEach(reference -> {
                    String attributeName = indexAttributes.getAttributeName(reference.getReferenceType().name());
                    if (attributeName != null) {
                        indexQuery.should(QueryBuilders.matchPhraseQuery(attributeName,reference.getReferenceValue()));
                    }
                });

        // At least one reference must be found
        indexQuery.minimumShouldMatch(1);
        return indexQuery;
    }

    /**
     * Build a Search.Builder for the given Container Event, for each searchable index
     * @param containerEvent - Container Event containing the carrier booking number or bl reference to be searched
     * @return Search.Builder
     */
    private Search.Builder newSearchBuilder(ContainerEvent containerEvent) {
        BoolQueryBuilder combinedQuery = new BoolQueryBuilder();

        // Create query for each searchable index
        indexAttributesMap.forEach((index, attributes) -> combinedQuery.should(buildIndexQuery(index, attributes, containerEvent)));

        // At least one index must return a match
        combinedQuery.minimumShouldMatch(1);

        // Convert combined query ro string
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String query = searchSourceBuilder.query(combinedQuery).toString();

        // Limit size and returned fields for Elasticsearch Query
        Search.Builder searchBuilder = new Search.Builder(query)
                .addIndex("_all")
                .setParameter(Parameters.FROM, 0)
                .setParameter(Parameters.SIZE, RESULT_SIZE);
        allSourceFields.forEach(searchBuilder::addSourceIncludePattern);

        return searchBuilder;
    }

    /**
     * Builds a Search request from Template Query, populated with Container Event details
     * @param containerEvent - Container Event containing the carrier booking number or bl reference to be searched
     * @return Search - Elasticsearch Search, returns null if there are no references
     */
    public Search buildSearch(ContainerEvent containerEvent) {
        if (isInvalid(containerEvent)) {
            throw new IllegalArgumentException("Container event is invalid");
        }

        Search.Builder searchBuilder = newSearchBuilder(containerEvent);
        searchBuilder.setParameter(Parameters.SCROLL, SCROLL_TIMEOUT);
        return searchBuilder.build();
    }

    private boolean isInvalid(ContainerEvent containerEvent) {
        return containerEvent == null ||
               containerEvent.getEnrichedProperties() == null ||
               containerEvent.getEnrichedProperties().getCarrierNetworkParticipant() == null ||
               containerEvent.getContainerEventSubmission() == null ||
               containerEvent.getContainerEventSubmission().getReferences() == null ||
               !(containerEvent.getContainerEventSubmission().getReferences().stream().anyMatch(ref-> ref.getReferenceType() == ReferenceType.CarrierBookingReference) ||
               containerEvent.getContainerEventSubmission().getReferences().stream().anyMatch(ref-> ref.getReferenceType() == ReferenceType.BillOfLadingNumber));
    }
    /**
     * Builds a Search request containing multiple Search Queries (one for each Container Event)
     * @param containerEvents - List of Container Event transactions, which have carrier and bl references to be found in ES
     * @return MultiSearch - Multisearch request
     */
    public MultiSearch buildMultiSearch(List<ContainerEvent> containerEvents) {
        if (containerEvents == null || containerEvents.isEmpty() || containerEvents.stream().anyMatch(this::isInvalid)) {
            throw new IllegalArgumentException("Invalid list of containerEvents");
        }
        Collection<Search> searchCollection = containerEvents
                .stream()
                .map(containerEvent -> newSearchBuilder(containerEvent).build())
                .collect(Collectors.toList());
        return new MultiSearch.Builder(searchCollection).build();
    }

    /**
     * Get type specific attribute name for a Reference
     * @param indexType Name of type used by the index
     * @param referenceType Reference type
     * @return Attribute name in this type, for this reference type
     */
    public String getAttributeNameByReferenceType(String indexType, ReferenceType referenceType) {
        return getAttributeName(indexType, referenceType.name());
    }

    /**
     * Get type specific attribute name for the business context (key)
     * The Bill of Lading Reference context has a key value of "BillOfLadingNumber"
     * The mapping for the Booking type is "BillOfLadingNumber" -> "billOfLadingNumbers"
     * The mapping for the si type is "BillOfLadingNumber" -> "blReferenceNumbers"
     * @param indexType Name of type used by the index
     * @param attributeKey - Business context name
     * @return Attribute name in this type, for this context
     */
    public String getAttributeName(String indexType, String attributeKey) {
        IndexAttributes attributes = indexAttributesMap.get(indexType);
        if (attributes != null) {
            return attributes.getAttributeName(attributeKey);
        } else {
            return null;
        }
    }

    public boolean isBookingType(String indexType) {
        return ElasticsearchTypeName.Booking.name().equals(indexType);
    }

    public boolean isShippingInstructions(String indexType) {
        return ElasticsearchTypeName.si.name().equals(indexType);
    }

    public boolean isBillOfLading(String indexType) {
        return ElasticsearchTypeName.bl.name().equals(indexType);
    }
}

