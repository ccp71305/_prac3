package com.inttra.mercury.visibility.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.visibility.model.Container;
import com.inttra.mercury.visibility.service.ContainerTrackingService;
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
public class VisibilityResource {

    private ContainerTrackingService containerTrackingService;

    @Inject
    public VisibilityResource(ContainerTrackingService containerTrackingService) {
        this.containerTrackingService = containerTrackingService;
    }

    @GET
    @Timed
    @Path("/containers")
    @ApiOperation(value = "Fetch all events that associated with an identifier which can be either inttra_reference, bill_of_lading, booking_number or equipment_id. " +
     "Events are grounded by different containers. Note: Using broad_search_key param will search through all types of indexes, while inttra_reference, bill_of_lading, " +
     "booking_number or equipment_id param will search a specific index type.")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> getContainers(@Context SecurityContext sc,
                                         @QueryParam("inttra_reference") String inttraReference,
                                         @QueryParam("bill_of_lading") String billOfLading,
                                         @QueryParam("booking_number") String bookingNumber,
                                         @QueryParam("equipment_id") String equipmentId,
                                         @QueryParam("broad_search_key") String broadSearchKey) {
        if (inttraReference != null) {
            return containerTrackingService.searchContainerEventsByBkInttraReference(inttraReference);
        } else if (billOfLading != null) {
            return containerTrackingService.searchContainerEventsByBookingNumberOrBillOfLading(billOfLading);
        } else if (bookingNumber != null) {
            return containerTrackingService.searchContainerEventsByBookingNumberOrBillOfLading(bookingNumber);
        } else if (equipmentId != null) {
            return containerTrackingService.searchContainerEventsByEquipmentId(equipmentId);
        } else if (broadSearchKey != null) {
            return containerTrackingService.searchContainerEventsThroughAllKeys(broadSearchKey);
        }
        return Collections.emptyList();
    }
}
