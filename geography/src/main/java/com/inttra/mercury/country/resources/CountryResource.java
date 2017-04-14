package com.inttra.mercury.country.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.country.persistence.CountryDao;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/country")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CountryResource {

    private final CountryDao persistenceLayer;

    @Inject
    public CountryResource(CountryDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    public Country addNewCountry(Country country) {
        try {
            return persistenceLayer.addNewCountry(country);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Path("/{id}")
    @Timed
    public Country getCountryById(@PathParam("id") String id) {
        try {
            return persistenceLayer.getCountryById(id);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public List<Country> getCountry(@QueryParam("standardName") String standardName) {
        try {
            return persistenceLayer.getCountry(standardName);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

}
