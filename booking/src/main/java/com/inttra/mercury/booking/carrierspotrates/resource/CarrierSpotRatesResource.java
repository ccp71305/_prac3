package com.inttra.mercury.booking.carrierspotrates.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.booking.carrierspotrates.client.CarrierRatesClient;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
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
    public CarrierSpotRatesResource(CarrierRatesClient carrierRatesClient) {
        this.carrierRatesClient = carrierRatesClient;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot PriceLineItem offers for provided carrier company")
    @RolesAllowed({"BOOKING_RAC"})
    @Path("/{inttraCompanyId}")
    public SpotRates getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                              @NotEmpty @PathParam("inttraCompanyId") String inttraCompanyId,
                                              @QueryParam("carrierScac") String scac,
                                              @NotEmpty @QueryParam("departureDate") String departureDate,
                                              @NotEmpty @QueryParam("originUnloc") String originUnloc,
                                              @NotEmpty @QueryParam("destinationUnloc") String destinationUnloc,
                                              @NotEmpty @BeanParam List<Container> containers) {

        return carrierRatesClient.getSpotRateOffersForInttraCompanyId(inttraCompanyId,
                scac,
                departureDate,
                containers,
                originUnloc,
                destinationUnloc);
    }

}
