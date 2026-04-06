package com.inttra.mercury.booking.rapidreservation.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.service.RapidReservationService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.util.List;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import org.hibernate.validator.constraints.NotEmpty;

@Path("/rapid-reservation")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Rapid Reservation API")
public class RapidReservationResource {

    private RapidReservationService rapidReservationService;

    @Inject
    public RapidReservationResource(RapidReservationService rapidReservationService) {
        this.rapidReservationService = rapidReservationService;
    }

    @POST
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Configure a rapid reservation configuration for the specified carrier",
        notes = "BOOKING_ADMIN role is required")
    public RapidReservation createOrUpdateRapidReservation(@Context SecurityContext secContxt,
                                                           @Valid RapidReservation rapidReservation) {
        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return rapidReservationService.createOrUpdateRapidReservation(actor, rapidReservation);
    }

    @POST
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Update a range list for the specified carrier & condition",
        notes = "BOOKING_ADMIN role is required")
    @Path("/{inttraCompanyId}/{name}/add-range")
    public RapidReservation addRange(@Context SecurityContext secContxt,
                                             @NotEmpty @PathParam("inttraCompanyId") String inttraCompanyId,
                                             @NotEmpty @PathParam("name") String name, Range range) {
        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return rapidReservationService.addRange(actor, inttraCompanyId, name, range);
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    public List<RapidReservation> getRapidReservation(@Context SecurityContext secContxt,
                                                      @NotEmpty @PathParam("inttraCompanyId") String inttraCompanyId,
                                                      @QueryParam("name") String name) {
        return rapidReservationService.getRapidReservationForInttraCompanyId(inttraCompanyId, name);
    }

    @DELETE
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @Path("/{inttraCompanyId}")
    public void deleteRapidReservationConfigurations(@Context SecurityContext secContxt,
                                                     @NotEmpty @PathParam("inttraCompanyId") String inttraCompanyId,
                                                     @QueryParam("name") String name) throws DBRecordNotFoundException {
        rapidReservationService.deleteRapidReservation(inttraCompanyId, name);
    }
}
