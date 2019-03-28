package com.inttra.mercury.integrationprofileformat.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormats;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.java.Log;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
    private final NetworkParticipantService networkParticipantService;
    private final IntegrationProfileDao integrationProfileDao;
    private final FormatDao formatDao;

    @Inject
    public IntegrationProfileFormatResource(IntegrationProfileFormatDao persistenceLayer, NetworkParticipantService networkParticipantService,
                                            IntegrationProfileDao integrationProfileDao, FormatDao formatDao) {
        this.persistenceLayer = persistenceLayer;
        this.networkParticipantService = networkParticipantService;
        this.integrationProfileDao = integrationProfileDao;
        this.formatDao = formatDao;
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
            throw new WebApplicationException(e, Response.Status.INTERNAL_SERVER_ERROR);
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

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/inttracompanyid/{inttraCompanyId}")
    public List<SubscriptionIPF> getIntegrationProfileFormatsForInttraCompanyId(@PathParam("inttraCompanyId") int inttraCompanyId) {
        NetworkParticipant networkParticipant = networkParticipantService.findNetworkParticipant(inttraCompanyId).orElse(null);
        List<IntegrationProfile> integrationProfileList = new ArrayList<>();

        if(networkParticipant != null) {
            IntegrationProfile ip = IntegrationProfile.builder().networkParticipantId(networkParticipant.getId()).build();
            integrationProfileList.addAll(integrationProfileDao.getIntegrationProfile(ip));
            if(networkParticipant.getGlobalParentId() != null) {
                integrationProfileList.addAll(integrationProfileDao.getIntegrationProfile(IntegrationProfile.builder()
                        .networkParticipantId(networkParticipant.getGlobalParentId()).build()));
            }
        }

        List<SubscriptionIPF> subscriptionIPFList = new ArrayList<>();
        List<Format> formatList = formatDao.getFormat();
        for (IntegrationProfile ip : integrationProfileList) {

            List<IntegrationProfileFormat> ipfList = persistenceLayer.getIntegrationProfileFormat(IntegrationProfileFormat.builder()
                    .integrationProfileId(ip.getIntegrationProfileId()).build());

            subscriptionIPFList.addAll(ipfList.stream().map(ipf -> SubscriptionIPF.builder()
                    .networkParticipantId(ip.getNetworkParticipantId())
                    .integrationProfileFormatId(ipf.getIntegrationProfileFormatId())
                    .integrationProfileId(ip.getIntegrationProfileId())
                    .formatId(ipf.getFormatId())
                    .ediId(ip.getEDIId())
                    .mftId(ip.getMFTId())
                    .formatDescription(formatList.stream().filter(f -> f.getId() == ipf.getFormatId())
                            .map(Format::getDescription).findFirst().orElse(""))
                    .active(ipf.getActive())
                    .isParent(networkParticipant.getGlobalParentId() != null && networkParticipant.getGlobalParentId() == ip.getNetworkParticipantId())
                    .createdBy(ipf.getCreatedBy())
                    .createdDateUtc(ipf.getCreatedDateUtc())
                    .lastModifiedBy(ipf.getLastModifiedBy())
                    .lastModifiedByDateUtc(ipf.getLastModifiedByDateUtc())
                    .build()).collect(Collectors.toList()));
        }



        return subscriptionIPFList;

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
