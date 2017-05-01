package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import io.dropwizard.validation.Validated;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.awt.geom.GeneralPath;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/geography")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GeographyResource {

    private final GeographyDao persistenceLayer;

    @Inject
    public GeographyResource(GeographyDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Path("/all")
    @Timed
    public List<Geography> getAllGeography() {

        try {
            return persistenceLayer.getAllGeography();
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @GET
    @Path("/search")
    @Timed
    public List<Geography> searchGeography(@QueryParam("standardName") String standardName,
                                           @QueryParam("status") String status,
                                           @QueryParam("ISO3166Alpha2") String ISO3166Alpha2,
                                           @QueryParam("ISO3166Alpha3") String ISO3166Alpha3,
                                           @QueryParam("ISO3166Alpha5") String ISO3166Alpha5,
                                           @QueryParam("alternativeName") String alternativeName) {

        try {
            if (Strings.isNullOrEmpty(standardName) && Strings.isNullOrEmpty(status)
                    &&  Strings.isNullOrEmpty(ISO3166Alpha2)  &&  Strings.isNullOrEmpty(ISO3166Alpha3)
                    &&  Strings.isNullOrEmpty(ISO3166Alpha5) && Strings.isNullOrEmpty(alternativeName)) {
                return Collections.emptyList();
            } else {
                return persistenceLayer.getGeography(standardName, status, ISO3166Alpha2,
                        ISO3166Alpha3, ISO3166Alpha5, alternativeName);
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }
}
