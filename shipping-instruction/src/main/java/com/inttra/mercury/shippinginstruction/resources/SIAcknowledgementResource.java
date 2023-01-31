package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.service.SIService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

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
    @ApiOperation(value = "SI Update Acknowledgement Status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public Boolean updateSIAcknowledge(@Context SecurityContext sc,
                                       @NotNull SIAcknowledgementRequest req) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return siService.updateSIAcknowledge(req.getSiInttraReference(), actor, req);
    }
}
