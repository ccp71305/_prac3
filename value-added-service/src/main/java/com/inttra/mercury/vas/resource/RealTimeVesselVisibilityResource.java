package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.service.VesslVisibilityClientService;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.jdbc.pool.ClassLoaderUtil;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.UUID;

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

        log.info("On the resource for routing Request");
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        RoutingsResponse response =  populateDummyResponse();
        log.info("Routing response ready");
        return response;
        //return vesslVisibilityClientService.getRoutings(routingsRequest, actor);

    }

    private RoutingsResponse populateDummyResponse() {

        try{
            RoutingsResponse response =
                    new Gson().fromJson(new FileReader(RealTimeVesselVisibilityResource.class.getClassLoader().getResource(
                            "routings.json").getFile()),
                    RoutingsResponse.class);
            response.setCarrierUniqueResponseId(UUID.randomUUID().toString());
            response.setId(UUID.randomUUID().toString());
            log.info(new Gson().toJson(response));
            return response;
        }catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
