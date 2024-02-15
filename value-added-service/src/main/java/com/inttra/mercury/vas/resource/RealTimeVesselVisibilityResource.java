package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.service.VesslVisibilityClientService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

@Path("/vsv")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Real Time Vessel Space Visibility API")
public class RealTimeVesselVisibilityResource {

    private final VesslVisibilityClientService vesslVisibilityClientService;

    @Inject
    public RealTimeVesselVisibilityResource(VesslVisibilityClientService vesslVisibilityClientService) {
        this.vesslVisibilityClientService = vesslVisibilityClientService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get the Contract Party information using a contract number from selected carrier")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required =
            true, dataType = "string", paramType = "header")})
    @Path("/contract-parties/{contractOrPartyNumber}/{scacCode}")
    public PartyResponse getContractParties(@Context final SecurityContext sc,
                                            @ApiParam(name = "contractOrPartyNumber",
                                                    value = "Contract/Tariff Number from booking",
                                                    required = true)
                                            @PathParam("contractOrPartyNumber") final String contractOrPartyNumber,
                                            @ApiParam(name = "scacCode",
                                                    value = "SCAC Code of the carrier selected in Booking",
                                                    required = true)
                                            @PathParam("scacCode") final String scacCode) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return vesslVisibilityClientService.getContractParties(scacCode, contractOrPartyNumber, actor);
    }

    @POST
    @Timed
    @ApiOperation(value = "Get the Vessel Space Availability schedule for selected request parameters")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>",
            required = true, dataType = "string", paramType = "header")})
    @Path("/search/schedule")
    public RoutingsResponse searchSchedules(@Context SecurityContext sc,
                                            @ApiParam(name = "routingsRequest",
                                                    value = "Search parameters for Real Time Vessel " +
                                                            "Space Availability check",
                                                    required = true) @NotNull RoutingsRequest routingsRequest) {

        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        //return new Gson().fromJson(DummyData.ROUTINGS, RoutingsResponse.class);
        return vesslVisibilityClientService.getRoutings(routingsRequest, actor);
    }
}
