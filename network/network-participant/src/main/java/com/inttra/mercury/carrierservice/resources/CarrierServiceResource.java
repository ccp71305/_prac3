package com.inttra.mercury.carrierservice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Path("/service")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarrierServiceResource {
    private final CarrierServiceDao carrierServiceDao;

    @Inject
    public CarrierServiceResource(CarrierServiceDao carrierServiceDao) {
        this.carrierServiceDao = carrierServiceDao;
    }

    @GET
    @Timed
    public List<CarrierService> getServices(@QueryParam("load") int polLocationId,
                                            @QueryParam("discharge") int discharge,
                                            @QueryParam("carrier") int participantId) {
        return carrierServiceDao.getCarrierServices(participantId);
    }
}
