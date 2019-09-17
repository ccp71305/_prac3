package com.inttra.mercury.booking.carrierspotrates.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.booking.carrierspotrates.client.CarrierRatesClient;
import com.inttra.mercury.booking.carrierspotrates.model.Offers;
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
@Api(value = "Carrier Spot Rates API")
public class CarrierSpotRatesResource {

    private CarrierRatesClient carrierRatesClient;

    @Inject
    public CarrierSpotRatesResource(CarrierRatesClient carrierRatesClient) {
        this.carrierRatesClient = carrierRatesClient;
    }

    @GET
    @Timed
    @ApiOperation(value = "Get Spot Rate offers for provided carrier company")
    @RolesAllowed({"BOOKING_RAC"})
    @Path("/{inttraCompanyId}")
    public Offers getCarrierSpotRateOffers(@Context SecurityContext secContxt,
                                           @NotEmpty @PathParam("inttraCompanyId") String inttraCompanyId,
                                           @NotEmpty @QueryParam("scac") String scac,
                                           @NotEmpty @QueryParam("departureDate") String departureDate,
                                           @NotEmpty @QueryParam("containers") List<String> containers,
                                           @QueryParam("productCode") String productCode,
                                           @QueryParam("numberOfWeeks") String numberOfWeeks,
                                           @QueryParam("originUnLocCode") String originUnLocCode,
                                           @QueryParam("originRkstCode") String originRkstCode,
                                           @QueryParam("originGeoId") String originGeoId,
                                           @QueryParam("destinationUnLocCode") String destinationUnLocCode,
                                           @QueryParam("destinationRkstCode") String destinationRkstCode,
                                           @QueryParam("destinationGeoId") String destinationGeoId) {

        if (originUnLocCode == null && originGeoId == null && originRkstCode == null) {
            throw new IllegalArgumentException("At least one of the origin params must be provided.");
        }

        if (destinationUnLocCode == null && destinationGeoId == null && destinationRkstCode == null) {
            throw new IllegalArgumentException("At least one of the destination params must be provided.");
        }

        return carrierRatesClient.getSpotRateOffersForInttraCompanyId(inttraCompanyId, scac, departureDate, containers,
                productCode,numberOfWeeks, originUnLocCode, originRkstCode, originGeoId, destinationUnLocCode,
                destinationRkstCode, destinationGeoId);
    }

}
