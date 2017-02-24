package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.resources.ICountryResource;
import java.io.IOException;
import java.text.ParseException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/countries")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CountryResource implements ICountryResource {

    private final ICountryDao persistenceLayer;

    @Inject
    public CountryResource(ICountryDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    @Override
    public Country addNewCountry(Country country) {
        try {
            return persistenceLayer.addNewCountry(country);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        } catch (ParseException e) {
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
    @Override
    public Country getCountryById(@PathParam("id") String id) {
        try {
            return persistenceLayer.getCountryById(id);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        } catch (ParseException e) {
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
    @Override
    public Country getCountry(@QueryParam("standardName") String standardName) {
        try {
            return persistenceLayer.getCountry(standardName);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        } catch (ParseException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }
}
