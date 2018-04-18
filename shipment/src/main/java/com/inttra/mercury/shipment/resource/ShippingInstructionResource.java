package com.inttra.mercury.shipment.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.Lists;
import com.inttra.mercury.shipment.rto.Si;
import com.inttra.mercury.shipment.validation.QueryValidator;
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
@Path("/si")
@Slf4j
public class ShippingInstructionResource {

    @GET
    @RolesAllowed({"SHIPMENT_API_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getShippingInstructionData(
            @QueryParam("billOfLadingNumber") String billOfLadingNumber,
            @QueryParam("scac") String scac,
            @QueryParam("source") String source) {
        QueryValidator.validateSiParameters(billOfLadingNumber, scac, source);
        List<Si> siData = getStaticSiData(billOfLadingNumber, scac, source);
        return Response.status(Response.Status.OK).entity(siData).build();
    }

    private List<Si> getStaticSiData(String billOfLadingNumber, String scac, String source) {
        return Lists.newArrayList(new Si());
    }
}
