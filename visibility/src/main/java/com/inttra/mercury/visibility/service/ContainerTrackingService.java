package com.inttra.mercury.visibility.service;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.model.Container;
import com.inttra.mercury.visibility.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.model.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.persistence.ContainerTrackingEventDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ContainerTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingService.class);
    private static final ResourceBundle fullEmptyIndicatorCodeDescription = ResourceBundle.getBundle("i18n/FullEmptyIndicatorCode");

    private ContainerTrackingEventDao containerTrackingEventDao;
    private ReferenceDataService referenceDataService;
    private GeographyService geographyService;

    @Inject
    public ContainerTrackingService(ContainerTrackingEventDao containerTrackingEventDao, ReferenceDataService referenceDataService, GeographyService geographyService) {
        this.containerTrackingEventDao = containerTrackingEventDao;
        this.referenceDataService = referenceDataService;
        this.geographyService = geographyService;
    }

    public List<Container> searchContainerEventsByBkInttraReference(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByBkInttraReference(id);
        String carrierId = CollectionSupport.lastOrNull(events, ContainerTrackingEvent::getCarrierId);
        return enrichAndGroupingEvents(carrierId, id, events);
    }

    public List<Container> searchContainerEventsByEquipmentId(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByEquipmentId(id);
        return enrichAndGroupingEvents(null, null, events);
    }

    public List<Container> searchContainerEventsByBookingNumber(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByBookingNumber(id);
        return enrichAndGroupingEvents(null, null, events);
    }

    public List<Container> searchContainerEventsByBillOfLading(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByBillOfLading(id);
        return enrichAndGroupingEvents(null, null, events);
    }

    public List<Container> searchContainerEventsThroughAllKeys(String id) {
        List<ContainerTrackingEvent> events = containerTrackingEventDao.findByBkInttraReference(id);
        if (events.isEmpty()) {
            events = containerTrackingEventDao.findBySiInttraReference(id);
        }
        if (events.isEmpty()) {
            events = containerTrackingEventDao.findByBookingNumber(id);
        }
        if (events.isEmpty()) {
            events = containerTrackingEventDao.findByBillOfLading(id);
        }
        if (events.isEmpty()) {
            events = containerTrackingEventDao.findByEquipmentId(id);
        }
        return enrichAndGroupingEvents(null, null, events);
    }

    private List<Container> enrichAndGroupingEvents(String carrierId, String inttraReferenceNumber, List<ContainerTrackingEvent> events) {
        if (events != null && !events.isEmpty()) {
            Map<String, List<ContainerTrackingEventMessage>> groupedEvents = events.stream()
                .map(ContainerTrackingEvent::getMessage)
                .filter(Objects::nonNull)
                .map(ContainerTrackingEventMessage::new)
                .map(this::enrichFullEmptyIndicatorDescription)
                .map(this::enrichStatusLocation)
                .map(this::enrichContainerType)
                .collect(Collectors.groupingBy(ContainerTrackingEventMessage::getEquipmentId));
            return groupedEvents.values().stream()
                    .map(e -> new Container(carrierId, inttraReferenceNumber, e))
                    .collect(Collectors.toList());
        } else {
            logger.info("No event found.");
        }
        return Collections.emptyList();
    }

    private ContainerTrackingEventMessage enrichFullEmptyIndicatorDescription(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String description = fullEmptyIndicatorCodeDescription.getString(containerTrackingEventMessage.getFullEmptyIndicatorCode());
        containerTrackingEventMessage.setFullEmptyIndicatorDescription(description);
        return containerTrackingEventMessage;
    }

    private ContainerTrackingEventMessage enrichContainerType(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String equipmentTypeId = containerTrackingEventMessage.getEquipmentTypeId();
        if (equipmentTypeId != null) {
            Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(equipmentTypeId);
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

}
