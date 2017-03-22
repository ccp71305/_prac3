package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import java.io.IOException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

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
    public IntegrationProfileFormat getIntegrationProfileFormatById(@PathParam("id") String id) {
        try {
            return persistenceLayer.getIntegrationProfileFormatById(id);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }
}
