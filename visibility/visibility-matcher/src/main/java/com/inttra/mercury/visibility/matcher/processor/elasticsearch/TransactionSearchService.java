package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.booking.BookingService;
import com.inttra.mercury.visibility.common.model.booking.BookingDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty;
import com.inttra.mercury.visibility.common.processor.exception.RecoverableException;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.MultiSearch;
import io.searchbox.core.Search;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class TransactionSearchService {
    private final TypeReference<Map<String, List<Map<String, Object>>>> MULTI_SEARCH_RESULT_TYPE = new TypeReference<Map<String, List<Map<String, Object>>>>() {};
    private final TypeReference<Map<String, Object>> SINGLE_SEARCH_RESULT_TYPE = new TypeReference<Map<String, Object>>() {};
    private final JestClient jestClient;
    private final TransactionQueryUtil transactionQueryUtil;
    private final BookingService bookingService;

    @Inject
    public TransactionSearchService(JestClient jestClient,
                                    TransactionQueryUtil transactionQueryUtil, BookingService bookingService) {
        this.jestClient = jestClient;
        this.transactionQueryUtil = transactionQueryUtil;
        this.bookingService = bookingService;
    }

    public boolean findMatchingTransactions(ContainerEvent containerEvent) {
        if (isInvalid(containerEvent)) {
            throw new IllegalArgumentException("Container Event is invalid");
        }
        initializeEnrichmentFields(containerEvent.getEnrichedProperties());
        Search referenceSearch = transactionQueryUtil.buildSearch(containerEvent);
        JestResult result = getElasticsearchResults(referenceSearch);
        Map<String, Object> resultsAsMap = getResultAsMap(result.getJsonString(), SINGLE_SEARCH_RESULT_TYPE);
        return updateContainerEventFromElasticSearchResults(containerEvent, resultsAsMap);
    }

    public void bulkMatchTransactions(List<ContainerEvent> containerEvents) {
        if (containerEvents == null || containerEvents.isEmpty() || containerEvents.parallelStream().anyMatch(this::isInvalid)) {
            throw new IllegalArgumentException("Container Event list is invalid");
        }
        containerEvents.parallelStream().forEach(containerEvent -> initializeEnrichmentFields(containerEvent.getEnrichedProperties()));
        MultiSearch buildMultiSearch = transactionQueryUtil.buildMultiSearch(containerEvents);
        JestResult result = getElasticsearchResults(buildMultiSearch);
        Map<String, List<Map<String, Object>>> resultsAsMap = getResultAsMap(result.getJsonString(), MULTI_SEARCH_RESULT_TYPE);
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            List<Map<String, Object>> responses = resultsAsMap.getOrDefault("responses", Collections.emptyList());
            for (int i = 0; i < responses.size(); i++) {
                ContainerEvent containerEvent = containerEvents.get(i);
                updateContainerEventFromElasticSearchResults(containerEvent, responses.get(i));            }
        }
    }

    private boolean isInvalid(ContainerEvent containerEvent) {
        return containerEvent == null
                || containerEvent.getContainerEventSubmission() == null
                || containerEvent.getContainerEventSubmission().getReferences() == null
                || containerEvent.getContainerEventSubmission().getReferences().isEmpty()
                || containerEvent.getEnrichedProperties() == null;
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

    private JestResult getElasticsearchResults(Action<?> request) {
        JestResult result = null;
        try {
            result = jestClient.execute(request);
            if (result != null) {
                log.debug("Response code = {}, error message = {}, json result = {}", result.getResponseCode(), result.getErrorMessage(), result.getJsonString());
                if (result.getResponseCode() != 200) {
                    if (result.getResponseCode() == 429) {
                         throw new RecoverableException("Elastic search failed due to too many requests");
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
        }
        catch (Exception e) {
            log.error("Failed to execute search", e);
            result = null;
        }
        return result;
    }

    private <T> T getResultAsMap(String sourceString, TypeReference<T> typeReference) {
        return (StringUtils.isBlank(sourceString))
                ? null
                : JsonSupport.fromJsonArrayString(sourceString, typeReference);
    }

    private boolean updateContainerEventFromElasticSearchResults(ContainerEvent containerEvent, Map<String, Object> resultsAsMap) {
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            enrichContainerEvent(containerEvent.getEnrichedProperties(), resultsAsMap);
            String matchedProducts = listMatchedProducts(containerEvent);
            if (StringUtils.isNotBlank(matchedProducts)) {
                log.info("Successfully matched container event Id {} to {}", containerEvent.getHashKey(), matchedProducts);
                setContainerEventBookingInttraReference(containerEvent);
                setContainerEventShippingInstructionsInttraReference(containerEvent);
                return true;
            }
        }
        return false;
    }

    private void enrichContainerEvent(ContainerEventEnrichedProperties enrichedProperties, Map<String, Object> results) {
        Map<String, Object> hitResults = (Map<String, Object>) results.getOrDefault(IndexAttributes.HITS, Collections.emptyMap());
        List<Map<String, Object>> hits = (List<Map<String, Object>>) hitResults.getOrDefault(IndexAttributes.HITS, Collections.emptyList());

        hits.forEach(hit -> {
            String type = (String) hit.get(IndexAttributes.TYPE_ATTRIBUTE);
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
        String referenceAttribute = transactionQueryUtil.getAttributeNameByReferenceType(type, referenceType);
        Object referenceValue;
        if (referenceAttribute != null && ((referenceValue = source.get(referenceAttribute)) != null)) {
            if (referenceValue instanceof String) {
                references.add(new Reference(referenceType, (String) referenceValue, false));
            } else if (referenceValue instanceof List) {
                ((List<String>) referenceValue)
                        .forEach(value -> references.add(new Reference(referenceType, value, false)));
            } else {
                log.warn("Unknown value type {}. Did not add references", referenceValue.getClass().getName());
            }
        }
    }

    private void addInttraReference(String type, Map<String, Object> source, ContainerEventEnrichedProperties enrichedProperties) {
        String referenceAttribute = transactionQueryUtil.getAttributeNameByReferenceType(type, ReferenceType.INTTRAReferenceNumber);
        Object value;
        if (referenceAttribute != null && ((value = source.get(referenceAttribute)) != null)) {
            if (transactionQueryUtil.isBookingType(type)) {
                String nonInttraBookingAttribute = transactionQueryUtil.getAttributeName(type, IndexAttributes.NON_INTTRA_BOOKING_ATTRIBUTE_KEY);
                Optional<List<BookingDetail>> details = bookingService.getBookingByInttraRef(String.valueOf(value));
                Set<TransactionParty> bookingParties = details.map(TransactionSearchService::getTransactionParties).orElse(Collections.emptySet());
                MatchedBooking matchedBooking = MatchedBooking.builder()
                        .bookingNumber((String) value)
                        .nonInttraBooking((Boolean) source.getOrDefault(nonInttraBookingAttribute, Boolean.FALSE))
                        .bookingParties(bookingParties)
                        .build();
                enrichedProperties.getMatchedBookings().add(matchedBooking);
            } else if (transactionQueryUtil.isShippingInstructions(type)) {
                enrichedProperties.getMatchedShippingInstructions().add((String) value);
            } else if (transactionQueryUtil.isBillOfLading(type)) {
                enrichedProperties.getMatchedBillOfLadings().add((String) value);
            } else {
                log.warn("Did not add INTTRA Reference {}, UNKNOWN INDEX {}", value, type);
            }
        }
    }

    private static Set<TransactionParty> getTransactionParties(List<BookingDetail> details){
        Set<TransactionParty> transactionParties = new HashSet<>();
        if (details != null && !details.isEmpty()) {
            List<com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty> bkParties;

            if(details.get(0).getCoreBooking())
            {
                bkParties = calcAllHeaderParties(details);
            }
            else {
                bkParties = calcAllHeaderPartiesFromEnrichedAttributes(details);
            }
            transactionParties = bkParties.stream().map(party -> TransactionParty.builder()
                    .partyRole(party.getPartyRole())
                    .partyAlias(party.getPartyAlias())
                    .partyINTTRACompanyId(party.getPartyINTTRACompanyId())
                    .partyName(party.getPartyName()).build()).collect(Collectors.toSet());
        }
        return transactionParties;
    }

    private void addCompanyId(String type, Map<String, Object> source, Set<String> companyIds) {
        String companyIdListAttribute = transactionQueryUtil.getAttributeName(type, IndexAttributes.COMPANY_ID_LIST_ATTRIBUTE_KEY);
        List<String> value;
        if (companyIdListAttribute != null && (value = (List<String>) source.get(companyIdListAttribute)) != null) {
            companyIds.addAll(value);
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

    private String listMatchedProducts(ContainerEvent containerEvent) {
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
                .replaceAll(",$", "");
    }

    private static List<com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty> calcAllHeaderPartiesFromEnrichedAttributes(List<BookingDetail> details) {
        if (details != null && !details.isEmpty()) {
            BookingDetail lastVersion = details.get(details.size() - 1);
            MultiVersionAttributes multiVersionAttributes = lastVersion.getEnrichedAttributes().getMultiVersionAttributes();
            if (multiVersionAttributes.hasCodedParties()) {
                   return multiVersionAttributes.getAllParties().collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    private static List<com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty> calcAllHeaderParties(List<BookingDetail> details) {
        Map<String, com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty> transactionPartyMap = new HashMap<>();
        if (details != null) {
            for (int index = 0; index < details.size(); index++) {
                Contract contract = details.get(index).getPayload();
                EnrichedAttributes enrichedAttributes = details.get(index).getEnrichedAttributes();

                for (com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty party : contract.getTransactionParties()) {
                    com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty transactionParty = enrichedAttributes.getResolvedParty(party.calcPartyRole());

                    // Incase party identifier is not provided.
                    if (transactionParty == null) {
                        transactionParty = com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty.builder().partyRole(party.getPartyRole())
                                .build();
                    }

                    // set the contacts from source.
                    transactionParty.setContacts(party.getContacts());

                    String mapKey = String.format("%s_%s", Strings.nullToEmpty(transactionParty.getPartyId()),
                            transactionParty.calcPartyRole().toString());

                    // For Carrier push notification, always get the latest TransactionParty from the carrier transaction
                    if (PartyRole.Carrier.equals(party.calcPartyRole()) && contract.getBookingStateValue().isCarrierStatus()) {
                        transactionPartyMap.put(mapKey, transactionParty);
                    } else {
                        if (!transactionPartyMap.containsKey(mapKey)) {
                            transactionPartyMap.put(mapKey, transactionParty);
                        } else {
                            // override the party if the latest party has notification email address.
                            if (!transactionParty.getPushNotificationEmailAddresses().isEmpty()) {
                                transactionPartyMap.put(mapKey, transactionParty);
                            }
                        }
                    }
                }
            }
        }

        return new ArrayList<>(transactionPartyMap.values());
    }

}
