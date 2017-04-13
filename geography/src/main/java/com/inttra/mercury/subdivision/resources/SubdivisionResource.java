package com.inttra.mercury.subdivision.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.subdivision.model.Subdivision;
import com.inttra.mercury.subdivision.persistence.SubdivisionDao;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/subdivision")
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
    public Subdivision addNewSubdivision(Subdivision country) {
        try {
            return persistenceLayer.addNewSubdivision(country);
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
    public Subdivision getSubdivisionById(@PathParam("id") String id) {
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
    public List<Subdivision> getSubdivision(@QueryParam("standardName") String standardName) {

        try {
            return persistenceLayer.getSubdivision(standardName);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }
}
