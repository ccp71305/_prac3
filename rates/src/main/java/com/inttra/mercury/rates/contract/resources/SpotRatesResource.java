package com.inttra.mercury.rates.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.rates.contract.model.spot.canonical.SpotRates;
import com.inttra.mercury.rates.contract.services.CarrierSpotRatesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Path("/spot-rates")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Spot ScheduleRate API")
public class SpotRatesResource {

    private CarrierSpotRatesService carrierSpotRatesService;

    @Inject
    public SpotRatesResource(CarrierSpotRatesService carrierSpotRatesService) {
        this.carrierSpotRatesService = carrierSpotRatesService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company(s)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "carrierScacs", value = "Comma separated list of carrier scac codes. Leave empty for all carreirs", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "originUnloc", value = "UNECE location code of Origin location", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "departureDate", value = "Date of departure from Origin location)", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "destinationUnloc", value = "UNECE location code of Destination location", required = true, dataType = "string", paramType = "query")
            @ApiImplicitParam(name = "containerType", value = "ISO container type", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "containerQuantity", value = "Number of containers", required = true, dataType = "string", paramType = "query")
    })
    @Path("/{inttraCompanyId}")
    public SpotRates getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                              @QueryParam("carrierScacs") String scacs,
                                              @QueryParam("originUnloc") String originUnLoc,
                                              @QueryParam("departureDate") String departureDate,
                                              @QueryParam("destinationUnloc") String destinationUnloc,
                                              @QueryParam("containerType") String containerType,
                                              @QueryParam("containerQuantity") String containerQuantity) {
        final InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();

        return carrierSpotRatesService.getSpotRateOffersForInttraCompanyId(
                actor,
                inttraCompanyId,
                scac,
                departureDate,
                containerList,
                originUnloc,
                destinationUnloc);
    }

    @Timed
    @POST
    @Path("/saveLinkToInttraRef")
    @ApiOperation("saves inttraReference and spot rate contract Number to dynamo")
    public boolean saveSpotRateLinkToInttraReference(@Context SecurityContext securityContext,
                                                     SaveSpotRateRef saveSpotRateRef) {
        final InttraPrincipal actor = (InttraPrincipal) securityContext.getUserPrincipal();
        return carrierSpotRatesService.saveSpotRateLinkToInttraReference(new Audit(actor), saveSpotRateRef);
    }

    @Timed
    @GET
    @Path("/isSpotRateBooking/{inttraReferenceId}")
    @ApiOperation("verify a booking is Spot Rate Or Not, given its INTTRA reference ID")
    public SpotRates isSpotRateBooking(@Context SecurityContext sc,
                                       @NotEmpty @PathParam("inttraReferenceId") String inttraReference) {
        return carrierSpotRatesService.isSpotRateBooking(inttraReference);
    }
}
