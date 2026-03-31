package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.geography.model.GeographyWithoutSubdivision;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.inbound.persistence.dynamodb.ContainerEventTableDao;
import org.apache.commons.lang3.EnumUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ExternalContainerTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(ExternalContainerTrackingService.class);
    private static final ResourceBundle eventCodeDescription = ResourceBundle.getBundle("i18n/EventCodeDescription");
    public static final Integer INTTRA_COMPANY_ID = 1000;
    private static final String PROVIDER_SHIPPEO = "SHIPPEO";
    private static final String PROVIDER_CARGOWISE = "CargoWise";

    private final ContainerTypeService containerTypeService;
    private final GeographyResolutionService geographyResolutionService;
    private final NetworkParticipantService networkParticipantService;
    private final ContainerEventTableDao containerEventTableDao;
    private final ParticipantService participantService;

    @Inject
    public ExternalContainerTrackingService(ContainerTypeService containerTypeService,
                                            GeographyResolutionService geographyResolutionService,
                                            NetworkParticipantService networkParticipantService,
                                            ContainerEventTableDao containerEventTableDao,
                                            ParticipantService participantService) {
        this.containerTypeService = containerTypeService;
        this.networkParticipantService = networkParticipantService;
        this.containerEventTableDao = containerEventTableDao;
        this.geographyResolutionService = geographyResolutionService;
        this.participantService = participantService;
    }

    public List<Container> searchContainerEventsByBkInttraReference(String id, Integer companyId) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByInttraReference(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByInttraBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByEquipmentId(String id, Integer companyId) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByEquipmentId(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByEquipmentId);
        return containers;
    }

    public List<Container> searchContainerEventsByBookingNumber(String id, Integer companyId) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByBookingNumber(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByCarrierBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByBillOfLading(String id, Integer companyId) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByBillOfLadingNumber(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByBillOfLading);
        return containers;
    }

    public List<Container> searchContainerEventsThroughAllKeys(String id, Integer companyId) {
        List<Container> containers = searchContainerEventsByBkInttraReference(id, companyId);
        if (containers.isEmpty()) {
            containers = searchContainerEventsByBookingNumber(id, companyId);
        }
        if (containers.isEmpty()) {
            containers = searchContainerEventsByBillOfLading(id, companyId);
        }
        if (containers.isEmpty()) {
            containers = searchContainerEventsByEquipmentId(id, companyId);
        }
        return containers;
    }

    private List<Container> mapContainerEventTableItemsToContainer(ContainerEventTableQueryResults containerEventItems,
                                                                   Integer companyId) {
        List<ContainerTrackingEventMessage> containerTrackingEventMessages = new ArrayList<>();
        if (containerEventItems != null) {
            containerTrackingEventMessages.addAll( mapContainerTrackingEvent( containerEventItems.getContainerTrackingEventList() ));
            containerTrackingEventMessages.addAll( mapContainerEvent( containerEventItems.getContainerEventList(), companyId));
        }
        return enrichAndGroupingEvents(containerTrackingEventMessages);
    }

    private List<ContainerTrackingEventMessage> mapContainerTrackingEvent(List<ContainerTrackingEvent> events) {
        return (events != null)
                ? events.stream()
                    .filter(e -> e.getMessage() != null)
                    .map(e -> {
                        String carrierScac = fetchCarrierScac(e.getCarrierId());
                        return new ContainerTrackingEventMessage(carrierScac, e);
                    })
                    .collect(Collectors.toList())
            : Collections.emptyList();
    }

    private List<ContainerTrackingEventMessage> mapContainerEvent(List<ContainerEvent> events, Integer companyId) {
        return (events != null)
                ? events.stream()
                .filter(e -> e.getContainerEventSubmission() != null && e.getEnrichedProperties() != null)
                .filter(e -> isEventVisibleForCompany(e, companyId))
                .map(this::resolveTransportationLocations)
                .map(ContainerTrackingEventMessage::new)
                .collect(Collectors.toList())
                : Collections.emptyList();
    }

    /**
     * Determines whether a container event should be visible to the requesting company
     * based on the event's provider and the company's visibility program enrollment.
     *
     * <p>The visibility check is delegated to {@link ParticipantService} and is only performed
     * when the provider is SHIPPEO or CargoWise. For any other provider the event is always visible.</p>
     *
     * <ul>
     *   <li><b>INTTRA (companyId 1000)</b> — always visible.</li>
     *   <li><b>SHIPPEO provider</b> — visible when premium status matches the company's
     *       PremiumVisibility enrollment (via {@link ParticipantService#hasPremiumVisibility}).</li>
     *   <li><b>CargoWise provider</b> — visible when premium status matches the company's
     *       CargoVisibility enrollment (via {@link ParticipantService#hasCargoVisibility}).</li>
     *   <li><b>Any other provider</b> — always visible.</li>
     * </ul>
     *
     * @param event     the container event whose provider and premium flag drive the filtering logic
     * @param companyId the INTTRA company ID of the requesting party
     * @return {@code true} if the event should be visible to the company, {@code false} otherwise
     */
    private boolean isEventVisibleForCompany(ContainerEvent event, Integer companyId) {
        if (INTTRA_COMPANY_ID.equals(companyId)) {
            return true;
        }
        boolean isPremium = Boolean.TRUE.equals(event.getContainerEventSubmission().getPremiumEvent());
        String provider = event.getContainerEventSubmission().getProvider();
        if (PROVIDER_SHIPPEO.equalsIgnoreCase(provider)) {
            return isPremium == participantService.hasPremiumVisibility(companyId);
        } else if (PROVIDER_CARGOWISE.equalsIgnoreCase(provider)) {
            return isPremium == participantService.hasCargoVisibility(companyId);
        }
        return true;
    }

    private List<Container> enrichAndGroupingEvents(List<ContainerTrackingEventMessage> containerTrackingEventMessages) {
        if (containerTrackingEventMessages != null && !containerTrackingEventMessages.isEmpty()) {
            return containerTrackingEventMessages
                    .stream()
                    .map(this::enrichStatusLocation)
                    .map(this::enrichEquipmentSizeType)
                    .map(this::overrideCustomizedEventCodeDescription)
                    .collect(Collectors.groupingBy(
                            event -> List.of(
                                    event.getEquipmentReference(),
                                    event.getEventTypeCode(),
                                    event.getEventLocation() == null ? "" : Objects.toString(event.getEventLocation().getUnLocode(), ""),
                                    event.getVesselName() == null ? "" : event.getVesselName(),
                                    event.getVoyageNumber() == null ? "" : event.getVoyageNumber())))
                    .values()
                    .stream()
                    .map(eventList -> Collections.max(eventList, Comparator.comparing(ContainerTrackingEventMessage::getTransactionDate)))
                    .sorted(Comparator.comparing(ContainerTrackingEventMessage::getTransactionDate).reversed())
                    .collect(Collectors.groupingBy(ContainerTrackingEventMessage::getEquipmentReference)).values().stream()
                    .map(this::extractEventsWithLastBookingOrBillOfLadingReference)
                    .map(Container::new)
                    .sorted(Comparator.reverseOrder())
                    .collect(Collectors.toList());
        }
        logger.info("No event found.");
        return Collections.emptyList();
    }

    private List<ContainerTrackingEventMessage> extractEventsWithLastBookingOrBillOfLadingReference(List<ContainerTrackingEventMessage> eventList) {
        if (!eventList.isEmpty()) {
            boolean useBooking = CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getCarrierBookingReference) != null;
            String lastReference = useBooking
                    ? CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getCarrierBookingReference)
                    : CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getBillOfLadingNumber);
            return eventList
                    .stream()
                    .filter(e -> {
                        String eventReference = useBooking
                                ? e.getCarrierBookingReference()
                                : e.getBillOfLadingNumber();
                        boolean show = lastReference.equalsIgnoreCase(eventReference);
                        if (!show) {
                            String eventLocationCode =
                                    (e.getEventLocation() == null || e.getEventLocation().getUnLocode() == null)
                                    ? ""
                                    : e.getEventLocation().getUnLocode();
                            logger.info("Container {} on {} at {} with status {} and Reference {} is filtered out", e.getEquipmentReference(), e.getEventDateTime().getDateValue(), eventLocationCode, e.getEventTypeCode(), eventReference);
                        }
                        return show;
                    })
                    .sorted(Comparator.reverseOrder())
                    .collect(Collectors.toList());
        }
        return eventList;
    }

    private ContainerTrackingEventMessage enrichStatusLocation(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String statusLocationCode = (containerTrackingEventMessage.getEventLocation() == null)
                ? null
                : containerTrackingEventMessage.getEventLocation().getUnLocode();
        if (statusLocationCode != null) {
            Optional<Geography> statusLocation = geographyResolutionService.getGeographyByUnlocCode(statusLocationCode);
            statusLocation.ifPresent(geo -> containerTrackingEventMessage.setEventLocation(new GeographyWithoutSubdivision(geo)));
        }
        return containerTrackingEventMessage;
    }

    private String fetchCarrierScac(String carrierId) {
        if (carrierId != null) {
            Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(carrierId);
            return networkParticipant.map(p -> p.getScacCode()).orElse(null);
        }
        return null;
    }

    private ContainerTrackingEventMessage enrichEquipmentSizeType(ContainerTrackingEventMessage message) {
        String equipmentSizeTypeCode = message.getEquipmentSizeTypeCode();
        if (equipmentSizeTypeCode != null) {
            Optional<ContainerType> containerType = containerTypeService.getContainerGroupType(equipmentSizeTypeCode);
            containerType.ifPresent(ct -> message.setEquipmentSizeTypeDescription(ct.getShortDescription()));
        }
        return message;
    }

    private ContainerTrackingEventMessage overrideCustomizedEventCodeDescription(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String eventCode = containerTrackingEventMessage.getEventTypeCode();
        if (eventCode != null && eventCodeDescription.containsKey(eventCode)) {
            String description = eventCodeDescription.getString(eventCode);
            containerTrackingEventMessage.setEventTypeDescription(description);
        }
        return containerTrackingEventMessage;
    }

    /**
     * Only show the searched reference and hide all other confidential references that not in that search type
     */
    private void hideConfidentialReferencesBySearchType(List<Container> containers, SearchType searchType) {
        for (Container container : containers) {
            if (searchType != SearchType.SearchByCarrierBookingReference) {
                container.setCarrierBookingReference(null);
            }
            if (searchType != SearchType.SearchByBillOfLading) {
                container.setBillOfLadingNumber(null);
            }
            if (searchType != SearchType.SearchByInttraBookingReference) {
                container.setInttraBookingReference(null);
            }
            for (ContainerTrackingEventMessage event : container.getEvents()) {
                if (searchType != SearchType.SearchByCarrierBookingReference) {
                    event.setCarrierBookingReference(null);
                }
                if (searchType != SearchType.SearchByBillOfLading) {
                    event.setBillOfLadingNumber(null);
                }
                if (searchType != SearchType.SearchByInttraBookingReference) {
                    event.setInttraBookingReference(null);
                }
            }
        }
    }

    /**
     * A model change impacted the way resolved transportation locations were saved.
     * The resolved map types changed from Map<LocationType, Geography> to Map<String, Geography>
     * Instead of fixing the map for all transactions at once, fix them as they are returned in a Search Request.
     * This method will resolve transportation locations if needed, and save results to container event table.
     * @param containerEvent Source container event transaction.
     */
    private ContainerEvent resolveTransportationLocations(ContainerEvent containerEvent) {
        Map<String, Geography> resolvedLocations = containerEvent.getEnrichedProperties().getTransportationLocationGeography();
        // if at least one key of the resolved map is a location type, then resolve all Transportation Locations
        if (resolvedLocations != null &&
                resolvedLocations.size() > 0 &&
                EnumUtils.isValidEnum(LocationType.class, resolvedLocations.entrySet().iterator().next().getKey())) {
            logger.info("Resolving transportation locations for ce id: {}", containerEvent.getHashKey());
            NetworkParticipant carrier = containerEvent.getEnrichedProperties().getCarrierNetworkParticipant();
            resolvedLocations.clear();
            containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                    .stream()
                    .filter(transportationLocation -> transportationLocation != null &&
                            !transportationLocation.isIgnoreForOutbound())
                    .forEach(transportationLocation -> {
                        Optional<Geography> geography;
                        try {
                            String locationCode = transportationLocation.getIdentifierValue();
                            switch (transportationLocation.getIdentifierType()) {
                                case UNLOC:
                                    geography = geographyResolutionService.getGeographyByUnlocCode(locationCode);
                                    break;
                                case Alias:
                                    geography = geographyResolutionService.getGeographyByAliasAndOwner(locationCode, carrier.getId());
                                    break;
                                case UnlocOrAlias:
                                    geography = geographyResolutionService.getGeographyByAliasAndOwner(locationCode, carrier.getId());
                                    if (geography.isEmpty()) {
                                        geography = geographyResolutionService.getGeographyByUnlocCode(locationCode);
                                    }
                                    break;
                                default:
                                    geography = Optional.empty();
                                    break;
                            }
                        } catch (Exception e) {
                            geography = Optional.empty();
                        }
                        geography.ifPresent(value -> resolvedLocations.put(transportationLocation.getId(), value));
                    });
            containerEvent.getEnrichedProperties().setTransportationLocationGeography(resolvedLocations);
            containerEvent = containerEventTableDao.saveContainerEvent(containerEvent);
        }
        return containerEvent;
    }
}
