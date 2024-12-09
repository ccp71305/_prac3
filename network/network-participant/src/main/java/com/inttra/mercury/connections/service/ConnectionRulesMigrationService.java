package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.CustomFields;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.persistence.ConnectionRuleInttraDao;
import com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType;
import com.inttra.mercury.connections.persistence.model.inttra.InttraData;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import jakarta.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType.ANNUAL_TEU_VOLUME;
import static com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType.BOOKING_NUMBER;
import static com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType.B_L_NUMBER;
import static com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType.CONTRACT_NUMBER;
import static com.inttra.mercury.connections.persistence.model.inttra.InttraConnectionRuleAttributeType.CUSTOMER_NUMBER;

@Slf4j
@Singleton
public class ConnectionRulesMigrationService {

    private NetworkParticipantService nParticipantService;
    private GeographyService geographyService;
    private ConnectionRuleInttraDao connectionRuleInttraDao;
    private ConnectionRulesService connectionRulesService;

    @Inject
    public ConnectionRulesMigrationService(NetworkParticipantService nParticipantService,
                                           GeographyService geographyService,
                                           ConnectionRuleInttraDao connectionRuleInttraDao,
                                           ConnectionRulesService connectionRulesService) {
        this.nParticipantService = nParticipantService;
        this.geographyService = geographyService;
        this.connectionRuleInttraDao = connectionRuleInttraDao;
        this.connectionRulesService = connectionRulesService;
    }

    @Transactional
    public boolean migrateConnectionRules(InttraPrincipal loggedInUser, int carrierNetworkParticipantId, boolean override) {
        log.error("Migrating networkparticipant: " + String.valueOf(carrierNetworkParticipantId));
        try {
            NetworkParticipant carrierNetworkParticipant = getNetworkParticipant(carrierNetworkParticipantId);

            migrateParticipantConnectionRuleStatus(loggedInUser, carrierNetworkParticipant, override);

            migrateParticipantExcludedCountries(loggedInUser, carrierNetworkParticipant, override);

            clearAnyCustomFields(loggedInUser, carrierNetworkParticipant);

            migrateParticipantConnectionRules(loggedInUser, carrierNetworkParticipant, override);

            return true;

        }
        catch (Exception ex) {
            log.error("Error while migrating networkparticipant: " + String.valueOf(carrierNetworkParticipantId), ex);
        }

        return false;
    }

    private void clearAnyCustomFields(InttraPrincipal inttraPrincipal, NetworkParticipant carrierNetworkParticipant) {
        ParticipantCustomFields participantCustomFieldsToClear = ParticipantCustomFields.builder()
                .networkParticipantId(carrierNetworkParticipant.getId())
                .customFields(CustomFields.builder().build())
                .build();
        connectionRulesService.refreshParticipantCustomFields(inttraPrincipal, participantCustomFieldsToClear, Collections.emptyList());
    }

    private void migrateParticipantConnectionRuleStatus(InttraPrincipal inttraPrincipal, NetworkParticipant carrierNetworkParticipant, boolean override) {
        ParticipantConnectionRulesStatus connectionRulesStatusFromDB = connectionRulesService.getParticipantConnectionRulesStatus(carrierNetworkParticipant.getId());
        String attributeValue = connectionRuleInttraDao.getConnectionRuleStatusValue(carrierNetworkParticipant.getInttraCompanyId());
        if(!Strings.isNullOrEmpty(attributeValue)) {
            ParticipantConnectionRulesStatus newParticipantConnectionRuleStatus = ParticipantConnectionRulesStatus.builder()
                    .networkParticipantId(carrierNetworkParticipant.getId())
                    .status(Boolean.valueOf(attributeValue))
                    .statusDefined(true)
                    .build();

            /**
             * Migrate if
             *  override flag is set
             *  current status is undefined.
             */
            if(override) {
                connectionRulesService.setParticipantConnectionRulesStatus(inttraPrincipal, newParticipantConnectionRuleStatus, Collections.emptyList());
            }
            else {
                if(!connectionRulesStatusFromDB.isStatusDefined()) {
                    connectionRulesService.setParticipantConnectionRulesStatus(inttraPrincipal, newParticipantConnectionRuleStatus, Collections.emptyList());
                }
            }
        }
        else {
            log.info("Participant Status is not set in legacy for networkparticipantId: " + carrierNetworkParticipant.getId());
        }
    }

    private void migrateParticipantExcludedCountries(InttraPrincipal inttraPrincipal, NetworkParticipant carrierNetworkParticipant, boolean override) {
        ParticipantExcludedCountries participantExcludedCountries = connectionRulesService.getParticipantExcludedCountries(inttraPrincipal, carrierNetworkParticipant.getId(), Collections.emptyList());

        if(participantExcludedCountries != null && participantExcludedCountries.getExcludedCountries() != null
                && !participantExcludedCountries.getExcludedCountries().isEmpty() && !override) {
            // if override value is false and excluded countries is already set
            return;
        }

        List<String> excludedCountryCodes = connectionRuleInttraDao.getConnectionRulesExcludedCountryCodes(carrierNetworkParticipant.getInttraCompanyId());
        List<Integer> excludedCountryIdList = new ArrayList<>();
        if(excludedCountryCodes != null && !excludedCountryCodes.isEmpty()) {
            excludedCountryIdList = excludedCountryCodes.stream().filter(countryCode -> !Strings.isNullOrEmpty(countryCode))
                                                  .map(countryCode -> geographyService.getCountryByCode(countryCode.trim().toUpperCase()))
                                                  .filter(Optional::isPresent)
                                                  .map(countryBasics -> countryBasics.get()) // filtered above
                                                  .map(CountryBasics::getId)
                                                  .distinct()
                                                  .collect(Collectors.toList());
        }

        ParticipantExcludedCountries newParticipantExcludedCountries = ParticipantExcludedCountries.builder()
                .networkParticipantId(carrierNetworkParticipant.getId())
                .excludedCountries(excludedCountryIdList)
                .build();
        connectionRulesService.refreshParticipantExcludedCountries(inttraPrincipal, newParticipantExcludedCountries, Collections.emptyList());
    }

