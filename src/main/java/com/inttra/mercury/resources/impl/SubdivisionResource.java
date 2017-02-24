package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.resources.ISubdivisionResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.text.ParseException;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/subdivisions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubdivisionResource implements ISubdivisionResource {

    private final ISubdivisionDao persistenceLayer;

    @Inject
    public SubdivisionResource(ISubdivisionDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @POST
    @Timed
    @Override
    public Subdivision addNewSubdivision(Subdivision country) {
        try {
            return persistenceLayer.addNewSubdivision(country);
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
    public Subdivision getSubdivisionById(@PathParam("id") String id) {
        try {
            return persistenceLayer.getSubdivisionById(id);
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
    public Subdivision getSubdivision(@QueryParam("standardName") String standardName) {
        try {
            return persistenceLayer.getSubdivision(standardName);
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
