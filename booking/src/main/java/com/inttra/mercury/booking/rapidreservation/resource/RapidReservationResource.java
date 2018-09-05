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
import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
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
