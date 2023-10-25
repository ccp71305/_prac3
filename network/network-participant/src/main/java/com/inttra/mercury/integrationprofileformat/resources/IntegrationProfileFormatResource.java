package com.inttra.mercury.integrationprofileformat.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormats;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import lombok.extern.java.Log;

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
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

/**
 * A web service resource for retrieving and manipulating IntegrationProfileFormat resources.
 */
@Singleton
@Path("/participant/integrationProfile/format")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class IntegrationProfileFormatResource {

    private final IntegrationProfileFormatDao persistenceLayer;

    @Inject
    public IntegrationProfileFormatResource(IntegrationProfileFormatDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
    public IntegrationProfileFormat getIntegrationProfileFormatById(@PathParam("id") int id) {
        try {
            return persistenceLayer.getIntegrationProfileFormatById(id);
        } catch (RuntimeException e) {
            e.printStackTrace();
            // TODO: Handle this.
            throw new WebApplicationException(e, Response.Status.NOT_FOUND);
        }
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public IntegrationProfileFormats getIntegrationProfileFormat(@QueryParam("integrationProfileId") int integrationProfileId,
                                                                 @QueryParam("formatId") int formatId,
                                                                 @QueryParam("format") String format,
                                                                 @QueryParam("envelopeVersion") String envelopeVersion,
                                                                 @QueryParam("direction") String directionCode,
                                                                 @QueryParam("transformer") String transformer,
                                                                 @QueryParam("active") String active,
                                                                 @QueryParam("formatCode") String formatCode) {
        if (integrationProfileId == 0 && formatId == 0 &&
              Strings.isNullOrEmpty(format) && Strings.isNullOrEmpty(transformer)
              && Strings.isNullOrEmpty(active) && Strings.isNullOrEmpty(envelopeVersion) && Strings.isNullOrEmpty(directionCode) && Strings.isNullOrEmpty(formatCode)) {
            return new IntegrationProfileFormats(persistenceLayer.getAllIntegrationProfileFormats());
        } else {
            return new IntegrationProfileFormats(persistenceLayer.getIntegrationProfileFormat(buildIntegrationProfileFormat(integrationProfileId, formatId, format, envelopeVersion, directionCode, transformer, active, formatCode)));
        }
    }


    @POST
    @Timed
    @Path("/search")
    public IntegrationProfileFormats searchIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return new IntegrationProfileFormats(persistenceLayer.getIntegrationProfileFormat(integrationProfileFormat));
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return persistenceLayer.addIntegrationProfileFormat(integrationProfileFormat);
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    @Timed
    public IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat, @PathParam("id") int id) {
        if (id == integrationProfileFormat.getIntegrationProfileFormatId()) {
            return persistenceLayer.updateIntegrationProfileFormat(integrationProfileFormat);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteIntegrationProfileFormat(@PathParam("id") int id) {
        persistenceLayer.deleteIntegrationProfileFormat(id);
    }

    @POST
    @Timed
    @Path("/updatestatus/{id}/{status}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public IntegrationProfileFormat updateIntegrationProfileStatus(@Context SecurityContext context,
                                                                   @PathParam("id") int id,
                                                                   @PathParam("status") boolean status) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        return persistenceLayer.updateIntegrationProfileFormatStatus(loggedInUser, id, status);
    }

    private static IntegrationProfileFormat buildIntegrationProfileFormat(int integrationProfileId,
                                                                          int formatId,
                                                                          String format,
                                                                          String envelopeVersion,
                                                                          String directionCode,
                                                                          String transformer,
                                                                          String active,
                                                                          String formatCode) {

        Boolean activeFlag = null;

        if (!Strings.isNullOrEmpty(active)) {
            activeFlag = Boolean.valueOf(active);
        }

        IntegrationProfileFormat integrationProfileFormat = IntegrationProfileFormat.builder().integrationProfileId(integrationProfileId)
              .formatId(formatId).format(format).transformer(transformer).active(activeFlag).envelopeVersion(envelopeVersion).directionCode(directionCode).formatCode(formatCode).build();

        System.out.println(integrationProfileFormat.getActive());

        return integrationProfileFormat;
    }
}
