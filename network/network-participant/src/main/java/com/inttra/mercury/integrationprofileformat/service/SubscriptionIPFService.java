package com.inttra.mercury.integrationprofileformat.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.module.model.ContextCode;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.service.ModuleService;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class SubscriptionIPFService {

    private final IntegrationProfileDao integrationProfileDao;
    private final FormatDao formatDao;
    private final IntegrationProfileFormatDao integrationProfileFormatDao;
    private final NetworkParticipantService networkParticipantService;
    private final IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao;
    private final ModuleService moduleService;

    @Inject
    public SubscriptionIPFService(IntegrationProfileDao integrationProfileDao,
                                  FormatDao formatDao,
                                  IntegrationProfileFormatDao integrationProfileFormatDao,
                                  IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao,
                                  NetworkParticipantService networkParticipantService,
                                  ModuleService moduleService) {
        this.integrationProfileDao = integrationProfileDao;
        this.formatDao = formatDao;
        this.integrationProfileFormatDao = integrationProfileFormatDao;
        this.integrationProfileFormatInttraDao = integrationProfileFormatInttraDao;
        this.networkParticipantService = networkParticipantService;
        this.moduleService = moduleService;
    }

    /**
     * Get SubscriptionIPF for Booking Module
     * This approach only supports outbound flow for both company & edi subscription.
     * @param identifierType
     * @param identifierValue
     * @param contextCodeList
     * @return
     */
    public List<SubscriptionIPF> getIntegrationProfileFormatsForBooking(IdentifierType identifierType, String identifierValue, List<String> contextCodeList) {
        validateContextCodes(contextCodeList, true, ModuleType.Booking);
        List<Format> acceptedFormats = getOutboundFormatForContextCodes(contextCodeList);
        switch (identifierType) {
            case NetworkParticipantId:
            case InttraCompanyId:
                return getSubscriptionIPFsByNetworkParticipant(getNetworkParticipant(identifierType, identifierValue), acceptedFormats);

            case EdiId:
                return getSubscriptionIPFsByEdiId(identifierValue, acceptedFormats);

            default:
                throw new IllegalArgumentException("Invalid identifierType");
        }
    }

    /**
     * Get SubscriptionIPF for Ocean Schedule Module
     * This approach only supports outbound flow for both company & edi subscription.
     * @param identifierType
     * @param identifierValue
     * @param contextCodeList
     * @return
     */
    public List<SubscriptionIPF> getIntegrationProfileFormatsForOceanSchedules(IdentifierType identifierType, String identifierValue, List<String> contextCodeList) {
        validateContextCodes(contextCodeList, true, ModuleType.OceanSchedule);
        List<Format> acceptedFormats = getOutboundFormatForContextCodes(contextCodeList);
        switch (identifierType) {
            case NetworkParticipantId:
            case InttraCompanyId:
                return getSubscriptionIPFsByNetworkParticipant(getNetworkParticipant(identifierType, identifierValue), acceptedFormats);

            case EdiId:
                return getSubscriptionIPFsByEdiId(identifierValue, acceptedFormats);

            default:
                throw new IllegalArgumentException("Invalid identifierType");
        }
    }

    /**
     * Get SubscriptionIPF for VAS Module
     * This approach only supports outbound flow for both company & edi subscription.
     * @param identifierType
     * @param identifierValue
     * @param contextCodeList
     * @return
     */
    public List<SubscriptionIPF> getIntegrationProfileFormatsForVAS(IdentifierType identifierType, String identifierValue, List<String> contextCodeList) {
        validateContextCodes(contextCodeList, false, ModuleType.VAS);
        List<Format> acceptedFormats = getOutboundFormatForContextCodes(contextCodeList);
        switch (identifierType) {
            case NetworkParticipantId:
            case InttraCompanyId:
                return getSubscriptionIPFsByNetworkParticipant(getNetworkParticipant(identifierType, identifierValue), acceptedFormats);

            case EdiId:
                return getSubscriptionIPFsByEdiId(identifierValue, acceptedFormats);

            default:
                throw new IllegalArgumentException("Invalid identifierType");
        }
    }

    /**
     * Get SubscriptionIPF for Rates Module
     * This approach only supports outbound flow for both company & edi subscription.
     * @param identifierType
     * @param identifierValue
     * @param contextCodeList
     * @return
     */
    public List<SubscriptionIPF> getIntegrationProfileFormatsForRates(IdentifierType identifierType, String identifierValue, List<String> contextCodeList) {
        validateContextCodes(contextCodeList, false, ModuleType.Rates);
        List<Format> acceptedFormats = getOutboundFormatForContextCodes(contextCodeList);
        switch (identifierType) {
            case NetworkParticipantId:
            case InttraCompanyId:
                return getSubscriptionIPFsByNetworkParticipant(getNetworkParticipant(identifierType, identifierValue), acceptedFormats);

            case EdiId:
                return getSubscriptionIPFsByEdiId(identifierValue, acceptedFormats);

            default:
                throw new IllegalArgumentException("Invalid identifierType");
        }
    }


    /**
     * Get SubscriptionIPF for Shipping Instruction Module
     * @return
     */
    public List<SubscriptionIPF> getIntegrationProfileFormatsForShippingInstructions() {
        return integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats();
    }

    public List<SubscriptionIPF> getIntegrationProfileFormatsForWebBL(IdentifierType identifierType, String identifierValue, List<String> contextCodeList) {
            validateContextCodes(contextCodeList, true, ModuleType.WebBL);
            List<Format> acceptedFormats = getOutboundFormatForContextCodes(contextCodeList);
            switch (identifierType) {
                case NetworkParticipantId:
                case InttraCompanyId:
                    return getSubscriptionIPFsByNetworkParticipant(getNetworkParticipant(identifierType, identifierValue), acceptedFormats);
                case EdiId:
                    return getSubscriptionIPFsByEdiId(identifierValue, acceptedFormats);
                default:
                    throw new IllegalArgumentException("Invalid identifierType");
        }
    }

    /**
     * Get SubscriptionIPF for Shipping Instruction Module
     * This method support inbound formats for EDI and outbound flow for company subscriptions
     * @param identifierType
     * @param identifierValue
     * @param contextCodeList
     * @return
     */
    public List<SubscriptionIPF> getIntegrationProfileFormatForContainerEvents(IdentifierType identifierType, String identifierValue, List<String> contextCodeList) {
        validateContextCodes(contextCodeList, true, ModuleType.ContainerEvent);
        switch (identifierType) {
            case NetworkParticipantId:
            case InttraCompanyId:
                getNetworkParticipant(identifierType, identifierValue); // validate identifier
                return getSubscriptionIPFByModule(ModuleType.ContainerEvent, getOutboundFormatForContextCodes(contextCodeList));

            case EdiId:
                return getSubscriptionIPFsByEdiId(identifierValue, getInboundFormatForContextCodes(contextCodeList));

            default:
                throw new IllegalArgumentException("Invalid identifierType");
        }
    }

    private void validateContextCodes(List<String> contextCodeList, boolean contextIsRequired, ModuleType moduleType) {
        if(contextIsRequired && (contextCodeList == null || contextCodeList.isEmpty())) {
            throw new IllegalArgumentException("At least one context code value has to be selected");
        }

        ModuleContext moduleContext =  moduleService.getModuleContext(moduleType);
        boolean matched = false;
        if(moduleContext != null && moduleContext.getContextCodes() != null) {
            matched = moduleContext.getContextCodes().stream().map(ContextCode::getCodeValue)
                    .anyMatch(codeValue -> foundInList(contextCodeList, codeValue));
        }

        if(!contextCodeList.isEmpty() && !matched) {
            String acceptedValues = moduleContext.getContextCodes().stream().map(ContextCode::getDisplayName).collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Invalid contextcode values provided: accepted values: " + acceptedValues);
        }
    }

    private NetworkParticipant getNetworkParticipant(IdentifierType identifierType, String identifierValue) {
        NetworkParticipant networkParticipant = null;
        switch (identifierType) {
            case NetworkParticipantId:
                networkParticipant = networkParticipantService.getNetworkParticipantById(Integer.valueOf(identifierValue)).orElse(null);
                break;

            case InttraCompanyId:
                networkParticipant = networkParticipantService.getNetworkParticipant(identifierValue);
                break;

            default:
                throw new IllegalArgumentException("Invalid IdentifierType: " + identifierType.name());
        }

        if(networkParticipant == null) {
            throw new IllegalArgumentException(String.format("Invalid value : %s for identifier type: %s", identifierValue, identifierType.name()));
        }
        return networkParticipant;
    }

    private List<SubscriptionIPF> getSubscriptionIPFByModule(ModuleType moduleType, List<Format> acceptedFormats) {
        List<IntegrationProfile> integrationProfileListByModule = getIntegrationProfilesByModule(moduleType);
        return getIntegrationProfileFormats(integrationProfileListByModule, acceptedFormats);
    }

    private List<SubscriptionIPF> getSubscriptionIPFsByNetworkParticipant(NetworkParticipant networkParticipant, List<Format> acceptedFormats) {
        List<IntegrationProfile> integrationProfileListByNp = getIntegrationProfilesByNetworkParticipant(networkParticipant);
        return getIntegrationProfileFormats(integrationProfileListByNp, acceptedFormats);
    }

    private List<SubscriptionIPF> getSubscriptionIPFsByEdiId(String ediId, List<Format> acceptedFormats) {
        List<IntegrationProfile> integrationProfileListByEdiId = getIntegrationProfilesByEdiId(ediId);
        return getIntegrationProfileFormats(integrationProfileListByEdiId, acceptedFormats);
    }

    private List<IntegrationProfile> getIntegrationProfilesByModule(ModuleType moduleType) {
        return integrationProfileDao.getIntegrationProfilesByModule(moduleType);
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

    private List<IntegrationProfile> getIntegrationProfilesByEdiId(String ediId) {
        if(Strings.isNullOrEmpty(ediId)) {
            return Collections.emptyList();
        }
        IntegrationProfileAttribute ediIdAttribute = IntegrationProfileAttribute.builder().code("ediId").value(ediId).build();
        return integrationProfileDao.getIntegrationProfile(IntegrationProfile.builder().integrationProfileAttributes(Arrays.asList(ediIdAttribute)).build());
    }

    private List<SubscriptionIPF> getIntegrationProfileFormats(List<IntegrationProfile> integrationProfileList,
                                                               List<Format> acceptedFormats) {

        List<SubscriptionIPF> results = new ArrayList<>();
        if(acceptedFormats == null && acceptedFormats.isEmpty()) {
            throw new IllegalArgumentException("Accepted formats cannot be empty");
        }

        List<Integer> formatIdList = acceptedFormats.stream().map(Format::getId).collect(Collectors.toList());

        for (IntegrationProfile ip : integrationProfileList) {
            List<IntegrationProfileFormat> integrationProfileFormatList = integrationProfileFormatDao.getIntegrationProfileFormat(IntegrationProfileFormat.builder()
                    .integrationProfileId(ip.getIntegrationProfileId()).build());

            for (IntegrationProfileFormat ipf : integrationProfileFormatList) {
                if(ipf != null && formatIdList.contains(ipf.getFormatId())) {
                    Format ipfFormat = acceptedFormats.stream().filter(format -> format.getId() == ipf.getFormatId()).findFirst().orElse(Format.builder().build());
                    results.add(buildSubscriptionIPF(ip, ipf, ipfFormat));
                }
            }
        }
        return results;
    }

    private SubscriptionIPF buildSubscriptionIPF(IntegrationProfile ip, IntegrationProfileFormat ipf, Format format) {
        return SubscriptionIPF.builder()
                .networkParticipantId(ip.getNetworkParticipantId())
                .integrationProfileFormatId(ipf.getIntegrationProfileFormatId())
                .integrationProfileId(ip.getIntegrationProfileId())
                .formatId(ipf.getFormatId())
                .ediId(ip.getEDIId())
                .mftId(ip.getMFTId())
                .formatDescription(format.getDescription())
                .formatCode(format.getFormat())
                .active(ipf.getActive())
                .transformerName(ipf.getTransformer())
                .createdBy(ipf.getCreatedBy())
                .createdDateUtc(ipf.getCreatedDateUtc())
                .lastModifiedBy(ipf.getLastModifiedBy())
                .lastModifiedByDateUtc(ipf.getLastModifiedByDateUtc())
                .build();
    }

    @Deprecated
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

    private List<Format> getInboundFormatForContextCodes(List<String> contextCodeList) {
        return formatDao.getInboundFormat().stream()
                .filter(frmt -> foundInList(contextCodeList, frmt.getContextCode()))
                .collect(Collectors.toList());
    }

    private List<Format> getOutboundFormatForContextCodes(List<String> contextCodeList) {
        return formatDao.getOutboundFormat().stream()
                .filter(frmt -> foundInList(contextCodeList, frmt.getContextCode()))
                .collect(Collectors.toList());
    }

    private boolean foundInList(List<String> listOfString, String value) {
        return listOfString.stream().filter(Objects::nonNull)
                .anyMatch(strFromList -> strFromList.equalsIgnoreCase(value));
    }
}
