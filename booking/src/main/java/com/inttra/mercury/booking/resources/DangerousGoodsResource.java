package com.inttra.mercury.booking.resources;

import com.google.inject.Inject;
import com.inttra.mercury.booking.dgs.DGSService;
import com.inttra.mercury.booking.model.DGSDetails;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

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
    @Path("/{undg}/{variant}")
    @ApiOperation(value = "Booking - Fetch Dangerous Goods details using primary key of the master")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public DGSDetails getDGSDetails(@NotNull @PathParam("undg") String undg, @PathParam("variant") String variant) {
        try {
            if (Integer.parseInt(undg) > 0) {
                DGSDetails dgsDetails = dgsService.getDGSDetailsById(undg, variant);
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
