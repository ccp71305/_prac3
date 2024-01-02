package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.model.Aka;
import io.dropwizard.validation.Validated;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/subdivision")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubdivisionResource {

    private final SubdivisionDao persistenceLayer;

    @Inject
    public SubdivisionResource(SubdivisionDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public Subdivision addNewSubdivision(@Validated Subdivision subdivision) {
        try {
            return persistenceLayer.addNewSubdivision(subdivision);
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
    public Subdivision updateSubdivision(@Validated Subdivision subdivision, @PathParam("id") int id) {
        try {
            if (id == subdivision.getId()) {
                return persistenceLayer.upsertSubdivision(subdivision);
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
        persistenceLayer.deleteSubdivision(id);
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
    public Subdivision getSubdivisionById(@PathParam("id") int id) {
        try {
            return persistenceLayer.getSubdivisionById(id);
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
    public List<Subdivision> getSubdivision(@QueryParam("standardName") String standardName,
                                            @QueryParam("countryReference") int countryReference,
                                            @QueryParam("latitude") String latitude,
                                            @QueryParam("longitude") String longitude,
                                            @QueryParam("status") String status,
                                            @QueryParam("ISO3166_2") String ISO3166,
                                            @QueryParam("alternativeName") String alternativeName) {

        try {
            if (countryReference == 0 && Strings.isNullOrEmpty(standardName) && Strings.isNullOrEmpty(latitude) && Strings.isNullOrEmpty(longitude)
                  && Strings.isNullOrEmpty(status) &&  Strings.isNullOrEmpty(ISO3166) && Strings.isNullOrEmpty(alternativeName)) {
                return persistenceLayer.getAllSubdivision();
            } else {
                return persistenceLayer.getSubdivision(buildSubdivision(countryReference, standardName, latitude, longitude, status, ISO3166, alternativeName));
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    private Subdivision buildSubdivision(int countryReference, String standardName, String latitude, String longitude, String status, String ISO3166, String alternativeName) {

        List<GeographyIdentifier<SubdivisionIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(ISO3166)) {
            GeographyIdentifier<SubdivisionIdentifierType> ISOAlpha2Identifier  = new GeographyIdentifier<>();
            ISOAlpha2Identifier.setType(SubdivisionIdentifierType.ISO3166_2);
            ISOAlpha2Identifier.setValue(ISO3166);
            identifiers.add(ISOAlpha2Identifier);
        }

        List<Aka> akas = new ArrayList<>();

        if (!Strings.isNullOrEmpty(alternativeName)) {
            Aka aka = new Aka();
            aka.setValue(alternativeName);
            akas.add(aka);
        }

        return Subdivision.builder().countryReference(countryReference).standardName(standardName).latitude(latitude).longitude(longitude)
              .status(status).identifiers(identifiers).aka(akas).build();
    }
}
