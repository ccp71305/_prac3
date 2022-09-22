package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import com.inttra.mercury.visibility.inbound.service.ExternalContainerTrackingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Path("/")
@Slf4j
@Api(value = "Visibility API")
public class ContainerTrackingResource {
    private ExternalContainerTrackingService containerTrackingService;
    private ContainerEventService containerEventService;

    @Inject
    public ContainerTrackingResource(ExternalContainerTrackingService containerTrackingService,
                                     ContainerEventService containerEventService) {
        this.containerTrackingService = containerTrackingService;
        this.containerEventService = containerEventService;
    }

    // VERSION 1
    @GET
    @Timed
    @ApiOperation(
            value = "Search all events that associated with an identifier which can be either inttra_booking_reference, bill_of_lading_number, carrier_booking_reference or equipment_reference.",
            notes = "Notes: 1. Only one param at a time is supported. 2.Events are grouped by different containers, which contain the latest event information for the container.",
            nickname="getEvents_v1"
    )
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/track")
    @Produces(MediaType.APPLICATION_JSON)
    public List<com.inttra.mercury.visibility.common.model.versions.v1.external.Container> getEvents_v1(@Context SecurityContext sc,
                                                                                                        @ApiParam(name = "inttra_booking_reference", value = "gets all milestone events associated with the equiment. Only events related to the latest shipment to which the equipment is associated should be displayed.")
                                                                                                        @QueryParam("inttra_booking_reference") String inttraBookingReference,
                                                                                                        @ApiParam(name = "carrier_booking_reference", value = "gets all milestone events associated with all equipments associated with the carrier booking reference.")
                                                                                                        @QueryParam("carrier_booking_reference") String carrierBookingReference,
                                                                                                        @ApiParam(name = "bill_of_lading_number", value = "gets all milestone events associated with all equipments associated with the bill of lading number.")
                                                                                                        @QueryParam("bill_of_lading_number") String billOfLadingNumber,
                                                                                                        @ApiParam(name = "equipment_reference", value = "gets all milestone events associated with all equipments associated with the INTTRA booking reference.")
                                                                                                        @QueryParam("equipment_reference") String equipmentReference) {
        List<Container> result =  getEvents(inttraBookingReference, carrierBookingReference, billOfLadingNumber, equipmentReference);
        return convertContainersToVersion1(result);
    }

    // VERSION 1
    @GET
    @Timed
    @ApiOperation(
            value = "Search events through all indexes. {broad_search_key} can be any type within inttra_booking_reference, bill_of_lading_number, carrier_booking_reference or equipment_reference.",
            nickname="broadSearchEvents_v1"
    )

    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/track/{broad_search_key}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<com.inttra.mercury.visibility.common.model.versions.v1.external.Container> broadSearchEvents_v_1(@Context SecurityContext sc,
                                                                                                                 @PathParam("broad_search_key") String broadSearchKey) {
        List<Container> result =  broadSearchEvents(broadSearchKey);
        return convertContainersToVersion1(result);
    }

    // VERSION 1.2
    @GET
    @Timed
    @ApiOperation(
            value = "Search all events that associated with an identifier which can be either inttra_booking_reference, bill_of_lading_number, carrier_booking_reference or equipment_reference.",
            notes = "Notes: 1. Only one param at a time is supported. 2.Events are grouped by different containers, which contain the latest event information for the container.")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/v1.2/track")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> getEvents_v1_2(@Context SecurityContext sc,
                                          @ApiParam(name = "inttra_booking_reference", value = "gets all milestone events associated with the equiment. Only events related to the latest shipment to which the equipment is associated should be displayed.")
                                          @QueryParam("inttra_booking_reference") String inttraBookingReference,
                                          @ApiParam(name = "carrier_booking_reference", value = "gets all milestone events associated with all equipments associated with the carrier booking reference.")
                                          @QueryParam("carrier_booking_reference") String carrierBookingReference,
                                          @ApiParam(name = "bill_of_lading_number", value = "gets all milestone events associated with all equipments associated with the bill of lading number.")
                                          @QueryParam("bill_of_lading_number") String billOfLadingNumber,
                                          @ApiParam(name = "equipment_reference", value = "gets all milestone events associated with all equipments associated with the INTTRA booking reference.")
                                          @QueryParam("equipment_reference") String equipmentReference) {
        return getEvents(inttraBookingReference, carrierBookingReference, billOfLadingNumber, equipmentReference);
    }

    // VERSION 1.2
    @GET
    @Timed
    @ApiOperation(
            value = "Search events through all indexes. {broad_search_key} can be any type within inttra_booking_reference, bill_of_lading_number, carrier_booking_reference or equipment_reference.")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/v1.2/track/{broad_search_key}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> broadSearchEvents_v_1_2(@Context SecurityContext sc,
                                                   @PathParam("broad_search_key") String broadSearchKey) {
        return broadSearchEvents(broadSearchKey);
    }

    // VERSION 1.2
    @POST
    @Timed
    @ApiOperation(value = "Submit container status event", response = ContainerEventResponse.class)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/event")
    @Produces(MediaType.APPLICATION_JSON)
    public ContainerEventResponse createContainerEvent(@Context SecurityContext sc,
                                                       ContainerEventSubmission containerEventSubmission) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return containerEventService.createContainerEvent(containerEventSubmission);
    }

    // VERSION 1.2
    @GET
    @Timed
    @ApiOperation(
            value = "Get event by internal ID", hidden = true)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/event/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ContainerEvent> getContainerEvent(@Context SecurityContext sc,
                                                  @PathParam("id") String id) {
        return containerEventService.getById(id);
    }

    private List<Container> getEvents(String inttraBookingReference,
                                      String carrierBookingReference,
                                      String billOfLadingNumber,
                                      String equipmentReference) {
        if (inttraBookingReference != null) {
            return containerTrackingService.searchContainerEventsByBkInttraReference(toUpperCaseAndTrim(inttraBookingReference));
        } else if (carrierBookingReference != null) {
            return containerTrackingService.searchContainerEventsByBookingNumber(toUpperCaseAndTrim(carrierBookingReference));
        } else if (billOfLadingNumber != null) {
            return containerTrackingService.searchContainerEventsByBillOfLading(toUpperCaseAndTrim(billOfLadingNumber));
        } else if (equipmentReference != null) {
            return containerTrackingService.searchContainerEventsByEquipmentId(toUpperCaseAndTrim(equipmentReference));
        } else {
            return Collections.emptyList();
        }
    }

    private List<Container> broadSearchEvents(String broadSearchKey) {
        if (broadSearchKey != null) {
            return containerTrackingService.searchContainerEventsThroughAllKeys(toUpperCaseAndTrim(broadSearchKey));
        }
        return Collections.emptyList();
    }

    private static String toUpperCaseAndTrim(String input) {
        if (StringUtils.isBlank(input)) {
            throw new WebApplicationException("No event found", Response.Status.NOT_FOUND);
        }
        return input.trim().toUpperCase();
    }


    private List<com.inttra.mercury.visibility.common.model.versions.v1.external.Container> convertContainersToVersion1(List<Container> containers) {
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
                            .transactionDate(latestEvent.getTransactionDate())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
