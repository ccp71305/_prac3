package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttributeType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.AccountValidator;
import com.inttra.mercury.validator.JSRValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Slf4j
public class ConnectionRulesService {

    private NetworkParticipantService nParticipantService;
    private GeographyService geographyService;

    @Inject
    public ConnectionRulesService(NetworkParticipantService nParticipantService, GeographyService geographyService) {
        this.nParticipantService = nParticipantService;
        this.geographyService = geographyService;
    }

    /**
     * Get Participant Excluded Country list.
     * @param networkParticipantId
     * @return
     */
    public ParticipantExcludedCountries getParticipantExcludedCountries(int networkParticipantId)  {
        validateAndGetCarrierNetworkParticipant(networkParticipantId);
        List<NetworkParticipantAttribute> excludedCountryForConnRulesAttList = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey());
        return buildParticipantExcludedCountries(networkParticipantId, excludedCountryForConnRulesAttList);
    }

    /**
     * Refresh the Excluded country list for a specific Network Participant.
     * @param pExcludedCountries
     * @return
     */
    @Transactional
    public ParticipantExcludedCountries refreshParticipantExcludedCountries(InttraPrincipal inttraPrincipal,  ParticipantExcludedCountries pExcludedCountries) {

        log.info("Refresh Participant Excluded Countries: " + JsonSupport.toJson(pExcludedCountries));

        // Validations
        JSRValidator.validateAndThrow(pExcludedCountries, "Participant Excluded Countries cannot be null"); // request validation
        int networkParticipantId = pExcludedCountries.getNetworkParticipantId();
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        validateCountryIdList(pExcludedCountries.getExcludedCountries());


        List<NetworkParticipantAttribute> excludedCountryForConnRulesAttListFromDB = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey());
        log.info("Existing Attributes count (Exclude country List) : " + excludedCountryForConnRulesAttListFromDB.size());

        // delete the existing attributeList
        if (!excludedCountryForConnRulesAttListFromDB.isEmpty()) {
             nParticipantService.deleteParticipantAttributes(excludedCountryForConnRulesAttListFromDB.stream().map(NetworkParticipantAttribute::getId).collect(Collectors.toList()));
        }

        // add new entries
        final List<NetworkParticipantAttribute> updatedNetworkParticipantAttributeList = new ArrayList<>();
        if (pExcludedCountries.getExcludedCountries() != null && !pExcludedCountries.getExcludedCountries().isEmpty()) {
            pExcludedCountries.getExcludedCountries().stream()
                    .filter(Objects::nonNull)
                    .map(countryId -> {
                        NetworkParticipantAttribute attribute = NetworkParticipantAttribute.builder()
                                .networkParticipantId(networkParticipantId)
                                .name(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())
                                .value(countryId.toString())
                                .active(true)
                                .build();
                        attribute.addAudit(inttraPrincipal, true);
                        return attribute;
                    })
                    .forEach(pAttribute -> updatedNetworkParticipantAttributeList.add(nParticipantService.addParticipantAttribute(pAttribute)));
        }
        return buildParticipantExcludedCountries(networkParticipantId, updatedNetworkParticipantAttributeList);
    }

    private ParticipantExcludedCountries buildParticipantExcludedCountries(int networkParticipantId, List<NetworkParticipantAttribute> participantAttributeList) {
        ParticipantExcludedCountries pExcludedCountries = ParticipantExcludedCountries.builder()
                .networkParticipantId(networkParticipantId).build();

        if (participantAttributeList != null && !participantAttributeList.isEmpty()) {
            pExcludedCountries.setExcludedCountries(participantAttributeList.stream()
                    .filter(Objects::nonNull)
                    .filter(attribute -> networkParticipantId == attribute.getNetworkParticipantId())
                    .filter(attribute -> NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey().equalsIgnoreCase(attribute.getName()))
                    .filter(attribute -> StringUtils.isNumeric(attribute.getValue()))
                    .map(attribute -> Integer.valueOf(attribute.getValue()))
                    .collect(Collectors.toList()));
            /*
             All entries corresponding to this attribute for a specific company will have same audit entries.
             any individual add/remove will completely refresh the list. (remove all & add all)
             */

            pExcludedCountries.setCreatedDate(participantAttributeList.get(0).getCreatedDate());
            pExcludedCountries.setCreatedBy(participantAttributeList.get(0).getCreatedBy());
            pExcludedCountries.setLastModifiedDate(participantAttributeList.get(0).getLastModifiedDate());
            pExcludedCountries.setLastModifiedBy(participantAttributeList.get(0).getLastModifiedBy());
        }
        return pExcludedCountries;
    }

    private void validateLoggedInUser(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }

    private void validateCountryIdList(List<Integer> countryIdList) {
        if (countryIdList != null) {
            for (Integer countryId  : countryIdList) {
                if (countryId == null) {
                    throw new BadRequestException("CountryId cannot be null");
                }
                else if(geographyService.getCountry(Country.builder().id(countryId).build()) == null) {
                    throw new NotFoundException("No country found with id: " + countryId);
                }
            }
        }
    }
    private NetworkParticipant validateAndGetCarrierNetworkParticipant(int networkParticipantId) {
        NetworkParticipant networkParticipant = nParticipantService.getNetworkParticipantById(networkParticipantId)
                .orElseThrow(() -> new NotFoundException("Participant not found for the id: " + networkParticipantId));
        if(!networkParticipant.hasVesselOperatingCarrierRole()) {
            throw new ForbiddenException("This feature is only available for Vessel Operating Carrier");
        }
        return networkParticipant;
    }
}
