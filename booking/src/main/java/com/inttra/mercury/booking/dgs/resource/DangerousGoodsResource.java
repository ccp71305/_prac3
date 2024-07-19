package com.inttra.mercury.booking.dgs.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.model.DGSDetails;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/dgs")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "DGS APIs")
public class DangerousGoodsResource {

    private final DGSService dgsService;

    @Inject
    public DangerousGoodsResource(DGSService dgsService) {
        this.dgsService = dgsService;
    }

    @GET
    @Timed
    @Path("/undg/{undg}")
    @ApiOperation(value = "Booking - Fetch Dangerous Goods details using undg number anc variant")
    @RolesAllowed({"BOOKING_RAC"})
    public DGSDetails getDGSDetails(@NotNull @PathParam("undg") String undg, @QueryParam("variant") String variant) {
        try {
            if (Integer.parseInt(undg) > 0) {
                DGSDetails dgsDetails = dgsService.getDGSDetailsByUndgNumberAndVariant(undg, variant);
                if (dgsDetails != null) {
                    return dgsDetails;
                } else {
                    throw new WebApplicationException(Response.Status.NOT_FOUND);
                }
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } catch (NumberFormatException e) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }
}
