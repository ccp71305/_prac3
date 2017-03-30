package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.resources.IIntegrationProfileResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;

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

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Override
    public List<IntegrationProfile> getIntegrationProfile() {
        return persistenceLayer.getAllIntegrationProfiles();
    }

    @POST
    @Timed
    @Path("/search")
    @Override
    public IntegrationProfile searchIntegrationProfile(IntegrationProfile integrationProfile) {
        return persistenceLayer.getIntegrationProfile(integrationProfile);
    }

    @POST
    @Timed
    @Override
    public IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile) {
        return persistenceLayer.addIntegrationProfile(integrationProfile);
    }

    @PUT
    @Path("/{id}")
    @Timed
    @Override
    public IntegrationProfile updateIntegrationProfile(@PathParam("id") int id, IntegrationProfile integrationProfile) {
        if (id == integrationProfile.getIntegrationProfileId()) {
            return persistenceLayer.updateIntegrationProfile(integrationProfile);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @DELETE
    @Path("/{id}")
    @Timed
    @Override
    public void deleteIntegrationProfile(@PathParam("id") int id) {
        persistenceLayer.deleteIntegrationProfile(id);
    }

}
