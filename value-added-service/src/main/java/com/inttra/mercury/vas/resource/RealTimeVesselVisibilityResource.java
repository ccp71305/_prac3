package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import com.google.inject.Inject;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.service.RealTimeVesslVisibilityClientService;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.FileReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Path("/vsv")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Real Time Vessel Space Visibility API")
public class RealTimeVesselVisibilityResource {

    private final RealTimeVesslVisibilityClientService realTimeVesslVisibilityClientService;

    @Inject
    public RealTimeVesselVisibilityResource(RealTimeVesslVisibilityClientService realTimeVesslVisibilityClientService) {
        this.realTimeVesslVisibilityClientService = realTimeVesslVisibilityClientService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get the Contract Party information using a contract number from selected carrier")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/contract-parties/{contractOrPartyNumber}/{scacCode}")
    public PartyResponse getContractParties(@Context SecurityContext sc,
                                            @ApiParam(name = "contractOrPartyNumber", value = "Contract/Tariff Number from booking", required = true) @PathParam("contractOrPartyNumber") String contractOrPartyNumber,
                                            @ApiParam(name = "scacCode", value = "SCAC Code of the carrier selected in Booking", required = true) @PathParam("scacCode") String scacCode) {

        List<PartyResponse> stndResponseTemplates = getPartyResponses();
        return stndResponseTemplates.get(new Random().ints(0, 7).iterator().nextInt());
    }

    @POST
    @Timed
    @ApiOperation(value = "Get the Vessel Space Availability schedule for selected request parameters")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/searchSchedules")
    public List<RoutingsResponse> searchSchedules(@Context SecurityContext sc, @ApiParam(name = "routingsRequest", value = "Search parameters for Real Time Vessel Space Availability check", required = true) @NotNull RoutingsRequest routingsRequest) {

        List<RoutingsResponse> routingsTemplate = new ArrayList<>();
        generateRoutings(routingsTemplate);
        return routingsTemplate;
    }

    /**
     *
     * Generate dummy Party responses
     *
     * @return
     */
    private List<PartyResponse> getPartyResponses() {
        List<PartyResponse> stndResponseTemplates = new ArrayList<>();
        PartyResponse successResponse = PartyResponse.builder().contractPartyIdentifier("ABC-1").contractPartyShortName("ABC Company").validityOfContract("2021-11-02").build();
        PartyResponse errResponse1 = PartyResponse.builder().error(ErrorResponse.builder().title("INVALID_SYNTAX").status(400).description("The request could not be understood by the server due to incorrect syntax.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse2 = PartyResponse.builder().error(ErrorResponse.builder().title("NO_VALID_AUTHENTICATION").status(401).description("NO_VALID_AUTHENTICATION").globalTransactionId("123456").build()).build();
        PartyResponse errResponse3 = PartyResponse.builder().error(ErrorResponse.builder().title("FORBIDDEN").status(403).description("The client did not have permission to access the requested resource.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse4 = PartyResponse.builder().error(ErrorResponse.builder().title("NO_CONTRACT_PARTY_FOUND_TO_COMMERCIAL_REFERENCE").status(404).description("No contract party could be found based on the entered commercial-reference.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse5 = PartyResponse.builder().error(ErrorResponse.builder().title("NO_DISTINCT_CONTRACT_PARTY_FOUND_TO_COMMERCIAL_REFERENCE").status(409).description("No distinct contract party could be found to the entered commercial-reference.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse6 = PartyResponse.builder().error(ErrorResponse.builder().title("SERVICE_UNAVAILABLE").status(503).description("Connection timed out.").globalTransactionId("123456").build()).build();
        stndResponseTemplates.add(successResponse);
        stndResponseTemplates.add(errResponse1);
        stndResponseTemplates.add(errResponse2);
        stndResponseTemplates.add(errResponse3);
        stndResponseTemplates.add(errResponse4);
        stndResponseTemplates.add(errResponse5);
        stndResponseTemplates.add(errResponse6);
        return stndResponseTemplates;
    }

    /**
     *  Generate Dummy Routing for testing
     * @param routingsTemplate
     */
    private void generateRoutings(List<RoutingsResponse> routingsTemplate) {
        try {
            URL url = getClass().getClassLoader().getResource("sample_routing.json");
            log.info("Sample JSON : ",url.toString());
            JsonReader reader = new JsonReader(new FileReader(url.toURI().getPath()));
            RoutingsResponse successResponse = new Gson().fromJson(reader, RoutingsResponse.class);
            RoutingsResponse errResponse1 = RoutingsResponse.builder().error(ErrorResponse.builder().title("INVALID_SYNTAX").status(400).description("The request could not be understood by the server due to incorrect syntax.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse2 = RoutingsResponse.builder().error(ErrorResponse.builder().title("NO_VALID_AUTHENTICATION").status(401).description("NO_VALID_AUTHENTICATION").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse3 = RoutingsResponse.builder().error(ErrorResponse.builder().title("FORBIDDEN").status(403).description("The client did not have permission to access the requested resource.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse4 = RoutingsResponse.builder().error(ErrorResponse.builder().title("NO_VOYAGES_FOUND_FOR_ROUTE").status(404).description("No voyages could be found based on the entered scheduling data.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse5 = RoutingsResponse.builder().error(ErrorResponse.builder().title("CONFLICTING_PARAMETERS").status(409).description("The request body contained parameters that are conflicting.").globalTransactionId("123456").build()).build();
            RoutingsResponse errResponse6 = RoutingsResponse.builder().error(ErrorResponse.builder().title("SERVICE_UNAVAILABLE").status(503).description("Connection timed out.").globalTransactionId("123456").build()).build();

            Integer nextRandom = new Random().ints(0, 7).iterator().nextInt();
            log.info("Next Random Response : ",nextRandom);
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

        }
    }
}
