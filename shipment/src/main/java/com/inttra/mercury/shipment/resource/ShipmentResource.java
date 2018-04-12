package com.inttra.mercury.shipment.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.Lists;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.Shipment;
import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.source.DataSourceType;
import java.util.List;
import javax.annotation.security.RolesAllowed;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Path("/")
@Slf4j
public class ShipmentResource {

    @GET
    @RolesAllowed({"SHIPMENT_API_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getShipments(
            @QueryParam("billOfLadingNumber") String billOfLadingNumber,
            @QueryParam("scac") String scac,
            @QueryParam("source") DataSourceType source) {
        List<Shipment> shipments = getStaticShipments(billOfLadingNumber, scac, source);
        return Response.status(Response.Status.OK).entity(shipments).build();
    }

    private List<Shipment> getStaticShipments(String billOfLadingNumber, String scac, DataSourceType source) {
        Shipment shipment = new Shipment();
        shipment.setBooking(new Booking());
        shipment.setSi(new Si());
        return Lists.newArrayList(shipment);
    }
}
