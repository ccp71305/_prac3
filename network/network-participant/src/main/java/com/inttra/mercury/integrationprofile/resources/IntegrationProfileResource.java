package com.inttra.mercury.integrationprofile.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.model.IntegrationProfiles;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A web service resource for retrieving and manipulating IntegrationProfile resources.
 */
@Singleton
@Path("/participant/integrationProfile")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class IntegrationProfileResource {

    private final IntegrationProfileDao persistenceLayer;

    @Inject
    public IntegrationProfileResource(IntegrationProfileDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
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
    public IntegrationProfiles getIntegrationProfile(@QueryParam("networkParticipantId") int networkParticipantId,
                                                     @QueryParam("name") String name,
                                                     @QueryParam("integrationProtocolCode") String integrationProtocolCode,
                                                     @QueryParam("status") String status,
                                                     @QueryParam("mftId") String mftId,
                                                     @QueryParam("ediId") String ediId) {

        if (networkParticipantId == 0 && Strings.isNullOrEmpty(name) &&
              Strings.isNullOrEmpty(integrationProtocolCode) && Strings.isNullOrEmpty(status) &&
              Strings.isNullOrEmpty(mftId) && Strings.isNullOrEmpty(ediId)) {

            return new IntegrationProfiles(persistenceLayer.getAllIntegrationProfiles());
        } else {
            return new IntegrationProfiles(persistenceLayer.getIntegrationProfile(buildIntegrationProfile(networkParticipantId, name, integrationProtocolCode, status, mftId, ediId)));
        }
    }

    @GET
    @Timed
    @Path("/searchEdiFtp")
    public List<String> searchEdiFtpIds(@QueryParam("ftpId") String ftpId,
                                        @QueryParam("ediId") String ediId) {

        if (StringUtils.isNotEmpty(ftpId)) {
            return persistenceLayer.searchEdiIdOrFtpId("mftId", ftpId);
        } else if (StringUtils.isNotEmpty(ediId)) {
            return persistenceLayer.searchEdiIdOrFtpId("ediId", ediId);
        }

        return Collections.emptyList();
    }

    @POST
    @Timed
    @Path("/search")
    public IntegrationProfiles searchIntegrationProfile(IntegrationProfile integrationProfile) {
        return new IntegrationProfiles(persistenceLayer.getIntegrationProfile(integrationProfile));
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile) {
        return persistenceLayer.addIntegrationProfile(integrationProfile);
    }

    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public IntegrationProfile updateIntegrationProfile(@PathParam("id") int id, IntegrationProfile integrationProfile) {
        if (id == integrationProfile.getIntegrationProfileId()) {
            return persistenceLayer.updateIntegrationProfile(integrationProfile);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteIntegrationProfile(@PathParam("id") int id) {
        persistenceLayer.deleteIntegrationProfile(id);
    }

    private static IntegrationProfile buildIntegrationProfile(int networkParticipantId, String name,
                                                              String integrationProtocolCode, String status,
                                                              String MFT_ID, String EDI_ID) {

        IntegrationProfile integrationProfile = IntegrationProfile.builder().networkParticipantId(networkParticipantId)
              .name(name).integrationProtocolCode(integrationProtocolCode).status(status).build();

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

    @GET
    @Timed
    @Path("/search/{search}")
    public IntegrationProfiles searchByNameOrEdiId(@PathParam("search") String searchString) {
        return new IntegrationProfiles(persistenceLayer.searchByNameOrEdiId(searchString));
    }

}