    private void migrateParticipantConnectionRules(InttraPrincipal inttraPrincipal, NetworkParticipant carrierNetworkParticipant, boolean override) {
        List<ConnectionRule> connectionRuleList = connectionRulesService.findConnectionRulesByNetworkParticipantId(carrierNetworkParticipant.getId());
        // if connection rules are present and override is false
        if(connectionRuleList != null && !connectionRuleList.isEmpty() && !override) {
            return;
        }

        // delete all existing rule
        connectionRuleList.forEach(connectionRule -> connectionRulesService.deleteConnectionRule(inttraPrincipal, carrierNetworkParticipant.getId(), connectionRule.getRuleId(), Collections.emptyList()));

        List<ConnectionRule> newConnectionRulesToMigrate = getInttraConnectionRules(carrierNetworkParticipant);
        newConnectionRulesToMigrate.forEach(newConnectionRule -> connectionRulesService.upsertConnectionRule(inttraPrincipal, carrierNetworkParticipant.getId(), newConnectionRule, Collections.emptyList()));
    }

    private List<ConnectionRule> getInttraConnectionRules(NetworkParticipant carrierNetworkParticipant) {
        List<ConnectionRule> connectionRuleList = connectionRuleInttraDao.getConnectionRules(carrierNetworkParticipant.getInttraCompanyId());
        for (ConnectionRule connectionRule : connectionRuleList) {
            int ruleId = Integer.valueOf(connectionRule.getRuleId());
            prepConnectionRuleCountry(connectionRule);
            List<InttraData> connectionRuleStaticList =  connectionRuleInttraDao.getConnectionRuleStaticDataList(ruleId);
            connectionRule.setFields(getConnectionRulesDataFields(connectionRuleStaticList));
            connectionRule.setSendNotificationForNewRequests(getCarrierNotificationFlag(connectionRuleStaticList));
            connectionRule.setNetworkParticipantId(carrierNetworkParticipant.getId());
            connectionRule.setRuleId(null);
        }
        return connectionRuleList;
    }

    private boolean getCarrierNotificationFlag(List<InttraData> connectionRuleStaticList) {
        String namedValue = getNamedValue(connectionRuleStaticList, InttraConnectionRuleAttributeType.CARRIER_NOTIFICATION);
        return Strings.isNullOrEmpty(namedValue) ? false : Boolean.parseBoolean(namedValue);
    }

    private List<DataField> getConnectionRulesDataFields(List<InttraData> connectionRuleStaticList) {
        List<DataField> dataFieldList = new ArrayList<>();
        if(connectionRuleStaticList != null) {
            for (InttraConnectionRuleAttributeType attrType : Arrays.asList(BOOKING_NUMBER,
                    B_L_NUMBER, CUSTOMER_NUMBER, CONTRACT_NUMBER, ANNUAL_TEU_VOLUME)) {
                if(attrType.getDataField() != null) {
                    DataField tempDataField = (DataField) attrType.getDataField().clone();
                    String isRequiredStr = getNamedValue(connectionRuleStaticList, attrType);
                    tempDataField.setIsRequired(Strings.isNullOrEmpty(isRequiredStr) ? DataFieldRequiredType.O : DataFieldRequiredType.valueOf(isRequiredStr));
                    dataFieldList.add(tempDataField);
                }
            }
        }
        return dataFieldList;
    }


    private void prepConnectionRuleCountry(ConnectionRule connectionRule) {
        if(connectionRule != null && connectionRule.getCountriesWhereRulesApplied() != null) {
            List<ConnectionRuleCountry> connectionRuleCountryList = new ArrayList<>();

            List<String> countryCodeList = connectionRule.getCountriesWhereRulesApplied().stream().filter(Objects::nonNull)
                    .map(ConnectionRuleCountry::getCode).filter(code -> !Strings.isNullOrEmpty(code))
                    .collect(Collectors.toList());
            connectionRuleCountryList = countryCodeList.stream().map(code -> geographyService.getCountryByCode(code))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .map(countryBasics -> ConnectionRuleCountry.builder().name(countryBasics.getName()).id(countryBasics.getId()).code(countryBasics.getIsoAlpha2Code()).build())
                    .collect(Collectors.toList());

            connectionRule.setCountriesWhereRulesApplied(connectionRuleCountryList);
        }
    }

    private String getNamedValue(List<InttraData> dataFieldList, InttraConnectionRuleAttributeType connectionRuleAttributeType) {
        return dataFieldList.stream()
                .filter(dataField -> connectionRuleAttributeType.getAttribute_type_id() == Integer.valueOf(dataField.getId()).intValue())
                .map(InttraData::getValue).findFirst().orElse(null);
    }

    private NetworkParticipant getNetworkParticipant(int networkParticipantId) {
        return nParticipantService.getNetworkParticipantById(networkParticipantId)
                .orElseThrow(() -> new NotFoundException("Participant not found for the id: " + networkParticipantId));
    }
}
