package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.containerEvent.Channel;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventResponse;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.inbound.service.ContainerEventService;
import com.inttra.mercury.visibility.inbound.service.ContainerTrackingSearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/")
@Slf4j
@Api(value = "Visibility API")
public class ContainerTrackingResource {
    private final ContainerTrackingSearchService containerTrackingSearchService;
    private final ContainerEventService containerEventService;

    @Inject
    public ContainerTrackingResource(ContainerTrackingSearchService containerTrackingSearchService,
                                     ContainerEventService containerEventService) {
        this.containerTrackingSearchService = containerTrackingSearchService;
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
        final InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
        return containerTrackingSearchService.getEvents_v1(inttraBookingReference, carrierBookingReference, billOfLadingNumber, equipmentReference, actor.getCompanyId());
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
        final InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
        return containerTrackingSearchService.broadSearchEvents_v1(broadSearchKey, actor.getCompanyId());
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
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return containerTrackingSearchService.getEvents_v1_2(inttraBookingReference, carrierBookingReference, billOfLadingNumber, equipmentReference, actor.getCompanyId());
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
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return containerTrackingSearchService.broadSearchEvents_v1_2(broadSearchKey, actor.getCompanyId());
    }

    // VERSION 1.2
    @POST
    @Timed
    @ApiOperation(value = "Submit container status event", response = ContainerEventResponse.class)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/v1.2/event")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    public ContainerEventResponse createContainerEvent(@Context SecurityContext sc,
                                                       ContainerEventSubmission containerEventSubmission) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        populateChannelAndProvider(containerEventSubmission, actor);

        return containerEventService.createContainerEvent(containerEventSubmission);
    }

    private static void populateChannelAndProvider(ContainerEventSubmission containerEventSubmission, InttraPrincipal actor) {
        if (containerEventSubmission.getChannel() == null || containerEventSubmission.getChannel() != Channel.WATERMILL) {
            containerEventSubmission.setChannel(Channel.API);
            containerEventSubmission.setProvider(String.valueOf(actor.getCompanyId()));
        }
    }

    // VERSION 1.2
    @GET
    @Timed
    @ApiOperation(
            value = "Get event by internal ID", hidden = true)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/v1.2/event/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    public List<ContainerEvent> getContainerEvent(@Context SecurityContext sc,
                                                  @PathParam("id") String id) {
        return containerEventService.getById(id);
    }

}
