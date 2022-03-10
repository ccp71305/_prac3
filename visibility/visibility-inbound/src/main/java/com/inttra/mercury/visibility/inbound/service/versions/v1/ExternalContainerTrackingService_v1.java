package com.inttra.mercury.visibility.inbound.service.versions.v1;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.versions.v1.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.model.versions.v1.external.Container;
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

    public List<Container> searchContainerEventsByBkInttraReference(String id) {
        List<com.inttra.mercury.visibility.common.model.external.Container> containers = externalContainerTrackingService.searchContainerEventsByBkInttraReference(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container> searchContainerEventsByEquipmentId(String id) {
        List<com.inttra.mercury.visibility.common.model.external.Container> containers = externalContainerTrackingService.searchContainerEventsByEquipmentId(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container> searchContainerEventsByBookingNumber(String id) {
        List<com.inttra.mercury.visibility.common.model.external.Container> containers = externalContainerTrackingService.searchContainerEventsByBookingNumber(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container> searchContainerEventsByBillOfLading(String id) {
        List<com.inttra.mercury.visibility.common.model.external.Container> containers = externalContainerTrackingService.searchContainerEventsByBillOfLading(id);
        return convertContainersToVersion1(containers);
    }

    public List<Container> searchContainerEventsThroughAllKeys(String id) {
        List<com.inttra.mercury.visibility.common.model.external.Container> containers = externalContainerTrackingService.searchContainerEventsThroughAllKeys(id);
        return convertContainersToVersion1(containers);
    }

    private List<Container> convertContainersToVersion1(List<com.inttra.mercury.visibility.common.model.external.Container> containers) {
        if (containers == null || containers.isEmpty()) {
            return Collections.emptyList();
        }
        return containers
                .stream()
                .map(latestContainer -> {
                    return new Container(convertEventsToVersion1(latestContainer.getEvents()));
                })
                .collect(Collectors.toList());
    }

    private List<ContainerTrackingEventMessage> convertEventsToVersion1(List<com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage> latestEvents) {
        if (latestEvents == null || latestEvents.isEmpty()) {
            return Collections.emptyList();
        }
        return latestEvents
                .stream()
                .map(latestEvent -> {
                    return ContainerTrackingEventMessage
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
