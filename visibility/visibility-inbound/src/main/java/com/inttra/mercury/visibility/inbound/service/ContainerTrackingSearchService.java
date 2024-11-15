package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ContainerTrackingSearchService {
    private final ExternalContainerTrackingService containerTrackingService;

    @Inject
    public ContainerTrackingSearchService(ExternalContainerTrackingService containerTrackingService) {
        this.containerTrackingService = containerTrackingService;
    }

    public List<com.inttra.mercury.visibility.common.model.versions.v1.external.Container> getEvents_v1(String inttraBookingReference,
                                                                                                        String carrierBookingReference,
                                                                                                        String billOfLadingNumber,
                                                                                                        String equipmentReference, Integer companyId) {
        List<Container> result =  getEvents(inttraBookingReference, carrierBookingReference, billOfLadingNumber, equipmentReference, companyId);
        return convertContainersToVersion1(result);

    }

    public List<Container> getEvents_v1_2(String inttraBookingReference,
                                          String carrierBookingReference,
                                          String billOfLadingNumber,
                                          String equipmentReference, Integer companyId) {
        return getEvents(inttraBookingReference, carrierBookingReference, billOfLadingNumber, equipmentReference, companyId);
    }

    private List<Container> getEvents(String inttraBookingReference,
                                      String carrierBookingReference,
                                      String billOfLadingNumber,
                                      String equipmentReference, Integer companyId) {
        if (inttraBookingReference != null) {
            return containerTrackingService.searchContainerEventsByBkInttraReference(toUpperCaseAndTrim(inttraBookingReference), companyId);
        } else if (carrierBookingReference != null) {
            return containerTrackingService.searchContainerEventsByBookingNumber(toUpperCaseAndTrim(carrierBookingReference), companyId);
        } else if (billOfLadingNumber != null) {
            return containerTrackingService.searchContainerEventsByBillOfLading(toUpperCaseAndTrim(billOfLadingNumber), companyId);
        } else if (equipmentReference != null) {
            return containerTrackingService.searchContainerEventsByEquipmentId(toUpperCaseAndTrim(equipmentReference), companyId);
        } else {
            return Collections.emptyList();
        }
    }

    public List<com.inttra.mercury.visibility.common.model.versions.v1.external.Container> broadSearchEvents_v1(String broadSearchKey, Integer companyId) {
        List<Container> result =  broadSearchEvents(broadSearchKey, companyId);
        return convertContainersToVersion1(result);
    }

    public List<Container> broadSearchEvents_v1_2(String broadSearchKey, Integer companyId) {
        return broadSearchEvents(broadSearchKey, companyId);
    }

    private List<Container> broadSearchEvents(String broadSearchKey, Integer companyId) {
        if (broadSearchKey != null) {
            return containerTrackingService.searchContainerEventsThroughAllKeys(toUpperCaseAndTrim(broadSearchKey), companyId);
        }
        return Collections.emptyList();
    }

    private static String toUpperCaseAndTrim(String input) {
        if (StringUtils.isBlank(input)) {
            throw new WebApplicationException("No event found", Response.Status.NOT_FOUND);
        }
        return input.trim().toUpperCase();
    }


    public List<com.inttra.mercury.visibility.common.model.versions.v1.external.Container> convertContainersToVersion1(List<Container> containers) {
        if (containers == null || containers.isEmpty()) {
            return Collections.emptyList();
        }
        return containers
                .stream()
                .map(latestContainer -> {
                    return new com.inttra.mercury.visibility.common.model.versions.v1.external.Container(convertEventsToVersion1(latestContainer.getEvents()));
                })
                .collect(Collectors.toList());
    }

    private List<com.inttra.mercury.visibility.common.model.versions.v1.external.ContainerTrackingEventMessage> convertEventsToVersion1(List<ContainerTrackingEventMessage> latestEvents) {
        if (latestEvents == null || latestEvents.isEmpty()) {
            return Collections.emptyList();
        }
        return latestEvents
                .stream()
                .map(latestEvent -> {
                    return com.inttra.mercury.visibility.common.model.versions.v1.external.ContainerTrackingEventMessage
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
                            .comments(latestEvent.getComments() != null && latestEvent.getComments().stream().filter(Objects::nonNull).count() > 0 ? latestEvent.getComments().stream().filter(Objects::nonNull).collect(Collectors.toList()) : null)
                            .transactionDate(latestEvent.getTransactionDate())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
