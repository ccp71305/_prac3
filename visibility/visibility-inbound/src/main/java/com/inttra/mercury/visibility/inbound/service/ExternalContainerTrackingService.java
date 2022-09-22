package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.inbound.persistence.dynamodb.ContainerEventTableDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ExternalContainerTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(ExternalContainerTrackingService.class);
    private static final ResourceBundle eventCodeDescription = ResourceBundle.getBundle("i18n/EventCodeDescription");

    private final ContainerTypeService containerTypeService;
    private final GeographyService geographyService;
    private final NetworkParticipantService networkParticipantService;
    private final ContainerEventTableDao containerEventTableDao;

    @Inject
    public ExternalContainerTrackingService(ContainerTypeService containerTypeService,
                                            GeographyService geographyService,
                                            NetworkParticipantService networkParticipantService,
                                            ContainerEventTableDao containerEventTableDao) {
        this.containerTypeService = containerTypeService;
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
        this.containerEventTableDao = containerEventTableDao;
    }

    public List<Container> searchContainerEventsByBkInttraReference(String id) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByInttraReference(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByInttraBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByEquipmentId(String id) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByEquipmentId(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByEquipmentId);
        return containers;
    }

    public List<Container> searchContainerEventsByBookingNumber(String id) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByBookingNumber(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByCarrierBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByBillOfLading(String id) {
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByBillOfLadingNumber(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByBillOfLading);
        return containers;
    }

    public List<Container> searchContainerEventsThroughAllKeys(String id) {
        List<Container> containers = searchContainerEventsByBkInttraReference(id);
        if (containers.isEmpty()) {
            containers = searchContainerEventsByBookingNumber(id);
        }
        if (containers.isEmpty()) {
            containers = searchContainerEventsByBillOfLading(id);
        }
        if (containers.isEmpty()) {
            containers = searchContainerEventsByEquipmentId(id);
        }
        return containers;
    }

    private List<Container> mapContainerEventTableItemsToContainer(ContainerEventTableQueryResults containerEventItems) {
        List<ContainerTrackingEventMessage> containerTrackingEventMessages = new ArrayList<>();
        if (containerEventItems != null) {
            containerTrackingEventMessages.addAll( mapContainerTrackingEvent( containerEventItems.getContainerTrackingEventList() ));
            containerTrackingEventMessages.addAll( mapContainerEvent( containerEventItems.getContainerEventList() ));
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

    private List<ContainerTrackingEventMessage> mapContainerEvent(List<ContainerEvent> events) {
        return (events != null)
                ? events.stream()
                .filter(e -> e.getContainerEventSubmission() != null && e.getEnrichedProperties() != null)
                .map(ContainerTrackingEventMessage::new)
                .collect(Collectors.toList())
                : Collections.emptyList();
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
            Optional<Geography> statusLocation = geographyService.getByLocationCode(statusLocationCode);
            statusLocation.ifPresent(containerTrackingEventMessage::setEventLocation);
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
}
