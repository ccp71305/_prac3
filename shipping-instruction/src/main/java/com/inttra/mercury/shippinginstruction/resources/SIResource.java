package com.inttra.mercury.shippinginstruction.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.service.SIService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;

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
    @Timed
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
    @Timed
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

    /**
     * Get by oracle draft id
     */
    @GET
    @Path("/draft/draftId/{draftID}")
    public SIDraftResponse getSIDraftByDraftId(@Context SecurityContext sc, @PathParam("draftID") String draftID) {
        if (!Strings.isNullOrEmpty(draftID)) {
            SIDraftResponse draft = siService.getSIDraftByDraftID(draftID);
            if (draft == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return draft;
        }
        throw new WebApplicationException(Response.Status.BAD_REQUEST);
    }

    @GET
    @Path("/siforbl")
    public SIDetailForBillOfLading findSIForBillOfLading(@Context SecurityContext sc,
                                            @NotNull @QueryParam("carrierId") Integer carrierId,
                                            @NotNull @QueryParam("blNumber") String blNumber) {
        InttraPrincipal loggedInUser = (InttraPrincipal) sc.getUserPrincipal();
        if(!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID_INTEGER)) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
        return siService.findSIForBillOfLading(carrierId, blNumber);
    }
}
