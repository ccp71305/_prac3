package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.common.model.Container;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.geography.model.GeographyWithoutSubdivision;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.StatusEventCodeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.inbound.persistence.dynamodb.ContainerEventTableDao;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Deprecated
public class ContainerTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingService.class);
    private static final ResourceBundle fullEmptyIndicatorCodeDescription = ResourceBundle.getBundle("i18n/FullEmptyIndicatorCode");
    private static final ResourceBundle eventCodeDescription = ResourceBundle.getBundle("i18n/EventCodeDescription");
    public static final Integer INTTRA_COMPANY_ID = 1000;

    private final ContainerEventTableDao containerEventTableDao;
    private final ContainerTypeService containerTypeService;
    private final GeographyService geographyService;
    private final NetworkParticipantService networkParticipantService;
    private final ParticipantService participantService;

    private final StatusEventCodeService statusEventCodeService;
    @Inject
    public ContainerTrackingService(ContainerEventTableDao containerEventTableDao,
                                    ContainerTypeService containerTypeService,
                                    GeographyService geographyService,
                                    NetworkParticipantService networkParticipantService,
                                    ParticipantService participantService, StatusEventCodeService statusEventCodeService) {
        this.containerEventTableDao = containerEventTableDao;
        this.containerTypeService = containerTypeService;
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
        this.participantService = participantService;
        this.statusEventCodeService= statusEventCodeService;
    }

    public List<Container> searchContainerEventsByBkInttraReference(String id, Integer companyId) {
        boolean hasPremiumVisibility = participantService.hasPremiumVisibility(companyId);
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByInttraReference(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, hasPremiumVisibility, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByInttraBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByEquipmentId(String id, Integer companyId) {
        boolean hasPremiumVisibility = participantService.hasPremiumVisibility(companyId);
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByEquipmentId(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, hasPremiumVisibility, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByEquipmentId);
        return containers;
    }

    public List<Container> searchContainerEventsByBookingNumber(String id, Integer companyId) {
        boolean hasPremiumVisibility = participantService.hasPremiumVisibility(companyId);
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByBookingNumber(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, hasPremiumVisibility, companyId);
        hideConfidentialReferencesBySearchType(containers, SearchType.SearchByCarrierBookingReference);
        return containers;
    }

    public List<Container> searchContainerEventsByBillOfLading(String id, Integer companyId) {
        boolean hasPremiumVisibility = participantService.hasPremiumVisibility(companyId);
        ContainerEventTableQueryResults containerEventTableQueryResults = containerEventTableDao.findByBillOfLadingNumber(id);
        List<Container> containers = mapContainerEventTableItemsToContainer(containerEventTableQueryResults, hasPremiumVisibility, companyId);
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

    private List<Container> mapContainerEventTableItemsToContainer(ContainerEventTableQueryResults containerEventItems, boolean hasPremiumVisibility, Integer companyId) {
        List<ContainerTrackingEventMessage> containerTrackingEventMessages = new ArrayList<>();
        if (containerEventItems != null) {
            containerTrackingEventMessages.addAll( mapContainerTrackingEvent( containerEventItems.getContainerTrackingEventList() ));
            containerTrackingEventMessages.addAll( mapContainerEvent( containerEventItems.getContainerEventList(), hasPremiumVisibility, companyId ));
        }
        return enrichAndGroupingEvents(containerTrackingEventMessages);
    }

    private List<ContainerTrackingEventMessage> mapContainerTrackingEvent(List<ContainerTrackingEvent> events) {
        return (events != null)
                ? events.stream()
                .filter(e -> e.getMessage() != null)
                .map(ContainerTrackingEventMessage::new)
                .map(this::populateEventClassifier)
                .collect(Collectors.toList())
                : Collections.emptyList();
    }

     private ContainerTrackingEventMessage populateEventClassifier(ContainerTrackingEventMessage containerTrackingEventMessage){
        if(containerTrackingEventMessage.getEventClassifierCode() == null || containerTrackingEventMessage.getEventClassifierCode().isEmpty()){
            Optional<StatusEventCode> statusEventCode = statusEventCodeService.getStatusEventCode(containerTrackingEventMessage.getStatusCode());
            if(statusEventCode.isPresent()) {
                containerTrackingEventMessage.setEventClassifierCode(statusEventCode.get().getClassifier());
            }
        }
         return containerTrackingEventMessage;
     }
    private List<ContainerTrackingEventMessage> mapContainerEvent(List<ContainerEvent> events, boolean hasPremiumVisibility, Integer companyId) {
        return (events != null)
                ? events.stream()
                .filter(e -> e.getContainerEventSubmission() != null && e.getEnrichedProperties() != null)
                .filter(e -> INTTRA_COMPANY_ID.equals(companyId) ||
                        ((e.getContainerEventSubmission().getPremiumEvent() == null ? false : e.getContainerEventSubmission().getPremiumEvent().booleanValue()) == hasPremiumVisibility))
                .map(ContainerTrackingEventMessage::new)
                .collect(Collectors.toList())
                : Collections.emptyList();
    }

    private List<Container> enrichAndGroupingEvents(List<ContainerTrackingEventMessage> events) {
        if (events != null && !events.isEmpty()) {
            return events.stream()
                    .map(this::enrichFullEmptyIndicatorDescription)
                    .map(this::enrichStatusLocation)
                    .map(this::enrichContainerType)
                    .map(this::overrideCustomizedEventCodeDescription)
                    .collect(Collectors.groupingBy(
                            event -> List.of(
                                    event.getStatusCode(),
                                    event.getCarrierId(),
                                    event.getEquipmentId(),
                                    event.getStatusLocationCode() == null ? "" : event.getStatusLocationCode(),
                                    event.getVesselName() == null ? "" : event.getVesselName(),
                                    event.getConveyanceNumber() == null ? "" : event.getConveyanceNumber())))
                    .values()
                    .stream()
                    .map(eventList -> Collections.max(eventList, Comparator.comparing(ContainerTrackingEventMessage::getTransactionDate)))
                    .sorted(Comparator.comparing(ContainerTrackingEventMessage::getTransactionDate).reversed())
                    .collect(Collectors.groupingBy( event -> event.getEquipmentId() +event.getCarrierId())).values().stream()
                    .map(this::extractEventsWithLastBookingOrBillOfLadingReference)
                    .map(Container::new)
                    .map(this::enrichCarrierInfo)
                    .sorted(Comparator.reverseOrder())
                    .sorted(Comparator.comparing(Container::getCarrierId).thenComparing(Container::getEquipmentId))
                    .collect(Collectors.toList());
        }
        logger.info("No event found.");
        return Collections.emptyList();
    }

    private List<ContainerTrackingEventMessage> extractEventsWithLastBookingOrBillOfLadingReference(List<ContainerTrackingEventMessage> eventList) {
        if (!eventList.isEmpty()) {
            boolean useBooking = CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getBookingNumber) != null;
            String lastReference = useBooking
                    ? CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getBookingNumber)
                    : CollectionSupport.firstOrNull(eventList, ContainerTrackingEventMessage::getBillOfLading);
            return eventList
                    .stream()
                    .filter(e -> {
                        String eventReference = useBooking
                                ? e.getBookingNumber()
                                : e.getBillOfLading();
                        boolean show = lastReference.equalsIgnoreCase(eventReference);
                        if (!show) {
                            String eventLocationCode = (e.getStatusLocationCode() == null)
                                    ? ""
                                    : e.getStatusLocationCode();
                            logger.info("Container {} on {} at {} with status {} and Reference {} is filtered out", e.getEquipmentId(), e.getStatusDate().getDateValue(), eventLocationCode, e.getStatusCode(), eventReference);
                        }
                        return show;
                    })
                    .sorted(Comparator.reverseOrder())
                    .collect(Collectors.toList());
        }
        return eventList;
    }

    private ContainerTrackingEventMessage enrichFullEmptyIndicatorDescription(ContainerTrackingEventMessage containerTrackingEventMessage) {
        if (containerTrackingEventMessage.getFullEmptyIndicatorDescription() == null && containerTrackingEventMessage.getFullEmptyIndicatorCode() != null) {
            String description = fullEmptyIndicatorCodeDescription.getString(containerTrackingEventMessage.getFullEmptyIndicatorCode());
            containerTrackingEventMessage.setFullEmptyIndicatorDescription(description);
        }
        return containerTrackingEventMessage;
    }

    private ContainerTrackingEventMessage enrichContainerType(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String equipmentTypeId = containerTrackingEventMessage.getEquipmentTypeId();
        if (equipmentTypeId != null && containerTrackingEventMessage.getEquipmentType() == null) {
            Optional<ContainerType> containerType = containerTypeService.getContainerGroupType(equipmentTypeId);
            containerType.ifPresent(containerTrackingEventMessage::setEquipmentType);
        }
        return containerTrackingEventMessage;
    }

    private ContainerTrackingEventMessage enrichStatusLocation(ContainerTrackingEventMessage containerTrackingEventMessage) {
        String statusLocationCode = containerTrackingEventMessage.getStatusLocationCode();
        if (statusLocationCode != null && containerTrackingEventMessage.getStatusLocation() == null) {
            Optional<Geography> statusLocation = geographyService.getByLocationCode(statusLocationCode);
            statusLocation.ifPresent(geo -> containerTrackingEventMessage.setStatusLocation(new GeographyWithoutSubdivision(geo)));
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
