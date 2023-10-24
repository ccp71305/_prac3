package com.inttra.mercury.carrierservice.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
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
