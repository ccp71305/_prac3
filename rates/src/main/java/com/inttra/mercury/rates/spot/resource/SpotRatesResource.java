package com.inttra.mercury.rates.spot.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.service.SpotRatesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;

@Slf4j
@Path("/spot")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Spot ScheduleRate API")
public class SpotRatesResource {

    private final SpotRatesService spotRatesService;

    @Inject
    public SpotRatesResource(SpotRatesService spotRatesService) {
        this.spotRatesService = spotRatesService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company(s)", response = SpotRates.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    public List<SpotRates> getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                                    @ApiParam(name = "carrierScacs", value = "Comma separated list of carrier scac codes. Leave empty for all carriers", required = false) @QueryParam("carrierScacs") String scacs,
                                                    @ApiParam(name = "originUnloc", value = "UNECE location code of Origin location", required = true) @QueryParam("originUnloc") String originUnLoc,
                                                    @ApiParam(name = "departureDate", value = "Date of departure from Origin location)", required = true) @QueryParam("departureDate") String departureDate,
                                                    @ApiParam(name = "destinationUnloc", value = "UNECE location code of Destination location", required = true) @QueryParam("destinationUnloc") String destinationUnloc,
                                                    @ApiParam(name = "containers", value = "Quantity 'x' ISO container type. Multiple containers ( qty 'x' iso type) can be sent, separated by a comma", required = true) @QueryParam("containers") String containers) {
        final InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return spotRatesService.getSpotRateOffersByScac(actor,
                scacs,
                originUnLoc,
                destinationUnloc,
                departureDate,
                containers);
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier INTTRA Company ID", response = SpotRates.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    @Path("/inttraCompanyId/{inttraCompanyId}")
    public List<SpotRates> getCarrierSpotRateOffersByInttraCompanyId(@Context SecurityContext secContxt,
                                                                     @ApiParam(name = "inttraCompanyId", value = "INTTRA Company Id of the carrier offering spot rates", required = true) @PathParam("inttraCompanyId") String inttraCompanyId,
                                                                     @ApiParam(name = "originUnloc", value = "UNECE location code of Origin location", required = true) @QueryParam("originUnloc") String originUnLoc,
                                                                     @ApiParam(name = "departureDate", value = "Date of departure from Origin location)", required = true) @QueryParam("departureDate") String departureDate,
                                                                     @ApiParam(name = "destinationUnloc", value = "UNECE location code of Destination location", required = true) @QueryParam("destinationUnloc") String destinationUnloc,
                                                                     @ApiParam(name = "containers", value = "Quantity 'x' ISO container type. Multiple containers ( qty 'x' iso type) can be sent, separated by a comma", required = true) @QueryParam("containers") String containers) {
        final InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();
        return spotRatesService.getSpotRateOffersByInttraCompanyId(actor,
                inttraCompanyId,
                originUnLoc,
                destinationUnloc,
                departureDate,
                containers);
    }

    @GET
    @Timed
    @ApiOperation(value = "Get persisted Spot PriceLineItem offer by key", response = SpotRates.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
    })
    @Path("/{hashKey}")
    public List<SpotRates> findByHashKey(@Context SecurityContext secContxt,
                                         @ApiParam(name = "hashKey", value = "Unique identifier of persisted spot rates", required = true) @PathParam("hashKey") String hashKey) {
        return spotRatesService.getSpotRateById(hashKey);
    }
}
