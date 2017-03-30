package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Override
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(@QueryParam("integrationProfileId") int integrationProfileId,
                                                                      @QueryParam("formatId") int formatId,
                                                                      @QueryParam("format") String format,
                                                                      @QueryParam("envelopeVersion") String envelopeVersion,
                                                                      @QueryParam("transformer") String transformer,
                                                                      @QueryParam("active") String active) {



        if (integrationProfileId == 0 && formatId == 0 &&
              Strings.isNullOrEmpty(format) && Strings.isNullOrEmpty(transformer)
              && Strings.isNullOrEmpty(active) && Strings.isNullOrEmpty(envelopeVersion)) {
            return persistenceLayer.getAllIntegrationProfileFormats();
        } else {
            return persistenceLayer.getIntegrationProfileFormat(buildIntegrationProfileFormat(integrationProfileId, formatId, format, envelopeVersion, transformer, active));
        }
    }

    @POST
    @Timed
    @Path("/search")
    @Override
    public List<IntegrationProfileFormat> searchIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return persistenceLayer.getIntegrationProfileFormat(integrationProfileFormat);
    }

    @POST
    @Timed
    @Override
    public IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return persistenceLayer.addIntegrationProfileFormat(integrationProfileFormat);
    }

    @PUT
    @Path("/{id}")
    @Timed
    @Override
    public IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat, @PathParam("id") int id) {
        if (id == integrationProfileFormat.getIntegrationProfileFormatId()) {
            return persistenceLayer.updateIntegrationProfileFormat(integrationProfileFormat);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @DELETE
    @Path("/{id}")
    @Timed
    @Override
    public void deleteIntegrationProfileFormat(int id) {
        persistenceLayer.deleteIntegrationProfileFormat(id);
    }

    private static IntegrationProfileFormat buildIntegrationProfileFormat(int integrationProfileId,
                                                                          int formatId,
                                                                          String format,
                                                                          String envelopeVersion,
                                                                          String transformer,
                                                                          String active) {

        boolean activeFlag = Boolean.getBoolean(active);

        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(integrationProfileId);
        integrationProfileFormat.setFormatId(formatId);
        integrationProfileFormat.setFormat(format);
        integrationProfileFormat.setTransformer(transformer);
        integrationProfileFormat.setActive(Boolean.getBoolean(active));
        integrationProfileFormat.setEnvelopeVersion(envelopeVersion);

        return integrationProfileFormat;
    }
}
