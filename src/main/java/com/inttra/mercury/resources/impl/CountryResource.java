package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.resources.ICountryResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.xml.bind.annotation.XmlRootElement;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/countries")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@XmlRootElement(name = "Countries")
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
        } catch (IOException | ParseException e) {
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
        } catch (IOException | ParseException e) {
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
    public List<Country> getCountry(@QueryParam("standardName") String standardName) {
        try {
            if (Strings.isNullOrEmpty(standardName)) {
                return persistenceLayer.getAllCountries();
            } else {
                List<Country> countries = new ArrayList<Country>();
                countries.add(persistenceLayer.getCountry(standardName));
                return countries;
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

}
