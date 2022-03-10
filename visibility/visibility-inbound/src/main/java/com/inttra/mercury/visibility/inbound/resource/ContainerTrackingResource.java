package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.versions.v1.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.versions.v1.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.versions.v1.external.Container;
import com.inttra.mercury.visibility.inbound.service.versions.v1.ContainerEventService_v1;
import com.inttra.mercury.visibility.inbound.service.versions.v1.ExternalContainerTrackingService_v1;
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

@Path("/")
@Slf4j
@Api(value = "Visibility API - v1")
public class ContainerTrackingResource {
    private ExternalContainerTrackingService_v1 containerTrackingService_v1;
    private ContainerEventService_v1 containerEventService_v1;

    @Inject
    public ContainerTrackingResource(ExternalContainerTrackingService_v1 containerTrackingService_v1,
                                     ContainerEventService_v1 containerEventService_v1) {
        this.containerTrackingService_v1 = containerTrackingService_v1;
        this.containerEventService_v1 = containerEventService_v1;
    }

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
    public List<Container> getEvents(@Context SecurityContext sc,
                                     @ApiParam(name = "inttra_booking_reference", value = "gets all milestone events associated with the equiment. Only events related to the latest shipment to which the equipment is associated should be displayed.")
                                     @QueryParam("inttra_booking_reference") String inttraBookingReference,
                                     @ApiParam(name = "carrier_booking_reference", value = "gets all milestone events associated with all equipments associated with the carrier booking reference.")
                                     @QueryParam("carrier_booking_reference") String carrierBookingReference,
                                     @ApiParam(name = "bill_of_lading_number", value = "gets all milestone events associated with all equipments associated with the bill of lading number.")
                                     @QueryParam("bill_of_lading_number") String billOfLadingNumber,
                                     @ApiParam(name = "equipment_reference", value = "gets all milestone events associated with all equipments associated with the INTTRA booking reference.")
                                     @QueryParam("equipment_reference") String equipmentReference) {
        if (inttraBookingReference != null) {
            return containerTrackingService_v1.searchContainerEventsByBkInttraReference(toUpperCaseAndTrim(inttraBookingReference));
        } else if (carrierBookingReference != null) {
            return containerTrackingService_v1.searchContainerEventsByBookingNumber(toUpperCaseAndTrim(carrierBookingReference));
        } else if (billOfLadingNumber != null) {
            return containerTrackingService_v1.searchContainerEventsByBillOfLading(toUpperCaseAndTrim(billOfLadingNumber));
        } else if (equipmentReference != null) {
            return containerTrackingService_v1.searchContainerEventsByEquipmentId(toUpperCaseAndTrim(equipmentReference));
        } else {
            return Collections.emptyList();
        }
    }

    @GET
    @Timed
    @ApiOperation(
            value = "Search events through all indexes. {broad_search_key} can be any type within inttra_booking_reference, bill_of_lading_number, carrier_booking_reference or equipment_reference.",
            nickname="broadSearchEvents_v1"
    )
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/track/{broad_search_key}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> broadSearchEvents(@Context SecurityContext sc,
                                             @PathParam("broad_search_key") String broadSearchKey) {
        if (broadSearchKey != null) {
            return containerTrackingService_v1.searchContainerEventsThroughAllKeys(toUpperCaseAndTrim(broadSearchKey));
        }
        return Collections.emptyList();
    }

    private static String toUpperCaseAndTrim(String input) {
        if (StringUtils.isBlank(input)) {
            throw new WebApplicationException("No event found", Response.Status.NOT_FOUND);
        }
        return input.trim().toUpperCase();
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Submit container status event",
            response = ContainerEventResponse.class,
            nickname="createContainerEvent_v1"
    )
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/event")
    @Produces(MediaType.APPLICATION_JSON)
    public ContainerEventResponse createContainerEvent(@Context SecurityContext sc,
                                                       ContainerEventSubmission containerEventSubmission) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return containerEventService_v1.createContainerEvent(containerEventSubmission);
    }

    @GET
    @Timed
    @ApiOperation(
            value = "Get event by internal ID",
            hidden = true,
            nickname="getEventById_v1"
    )
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/event/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ContainerEvent> getContainerEvent(@Context SecurityContext sc,
                                                  @PathParam("id") String id) {
        return containerEventService_v1.getById(id);
    }

}
