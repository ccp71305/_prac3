package com.inttra.mercury.visibility.common.processor.matcher;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.processor.matcher.model.ElasticsearchFields;
import com.inttra.mercury.visibility.common.processor.matcher.model.ElasticsearchTypeName;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class TransactionSearchService {
    private final static int RESULT_SIZE = 10000;
    private final static String SCROLL_TIMEOUT = "1m";
    private final JestClient jestClient;
    private final Map<ElasticsearchTypeName, ElasticsearchFields> fieldsMap = Map.of(
            ElasticsearchTypeName.Booking, ElasticsearchFields.getFields(ElasticsearchTypeName.Booking),
            ElasticsearchTypeName.si, ElasticsearchFields.getFields(ElasticsearchTypeName.si),
            ElasticsearchTypeName.bl, ElasticsearchFields.getFields(ElasticsearchTypeName.bl)
    );

    @Inject
    public TransactionSearchService(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public boolean findMatchingTransactions(ContainerEvent containerEvent) throws IOException {
        if (containerEvent == null
                || containerEvent.getContainerEventSubmission() == null
                || containerEvent.getContainerEventSubmission().getReferences() == null
                || containerEvent.getContainerEventSubmission().getReferences().isEmpty()) {
            log.warn("Missing references");
            return false;
        } else if (containerEvent.getEnrichedProperties() == null) {
            log.warn("Missing enrichment properties");
            return false;
        }
        initializeEnrichmentFields(containerEvent.getEnrichedProperties());

        getMatchedTransactions(containerEvent);

        containerEvent.setBkInttraReferenceNumber(containerEvent.getEnrichedProperties().getMatchedBookings() != null
                ? containerEvent.getEnrichedProperties().getMatchedBookings()
                        .stream()
                        .map(MatchedBooking::getBookingNumber)
                        .findFirst()
                        .orElse(null)
                : null);

        containerEvent.setSiInttraReferenceNumber(containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null
                ? containerEvent.getEnrichedProperties().getMatchedShippingInstructions()
                .stream()
                .findFirst()
                .orElse(null)
                : null);

        if ( ((containerEvent.getEnrichedProperties().getMatchedBillOfLadings() == null
                || containerEvent.getEnrichedProperties().getMatchedBillOfLadings().isEmpty())
                && (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() == null
                || containerEvent.getEnrichedProperties().getMatchedShippingInstructions().isEmpty())
                && (containerEvent.getEnrichedProperties().getMatchedBookings() == null
                || containerEvent.getEnrichedProperties().getMatchedBookings().isEmpty())) ) {
            return false;
        } else {
            String matchedTransactions = String.join("",
                            (containerEvent.getEnrichedProperties().getMatchedBookings() != null &&
                                    containerEvent.getEnrichedProperties().getMatchedBookings().size() > 0) ? "Booking, " : "",
                            (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null &&
                                    containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size() > 0) ? "Shipping Instructions, " : "",
                            (containerEvent.getEnrichedProperties().getMatchedBillOfLadings() != null &&
                                    containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size() > 0) ? "Bill Of Lading, " : "")
                    .replaceAll("..$", "");
            log.info("Successfully matched container event Id {} to {}", containerEvent.getHashKey(), matchedTransactions);
            return true;
        }
    }

    private void initializeEnrichmentFields(ContainerEventEnrichedProperties enrichedProperties) {
        if (enrichedProperties.getRecipientCompanyIds() == null) {
            enrichedProperties.setRecipientCompanyIds(new HashSet<>());
        }

        if (enrichedProperties.getMatchedBookings() == null) {
            enrichedProperties.setMatchedBookings(new HashSet<>());
        }

        if (enrichedProperties.getMatchedShippingInstructions() == null) {
            enrichedProperties.setMatchedShippingInstructions(new HashSet<>());
        }

        if (enrichedProperties.getMatchedBillOfLadings() == null) {
            enrichedProperties.setMatchedBillOfLadings(new HashSet<>());
        }

        if (enrichedProperties.getMatchedReferences() == null) {
            enrichedProperties.setMatchedReferences(new HashSet<>());
        }
    }

    private void getMatchedTransactions(ContainerEvent containerEvent) throws IOException {
        Search referenceSearch;
        if ((referenceSearch = buildReferenceQuery(containerEvent)) == null) {
            log.warn("Search query was not built. Did not perform a search");
            return;
        }

        log.debug("Search Build Headers = {}", referenceSearch.getHeaders());
        log.debug("Search Build URI = {}", referenceSearch.getURI());
        JestResult result = getElasticsearchResults(referenceSearch);
        while (result != null &&
                result.getSourceAsStringList() != null &&
                result.getSourceAsStringList().size() != 0) {
            enrichContainerEvent(containerEvent.getEnrichedProperties(), result);
            String scrollId = result.getJsonObject().get("_scroll_id").getAsString();

            TransactionScrollSearch scroll = new TransactionScrollSearch.Builder(scrollId, SCROLL_TIMEOUT).build();
            log.debug("Scroll search for ID {} - {} is {}", scrollId.length(), scrollId, scroll);
            result = getElasticsearchResults(scroll);
        }
    }

    private JestResult getElasticsearchResults(Action<?> request) {
        JestResult result = null;
        try {
            result =  jestClient.execute(request);
            if (result != null) {
                log.debug("Result = {}", result.getSourceAsString());
                log.debug("Response code = {}, error message = {}", result.getResponseCode(), result.getErrorMessage());
                if (result.getResponseCode() != 200) {
                    throw new Exception(String.format("Elasticsearch request failed with response code %s, %s", result.getResponseCode(), result.getErrorMessage()));
                }
            } else {
                log.debug("Result is null");
            }
        } catch (Exception e) {
            log.error("Failed to execute search", e);
            result = null;
        }
        return result;
    }

    private Search buildReferenceQuery(ContainerEvent containerEvent) {
        ReferenceQueryBuilder query = new ReferenceQueryBuilder();
        containerEvent.getContainerEventSubmission().getReferences().forEach(reference -> {
            if (!reference.isIgnoreForOutbound()) {
                ReferenceType referenceType = reference.getReferenceType();
                if (ReferenceType.CarrierBookingReference == referenceType) {
                    query.addCarrierRef(reference.getReferenceValue());
                } else if (ReferenceType.BillOfLadingNumber == referenceType) {
                    query.addBillOfLadingRef(reference.getReferenceValue());
                } else {
                    log.warn("Unknown reference type {}", referenceType);
                }
            }
        });
        if (!query.hasReferences()) {
            log.warn("No references were found. Did not build search query");
            return null;
        }
        String carrierId = containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getInttraCompanyId();
        BoolQueryBuilder combinedQuery = query.buildSearchQuery(carrierId);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String queryString = searchSourceBuilder
                .query(combinedQuery)
                .toString();
        log.debug("queryString = {}", queryString);
        Search.Builder search = new Search.Builder(queryString)
                .addIndex("_all")
                .setParameter(Parameters.SCROLL, SCROLL_TIMEOUT)
                .setParameter(Parameters.FROM, 0)
                .setParameter(Parameters.SIZE, RESULT_SIZE);
        return search.build();
    }

    private void enrichContainerEvent(ContainerEventEnrichedProperties enrichedProperties, JestResult result) throws IOException {
        Map<String, Object> results = Json.fromJsonArrayString(result.getJsonString(), new TypeReference<Map<String, Object>>() {});
        Map<String, Object> hitResults = (Map<String, Object>)results.getOrDefault("hits", Collections.emptyMap());
        List<Map<String, Object>> hits = (List<Map<String, Object>>)hitResults.getOrDefault("hits", Collections.emptyList());
        Set<String> companyIds = new HashSet<>();
        Set<Reference> references = new HashSet<>();

        hits.forEach(hit -> {
            ElasticsearchTypeName index = ElasticsearchTypeName.valueOf((String) hit.get("_type"));
            Map<String, Object> source = (Map<String, Object>) hit.get("_source");
            if (source != null) {
                addReference(index, source, ReferenceType.CarrierBookingReference, references);
                addReference(index, source, ReferenceType.BillOfLadingNumber, references);
                addReference(index, source, ReferenceType.PurchaseOrderNumber, references);
                addReference(index, source, ReferenceType.ContractPartyReferenceNumber, references);
                addReference(index, source, ReferenceType.ConsigneeReferenceNumber, references);
                addReference(index, source, ReferenceType.ShipperReferenceNumber, references);
                addReference(index, source, ReferenceType.FreightForwarderRefNumber, references);
                addReference(index, source, ReferenceType.ShipmentID, references);
                addInttraReference(index, source, enrichedProperties);
                addCompanyId(index, source, companyIds);
            }
        });

        enrichedProperties.getRecipientCompanyIds().addAll(companyIds);
        enrichedProperties.getMatchedReferences().addAll(references);
    }

    private void addReference(ElasticsearchTypeName index, Map<String, Object> source, ReferenceType referenceType, Set<Reference> references) {
        String key = fieldsMap.get(index).getReference(referenceType);
        Object value;
        if ( key != null && ( (value = source.get(key)) != null)) {
            if (value instanceof String) {
                references.add(new Reference(referenceType, (String) value, false));
            } else if (value instanceof List) {
                references.addAll(((List<String>)value)
                        .stream()
                        .map(_value -> {return new Reference(referenceType, _value, false);} )
                        .collect(Collectors.toSet())
                );
            } else {
                log.warn("Unknown value type {}. Did not add references", value.getClass().getName());
            }
        }
    }

    private void addInttraReference(ElasticsearchTypeName index, Map<String, Object> source, ContainerEventEnrichedProperties enrichedProperties) {
        String key = fieldsMap.get(index).getReference(ReferenceType.INTTRAReferenceNumber);
        Object value;
        if ( key != null && ( (value = source.get(key)) != null)) {
            if (index == ElasticsearchTypeName.Booking) {
                MatchedBooking matchedBooking = MatchedBooking.builder()
                        .bookingNumber((String) value)
                        .nonInttraBooking((Boolean)source.getOrDefault("nonInttraBooking", Boolean.FALSE))
                        .build();
                enrichedProperties.getMatchedBookings().add(matchedBooking);
            } else if (index == ElasticsearchTypeName.si) {
                enrichedProperties.getMatchedShippingInstructions().add((String) value);
            } else if (index == ElasticsearchTypeName.bl) {
                enrichedProperties.getMatchedBillOfLadings().add((String) value);
            }
        }
    }

    private void addCompanyId(ElasticsearchTypeName index, Map<String, Object> source, Set<String> companyIds) {
        String key = fieldsMap.get(index).getCompanyIds();
        if (key != null && source.get(key) != null) {
            companyIds.addAll( (List<String>)source.get(key)  );
        }
    }
}
