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
    private final Set<String> allSourceFields;
    private final Map<String, IndexAttributes> indexAttributesMap;
    private final String allReferenceCombinedTemplateQuery;
    private final String carrierNumberOnlyCombinedTemplateQuery;
    private final String blNumberOnlyCombinedTemplateQuery;

    @Inject
    public TransactionQueryUtil() {
        this.indexAttributesMap = createIndexAttributes();
        this.allSourceFields = collectAllSourceFields();
        this.allReferenceCombinedTemplateQuery = buildCombinedQueryTemplate(null);
        this.carrierNumberOnlyCombinedTemplateQuery = buildCombinedQueryTemplate(ReferenceType.CarrierBookingReference);
        this.blNumberOnlyCombinedTemplateQuery = buildCombinedQueryTemplate(ReferenceType.BillOfLadingNumber);
    }

    /**
     * Build map of all types used for searching
     * @return Map<String, IndexAttributes>  - Map of type name, type attributes
     */
    private Map<String, IndexAttributes> createIndexAttributes() {
        return Map.of(
                ElasticsearchTypeName.bl.name(), IndexAttributes.getBillOfLadingAttributes(),
                ElasticsearchTypeName.si.name(), IndexAttributes.getShippingInstructionsAttributes(),
                ElasticsearchTypeName.Booking.name(), IndexAttributes.getBookingAttributes());
    }

    /**
     * Get distinct list (set) or attribute names across all types
     * @return Set<String> - Unique list of attribute names
     */
    private Set<String> collectAllSourceFields() {
        return indexAttributesMap
                .values()
                .stream()
                .flatMap(attributes -> attributes.getAttributeNames().stream())
                .collect(Collectors.toSet());
    }

    /**
     * Build a template for Elasticsearch to match carrier, date range, and one or more references
     * There are three types of templates
     * 1. A template to search for carrier, date range and (booking number or bl number references)
     * 2. A template to search for carrier, date range and booking number
     * 3. A template to search for carrier, date range and bl number
     * Each template will contain queries for 3 indices - Booking, SI, BL
     * A template will be updated with specific details from the inbound Container Event
     * Carrier in template will be updated with SCAC from inbound message
     * Booking Number in template will be updated with Carrier Reference Number from inbound message (if provided)
     * BL Number in template will be updated with Bill Of Lading Number from inbound message (if provided)
     * @param includedReference Null for all references. Otherwise, Carrier or BL
     * @return String - String representation of an Elasticsearch Boolean Query
     */
    private String buildCombinedQueryTemplate(ReferenceType includedReference) {
        BoolQueryBuilder query = new BoolQueryBuilder();
        indexAttributesMap
                .values()
                .forEach(indexAttributes -> query.should(buildIndexQueryTemplate(indexAttributes, includedReference)));

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        return searchSourceBuilder
                .query(query)
                .toString();
    }

    /**
     * Builds index specific template for Elasticsearch Boolean Query
     * @param indexAttributes - Access to attribute names for an index
     * @param includedReference - Access to attribute names for an index
     * @return BoolQueryBuilder - An Elasticsearch Boolean Query for a specific index attribute
     */
    private BoolQueryBuilder buildIndexQueryTemplate(IndexAttributes indexAttributes, ReferenceType includedReference) {
        RangeQueryBuilder lastModifiedDateQuery = QueryBuilders
                .rangeQuery(indexAttributes.getAttributeName(IndexAttributes.LAST_MODIFIED_ATTRIBUTE_KEY))
                .gte("now-400d/d")
                .to("now/d");
        MatchPhraseQueryBuilder carrierQuery = QueryBuilders
                .matchPhraseQuery(indexAttributes.getAttributeName(IndexAttributes.CARRIER_ID_ATTRIBUTE_KEY), CARRIER_ID_PARAMETER);

        MatchPhraseQueryBuilder carrierRefQuery = QueryBuilders.matchPhraseQuery(indexAttributes.getAttributeName(ReferenceType.CarrierBookingReference.name()), CARRIER_BOOKING_REF_PARAMETER);
        MatchPhraseQueryBuilder blRefQuery = QueryBuilders.matchPhraseQuery(indexAttributes.getAttributeName(ReferenceType.BillOfLadingNumber.name()), BILL_OF_LADING_REF_PARAMETER);

        BoolQueryBuilder referenceQuery = new BoolQueryBuilder();

        if (ReferenceType.CarrierBookingReference == includedReference) {
            referenceQuery
                    .should(carrierRefQuery);
        } else if (ReferenceType.BillOfLadingNumber == includedReference) {
            referenceQuery
                    .should(blRefQuery);
        } else {
            referenceQuery
                    .should(carrierRefQuery)
                    .should(blRefQuery);
        }

        return new BoolQueryBuilder()
                .must(lastModifiedDateQuery)
                .must(carrierQuery)
                .must(referenceQuery);
    }

    /**
     * Builds a Search.Builder from Template Query, populated with Container Event details
     * @param containerEvent - Container Event containing the carrier booking number or bl reference to be searched
     * @return Search.Builder
     */
    private Search.Builder newSearchBuilder(ContainerEvent containerEvent) {
        String carrierId = containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getInttraCompanyId();
        String carrierBookingNumbers = getReferencesAsString(containerEvent.getContainerEventSubmission().getReferences(), ReferenceType.CarrierBookingReference);
        String billOfLadingReferences = getReferencesAsString(containerEvent.getContainerEventSubmission().getReferences(), ReferenceType.BillOfLadingNumber);
        String query = null;
        if (Strings.isBlank(billOfLadingReferences)) {
            query = carrierNumberOnlyCombinedTemplateQuery
                    .replaceAll(CARRIER_ID_PARAMETER, carrierId)
                    .replaceAll(CARRIER_BOOKING_REF_PARAMETER, carrierBookingNumbers);
        } else if (Strings.isBlank(carrierBookingNumbers)) {
            query = blNumberOnlyCombinedTemplateQuery
                    .replaceAll(CARRIER_ID_PARAMETER, carrierId)
                    .replaceAll(BILL_OF_LADING_REF_PARAMETER, billOfLadingReferences);
        } else {
            query = allReferenceCombinedTemplateQuery
                    .replaceAll(CARRIER_ID_PARAMETER, carrierId)
                    .replaceAll(CARRIER_BOOKING_REF_PARAMETER, carrierBookingNumbers)
                    .replaceAll(BILL_OF_LADING_REF_PARAMETER, billOfLadingReferences);
        }

        log.debug("Query String = {}", query);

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
     * Get comma separate list of references
     * @param inboundContainerEventReferences Set of references from Inbound Container Event to be searched
     * @param referenceType Reference type to collect
     * @return String
     */
    private String getReferencesAsString(Set<Reference> inboundContainerEventReferences,
                                         ReferenceType referenceType) {
        return inboundContainerEventReferences
                .stream()
                .filter(reference -> referenceType == reference.getReferenceType() && !reference.isIgnoreForOutbound())
                .map(Reference::getReferenceValue)
                .collect(Collectors.joining(","));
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

