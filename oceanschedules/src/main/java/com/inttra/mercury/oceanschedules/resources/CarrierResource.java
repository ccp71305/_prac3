package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/carrier")
@Slf4j
public class CarrierResource {

    private final CarrierService carrierService;

    @Inject
    public CarrierResource(CarrierService carrierService) {
        this.carrierService = carrierService;
    }

    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {

        List<CarrierData> carrierDataList = carrierService.getCarriers();

        return Response.status(Response.Status.OK).entity(carrierDataList).build();
    }

}
