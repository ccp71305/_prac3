package com.inttra.mercury.carrierservice.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Path("/continents")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CountryContinentResource {
    private final CountryToContinentMapper countryToContinentMapper;

    @Inject
    public CountryContinentResource(CountryToContinentMapper countryToContinentMapper) {
        this.countryToContinentMapper = countryToContinentMapper;
    }

    @GET
    @Path("/countries")
    public List<CountryToContinent> getCountriesToContinentMapping() {
        return countryToContinentMapper.getCountryToContinentMapping();
    }
}
