package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

/**
 * A web service resource for retrieving and manipulating IntegrationProfileFormat resources.
 */
@Singleton
@Path("/network/participant/integrationProfile/format")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IntegrationProfileFormatResource implements IIntegrationProfileFormatResource {

    private final IIntegrationProfileFormatDao persistenceLayer;

    @Inject
    public IntegrationProfileFormatResource(IIntegrationProfileFormatDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Path("/{id}")
    @Timed
    @Override
    public IntegrationProfileFormat getIntegrationProfileFormatById(@PathParam("id") int id) {
        try {
            return persistenceLayer.getIntegrationProfileFormatById(id);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @POST
    @Timed
    @Override
    public IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return persistenceLayer.addIntegrationProfileFormat(integrationProfileFormat);
    }
}
