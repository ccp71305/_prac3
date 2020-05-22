package com.inttra.mercury.visibility.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.visibility.model.external.Container;
import com.inttra.mercury.visibility.service.ExternalContainerTrackingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;

@Path("/")
@Slf4j
@Api(value = "Visibility API")
public class ContainerTrackingResource {

    private ExternalContainerTrackingService containerTrackingService;

    @Inject
    public ContainerTrackingResource(ExternalContainerTrackingService containerTrackingService) {
        this.containerTrackingService = containerTrackingService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Fetch all events that associated with an identifier which can be either inttra_booking_reference, bill_of_lading_number, carrier_booking_reference or equipment_reference. " +
     "Events are grouped by different containers. Note: Using broad_search_key param will search through all types of indexes, while inttra_booking_reference, bill_of_lading_number, " +
     "carrier_booking_reference or equipment_reference param will search a specific index type.")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/track")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> getEvents(@Context SecurityContext sc,
                                     @QueryParam("inttra_booking_reference") String inttraBookingReference,
                                     @QueryParam("bill_of_lading_number") String billOfLadingNumber,
                                     @QueryParam("carrier_booking_reference") String carrierBookingReference,
                                     @QueryParam("equipment_reference") String equipmentReference,
                                     @QueryParam("broad_search_key") String broadSearchKey) {
        if (inttraBookingReference != null) {
            return containerTrackingService.searchContainerEventsByBkInttraReference(inttraBookingReference);
        } else if (carrierBookingReference != null) {
            return containerTrackingService.searchContainerEventsByBookingNumber(carrierBookingReference);
        } else if (billOfLadingNumber != null) {
            return containerTrackingService.searchContainerEventsByBillOfLading(billOfLadingNumber);
        } else if (equipmentReference != null) {
            return containerTrackingService.searchContainerEventsByEquipmentId(equipmentReference);
        } else if (broadSearchKey != null) {
            return containerTrackingService.searchContainerEventsThroughAllKeys(broadSearchKey);
        } else {
            return Collections.emptyList();
        }
    }
}
