package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.common.model.Container;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.persistence.ContainerTrackingEventDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Deprecated
public class ContainerTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingService.class);
    private static final ResourceBundle fullEmptyIndicatorCodeDescription = ResourceBundle.getBundle("i18n/FullEmptyIndicatorCode");
    private static final ResourceBundle eventCodeDescription = ResourceBundle.getBundle("i18n/EventCodeDescription");

    private ContainerTrackingEventDao containerTrackingEventDao;
    private ContainerTypeService containerTypeService;
    private GeographyService geographyService;
    private NetworkParticipantService networkParticipantService;

    @Inject
    public ContainerTrackingService(ContainerTrackingEventDao containerTrackingEventDao, ContainerTypeService containerTypeService, GeographyService geographyService, NetworkParticipantService networkParticipantService) {
        this.containerTrackingEventDao = containerTrackingEventDao;
        this.containerTypeService = containerTypeService;
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
    }

    public List<Container> searchContainerEventsByBkInttraReference(String id) {
        List<ContainerTrackingEvent> events = new ArrayList<>();
        events.addAll(containerTrackingEventDao.findByBkInttraReference(id));
        events.addAll(containerTrackingEventDao.findBySiInttraReference(id));
        List<Container> containers = enrichAndGroupingEvents(events);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByInttraBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByEquipmentId(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByEquipmentId(id);
        List<Container> containers = enrichAndGroupingEvents(events);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByEquipmentId);
        return containers;
    }

    public List<Container> searchContainerEventsByBookingNumber(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByBookingNumber(id);
        List<Container> containers = enrichAndGroupingEvents(events);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByCarrierBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByBillOfLading(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByBillOfLading(id);
        List<Container> containers = enrichAndGroupingEvents(events);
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

    private List<Container> enrichAndGroupingEvents(List<ContainerTrackingEvent> events) {
        if (events != null && !events.isEmpty()) {
            List<ContainerTrackingEventMessage> eventMessageList = events
                    .stream()
                    .filter(e -> e.getMessage() != null)
                    .map(ContainerTrackingEventMessage::new)
                    .map(this::enrichFullEmptyIndicatorDescription)
                    .map(this::enrichStatusLocation)
                    .map(this::enrichContainerType)
                    .map(this::overrideCustomizedEventCodeDescription)
                    .sorted(Comparator.reverseOrder())
                    .collect(Collectors.groupingBy(
                            event -> List.of(
                                    event.getEquipmentId(),
                                    event.getStatusCode(),
                                    event.getStatusLocationCode() == null ? "" : event.getStatusLocationCode(),
                                    event.getVesselName() == null ? "" : event.getVesselName(),
                                    event.getConveyanceNumber() == null ? "" : event.getConveyanceNumber())))
                    .values()
                    .stream()
                    .map(eventList -> Collections.max(eventList, Comparator.comparing(ContainerTrackingEventMessage::getTransactionDate)))
                    .collect(toList());

            return eventMessageList.stream()
                    .collect(Collectors.groupingBy(ContainerTrackingEventMessage::getEquipmentId)).values().stream()
                    .map(this::extractEventsWithLastOrNullInttraReference)
                    .map(Container::new)
                    .map(this::enrichCarrierInfo)
                    .sorted(Comparator.reverseOrder())
                    .collect(toList());
        }
        logger.info("No event found.");
        return Collections.emptyList();
    }

    private List<ContainerTrackingEventMessage> extractEventsWithLastOrNullInttraReference(List<ContainerTrackingEventMessage> eventList) {
        if (!eventList.isEmpty()) {
            String lastInttraReference = CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getInttraReferenceNumber);
            return eventList.stream()
                .filter(e -> {
                    boolean show = e.getInttraReferenceNumber() == null || e.getInttraReferenceNumber().equals(lastInttraReference);
                    if (!show) {
                        logger.info("event on {} with inttra reference {} is filtered out", e.getStatusDate().getDateValue(), e.getInttraReferenceNumber());
                    }
                    return show;
                })
                .collect(toList());
        }
        return eventList;
    }

    private ContainerTrackingEventMessage enrichFullEmptyIndicatorDescription(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String description = fullEmptyIndicatorCodeDescription.getString(containerTrackingEventMessage.getFullEmptyIndicatorCode());
        containerTrackingEventMessage.setFullEmptyIndicatorDescription(description);
        return containerTrackingEventMessage;
    }

    private ContainerTrackingEventMessage enrichContainerType(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String equipmentTypeId = containerTrackingEventMessage.getEquipmentTypeId();
        if (equipmentTypeId != null) {
            Optional<ContainerType> containerType = containerTypeService.getContainerGroupType(equipmentTypeId);
            containerType.ifPresent(containerTrackingEventMessage::setEquipmentType);
        }
        return containerTrackingEventMessage;
    }

    private ContainerTrackingEventMessage enrichStatusLocation(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String statusLocationCode = containerTrackingEventMessage.getStatusLocationCode();
        if (statusLocationCode != null) {
            Optional<Geography> statusLocation = geographyService.getByLocationCode(statusLocationCode);
            statusLocation.ifPresent(containerTrackingEventMessage::setStatusLocation);
        }
        return containerTrackingEventMessage;
    }

    private Container enrichCarrierInfo(Container container) {
        String carrierId = container.getCarrierId();
        if (carrierId != null) {
            Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(carrierId);
            networkParticipant.ifPresent(p -> {
                container.setCarrierName(p.getName());
                container.setCarrierScac(p.getScacCode());
            });
        }
        return container;
    }

    private ContainerTrackingEventMessage overrideCustomizedEventCodeDescription(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String eventCode = containerTrackingEventMessage.getStatusCode();
        if (eventCode != null && eventCodeDescription.containsKey(eventCode)) {
            String description = eventCodeDescription.getString(eventCode);
            containerTrackingEventMessage.setStatusDescription(description);
        }
        return containerTrackingEventMessage;
    }

    private void hideConfidentialReferencesBySearchType(List<Container> containers, SearchType searchType) {
        for (Container container : containers) {
            if (searchType != SearchType.SearchByCarrierBookingReference) {
                container.setBookingNumber(null);
                container.setCarrierReferenceNumber(null);
            }
            if (searchType != SearchType.SearchByBillOfLading) {
                container.setBillOfLading(null);
            }
            if (searchType != SearchType.SearchByInttraBookingReference) {
                container.setInttraReferenceNumber(null);
            }
            for (ContainerTrackingEventMessage event : container.getEvents()) {
                if (searchType != SearchType.SearchByCarrierBookingReference) {
                    event.setBookingNumber(null);
                    event.setCarrierReferenceNumber(null);
                }
                if (searchType != SearchType.SearchByBillOfLading) {
                    event.setBillOfLading(null);
                }
                if (searchType != SearchType.SearchByInttraBookingReference) {
                    event.setInttraReferenceNumber(null);
                }
            }
        }
    }
}
