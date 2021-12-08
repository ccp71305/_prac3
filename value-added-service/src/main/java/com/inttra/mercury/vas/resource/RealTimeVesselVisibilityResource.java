package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.DummyData;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsDetails;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.service.VesslVisibilityClientService;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Random;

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
    @Path("/searchSchedules")
    public RoutingsResponse searchSchedules(@Context SecurityContext sc,
                                            @ApiParam(name = "routingsRequest",
                                                          value = "Search parameters for Real Time Vessel " +
                                                                  "Space Availability check",
                                                          required = true) @NotNull RoutingsRequest routingsRequest) {

        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return vesslVisibilityClientService.getRoutings(routingsRequest,actor);

    }
}
