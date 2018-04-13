package com.inttra.mercury.shipment.resource;

import com.inttra.mercury.shipment.validation.QueryValidator;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.shipment.exception.ShipmentRequestException;
import com.inttra.mercury.shipment.exception.ShipmentRequestException.SHIPMENT_REQ_EX;
import com.inttra.mercury.shipment.rto.Shipment;
import com.inttra.mercury.shipment.service.ShipmentDataService;
import com.inttra.mercury.shipment.validation.QueryValidator;
import javax.annotation.security.RolesAllowed;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import jersey.repackaged.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Path("/")
@Slf4j
public class ShipmentResource {

    private final ShipmentDataService shipmentDataService;

    @Inject
    public ShipmentResource(ShipmentDataService shipmentDataService) {
        this.shipmentDataService = shipmentDataService;
    }

    @GET
    @RolesAllowed({"SHIPMENT_API_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getShipment(
            @QueryParam("billOfLadingNumber") String billOfLadingNumber,
            @QueryParam("scac") String scac,
            @QueryParam("source") String source) {
        QueryValidator.validateShipmentParameters(billOfLadingNumber, scac, source);
        Shipment shipment = shipmentDataService.searchShipmentData(billOfLadingNumber, scac, source);
        if (shipment == null) {
            throw new ShipmentRequestException(SHIPMENT_REQ_EX.NO_SHIPMENT_DATA_FOUND);
        }
        return Response.status(Response.Status.OK).entity(shipment).build();
    }
}
