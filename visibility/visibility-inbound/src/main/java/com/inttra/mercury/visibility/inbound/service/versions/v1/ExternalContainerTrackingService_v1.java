package com.inttra.mercury.visibility.inbound.service.versions.v1;

import com.google.inject.Inject;
import com.inttra.mercury.messaging.util.Json;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.model.versions.v1.external.ContainerTrackingEventMessage_v1;
import com.inttra.mercury.visibility.common.model.versions.v1.external.Container_v1;
import com.inttra.mercury.visibility.inbound.service.ExternalContainerTrackingService;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class ExternalContainerTrackingService_v1 {
    private final ExternalContainerTrackingService externalContainerTrackingService;

    @Inject
    public ExternalContainerTrackingService_v1(ExternalContainerTrackingService externalContainerTrackingService) {
        this.externalContainerTrackingService = externalContainerTrackingService;
    }

    public List<Container_v1> searchContainerEventsByBkInttraReference(String id) {
        List<Container> containers = externalContainerTrackingService.searchContainerEventsByBkInttraReference(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container_v1> searchContainerEventsByEquipmentId(String id) {
        List<Container> containers = externalContainerTrackingService.searchContainerEventsByEquipmentId(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container_v1> searchContainerEventsByBookingNumber(String id) {
        List<Container> containers = externalContainerTrackingService.searchContainerEventsByBookingNumber(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container_v1> searchContainerEventsByBillOfLading(String id) {
        List<Container> containers = externalContainerTrackingService.searchContainerEventsByBillOfLading(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container_v1> searchContainerEventsThroughAllKeys(String id) {
        List<Container> containers = externalContainerTrackingService.searchContainerEventsThroughAllKeys(id);
        return convertContainersToVersion1(containers);
    }

    private List<Container_v1> convertContainersToVersion1(List<Container> containers) {
        if (containers == null || containers.isEmpty()) {
            return Collections.emptyList();
        }
        return containers
                .stream()
                .map(latestContainer -> {
                    return new Container_v1(convertEventsToVersion1(latestContainer.getEvents()));
                })
                .collect(Collectors.toList());
    }

    private List<ContainerTrackingEventMessage_v1> convertEventsToVersion1(List<ContainerTrackingEventMessage> latestEvents) {
        if (latestEvents == null || latestEvents.isEmpty()) {
            return Collections.emptyList();
        }
        return latestEvents
                .stream()
                .map(latestEvent -> {
                    return ContainerTrackingEventMessage_v1
                            .builder()
                            .carrierScac(latestEvent.getCarrierScac())
                            .carrierBookingReference(latestEvent.getCarrierBookingReference())
                            .billOfLadingNumber(latestEvent.getBillOfLadingNumber())
                            .inttraBookingReference(latestEvent.getInttraBookingReference())
                            .equipmentReference(latestEvent.getEquipmentReference())
                            .equipmentSizeTypeCode(latestEvent.getEquipmentSizeTypeCode())
                            .equipmentSizeTypeDescription(latestEvent.getEquipmentSizeTypeDescription())
                            .sealNumber(latestEvent.getSealNumber())
                            .eventTypeCode(latestEvent.getEventTypeCode())
                            .eventTypeDescription(latestEvent.getEventTypeDescription())
                            .eventDateTime(latestEvent.getEventDateTime())
                            .eventLocation(latestEvent.getEventLocation())
                            .eventClassifierCode(latestEvent.getEventClassifierCode())
                            .emptyIndicatorCode(latestEvent.getEmptyIndicatorCode())
                            .emptyIndicatorCodeDescription(latestEvent.getEmptyIndicatorCodeDescription())
                            .vesselName(latestEvent.getVesselName())
                            .vesselIMONumber(latestEvent.getVesselIMONumber())
                            .voyageNumber(latestEvent.getVoyageNumber())
                            .transportationDetails(latestEvent.getTransportationDetails())
                            .transactionDate(latestEvent.getTransactionDate())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
