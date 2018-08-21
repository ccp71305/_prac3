package com.inttra.mercury.booking.rapidreservation.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservationConfiguration;
import com.inttra.mercury.booking.rapidreservation.service.RapidReservationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.util.List;
import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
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

@Path("/rapidreservation")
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
    public RapidReservationConfiguration createOrUpdateRapidReservationConfiguration(@Context SecurityContext secContxt,
                                                                                     @Valid RapidReservationConfiguration rapidReservationConfiguration) {
        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return rapidReservationService.createOrUpdateRapidReservationConfiguration(actor, rapidReservationConfiguration);
    }

    @POST
    @Timed
    @RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Update a range list for the specified carrier & condition",
        notes = "BOOKING_ADMIN role is required")
    @Path("/update/{carrierId}/{configId}")
    public RapidReservationConfiguration addOrUpdateRange(@Context SecurityContext secContxt,
                                                          @NotEmpty @PathParam("carrierId") String carrierId,
                                                          @NotEmpty @PathParam("configId") String configId, Range range) {
        InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return rapidReservationService.addOrUpdateRange(actor, carrierId, configId, range);
    }

    @GET
    @Timed
    @Path("/view/{carrierId}")
    public List<RapidReservationConfiguration> getRapidReservationConfigurations(@Context SecurityContext secContxt,
                                                                                 @NotEmpty @PathParam("carrierId") String carrierId) {
        return rapidReservationService.getRapidReservationConfigurationsForCarrier(carrierId);
    }

    @POST
    @Timed
    @Path("/delete/{carrierId}")
    public void deleteRapidReservationConfigurations(@Context SecurityContext secContxt,
                                                     @NotEmpty @PathParam("carrierId") String carrierId,
                                                     @QueryParam("configId") String configId) {
        rapidReservationService.deleteRapidReservationConfigurationsForCarrier(carrierId, configId);
    }
}
