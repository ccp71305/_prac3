package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.DummyData;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.service.VesslVisibilityClientService;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.ArrayList;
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
    public List<RoutingsResponse> searchSchedules(@Context SecurityContext sc,
                                                  @ApiParam(name = "routingsRequest",
                                                          value = "Search parameters for Real Time Vessel " +
                                                                  "Space Availability check",
                                                          required = true) @NotNull RoutingsRequest routingsRequest) {

        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        vesslVisibilityClientService.getRoutings(routingsRequest,actor);
        List<RoutingsResponse> routingsTemplate = new ArrayList<>();
        generateRoutings(routingsTemplate);
        return routingsTemplate;
    }

    /**
     * Generate Dummy Routing for testing
     *
     * @param routingsTemplate
     */
    private void generateRoutings(List<RoutingsResponse> routingsTemplate) {
        try {
            RoutingsResponse successResponse = new Gson().fromJson(DummyData.ROUTINGS, RoutingsResponse.class);
            RoutingsResponse errResponse1 = RoutingsResponse.builder().error(ErrorResponse.builder().title(
                    "INVALID_SYNTAX").statusCode(400).detail("The request could not be understood by the server due to " +
                    "incorrect syntax.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse2 = RoutingsResponse.builder().error(ErrorResponse.builder().title(
                    "NO_VALID_AUTHENTICATION").statusCode(401).detail("NO_VALID_AUTHENTICATION").globalTransactionId(
                    "123456").build()).build();
            RoutingsResponse errResponse3 = RoutingsResponse.builder().error(ErrorResponse.builder().title("FORBIDDEN").
                    statusCode(403).detail("The client did not have permission to access the requested resource.").
                    globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse4 = RoutingsResponse.builder().error(ErrorResponse.builder().title(
                    "NO_VOYAGES_FOUND_FOR_ROUTE").statusCode(404).detail("No voyages could be found based on the entered" +
                    " scheduling data.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse5 = RoutingsResponse.builder().error(ErrorResponse.builder().title(
                    "CONFLICTING_PARAMETERS").statusCode(409).detail("The request body contained parameters that are " +
                    "conflicting.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse6 = RoutingsResponse.builder().error(ErrorResponse.builder().title(
                            "SERVICE_UNAVAILABLE").statusCode(503).detail("Connection timed out.").globalTransactionId("123456")
                    .build()).build();

            Integer nextRandom = new Random().ints(0, 7).iterator().nextInt();
            log.info("Next Random Response : ", nextRandom);
            switch (nextRandom) {
                case 0:
                    routingsTemplate.add(successResponse);
                    break;
                case 1:
                    routingsTemplate.add(errResponse1);
                    break;
                case 2:
                    routingsTemplate.add(errResponse2);
                    break;
                case 3:
                    routingsTemplate.add(errResponse3);
                    break;
                case 4:
                    routingsTemplate.add(errResponse4);
                    break;
                case 5:
                    routingsTemplate.add(errResponse5);
                    break;
                case 6:
                    routingsTemplate.add(errResponse6);
            }
        } catch (Exception e) {

            log.error("Resource Load Exception : ", e);
        }
    }
}
