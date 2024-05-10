package com.inttra.mercury.integrationprofileformat.resources;


import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.service.SubscriptionIPFInttraService;
import com.inttra.mercury.integrationprofileformat.service.SubscriptionIPFService;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.java.Log;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
@Path("/participant/SubscriptionIPF")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class SubscriptionIPFResource {

    private final NetworkParticipantService networkParticipantService;
    private final IntegrationProfileDao integrationProfileDao;
    private final FormatDao formatDao;
    private final IntegrationProfileFormatDao integrationProfileFormatDao;
    private final SubscriptionIPFInttraService subscriptionIPFInttraService;
    private final SubscriptionIPFService subscriptionIPFService;

    @Inject
    public SubscriptionIPFResource(NetworkParticipantService networkParticipantService, IntegrationProfileDao integrationProfileDao,
                                   FormatDao formatDao, IntegrationProfileFormatDao integrationProfileFormatDao,
                                   SubscriptionIPFService subscriptionIPFService, SubscriptionIPFInttraService subscriptionIPFInttraService) {
        this.networkParticipantService = networkParticipantService;
        this.integrationProfileDao = integrationProfileDao;
        this.integrationProfileFormatDao = integrationProfileFormatDao;
        this.formatDao = formatDao;
        this.subscriptionIPFService = subscriptionIPFService;
        this.subscriptionIPFInttraService = subscriptionIPFInttraService;
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Deprecated
    public List<SubscriptionIPF> getIntegrationProfileFormatsForInttraCompanyId(@QueryParam("inttraCompanyId") int inttraCompanyId, @QueryParam("contextCodes") String contextCodes) {
        List<String> contextCodeList = new ArrayList<>();
        if(!Strings.isNullOrEmpty(contextCodes)) {
            contextCodeList.addAll(Arrays.asList(contextCodes.split(",")));
        }

        // toLower
        List<String> contextCodeListToLower = contextCodeList.stream().map(str -> str.toLowerCase()).collect(Collectors.toList());

        if(contextCodeList.size() < 1) {
            throw new WebApplicationException("Invalid or No contextcode.", Response.Status.BAD_REQUEST);
        }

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
        List<Format> formatList = formatDao.getFormat().stream().filter(fmt -> contextCodeListToLower.contains(fmt.getContextCode().toLowerCase())).collect(Collectors.toList());

        List<Integer> formatIdList = formatList.stream().map(Format::getId).collect(Collectors.toList());

        for (IntegrationProfile ip : integrationProfileList) {

            List<IntegrationProfileFormat> ipfList = integrationProfileFormatDao.getIntegrationProfileFormat(IntegrationProfileFormat.builder()
                    .integrationProfileId(ip.getIntegrationProfileId()).build());

            subscriptionIPFList.addAll(ipfList.stream().filter(ipf -> formatIdList.contains(ipf.getFormatId())).filter(Objects::nonNull)
                    .map(ipf -> SubscriptionIPF.builder()
                            .networkParticipantId(ip.getNetworkParticipantId())
                            .integrationProfileFormatId(ipf.getIntegrationProfileFormatId())
                            .integrationProfileId(ip.getIntegrationProfileId())
                            .formatId(ipf.getFormatId())
                            .ediId(ip.getEDIId())
                            .mftId(ip.getMFTId())
                            .formatDescription(formatList.stream().filter(f -> f.getId() == ipf.getFormatId()).filter(Objects::nonNull)
                                    .map(Format::getDescription).findFirst().orElse(""))
                            .formatCode(formatList.stream().filter(f -> f.getId() == ipf.getFormatId()).filter(Objects::nonNull)
                                    .map(Format::getFormat).findFirst().orElse(""))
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


    @GET
    @Timed
    @Path("/module")
    @Deprecated // Will be monitored for few months before removing the endpoint
    public List<SubscriptionIPF> getIntegrationProfileFormatsForInttraCompanyId(@QueryParam("inttraCompanyId") int inttraCompanyId,
                                                                                @QueryParam("contextCodes") String contextCodes, @QueryParam("module") String module) {
        NetworkParticipant networkParticipant = networkParticipantService.findNetworkParticipant(inttraCompanyId).orElse(null);
        if (ModuleType.ShippingInstruction.getCode().equalsIgnoreCase(module) || ModuleType.ShippingInstruction.name().equalsIgnoreCase(module)) {
            return subscriptionIPFInttraService.getIntegrationProfileFormatsByCompany(networkParticipant, 2);
        } else {
            return subscriptionIPFService.getIntegrationProfileFormats(networkParticipant, contextCodes);
        }
    }


    @GET
    @Path("/module/{moduleType}/all")
    @Deprecated // Will be monitored for few months before removing the endpoint
    public List<SubscriptionIPF> getAllIntegrationProfileFormatsForModule(@PathParam("moduleType") String moduleType) {
        try {
            ModuleType validatedModuleType = ModuleType.fromCode(moduleType);
            if (validatedModuleType == ModuleType.ShippingInstruction) {
                return subscriptionIPFInttraService.getAllShippingInstructionIntegrationProfileFormats();
            } else {
                return subscriptionIPFService.getAllIntegrationProfileFormatByModuleType(validatedModuleType);
            }
        } catch (IllegalArgumentException e) {
            return Collections.emptyList();
        }
    }

    @GET
    @Path("/{moduleType}")
    public List<SubscriptionIPF> getIntegrationProfileFormats(@Context SecurityContext securityContext,
                                                              @NotNull @PathParam("moduleType") ModuleType moduleType,
                                                              @NotNull @QueryParam("identifierType") IdentifierType identifierType,
                                                              @NotNull @QueryParam("identifierValue") String identifierValue,
                                                              @QueryParam("contextCodes") String contextCodes) {
        List<String> contextCodeList = new ArrayList<>();
        if(!Strings.isNullOrEmpty(contextCodes)) {
            contextCodeList = Arrays.asList(contextCodes.split(",")).stream().filter(Objects::nonNull)
                    .map(String::toLowerCase).collect(Collectors.toList());
        }
        if(moduleType == null) {
            throw new IllegalArgumentException("ModuleType cannot be null");
        }
        IdentifierType.validateIdentifierValue(identifierType, identifierValue);
        switch (moduleType) {

            case Booking:
                return subscriptionIPFService.getIntegrationProfileFormatsForBooking(identifierType, identifierValue, contextCodeList);

            case ContainerEvent:
                return subscriptionIPFService.getIntegrationProfileFormatForContainerEvents(identifierType, identifierValue, contextCodeList);

            case OceanSchedule:
                return subscriptionIPFService.getIntegrationProfileFormatsForOceanSchedules(identifierType, identifierValue, contextCodeList);

            case Rates:
                return subscriptionIPFService.getIntegrationProfileFormatsForRates(identifierType, identifierValue, contextCodeList);

            case ShippingInstruction:
                return subscriptionIPFService.getIntegrationProfileFormatsForShippingInstructions();

            case VAS:
                return subscriptionIPFService.getIntegrationProfileFormatsForVAS(identifierType, identifierValue, contextCodeList);

            case WebBL:
                return subscriptionIPFService.getIntegrationProfileFormatsForWebBL(identifierType, identifierValue, contextCodeList);

            default:
                return Collections.emptyList();
        }
    }
}
