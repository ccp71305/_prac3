package com.inttra.mercury.carrierservice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.TradeLane;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.List;

@Singleton
@Path("/tradelanes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TradeLaneResource {
    private final List<TradeLane> tradeLanes = new ArrayList<>();

    public TradeLaneResource() {
        for (Continent from : Continent.values()) {
            for (Continent to : Continent.values()) {
                tradeLanes.add(new TradeLane(from, to));
            }
        }
    }

    @GET
    @RolesAllowed({"NETWORK_USER","NETWORK_ADMIN"})
    @Timed
    public List<TradeLane> getTradeLanes() {
        return tradeLanes;
    }
}
