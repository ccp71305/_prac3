package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.services.CountrySearchService;
import com.inttra.mercury.model.Aka;
import io.dropwizard.validation.Validated;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/country")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CountryResource {

    private final CountryDao persistenceLayer;
    private final CountrySearchService countrySearchService;

    @Inject
    public CountryResource(CountryDao persistenceLayer, CountrySearchService countrySearchService) {
        this.persistenceLayer = persistenceLayer;
        this.countrySearchService = countrySearchService;
    }


    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public Country addNewCountry(@Validated Country country) {
        try {
            return persistenceLayer.addNewCountry(country);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Country updateCountry(@Validated Country country, @PathParam("id") int id) {
        try {
            if (id == country.getId()) {
                return persistenceLayer.upsertCountry(country);
            } else {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void delete(@PathParam("id") int id) {
        persistenceLayer.deleteCountry(id);
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
    public Country getCountryById(@PathParam("id") int id) {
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
    public List<Country> getCountry(@QueryParam("standardName") String standardName,
                                    @QueryParam("latitude") String latitude,
                                    @QueryParam("longitude") String longitude,
                                    @QueryParam("status") String status,
                                    @QueryParam("ISOAlpha2") String ISOAlpha2,
                                    @QueryParam("ISOAlpha3") String ISOAlpha3,
                                    @QueryParam("ISONumeric") String ISONumericUNM49,
                                    @QueryParam("alternativeName") String alternativeName) {
        List<Country> resultList;

        try {
            if (Strings.isNullOrEmpty(standardName) && Strings.isNullOrEmpty(latitude) && Strings.isNullOrEmpty(longitude)
                  && Strings.isNullOrEmpty(status) &&  Strings.isNullOrEmpty(ISOAlpha2) && Strings.isNullOrEmpty(ISOAlpha3)
                  && Strings.isNullOrEmpty(ISONumericUNM49) && Strings.isNullOrEmpty(alternativeName) ) {
                resultList = persistenceLayer.getAllCountry();
                System.out.println("if : reslut list"+resultList);
            } else {
                resultList = persistenceLayer.getCountry(buildCountry(standardName, latitude, longitude, status, ISOAlpha2, ISOAlpha3, ISONumericUNM49, alternativeName));
                System.out.println("else : reslut list"+resultList);
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }

        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream()
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(country -> Normalizer.normalize(country.getStandardName(), Normalizer.Form.NFD))) // Normalize accent character for sorting
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private Country buildCountry(String standardName, String latitude, String longitude, String status, String ISOAlpha2, String ISOAlpha3, String ISONumericUNM49, String alternativeName) {

        List<GeographyIdentifier<CountryIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(ISOAlpha2)) {
            GeographyIdentifier<CountryIdentifierType> ISOAlpha2Identifier  = new GeographyIdentifier();
            ISOAlpha2Identifier.setType(CountryIdentifierType.ISOAlpha2);
            ISOAlpha2Identifier.setValue(ISOAlpha2);
            identifiers.add(ISOAlpha2Identifier);
        }


        if (!Strings.isNullOrEmpty(ISOAlpha3)) {
            GeographyIdentifier<CountryIdentifierType> ISOAlpha3Identifier = new GeographyIdentifier();
            ISOAlpha3Identifier.setType(CountryIdentifierType.ISOAlpha3);
            ISOAlpha3Identifier.setValue(ISOAlpha3);
            identifiers.add(ISOAlpha3Identifier);
        }

        if (!Strings.isNullOrEmpty(ISONumericUNM49)) {
            GeographyIdentifier<CountryIdentifierType> ISONumericIdentifier = new GeographyIdentifier();
            ISONumericIdentifier.setType(CountryIdentifierType.ISONumericUNM49);
            ISONumericIdentifier.setValue(ISONumericUNM49);
            identifiers.add(ISONumericIdentifier);
        }


        List<Aka> akas = new ArrayList<>();

        if (!Strings.isNullOrEmpty(alternativeName)) {
            Aka aka = new Aka();
            aka.setValue(alternativeName);
            akas.add(aka);
        }

        return Country.builder().standardName(standardName).latitude(latitude).longitude(longitude)
              .status(status).identifiers(identifiers).aka(akas).build();
    }

    @GET
    @Timed
    @Path("/search")
    public List<Country> search(@QueryParam("input") String input) {
        if (Strings.isNullOrEmpty(input)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        return countrySearchService.search(input);
    }
}
