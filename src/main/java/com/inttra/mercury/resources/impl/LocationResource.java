package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.resources.ILocationResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.text.ParseException;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/locations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LocationResource implements ILocationResource {

    private final ILocationDao persistenceLayer;

    @Inject
    public LocationResource(ILocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    @Override
    public Location addNewLocation(Location location) {
        try {
            return persistenceLayer.addNewLocation(location);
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
    @POST
    @Path("/{id}")
    @Timed
    @Override
    public Location updateExistingLocation(
            Location location,
            @PathParam("id") String id) {
        try {
            return persistenceLayer.updateExistingLocation(id, location);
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
    @Override
    public Location getLocationById(@PathParam("id") String id) {
        try {
            return persistenceLayer.getLocationById(id);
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
    public Location getLocation(
            @QueryParam("standardName") String standardName,
            @QueryParam("perPage") Integer perPage,
            @QueryParam("sort") String sort,
            @QueryParam("countryReference") String countryReference) {
        try {
            return persistenceLayer.getLocation(standardName, perPage, sort, countryReference);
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
