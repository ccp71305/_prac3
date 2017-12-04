package com.inttra.mercury.cam.allocation.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.constraints.Min;
import javax.ws.rs.Consumes;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.PUT;
import javax.ws.rs.GET;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.ArrayList;

@Path("/allocations")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AllocationResource {

    private AllocationService allocationService;

    @Inject
    public AllocationResource(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @PUT
    @Path("allocate-teu")
    @Timed
    @RolesAllowed({"ALLOCATION_EDIT", "ALLOCATION_SUPER"})
    public List<Allocation> update(@Context SecurityContext securityContext,
                                   @QueryParam("forecastId") String forecastId,
                                   @QueryParam("supplyId") String supplyId,
                                   @QueryParam("quantity") @Min(value = 0L, message = "The value must be positive") int quantity) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return allocationService.updateAllocationsQuantity(forecastId, supplyId, quantity, user);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path("details")
    @RolesAllowed({"ALLOCATION_SUPER"})
    public List<AllocationDetails> getAllocationDetails(@Context SecurityContext securityContext,
                                       @QueryParam("from") Integer from,
                                       @QueryParam("to") Integer to) throws NetworkParticipantNotFoundException {
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }


        final User user = (User) securityContext.getUserPrincipal();
        try {

            //TODO replace with real logic
            ArrayList<AllocationDetails> allocationDetailsList = new ArrayList<AllocationDetails>();

            AllocationDetails allocationDetails = new AllocationDetails("allocationId", "supplyId", "forecastID", 201752,
                    1,1,"22G0", "20 Standard Dry","customer Name", "customer Alias", "NLRTM", "USNYC", "MAEU","MAERSK",
                    "contract number", "EU-NA", "TA1", "TA1 Westbound");

            allocationDetailsList.add(allocationDetails);

            return allocationDetailsList;
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

}
