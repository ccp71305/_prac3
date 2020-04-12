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
    private SIDao siDao;

    @Inject
    public SIAcknowledgementResource(SIService siService, SIDao siDao) {
        this.siService = siService;
        this.siDao = siDao;
    }

    @PUT
    @ApiOperation(value = "SI Update Acknowlegement Status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public Boolean updateSIAcknowledge(@Context SecurityContext sc,
                                       @NotNull SIAcknowledgementRequest req) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();

        List<SIVersion> siVersions = siDao.findByInttraReferenceNumber(req.getSiInttraReference());
        if (siVersions == null || siVersions.isEmpty()) {
            throw new NotFoundException("SI not found " + req.getSiInttraReference());
        } else {
            if (!actor.getCompanyId().equals(Integer.valueOf(siVersions.get(0).getCarrierId()))) {
                throw new ForbiddenException("No permission to update this SI");
            }
        }

        return siService.updateSIAcknowledge(req.getSiInttraReference(), req.getStatus());
    }
}
