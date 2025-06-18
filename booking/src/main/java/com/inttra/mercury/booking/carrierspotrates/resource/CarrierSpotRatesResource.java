package com.inttra.mercury.booking.carrierspotrates.resource;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.service.CarrierSpotRatesService;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.util.Json;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;

@Slf4j
@Path("/carrier-spot-rates")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Spot ScheduleRate API")
public class CarrierSpotRatesResource {

    private CarrierSpotRatesService carrierSpotRatesService;

    @Inject
    public CarrierSpotRatesResource(CarrierSpotRatesService carrierSpotRatesService) {
        this.carrierSpotRatesService = carrierSpotRatesService;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company")
    @Path("/{inttraCompanyId}")
    public SpotRates getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                              @NotEmpty @PathParam("inttraCompanyId") String inttraCompanyId,
                                              @NotEmpty @QueryParam("departureDate") String departureDate,
                                              @NotEmpty @QueryParam("originUnloc") String originUnloc,
                                              @NotEmpty @QueryParam("destinationUnloc") String destinationUnloc,
                                              @NotEmpty @QueryParam("containersJson") String containers,
                                              @QueryParam("carrierScac") String scac) {

        final InttraPrincipal actor = (InttraPrincipal) secContxt.getUserPrincipal();

        List<Container> containerList = null;
        try {
            containerList = Json.fromJsonArrayString(containers, new TypeReference<List<Container>>() {
            });

        } catch (Exception illegalArgumentException) {
            log.error("Exception while getting CarrierSpotRateOffers", illegalArgumentException);
            throw new IllegalArgumentException("Container JSON String is invalid. valid Example: [{\"count\":10,\"isoCode\":\"40DRY\"},{\"count\":10,\"isoCode\":\"20DRY\"}] ");
        }

        return carrierSpotRatesService.getOffers(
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
