package com.inttra.mercury.location.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.location.persistence.LocationDao;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/location")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LocationResource {

    private final LocationDao persistenceLayer;

    @Inject
    public LocationResource(LocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    public Location addNewLocation(Location location) {
        try {
            return persistenceLayer.addNewLocation(location);
        } catch (IOException e) {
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
    public Location getLocationById(@PathParam("id") String id) {
        try {
            return persistenceLayer.getLocationById(id);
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
    public List<Location> getLocation(
            @QueryParam("standardName") String standardName,
            @QueryParam("countryReference") String countryReference,
            @QueryParam("subdivisionReference") String subdivisionReference,
            @QueryParam("perPage") Integer perPage,
            @QueryParam("sort") String sort){
        try {
            List<Location> location = persistenceLayer.getLocation(standardName, countryReference, subdivisionReference, perPage, sort);
            return location;
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }
}
