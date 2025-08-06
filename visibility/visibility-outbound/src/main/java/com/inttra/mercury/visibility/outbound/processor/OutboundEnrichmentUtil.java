package com.inttra.mercury.visibility.outbound.processor;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutboundMetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventEnvelopeCode;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ContainerEventPreferences;
import com.inttra.mercury.visibility.outbound.processor.gis.GISTransaction;
import com.inttra.mercury.visibility.outbound.processor.model.VisibilityOutboundContract;
import com.inttra.mercury.visibility.outbound.processor.model.VisibilityOutboundContractWrapper;
import com.inttra.mercury.visibility.outbound.processor.model.VisibilityOutboundTransformerDTO;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class OutboundEnrichmentUtil {
    public static final String DEFAULT_VOYAGE_NUMBER = "-----";
    private final ParticipantService participantService;
    private final GeographyResolutionService geographyResolutionService;

    @Inject
    public OutboundEnrichmentUtil(ParticipantService participantService, GeographyResolutionService geographyResolutionService) {
        this.participantService = participantService;
        this.geographyResolutionService = geographyResolutionService;
    }

    public VisibilityOutboundContractWrapper enrichForTransformerOutbound(List<ContainerEventOutboundMetaData> events) {
        VisibilityOutboundContract contract = VisibilityOutboundContract.builder().build();
        VisibilityOutboundContractWrapper wrapper = VisibilityOutboundContractWrapper.builder().contract(contract).build();
        if (events != null && !events.isEmpty()) {
            List<VisibilityOutboundTransformerDTO> transformedEvents = events.stream()
                    .map(this::transformToDTO)
                    .toList();
            contract.setEvents(transformedEvents);
        }

        return wrapper;
    }

    private VisibilityOutboundTransformerDTO transformToDTO(ContainerEventOutboundMetaData eventMetaData) {
        VisibilityOutboundTransformerDTO dto = new VisibilityOutboundTransformerDTO();
        dto.setEventDateTime(enrichDate(eventMetaData.getInboundEvent().getContainerEventSubmission().getEventDateTime()));
        dto.setStatusEventCode(eventMetaData.getInboundEvent().getEnrichedProperties().getStatusEventCode());
        dto.setCarrierNetworkParticipant(eventMetaData.getInboundEvent().getEnrichedProperties().getCarrierNetworkParticipant());
        dto.setCustomerEventLocationGeographyAlias(getScacCode(eventMetaData.getOutboundEvent(), eventMetaData.getInboundEvent()));
        dto.setComments(eventMetaData.getInboundEvent().getContainerEventSubmission().getComments());
        // Enrich additional fields
        enrichReferences(dto, eventMetaData.getOutboundEvent(), eventMetaData.getInboundEvent());
        enrichLocation(dto, eventMetaData.getOutboundEvent(), eventMetaData.getInboundEvent());
        enrichTransportationLocation(dto, eventMetaData.getOutboundEvent(), eventMetaData.getInboundEvent());
        enrichmentEquipmentDetails(dto, eventMetaData.getOutboundEvent(), eventMetaData.getInboundEvent());
        return dto;
    }

    private static Date enrichDate(Date dateTime) {
        if (dateTime != null && dateTime.getDateFormat() != null
                && !DateFormat.CCYYMMDDHHMM.equals(dateTime.getDateFormat())) {
            dateTime.setDateValue(DateFormat.CCYYMMDDHHMM.toString(dateTime.getDateFormat().toLocalDateTime(dateTime.getDateValue())));
            dateTime.setDateFormat(DateFormat.CCYYMMDDHHMM);
        }
        return dateTime;
    }

    private static boolean shouldProcessLocationType(ContainerEventOutbound containerEventOutbound,
                                                     TransportationLocation transportationLocation, Map<LocationType, Integer> locationTypeCount) {
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        boolean shouldSendTranshipmentLocationInIFSTAAndMultipleLocationTypes =
                Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes.name(), "false") : "false");
        Integer locationTypeCounter = getLocationTypeCounter(locationTypeCount, transportationLocation);

        // When the preference is not selected, don't send transhipment ports in EDIFACT o/b
        if (LocationType.TransshipmentLocation == transportationLocation.getLocationType()
                && !shouldSendTranshipmentLocationInIFSTAAndMultipleLocationTypes
                && (StatusEventEnvelopeCode.EDIFACT == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()
                || StatusEventEnvelopeCode.FF == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode())) {
            return false;
        }

        // When the preference is not selected, send only one location type per outbound for non-IFTSTA/XML
        if (!shouldSendTranshipmentLocationInIFSTAAndMultipleLocationTypes
                && locationTypeCounter > 1 && StatusEventEnvelopeCode.XML != containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            return false;
        }

        return !transportationLocation.isIgnoreForOutbound();
    }

    private static Integer getLocationTypeCounter(Map<LocationType, Integer> locationTypeCount, TransportationLocation transportationLocation) {
        Integer locationTypeCounter = locationTypeCount.get(transportationLocation.getLocationType());
        if (locationTypeCounter != null) {
            locationTypeCounter = locationTypeCounter + 1;
        } else {
            locationTypeCounter = 1;
        }
        locationTypeCount.put(transportationLocation.getLocationType(), locationTypeCounter);
        return locationTypeCounter;
    }

    private void enrichmentEquipmentDetails(VisibilityOutboundTransformerDTO dto, ContainerEventOutbound outboundEvent, ContainerEvent inboundEvent) {
        Map<String, String> preferences = outboundEvent.getSubscription().getPreferences();
        EquipmentDetail equipmentDetail = inboundEvent.getContainerEventSubmission().getEquipmentDetails();
        boolean shouldIncludeEquipmentReferenceUpto35Characters =
                Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.includeBrkBlkRoRo.name(), "false") : "false");
        if (!shouldIncludeEquipmentReferenceUpto35Characters && equipmentDetail.getEquipmentReference().length() > 17) {
            equipmentDetail.setEquipmentReference(equipmentDetail.getEquipmentReference().substring(0, 17));
        }

        ContainerType resolvedContainerType = inboundEvent.getEnrichedProperties().getIsoContainerType();
        String isoCode = (resolvedContainerType == null)
                ? equipmentDetail.getEquipmentSizeTypeCode()
                : (Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.isoContainerCodeToGroupCode.name(), "false") :"false"))
                ? resolvedContainerType.getGroupCode()
                : resolvedContainerType.getTypeCode();
        equipmentDetail.setEquipmentSizeTypeCode(isoCode);
        dto.setEquipmentDetails(equipmentDetail);
    }

    private String getScacCode(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        Optional<NetworkParticipant> customer = participantService.getByInttraCompanyId(containerEventOutbound.getSubscription().getInttraCompanyId().toString());
        if (customer.isPresent()) {
            Alias participantAlias = participantService.getAliasForParticipant(customer.get().getId(), containerEventInbound.getEnrichedProperties().getCarrierNetworkParticipant().getId());
            if (participantAlias != null && participantAlias.isActive() && participantAlias.isPrime()) {
                return participantAlias.getAlias();
            }
        }
        return null;
    }

    private void enrichReferences(VisibilityOutboundTransformerDTO dto, ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        List<Reference> references = new ArrayList<>();
        Integer maxRefCount = (StatusEventFormat.ANSI == containerEventOutbound.getGisOutboundDetails().getOutboundFormat()) ? 29 : 30;
        maxRefCount = addVesselCoordinatesReferences(containerEventInbound, maxRefCount, references);
        addReferences(containerEventOutbound, containerEventInbound, references, maxRefCount);
        if (references.size() <= 9) {
            dto.setReferences(references);
        } else {
            dto.setReferences(references.stream().limit(9).toList());
            dto.setAdditionalReferences(references.stream().skip(9).toList());
        }
    }

    private Integer addVesselCoordinatesReferences(ContainerEvent containerEventInbound, Integer maxRefCount, List<Reference> references) {
        // Add Vessel Coordinates (Latitude and Longitude)
        if (containerEventInbound.getContainerEventSubmission().getTransportationDetails() != null &&
                containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails() != null &&
                containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates() != null) {
            if (!StringUtils.isBlank(containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLatitude())) {
                references.add(Reference.builder().referenceType(ReferenceType.LatitudeReference).referenceValue(containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLatitude()).build());
                maxRefCount--;
            }

            if (!StringUtils.isBlank(containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLongitude())) {
                references.add(Reference.builder().referenceType(ReferenceType.LongitudeReference).referenceValue(containerEventInbound.getContainerEventSubmission().getTransportationDetails().getVesselDetails().getLastKnownCoordinates().getLongitude()).build());
                maxRefCount--;
            }
        }
        return maxRefCount;
    }

    private void addReferences(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound, List<Reference> references, Integer maxRefCount) {
        Set<ReferenceType> includedReferences = getIncludedReferences(containerEventOutbound);

        // If includedReferences is empty, then only use CarrierBookingReference and BillOfLadingNumber from original inbound message
        // If includedReferences is not empty, then include matched references. Ensure CarrierBookingReference is always included
        boolean useMatchedReferences = true;
        if (includedReferences.isEmpty()) {
            useMatchedReferences = false;
            includedReferences = Set.of(ReferenceType.CarrierBookingReference, ReferenceType.BillOfLadingNumber);
        } else {
            includedReferences.add(ReferenceType.CarrierBookingReference);
        }
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        boolean includeMultipleBLReferences =
                Boolean.parseBoolean(preferences != null ? containerEventOutbound.getSubscription().getPreferences().getOrDefault(ContainerEventPreferences.includeMultipleBLReferences.name(), "false") : "false");
        Map<ReferenceType, Set<Reference>> referenceMap = populateReferences(containerEventInbound, includedReferences, useMatchedReferences);

        maxRefCount = populateReferences(references, referenceMap, includeMultipleBLReferences, maxRefCount);
        maxRefCount = addSealNumberReferences(containerEventOutbound, containerEventInbound, references, maxRefCount);
    }

    private Set<ReferenceType> getIncludedReferences(ContainerEventOutbound containerEventOutbound) {
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        String referenceList = preferences != null ? preferences.get(ContainerEventPreferences.includeTransactionReferences.name()) : null;
        return (StringUtils.isBlank(referenceList))
                ? Collections.emptySet()
                : Arrays.stream(referenceList.split(","))
                .map(ReferenceType::valueOf)
                .collect(Collectors.toSet());
    }

    private Map<ReferenceType, Set<Reference>> populateReferences(ContainerEvent containerEventInbound,
                                                                  Set<ReferenceType> includedReferences,
                                                                  boolean useMatchedReferences) {
        Map<ReferenceType, Set<Reference>> references = containerEventInbound.getContainerEventSubmission().getReferences().stream()
                .filter(reference -> !reference.isIgnoreForOutbound() && includedReferences.contains(reference.getReferenceType()))
                .collect(Collectors.groupingBy(Reference::getReferenceType, Collectors.toCollection(LinkedHashSet::new)));
        if (useMatchedReferences) {
            containerEventInbound.getEnrichedProperties().getMatchedReferences().stream()
                    .filter(reference -> !reference.isIgnoreForOutbound()
                            && (ReferenceType.BillOfLadingNumber == reference.getReferenceType()
                            || includedReferences.contains(reference.getReferenceType())))
                    .collect(Collectors.groupingBy(Reference::getReferenceType, Collectors.toSet())).forEach((key,
                                                                                                              value) -> {
                        if (references.containsKey(key)) {
                            references.get(key).addAll(value);
                        } else {
                            references.put(key, value);
                        }
                    });
        }
        return references;
    }

    private Integer populateReferences(List<Reference> references, Map<ReferenceType, Set<Reference>> referenceMap,
                                       boolean isMultipleBlReferenceAllowed, Integer refCount) {
        final int[] maxRefCount = {refCount};
        Set<ReferenceType> singleReferences = new HashSet<>();
        int allowedBLCount = isMultipleBlReferenceAllowed ? 9 : 1;
        GISTransaction.REFERENCE_TYPE_ORDER.forEach(referenceType -> {
            if (referenceMap.containsKey(referenceType)) {
                Iterator<Reference> referenceMapItems = referenceMap.get(referenceType).iterator();
                int blRefCounter = 0;
                while (referenceMapItems.hasNext() && (maxRefCount[0] > 0)) {
                    Reference reference = referenceMapItems.next();
                    switch (reference.getReferenceType()) {
                        case PurchaseOrderNumber:
                            maxRefCount[0]--;
                            references.add(reference);
                            break;

                        case BillOfLadingNumber:
                            if (blRefCounter < allowedBLCount) {
                                maxRefCount[0]--;
                                blRefCounter++;
                                references.add(reference);
                            }
                            break;
                        case CarrierBookingReference:
                        case ContractPartyReferenceNumber:
                        case ConsigneeReferenceNumber:
                        case ShipperReferenceNumber:
                        case FreightForwarderRefNumber:
                            if (!singleReferences.contains(reference.getReferenceType())) {
                                maxRefCount[0]--;
                                singleReferences.add(reference.getReferenceType());
                                references.add(reference);
                            }
                            break;
                    }

                }
            }


        });
        return maxRefCount[0];
    }

    private Integer addSealNumberReferences(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound, List<Reference> references, Integer maxRefCount) {
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        if (containerEventInbound.getContainerEventSubmission().getEquipmentDetails().getSealNumbers() != null &&
                Boolean.parseBoolean(preferences != null ? preferences.getOrDefault(ContainerEventPreferences.includeSealNumbers.name(), "false") : "false")) {
            Iterator<String> sealNumbers = containerEventInbound.getContainerEventSubmission().getEquipmentDetails().getSealNumbers().iterator();
            while (sealNumbers.hasNext() && (maxRefCount-- > 0)) {
                references.add(Reference.builder().referenceType(ReferenceType.SealNumberReference).referenceValue(sealNumbers.next()).build());
            }
        }

        return maxRefCount;
    }

    private void enrichLocation(VisibilityOutboundTransformerDTO dto, ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        Location eventLocation = containerEventInbound.getContainerEventSubmission().getEventLocation();
        if (!StringUtils.isBlank(eventLocation.getName())) {
            containerEventInbound.getEnrichedProperties().getEventLocationGeography().setLocationName(eventLocation.getName());
        }
        dto.setEventLocationGeography(containerEventInbound.getEnrichedProperties().getEventLocationGeography());
        Geography resolvedEventLocation = containerEventInbound.getEnrichedProperties().getEventLocationGeography();
        Optional<String> alias = getLocationAlias(containerEventOutbound, resolvedEventLocation.getUnLocode());
        alias.ifPresent(dto::setCustomerEventLocationGeographyAlias);
    }

    private Optional<String> getLocationAlias(ContainerEventOutbound containerEventOutbound, String unloc) {
        Optional<NetworkParticipant> customer = participantService.getByInttraCompanyId(containerEventOutbound.getSubscription().getInttraCompanyId().toString());
        if (customer.isPresent()) {
            Optional<com.inttra.mercury.visibility.common.networkservices.geography.model.Alias> geoAlias = geographyResolutionService.getAliasByUnlocCodeAndOwner(unloc, customer.get().getId());
            if (geoAlias.isPresent() && geoAlias.get().isPrime()) {
                return Optional.of(geoAlias.get().getAlias());
            }
        }
        return Optional.empty();
    }

    private void enrichTransportationLocation(VisibilityOutboundTransformerDTO dto, ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {

        TransportationDetail transportationDetail = containerEventInbound.getContainerEventSubmission().getTransportationDetails();
        if (transportationDetail == null) {
            return ;
        }

        dto.setTransportationDetails(transportationDetail);
        dto.getTransportationDetails().setTransportationDetailsPresent(transportationDetail.getVesselDetails() != null ||
                transportationDetail.getVoyageNumber() != null || (transportationDetail.getTransportationLocations() != null
                && !transportationDetail.getTransportationLocations().isEmpty()));

        if (dto.getTransportationDetails() != null && StringUtils.isBlank(dto.getTransportationDetails().getVoyageNumber())) {
            dto.getTransportationDetails().setVoyageNumber(DEFAULT_VOYAGE_NUMBER);
        }

        if (transportationDetail.getTransportationLocations() == null || transportationDetail.getTransportationLocations().isEmpty()) {
            return;
        }


        Map<LocationType, Integer> locationTypeCounter = new EnumMap<>(LocationType.class);
        List<TransportationLocation> transportationLocations = new ArrayList<>();
        transportationDetail.getTransportationLocations()
                .stream()
                .filter(transportationLocation -> shouldProcessLocationType(containerEventOutbound, transportationLocation, locationTypeCounter))
                .forEach(transportationLocation -> {
                    TransportationLocation location = buildTransportationLocation(containerEventOutbound, containerEventInbound, transportationLocation);
                    // Get valid transportation dates
                    Set<TransportationDate> transportationDates = Objects.requireNonNullElse(transportationLocation.getTransportationDates(), new HashSet<TransportationDate>())
                            .stream()
                            .filter(transportationDate -> !transportationDate.isIgnoreForOutbound())
                            .map(transportationDate -> {
                                transportationDate.setDateTime(enrichDate(transportationDate.getDateTime()));
                                return transportationDate;
                            })
                            .collect(Collectors.toSet());
                    location.setTransportationDates(transportationDates);
                    transportationLocations.add(location);
                });
        dto.getTransportationDetails().setTransportationLocations(transportationLocations);
    }

    private TransportationLocation buildTransportationLocation(ContainerEventOutbound containerEventOutbound,
                                                               ContainerEvent containerEventInbound,
                                                               TransportationLocation transportationLocation) {
        Geography resolvedLocation = containerEventInbound.getEnrichedProperties().getTransportationLocationGeography().get(transportationLocation.getId());
        Optional<String> alias = getLocationAlias(containerEventOutbound, resolvedLocation.getUnLocode());
        TransportationLocation location = TransportationLocation.builder().locationType(transportationLocation.getLocationType())
                .identifierType(alias.isPresent() ? LocationIdentifierType.Alias : LocationIdentifierType.UNLOC)
                .name(StringUtils.isBlank(transportationLocation.getName()) ? resolvedLocation.getLocationName() : transportationLocation.getName())
                .identifierValue(alias.orElse(resolvedLocation.getUnLocode())).build();
        location.setTransportationDates(transportationLocation.getTransportationDates());
        return location;
    }
}