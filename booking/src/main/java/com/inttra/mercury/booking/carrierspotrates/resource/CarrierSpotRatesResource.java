package com.inttra.mercury.booking.carrierspotrates.resource;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierspotrates.client.CarrierRatesClient;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.util.Json;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/carrier-spot-rates")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Spot ScheduleRate API")
public class CarrierSpotRatesResource {

    private CarrierRatesClient carrierRatesClient;

    @Inject
    public CarrierSpotRatesResource(CarrierRatesClient carrierRatesClient,ObjectMapper objectMapper) {
        this.carrierRatesClient = carrierRatesClient;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company")
    @RolesAllowed({"BOOKING_RAC"})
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

        }catch (Exception illegalArgumentException){
            throw  new IllegalArgumentException("Container JSON String is invalid. valid Example: [{\"count\":10,\"isoCode\":\"40DRY\"},{\"count\":10,\"isoCode\":\"20DRY\"}] " );
        }

        return carrierRatesClient.getSpotRateOffersForInttraCompanyId(
                actor ,
                inttraCompanyId,
                scac,
                departureDate,
                containerList,
                originUnloc,
                destinationUnloc);
    }
}
