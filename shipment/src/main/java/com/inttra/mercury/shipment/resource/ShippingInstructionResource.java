package com.inttra.mercury.shipment.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.service.SiDataService;
import com.inttra.mercury.shipment.validation.QueryValidator;
import java.util.List;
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
@Path("/summary/si")
@Slf4j
public class ShippingInstructionResource {

    private final SiDataService siDataService;

    @Inject
    public ShippingInstructionResource(SiDataService siDataService) {
        this.siDataService = siDataService;
    }

    @GET
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getShippingInstructionData(
            @QueryParam("billOfLadingNumber") String billOfLadingNumber,
            @QueryParam("scac") String scac,
            @QueryParam("source") String source) {
        QueryValidator.validateSiParameters(billOfLadingNumber, scac, source);
        List<Si> siData = siDataService.searchSiDataByScac(billOfLadingNumber, scac, source);
        return Response.status(Response.Status.OK).entity(siData).build();
    }
}
