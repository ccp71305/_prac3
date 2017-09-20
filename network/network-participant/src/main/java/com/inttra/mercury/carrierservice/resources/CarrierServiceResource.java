package com.inttra.mercury.carrierservice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Path("/carrier/service")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarrierServiceResource {
    private final CarrierServiceDao carrierServiceDao;

    @Inject
    public CarrierServiceResource(CarrierServiceDao carrierServiceDao) {
        this.carrierServiceDao = carrierServiceDao;
    }

    /**
     * @param loadLocationId - Location Id of sea port of load
     * @param dischargeLocationId - Location Id of sea port of discharge
     * @param inttraCompanyId - inttra identifier for carrier (not participant id)
     * @return list of carrier services without ports list
     */
    @GET
    @Timed
    public List<CarrierService> getServices(@QueryParam("load") int loadLocationId,
                                            @QueryParam("discharge") int dischargeLocationId,
                                            @NotNull @QueryParam("companyid") Integer inttraCompanyId) {
        return carrierServiceDao.getCarrierServices(inttraCompanyId);
    }

    /**
     *
     * @param serviceId - unique id of carrier service
     * @return list of carrier services with ports list
     */
    @GET
    @Timed
    @Path("/{serviceId}")
    public CarrierService getServiceById(@PathParam("serviceId") int serviceId) {
        return carrierServiceDao.getServiceById(serviceId);
    }
}
