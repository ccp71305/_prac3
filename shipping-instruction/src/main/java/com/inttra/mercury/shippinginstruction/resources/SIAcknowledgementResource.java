package com.inttra.mercury.shippinginstruction.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.service.SIService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

@Path("/acknowledge")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Acknowledge SI API")
public class SIAcknowledgementResource {
    private SIService siService;

    @Inject
    public SIAcknowledgementResource(SIService siService) {
        this.siService = siService;
    }

    @PUT
    @Timed
    @ApiOperation(value = "SI Update Acknowledgement Status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public Boolean updateSIAcknowledge(@Context SecurityContext sc,
                                       @NotNull SIAcknowledgementRequest req) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return siService.updateSIAcknowledge(req.getSiInttraReference(), actor, req);
    }
}
