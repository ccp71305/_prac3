package com.inttra.mercury.visibility.processor.match;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.Reference;
import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchScroll;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.mockito.internal.util.collections.Sets;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class MatchingService {
    private final JestClient jestClient;

    @Inject
    public MatchingService(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public boolean findMatchingTransactions(ContainerEvent containerEvent) throws IOException {
        if (containerEvent == null
                || containerEvent.getContainerEventSubmission() == null
                || containerEvent.getContainerEventSubmission().getReferences() == null
                || containerEvent.getContainerEventSubmission().getReferences().isEmpty()) {
            log.warn("Missing references");
            return false;
        }

        getMatchedTransactions(containerEvent);

        return !((containerEvent.getEnrichedProperties().getMatchedBillOfLadings() == null
                || containerEvent.getEnrichedProperties().getMatchedBillOfLadings().isEmpty())
                && (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() == null
                || containerEvent.getEnrichedProperties().getMatchedShippingInstructions().isEmpty())
                && (containerEvent.getEnrichedProperties().getMatchedBookings() == null
                || containerEvent.getEnrichedProperties().getMatchedBookings().isEmpty()));
    }

    private void getMatchedTransactions(ContainerEvent containerEvent) throws IOException {
        Search referenceSearch = buildReferenceQuery(containerEvent);
        log.debug("Search = {}", referenceSearch.toString());
        JestResult result = jestClient.execute(referenceSearch);
        while (result.getSourceAsStringList().size() != 0) {
            enrichContainerEvent(containerEvent, result);
            String scrollId = result.getJsonObject().get("_scroll_id").getAsString();
            SearchScroll scroll = new SearchScroll.Builder(scrollId, "1m").build();
            result = jestClient.execute(scroll);
        }
    }

    private Search buildReferenceQuery(ContainerEvent containerEvent) {
        ReferenceQueryBuilder query = new ReferenceQueryBuilder();
        containerEvent.getContainerEventSubmission().getReferences().forEach(reference -> {
            ReferenceType referenceType = reference.getReferenceType();
            if (ReferenceType.CarrierBookingReference == referenceType) {
                query.addCarrierRef(reference.getReferenceValue());
            } else if (ReferenceType.BillOfLadingNumber == referenceType) {
                query.addBillOfLadingRef(reference.getReferenceValue());
            } else {
                log.warn("Unknown reference type {}", referenceType);
            }
        });

        String carrierId = containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getInttraCompanyId();
        BoolQueryBuilder combinedQuery = query.buildSearchQuery(carrierId);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String queryString = searchSourceBuilder
                .query(combinedQuery)
                .toString();
        Search.Builder search = new Search.Builder(queryString)
                .addIndex("*")
                .setParameter(Parameters.SCROLL, "1m")
                .setParameter(Parameters.FROM, 0)
                .setParameter(Parameters.SIZE, 10000);
        return search.build();
    }

    private void enrichContainerEvent(ContainerEvent containerEvent, JestResult result) throws IOException {
        Map<String, Object> results = Json.fromJsonArrayString(result.getJsonString(), new TypeReference<Map<String, Object>>() {});
        Map<String, Object> hitResults = (Map<String, Object>)results.getOrDefault("hits", Collections.emptyMap());
        List<Map<String, Object>> hits = (List<Map<String, Object>>)hitResults.getOrDefault("hits", Collections.emptyList());
        Set<String> companyIds = new HashSet<>();
        Set<Reference> references = new HashSet<>();
        hits.forEach(hit -> {
            String indexType = (String) hit.get("_type");
            Map<String, Object> source = (Map<String, Object>) hit.get("_source");
            if (source != null) {
                addReference(indexType, source, ReferenceType.CarrierBookingReference, references);
                addReference(indexType, source, ReferenceType.BillOfLadingNumber, references);
                addReference(indexType, source, ReferenceType.PurchaseOrderNumber, references);
                addReference(indexType, source, ReferenceType.ContractPartyReferenceNumber, references);
                addReference(indexType, source, ReferenceType.ConsigneeReferenceNumber, references);
                addReference(indexType, source, ReferenceType.ShipperReferenceNumber, references);
                addReference(indexType, source, ReferenceType.FreightForwarderRefNumber, references);
                addReference(indexType, source, ReferenceType.ShipmentID, references);
                addInttraReference(indexType, source, containerEvent);
                addCompanyId(indexType, source, companyIds);
            }
        });

        if (containerEvent.getEnrichedProperties().getRecipientCompanyIds() == null) {
            containerEvent.getEnrichedProperties().setRecipientCompanyIds(new HashSet<>(companyIds));
        } else {
            containerEvent.getEnrichedProperties().getRecipientCompanyIds().addAll(companyIds);
        }
        if (containerEvent.getEnrichedProperties().getMatchedReferences() == null) {
            containerEvent.getEnrichedProperties().setMatchedReferences(new HashSet<>(references));
        } else {
            containerEvent.getEnrichedProperties().getMatchedReferences().addAll(references);
        }
    }

    private void addReference(String indexType, Map<String, Object> source, ReferenceType referenceType, Set<Reference> references) {
        String key = getKey(indexType, referenceType);
        Object value;
        if ( key != null && ( (value = source.get(key)) != null)) {
            if (value instanceof String) {
                references.add(new Reference(referenceType, (String) value));
            } else {
                references.addAll(((List<String>)value)
                        .stream()
                        .map(_value -> {return new Reference(referenceType, _value);} )
                        .collect(Collectors.toSet())
                );
            }
        }
    }

    private String getKey(String indexType, ReferenceType referenceType) {
        String key = null;
        switch(referenceType) {
            case CarrierBookingReference:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "carrierReferenceNumber";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "carrierBookingNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "carrierBookingNumbers";
                }
                break;
            case BillOfLadingNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "billOfLadingNumbers";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "blReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "blReferenceNumbers";
                }
                break;
            case PurchaseOrderNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "purchaseOrderNumbers";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "purchaseOrderNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "purchaseOrderNumbers";
                }
                break;
            case ContractPartyReferenceNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "contractPartyReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "contractPartyReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "contractPartyReferenceNumbers";
                }
                break;
            case ConsigneeReferenceNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "consigneeReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "consigneeReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "consigneeReferenceNumbers";
                }
                break;
            case ShipperReferenceNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "shipperReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "shipperReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "shipperReferenceNumbers";
                }
                break;
            case FreightForwarderRefNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "forwarderReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "forwarderReferenceNumbers";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "forwarderReferenceNumbers";
                }
                break;
            case INTTRAReferenceNumber:
                if (indexType.equalsIgnoreCase(BK_INDEX)) {
                    key = "inttraReferenceNumber";
                } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                    key = "inttraReferenceNumber";
                } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                    key = "inttraReferenceNumber";
                }
                break;
            case ShipmentID:
                break;
            default:
                break;
        }
        return key;
    }

    private void addInttraReference(String indexType, Map<String, Object> source, ContainerEvent containerEvent) {
        String key = getKey(indexType, ReferenceType.INTTRAReferenceNumber);
        Object value;
        if ( key != null && ( (value = source.get(key)) != null)) {
            if (indexType.equalsIgnoreCase(BK_INDEX)) {
                if (containerEvent.getEnrichedProperties().getMatchedBookings() == null) {
                    containerEvent.getEnrichedProperties().setMatchedBookings(Sets.newSet((String)value));
                } else {
                    containerEvent.getEnrichedProperties().getMatchedBookings().add((String) value);
                }
            } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
                if (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() == null) {
                    containerEvent.getEnrichedProperties().setMatchedShippingInstructions(Sets.newSet((String)value));
                } else {
                    containerEvent.getEnrichedProperties().getMatchedShippingInstructions().add((String) value);
                }
            } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
                if (containerEvent.getEnrichedProperties().getMatchedBillOfLadings() == null) {
                    containerEvent.getEnrichedProperties().setMatchedBillOfLadings(Sets.newSet((String)value));
                } else {
                    containerEvent.getEnrichedProperties().getMatchedBillOfLadings().add((String) value);
                }
            }
        }
    }

    private void addCompanyId(String indexType, Map<String, Object> source, Set<String> companyIds) {
        String key = null;
        if (indexType.equalsIgnoreCase(BK_INDEX)) {
            key = "companyIds";
        } else if (indexType.equalsIgnoreCase(SI_INDEX)) {
            key = "companyIds";
        } else if (indexType.equalsIgnoreCase(BL_INDEX)) {
            key = "companyIds";
        }

        if (key != null && source.containsKey(key)) {
            companyIds.addAll( (List<String>)source.get(key)  );
        }
    }
}
