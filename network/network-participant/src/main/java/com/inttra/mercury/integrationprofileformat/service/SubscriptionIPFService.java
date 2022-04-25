package com.inttra.mercury.integrationprofileformat.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
public class SubscriptionIPFService {

    private IntegrationProfileDao integrationProfileDao;
    private final FormatDao formatDao;
    private final IntegrationProfileFormatDao integrationProfileFormatDao;

    @Inject
    public SubscriptionIPFService(IntegrationProfileDao integrationProfileDao, FormatDao formatDao, IntegrationProfileFormatDao integrationProfileFormatDao) {
        this.integrationProfileDao = integrationProfileDao;
        this.formatDao = formatDao;
        this.integrationProfileFormatDao = integrationProfileFormatDao;
    }

    public List<SubscriptionIPF> getIntegrationProfileFormatForBooking(NetworkParticipant networkParticipant, List<String> contextCodeList) {


    }

    private List<IntegrationProfile> getIntegrationProfilesByNetworkParticipant(NetworkParticipant networkParticipant) {
        List<IntegrationProfile> resultList = new ArrayList<>();
        if (networkParticipant != null) {
            resultList.addAll(integrationProfileDao.getIntegrationProfile(IntegrationProfile.builder()
                    .networkParticipantId(networkParticipant.getId()).build()));
            if (networkParticipant.getGlobalParentId() != null) {
                resultList.addAll(integrationProfileDao.getIntegrationProfile(IntegrationProfile.builder()
                        .networkParticipantId(networkParticipant.getGlobalParentId()).build()));
            }
        }
        return resultList;
    }

    public List<SubscriptionIPF> getIntegrationProfileFormats(NetworkParticipant networkParticipant, String contextCodes) {
        List<String> contextCodeList = new ArrayList<>();
        List<SubscriptionIPF> subscriptionIPFList = new ArrayList<>();

        if(!Strings.isNullOrEmpty(contextCodes)) {
            contextCodeList.addAll(Arrays.asList(contextCodes.split(",")));
        }

        // toLower
        List<String> contextCodeListToLower = contextCodeList.stream().map(str -> str.toLowerCase()).collect(Collectors.toList());
        if(contextCodeList.size() < 1) {
            throw new WebApplicationException("Invalid or No contextcode.", Response.Status.BAD_REQUEST);
        }
        List<IntegrationProfile> integrationProfileList = new ArrayList<>();
        if (networkParticipant != null) {
            IntegrationProfile ip = IntegrationProfile.builder().networkParticipantId(networkParticipant.getId()).build();
            integrationProfileList.addAll(integrationProfileDao.getIntegrationProfile(ip));
            if (networkParticipant.getGlobalParentId() != null) {
                integrationProfileList.addAll(integrationProfileDao.getIntegrationProfile(IntegrationProfile.builder()
                        .networkParticipantId(networkParticipant.getGlobalParentId()).build()));
            }
        }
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

    public List<SubscriptionIPF> getAllIntegrationProfileFormatByModuleType(ModuleType moduleType) {
        return integrationProfileFormatDao.getAllIntegrationProfileFormatsByModuleType(moduleType);
    }
}
