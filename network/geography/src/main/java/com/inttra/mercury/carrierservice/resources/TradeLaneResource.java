package com.inttra.mercury.carrierservice.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.CarrierServiceTradeLaneFinder;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.carrierservice.model.TradeLane;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/tradelanes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TradeLaneResource {
    private final List<TradeLane> tradeLanes = new ArrayList<>();
    private final CarrierServiceDao carrierServiceDao;

    @Inject
    public TradeLaneResource(CarrierServiceDao carrierServiceDao) {
        this.carrierServiceDao = carrierServiceDao;
        for (Continent from : Continent.values()) {
            for (Continent to : Continent.values()) {
                tradeLanes.add(new TradeLane(from, to));
            }
        }
    }

    @GET
    public List<TradeLane> getTradeLanes() {
        return tradeLanes;
    }

    @GET
    @Path("/matching/{serviceId}")
    public Optional<TradeLane> getTradeLane(@PathParam("serviceId") Integer serviceId,
                                            @QueryParam("pol") Integer portLocationId) {
        CarrierService service = carrierServiceDao.getCarrierServiceById(serviceId);
        if (service != null) {
            CarrierServiceTradeLaneFinder carrierServiceTradeLaneFinder = new CarrierServiceTradeLaneFinder(service.getPorts());
            if (portLocationId != null) {
                return carrierServiceTradeLaneFinder.getTradeLane(portLocationId);
            } else {
                return carrierServiceTradeLaneFinder.getTradeLane();
            }
        }
        return Optional.empty();
    }
}
