package com.inttra.mercury.shippinginstruction.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.service.SIInttraService;
import com.inttra.mercury.shippinginstruction.service.SIService;
import com.inttra.mercury.shippinginstruction.util.Constants;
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

    @Inject
    public SIResource(SIService siService) {
        this.siService = siService;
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
    @ApiOperation(value = "SI Draft Create")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "ShipmentType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response saveDraft(@Context SecurityContext sc, SIDraft siDraft) {
        SIDraftResponse response = siService.save(siDraft);
        return Response.ok(response).build();
    }

    @GET
    @Path("/draft/{siDraftID}")
    @ApiOperation(value = "SI Draft Get")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "ShipmentType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response getSIDraft(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("siDraftID") String siDraftID) {
        SIDraftResponse response = siService.getSIDraftByID(siDraftID);
        return Response.ok(response).build();
    }

    /**
     * Get by oracle draft id
     */
    @GET
    @Path("/draft/draftId/{draftID}")
    @ApiOperation(value = "SI Draft Get By Draft ID")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "ShipmentType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response getSIDraftByDraftId(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("draftID") String draftID) {
        SIDraftResponse response = siService.getSIDraftByDraftID(draftID);
        return Response.ok(response).build();
    }

    @GET
    @Path("/packageType/{packageTypeCode}")
    @ApiOperation(value = "Package Type - List the Package Type ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "PackageType", example = "FCL", required = true, dataType = "string", paramType = "header")})
    public Response getPackageTypeByCode(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("packageTypeCode") String packageTypeCode) {
        return Response.ok(siService.getPackageType(packageTypeCode)).build();
    }

    @PUT
    @Path("/draft/{siDraftID}")
    public Response updateSIID(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("siDraftID") String siDraftID, SIDraft siDraft) {
        SIDraftResponse response = siService.getSIDraftByID(siDraftID);
        if (response == null || response.getSiDraftID() != siDraftID) {
            if (siDraft != null && siDraft.getSiId() != null && !siDraft.getSiId().isEmpty()) {
                return Response.ok(siService.updateSIID(siDraftID, siDraft.getSiId())).build();
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @PUT
    @Path("/draft/")
    public Response updateSIID(@Context SecurityContext sc, SIUpdateRequest siUpdateRequest) {
        SIDraftResponse response = siService.getSIDraftByID(siUpdateRequest.getDraftID());
        if (response == null || response.getSiDraftID() != siUpdateRequest.getSiDraftID()) {
            if (siUpdateRequest.getSiDraft() != null && siUpdateRequest.getSiDraft().getSiId() != null && !siUpdateRequest.getSiDraft().getSiId().isEmpty()) {
                return Response.ok(siService.updateSIID(siUpdateRequest.getSiDraftID(), siUpdateRequest.getSiDraft().getSiId())).build();
            }else if (siUpdateRequest.getDraftID() != null && !siUpdateRequest.getDraftID().isEmpty()) {
                return Response.ok(siService.updateDraftID(siUpdateRequest.getSiDraftID(), siUpdateRequest.getDraftID())).build();
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }
}
