package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Singleton
public class TransactionSearchService {
    private final static String SCROLL_TIMEOUT = "1m";
    private final JestClient jestClient;
    private final TransactionSearchUtil transactionSearchUtil;

    @Inject
    public TransactionSearchService(JestClient jestClient,
                                    TransactionSearchUtil transactionSearchUtil) {
        this.jestClient = jestClient;
        this.transactionSearchUtil = transactionSearchUtil;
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
        String matchedTransactions = getMatchedTransactions(containerEvent);
        if (Strings.isNullOrEmpty(matchedTransactions)) {
            return false;
        } else {
            log.info("Successfully matched container event Id {} to {}", containerEvent.getHashKey(), matchedTransactions);
            setContainerEventBookingInttraReference(containerEvent);
            setContainerEventShippingInstructionsInttraReference(containerEvent);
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

    private void setContainerEventBookingInttraReference(ContainerEvent containerEvent) {
        if (containerEvent.getEnrichedProperties().getMatchedBookings() != null) {
            containerEvent.setBkInttraReferenceNumber(
                    containerEvent
                            .getEnrichedProperties()
                            .getMatchedBookings()
                            .stream()
                            .map(MatchedBooking::getBookingNumber)
                            .findFirst()
                            .orElse(null)
            );
        }
    }

    private void setContainerEventShippingInstructionsInttraReference(ContainerEvent containerEvent) {
        if (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null) {
            containerEvent.setSiInttraReferenceNumber(
                    containerEvent
                            .getEnrichedProperties()
                            .getMatchedShippingInstructions()
                            .stream()
                            .findFirst()
                            .orElse(null)
            );
        }
    }

    private String getMatchedTransactions(ContainerEvent containerEvent) throws IOException {
        Search referenceSearch = transactionSearchUtil.buildSearch(containerEvent);
        if (referenceSearch == null) {
            log.warn("No references were found. Did not build search query");
            return null;
        }

        log.debug("Search = {}", referenceSearch);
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

        return String.join("",
                        (containerEvent.getEnrichedProperties().getMatchedBookings() != null &&
                                containerEvent.getEnrichedProperties().getMatchedBookings().size() > 0)
                                ? "Booking," : "",
                        (containerEvent.getEnrichedProperties().getMatchedShippingInstructions() != null &&
                                containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size() > 0)
                                ? "Shipping Instructions," : "",
                        (containerEvent.getEnrichedProperties().getMatchedBillOfLadings() != null &&
                                containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size() > 0)
                                ? "Bill Of Lading," : "")
                .replaceAll(",$","");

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

    private void enrichContainerEvent(ContainerEventEnrichedProperties enrichedProperties, JestResult result) throws IOException {
        Map<String, Object> results = Json.fromJsonArrayString(result.getJsonString(), new TypeReference<Map<String, Object>>() {});
        Map<String, Object> hitResults = (Map<String, Object>)results.getOrDefault(IndexAttributes.HITS, Collections.emptyMap());
        List<Map<String, Object>> hits = (List<Map<String, Object>>)hitResults.getOrDefault(IndexAttributes.HITS, Collections.emptyList());

        hits.forEach(hit -> {
            String type = (String)hit.get(IndexAttributes.TYPE_ATTRIBUTE);
            Map<String, Object> source = (Map<String, Object>) hit.get(IndexAttributes.SOURCE);
            if (source != null) {
                addReference(type, source, ReferenceType.CarrierBookingReference, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.BillOfLadingNumber, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.PurchaseOrderNumber, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.ContractPartyReferenceNumber, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.ConsigneeReferenceNumber, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.ShipperReferenceNumber, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.FreightForwarderRefNumber, enrichedProperties.getMatchedReferences());
                addReference(type, source, ReferenceType.ShipmentID, enrichedProperties.getMatchedReferences());
                addInttraReference(type, source, enrichedProperties);
                addCompanyId(type, source, enrichedProperties.getRecipientCompanyIds());
            }
        });
    }

    private void addReference(String type, Map<String, Object> source, ReferenceType referenceType, Set<Reference> references) {
        String referenceAttribute = transactionSearchUtil.getAttributeNameByReferenceType(type, referenceType);
        Object referenceValue;
        if ( referenceAttribute != null && ( (referenceValue = source.get(referenceAttribute)) != null)) {
            if (referenceValue instanceof String) {
                references.add(new Reference(referenceType, (String) referenceValue, false));
            } else if (referenceValue instanceof List) {
                ((List<String>)referenceValue)
                        .forEach(value -> references.add(new Reference(referenceType, value, false)));
            } else {
                log.warn("Unknown value type {}. Did not add references", referenceValue.getClass().getName());
            }
        }
    }

    private void addInttraReference(String type, Map<String, Object> source, ContainerEventEnrichedProperties enrichedProperties) {
        String referenceAttribute = transactionSearchUtil.getAttributeNameByReferenceType(type, ReferenceType.INTTRAReferenceNumber);
        Object value;
        if ( referenceAttribute != null && ( (value = source.get(referenceAttribute)) != null)) {
            if (transactionSearchUtil.isBookingType(type)) {
                MatchedBooking matchedBooking = MatchedBooking.builder()
                        .bookingNumber((String) value)
                        .nonInttraBooking((Boolean)source.getOrDefault("nonInttraBooking", Boolean.FALSE))
                        .build();
                enrichedProperties.getMatchedBookings().add(matchedBooking);
            } else if (transactionSearchUtil.isShippingInstructions(type)) {
                enrichedProperties.getMatchedShippingInstructions().add((String) value);
            } else if (transactionSearchUtil.isBillOfLading(type)) {
                enrichedProperties.getMatchedBillOfLadings().add((String) value);
            } else {
                log.warn("Did not add INTTRA Reference {}, UNKNOWN INDEX {}", value, type);
            }
        }
    }

    private void addCompanyId(String type, Map<String, Object> source, Set<String> companyIds) {
        String companyIdListAttribute = transactionSearchUtil.getAttributeName(type, IndexAttributes.COMPANY_ID_LIST_ATTRIBUTE_KEY);
        List<String> value;
        if (companyIdListAttribute != null && (value = (List<String>)source.get(companyIdListAttribute)) != null) {
            companyIds.addAll( value );
        }
    }
}
