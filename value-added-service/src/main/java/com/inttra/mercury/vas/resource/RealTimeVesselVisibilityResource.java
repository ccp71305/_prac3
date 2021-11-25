package com.inttra.mercury.vas.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.service.RealTimeVesslVisibilityClientService;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Path("/rtvsv")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Real Time Vessel Visibility API")
public class RealTimeVesselVisibilityResource {

    private final RealTimeVesslVisibilityClientService realTimeVesslVisibilityClientService;

    @Inject
    public RealTimeVesselVisibilityResource(RealTimeVesslVisibilityClientService realTimeVesslVisibilityClientService) {
        this.realTimeVesslVisibilityClientService = realTimeVesslVisibilityClientService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get the Contract Party information using a contract number from HAPAG-LLYOD")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/contract-parties/{contractOrPartyNumber}/{scacCode}")
    public PartyResponse getContractParties(@Context SecurityContext sc,
                                            @ApiParam(name = "contractOrPartyNumber", value = "Contract/Tariff Number from booking", required = true) @PathParam("contractOrPartyNumber") String contractOrPartyNumber,
                                            @ApiParam(name = "scacCode", value = "SCAC Code of the carrier selected in Booking", required = true) @PathParam("scacCode") String scacCode) {


        //return realTimeVesslVisibilityClientService.


        List<PartyResponse> stndResponseTemple = new ArrayList<>();
        PartyResponse successResponse = PartyResponse.builder().contractPartyIdentificator("ABC-1").contractPartyShortName("ABC Company").validityOfContract("2021-11-02").build();
        PartyResponse errResponse1 = PartyResponse.builder().errorResponse(ErrorResponse.builder().title("INVALID_SYNTAX").status(400).description("The request could not be understood by the server due to incorrect syntax.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse2 = PartyResponse.builder().errorResponse(ErrorResponse.builder().title("NO_VALID_AUTHENTICATION").status(401).description("NO_VALID_AUTHENTICATION").globalTransactionId("123456").build()).build();
        PartyResponse errResponse3 = PartyResponse.builder().errorResponse(ErrorResponse.builder().title("FORBIDDEN").status(403).description("The client did not have permission to access the requested resource.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse4 = PartyResponse.builder().errorResponse(ErrorResponse.builder().title("NO_CONTRACT_PARTY_FOUND_TO_COMMERCIAL_REFERENCE").status(404).description("No contract party could be found based on the entered commercial-reference.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse5 = PartyResponse.builder().errorResponse(ErrorResponse.builder().title("NO_DISTINCT_CONTRACT_PARTY_FOUND_TO_COMMERCIAL_REFERENCE").status(409).description("No distinct contract party could be found to the entered commercial-reference.").globalTransactionId("123456").build()).build();
        PartyResponse errResponse6 = PartyResponse.builder().errorResponse(ErrorResponse.builder().title("SERVICE_UNAVAILABLE").status(503).description("Connection timed out.").globalTransactionId("123456").build()).build();
        stndResponseTemple.add(successResponse);
        stndResponseTemple.add(errResponse1);
        stndResponseTemple.add(errResponse2);
        stndResponseTemple.add(errResponse3);
        stndResponseTemple.add(errResponse4);
        stndResponseTemple.add(errResponse5);
        stndResponseTemple.add(errResponse6);


        return stndResponseTemple.get(new Random().ints(0, 7).iterator().nextInt());
    }
}
