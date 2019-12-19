package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.service.SIService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Path("/si")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Search/Summary SI API")
public class SIResource {
    private SIService siService;

    @Inject
    public SIResource(SIService siService) {
        this.siService = siService;
    }

    @GET
    @Path("/summary")
    @ApiOperation(value = "SI Summary - counts of the status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public SummaryResponse getSummaryByCompanyId(@Context SecurityContext sc,
                                                 @NotNull @NotEmpty @QueryParam("rangeInDays") int rangeInDays) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return siService.siSummary(actor.getCompanyId(), rangeInDays);
    }
}