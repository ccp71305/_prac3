package com.inttra.mercury.shippinginstruction.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.service.SIInttraService;
import com.inttra.mercury.shippinginstruction.service.SIService;
import io.dropwizard.validation.Validated;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Search/Summary SI API")
public class SIResource {
    private SIService siService;
    private SIInttraService siInttraService;

    @Inject
    public SIResource(SIService siService, SIInttraService siInttraService) {
        this.siService = siService;
        this.siInttraService = siInttraService;
    }

    @GET
    @Path("/summary")
    @ApiOperation(value = "SI Summary - counts of the status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public SummaryResponse getSummaryByCompanyId(@Context SecurityContext sc,
                                                 @NotNull @QueryParam("rangeInDays") Integer rangeInDays) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return siService.getSISummary(actor.getCompanyId(), rangeInDays);
    }

    @POST
    @Path("/draft")
    @ApiOperation(value = "SI Summary - counts of the status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "ShipmentType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response saveDraft(@Context SecurityContext sc, SIDraft siDraft) {
        resolvePackageTypes(siDraft);
        SIDraftResponse response = siService.save(siDraft);
        return Response.ok(response).build();
    }

    @GET
    @Path("/draft/{siDraftID}")
    @ApiOperation(value = "SI Summary - counts of the status ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "ShipmentType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response getSIDraft(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("siDraftID") String siDraftID) {
        SIDraftResponse response = siService.getSIDraftByID(siDraftID);
        return Response.ok(response).build();
    }

    @GET
    @Path("/packageType/{packageTypeCode}")
    @ApiOperation(value = "Package Type - List the Package Type ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "PackageType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response getPackageTypeByCode(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("packageTypeCode") String packageTypeCode) {
        PackageType response = siInttraService.getPackageType(packageTypeCode);
        return Response.ok(response).build();
    }

    @PUT
    @Path("/draft/{siDraftID}")
    public Response updateSIID(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("siDraftID") String siDraftID, SIDraft siDraft) {
        SIDraftResponse response = siService.getSIDraftByID(siDraftID);
        if (response == null || response.getSiDraftID() != siDraftID) {
            if(siDraft != null && siDraft.getSiId() != null && !siDraft.getSiId().isEmpty()) {
                return Response.ok(siService.updateSIID(siDraftID, siDraft.getSiId())).build();
            }else{
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    private void resolvePackageTypes(SIDraft siDraft) {
        Set<String> packageTypeCodes = new HashSet<String>();

        if (siDraft.getCargo() != null) {
            siDraft.getCargo().forEach(x -> {
                if (x.getPackageTypeCode() != null) {
                    packageTypeCodes.add(x.getPackageTypeCode());
                }
            });
        }

        Map<String, PackageType> packageTypeMap = siInttraService.getPackageTypesByCodes(packageTypeCodes);

        if (siDraft.getCargo() != null) {
            siDraft.getCargo().forEach(x -> {
                if (x.getPackageTypeCode() != null) {
                    PackageType packageType = packageTypeMap.get(x.getPackageTypeCode());
                    if (packageType != null) {
                        x.setPackageTypeCode(String.valueOf(packageType.getPackageTypeId()));
                        x.setPackageTypeDescription(packageType.getDescription());
                    }
                }
            });
        }
    }
}
