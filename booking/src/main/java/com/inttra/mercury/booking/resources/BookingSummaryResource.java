package com.inttra.mercury.booking.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Path("/summary")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Search/Summary SI API")
public class BookingSummaryResource {


    @GET
    @ApiOperation(value = "Booking Summary - counts of the status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public BookingSummaryResource getSummaryByCompanyId(@Context SecurityContext sc,
                                                 @NotNull @QueryParam("rangeInDays") Integer rangeInDays) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return null; //siService.getSISummary(actor.getCompanyId(), rangeInDays);
    }
}
