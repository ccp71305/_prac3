package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.resources.IIntegrationProfileResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

/**
 * A web service resource for retrieving and manipulating IntegrationProfile resources.
 */
@Singleton
@Path("/network/participant/integrationProfile")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IntegrationProfileResource implements IIntegrationProfileResource {

    private final IIntegrationProfileDao persistenceLayer;

    @Inject
    public IntegrationProfileResource(IIntegrationProfileDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Path("/{id}")
    @Timed
    @Override
    public IntegrationProfile getIntegrationProfileById(@PathParam("id") int id) {
        try {
            return persistenceLayer.getIntegrationProfileById(id);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @POST
    @Timed
    @Override
    public IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile) {
        return persistenceLayer.addIntegrationProfile(integrationProfile);
    }
}
