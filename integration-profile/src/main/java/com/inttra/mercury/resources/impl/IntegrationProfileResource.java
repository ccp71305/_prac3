package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfiles;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.resources.IIntegrationProfileResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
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
        } catch (RuntimeException e) {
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
    public IntegrationProfiles getIntegrationProfile(@QueryParam("networkParticipantId") String networkParticipantId,
                                                     @QueryParam("name") String name,
                                                     @QueryParam("integrationProtocolCode") String integrationProtocolCode,
                                                     @QueryParam("status") String status,
                                                     @QueryParam("mftId") String mftId,
                                                     @QueryParam("ediId") String ediId) {

        if (Strings.isNullOrEmpty(networkParticipantId) && Strings.isNullOrEmpty(name) &&
              Strings.isNullOrEmpty(integrationProtocolCode) && Strings.isNullOrEmpty(status) &&
              Strings.isNullOrEmpty(mftId) && Strings.isNullOrEmpty(ediId)) {

            return new IntegrationProfiles(persistenceLayer.getAllIntegrationProfiles());
        } else {
            return new IntegrationProfiles(persistenceLayer.getIntegrationProfile(buildIntegrationProfile(networkParticipantId, name, integrationProtocolCode, status, mftId, ediId)));
        }
    }

    @POST
    @Timed
    @Path("/search")
    @Override
    public IntegrationProfiles searchIntegrationProfile(IntegrationProfile integrationProfile) {
        return new IntegrationProfiles(persistenceLayer.getIntegrationProfile(integrationProfile));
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

    private static IntegrationProfile buildIntegrationProfile(String networkParticipantId, String name, String integrationProtocolCode, String status, String MFT_ID, String EDI_ID) {
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setNetworkParticipantId(networkParticipantId);
        integrationProfile.setName(name);
        integrationProfile.setIntegrationProtocolCode(integrationProtocolCode);
        integrationProfile.setStatus(status);

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();

        if (!Strings.isNullOrEmpty(MFT_ID)) {
            IntegrationProfileAttribute integrationProfileAttributeMFT_ID = new IntegrationProfileAttribute();
            integrationProfileAttributeMFT_ID.setCode("mftId");
            integrationProfileAttributeMFT_ID.setValue(MFT_ID);
            integrationProfileAttributes.add(integrationProfileAttributeMFT_ID);
        }

        if (!Strings.isNullOrEmpty(EDI_ID)) {
            IntegrationProfileAttribute integrationProfileAttributeEDI_ID = new IntegrationProfileAttribute();
            integrationProfileAttributeEDI_ID.setCode("ediId");
            integrationProfileAttributeEDI_ID.setValue(EDI_ID);
            integrationProfileAttributes.add(integrationProfileAttributeEDI_ID);
        }

        if (integrationProfileAttributes.size() > 0) {
            integrationProfile.setIntegrationProfileAttributes(integrationProfileAttributes);
        }

        return integrationProfile;
    }

}
