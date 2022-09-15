package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.CustomField;
import com.inttra.mercury.connections.model.connectionrules.CustomFields;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;
import com.inttra.mercury.connections.persistence.ConnectionRuleDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttributeType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.JSRValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.model.connectionrules.DataField.BILL_OF_LADING_NUMBER;
import static com.inttra.mercury.connections.model.connectionrules.DataField.BOOKING_NUMBER;
import static com.inttra.mercury.connections.model.connectionrules.DataField.CONTRACT_NUMBER;
import static com.inttra.mercury.connections.model.connectionrules.DataField.CUSTOMER_NUMBER;
import static com.inttra.mercury.connections.model.connectionrules.DataField.TEU_VOLUME;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUser;

@Slf4j
public class ConnectionRulesService {

    private final String CUSTOM_FIELD_VALUE_PATTERN = "%s|%s";
    private final String CUSTOM_FIELD_NUMBER_01 = "F01";
    private final String CUSTOM_FIELD_NUMBER_02 = "F02";
    private final String CUSTOM_FIELD_NUMBER_03 = "F03";
    private final String CUSTOM_FIELD_NUMBER_04 = "F04";
    private final String CUSTOM_FIELD_NUMBER_05 = "F05";
    private final String PIPELINE_DELIMITER = "\\|";
    private NetworkParticipantService nParticipantService;
    private GeographyService geographyService;
    private ConnectionsAuditTrailService connAuditTrailService;
    private ConnectionRuleDao connRulesDao;

    @Inject
    public ConnectionRulesService(NetworkParticipantService nParticipantService,
                                  GeographyService geographyService,
                                  ConnectionsAuditTrailService connAuditTrailService,
                                  ConnectionRuleDao connRulesDao) {
        this.nParticipantService = nParticipantService;
        this.geographyService = geographyService;
        this.connAuditTrailService = connAuditTrailService;
        this.connRulesDao = connRulesDao;
    }

    public List<ConnectionRule> getParticipantConnectionRules(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleName, Boolean status) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        return findConnectionRules(networkParticipantId, ruleName, status);
    }

    public ConnectionRule getConnectionRuleById(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleId) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        ConnectionRule connectionRule = findConnectionRuleById(ruleId);
        if(connectionRule.getNetworkParticipantId() != networkParticipantId) {
            throw new ForbiddenException("NetworkParticipantId on rule does not match with the parameter.");
        }
        return connectionRule;
    }

    public void updateConnectionRuleStatus(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleId, boolean status) {
        ConnectionRule connectionRuleFromDB = getConnectionRuleById(inttraPrincipal, networkParticipantId, ruleId); // Already does the validation

        if(connectionRuleFromDB.isActive() != status) {
            ConnectionRule connectionRuleToUpdate = JsonSupport.deepCopy(connectionRuleFromDB);
            connectionRuleToUpdate.setActive(status);
            persistConnectionRule(inttraPrincipal, connectionRuleToUpdate, connectionRuleFromDB.getDifference(connectionRuleToUpdate), false);
        }
    }


    @Transactional
    private ConnectionRule persistConnectionRule(InttraPrincipal inttraPrincipal, ConnectionRule connectionRuleToPersist, List<Field> fieldUpdates, boolean newConnectionRule) {
        ConnectionsAuditTrail auditTrail = null;
        try {
            auditTrail = Strings.isNullOrEmpty(connectionRuleToPersist.getAuditTrailId())
                    ? connAuditTrailService.save(inttraPrincipal, Feature.CONNECTION_RULE_UPDATES, fieldUpdates)
                    : connAuditTrailService.save(connectionRuleToPersist.getAuditTrailId(), inttraPrincipal ,Feature.CONNECTION_RULE_UPDATES, fieldUpdates);
            connectionRuleToPersist.setAuditTrailId(auditTrail.getAuditTrailId());
            return newConnectionRule ? connRulesDao.add(connectionRuleToPersist) : connRulesDao.update(connectionRuleToPersist);
        }
        catch (Exception ex) {
            log.error("Error while disabling the connection rule", ex);
            if(auditTrail != null) {
                // Delete audittrail created as part of updates
                connAuditTrailService.delete(auditTrail);
            }
            throw new RuntimeException(ex);
        }
    }


    public ConnectionRule upsertConnectionRule(InttraPrincipal inttraPrincipal, int networkParticipantId, ConnectionRule connectionRuleToPersist) {
        ConnectionRule connectionRuleFromDB = validateAndGetConnectionRule(inttraPrincipal, networkParticipantId, connectionRuleToPersist);
        connectionRuleToPersist.setActive(true);
        boolean newConnectionRule = true;
        List<Field> updatedFields = new ArrayList<>();
        if(!Strings.isNullOrEmpty(connectionRuleToPersist.getRuleId())) {
            // Existing updates.
            connectionRuleToPersist.setAuditTrailId(connectionRuleFromDB.getAuditTrailId());
            updatedFields = connectionRuleFromDB.getDifference(connectionRuleToPersist);
            newConnectionRule = false;
        }
        return persistConnectionRule(inttraPrincipal, connectionRuleToPersist, updatedFields, newConnectionRule);
    }


    private ConnectionRule validateAndGetConnectionRule(InttraPrincipal inttraPrincipal, int networkParticipantId, ConnectionRule connectionRuleToPersist) {
        ConnectionRule connectionRuleFromDBForUpd = null;
        List<ConnectionRule> connectionRulesForParticipant = findConnectionRulesByNetworkParticipantId(networkParticipantId);
        if(!Strings.isNullOrEmpty(connectionRuleToPersist.getRuleId())) {
            // Existing record update
            connectionRuleFromDBForUpd = getConnectionRuleById(inttraPrincipal, networkParticipantId, connectionRuleToPersist.getRuleId());
        }

        if (connectionRuleToPersist.getNetworkParticipantId() != networkParticipantId) {
            throw new IllegalArgumentException("NetworkParticipantId in request and payload does not match");
        }
        if (connectionRuleNameExists(connectionRulesForParticipant, connectionRuleFromDBForUpd, connectionRuleToPersist.getRuleName())) {
            throw new IllegalArgumentException("Same rule name found for the given participant");
        }
        return connectionRuleFromDBForUpd;
    }

    private boolean connectionRuleNameExists(List<ConnectionRule> participantConnectionRules, ConnectionRule connectionRuleFromDBForUpd, String newRuleName) {
        return participantConnectionRules.stream()
                .filter(connectionRule -> connectionRuleFromDBForUpd == null ? true : !connectionRule.getRuleId().equalsIgnoreCase(connectionRuleFromDBForUpd.getRuleId()))
                .anyMatch(connectionRule -> newRuleName.equalsIgnoreCase(connectionRule.getRuleName()));
    }


    /**
     * Get Participant Excluded Country list.
     * @param networkParticipantId
     * @return
     */
    public ParticipantExcludedCountries getParticipantExcludedCountries(InttraPrincipal inttraPrincipal, int networkParticipantId)  {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        return getParticipantExcludedCountries(carrierNetworkParticipant.getId());
    }

    /**
     * Get Participant defined custom fields
     * @param networkParticipantId
     * @return
     */
    public ParticipantCustomFields getParticipantCustomFields(InttraPrincipal inttraPrincipal, int networkParticipantId) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        return getParticipantCustomFields(networkParticipantId);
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

    /**
     * Refresh the custom field list for specific network participant
     * @param inttraPrincipal
     * @param participantCustomFields
     * @return
     */
    @Transactional
    public ParticipantCustomFields refreshParticipantCustomFields(InttraPrincipal inttraPrincipal, ParticipantCustomFields participantCustomFields) {
        log.info("Refresh Participant Custom fields: " + JsonSupport.toJson(participantCustomFields));

        // Validations
        JSRValidator.validateAndThrow(participantCustomFields, "Participant Custom fields cannot be null"); // request validation
        int networkParticipantId = participantCustomFields.getNetworkParticipantId();
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);

        List<NetworkParticipantAttribute> customFieldsAttributeListFromDB = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey());
        log.info("Existing Attributes count (Custom Fields) : " + customFieldsAttributeListFromDB.size());

        // delete the existing attributeList
        if (!customFieldsAttributeListFromDB.isEmpty()) {
            nParticipantService.deleteParticipantAttributes(customFieldsAttributeListFromDB.stream().map(NetworkParticipantAttribute::getId).collect(Collectors.toList()));
        }

        // add new entries
        final List<NetworkParticipantAttribute> refreshedNetworkParticipantAttributeList = new ArrayList<>();
        if (participantCustomFields != null && participantCustomFields.getCustomFields() != null &&
                participantCustomFields.getCustomFields().hasFieldsDefined()) {

            List<NetworkParticipantAttribute> tempNetworkAttributeList = new ArrayList<>();
            tempNetworkAttributeList.add(buildNetworkParticipantAttributeFromCustomField(inttraPrincipal, networkParticipantId,
                    CUSTOM_FIELD_NUMBER_01, participantCustomFields.getCustomFields().getField01()));
            tempNetworkAttributeList.add(buildNetworkParticipantAttributeFromCustomField(inttraPrincipal, networkParticipantId,
                    CUSTOM_FIELD_NUMBER_02, participantCustomFields.getCustomFields().getField02()));
            tempNetworkAttributeList.add(buildNetworkParticipantAttributeFromCustomField(inttraPrincipal, networkParticipantId,
                    CUSTOM_FIELD_NUMBER_03, participantCustomFields.getCustomFields().getField03()));
            tempNetworkAttributeList.add(buildNetworkParticipantAttributeFromCustomField(inttraPrincipal, networkParticipantId,
                    CUSTOM_FIELD_NUMBER_04, participantCustomFields.getCustomFields().getField04()));
            tempNetworkAttributeList.add(buildNetworkParticipantAttributeFromCustomField(inttraPrincipal, networkParticipantId,
                    CUSTOM_FIELD_NUMBER_05, participantCustomFields.getCustomFields().getField05()));

            // Filter out null entries
            tempNetworkAttributeList.stream().filter(Objects::nonNull)
                    .forEach(pAttribute -> refreshedNetworkParticipantAttributeList.add(nParticipantService.addParticipantAttribute(pAttribute)));

        }

        return buildParticipantCustomFields(networkParticipantId, refreshedNetworkParticipantAttributeList);
    }


    /**
     * GET Participant LOA Details.
     *  Participant LOA details are stored as part of Participant Attribute.
     *  If no value is set/found 'False' is sent back to the caller.
     *  But the loaRequirementsDefined --> is set to  false. (Not defined)
     * @param inttraPrincipal
     * @param networkParticipantId
     * @return
     */
    public ParticipantLOA getParticipantLOA(InttraPrincipal inttraPrincipal, int networkParticipantId) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        return getParticipantLOA(carrierNetworkParticipant.getId());
    }

    @Transactional
    public ParticipantLOA setParticipantLOA(InttraPrincipal inttraPrincipal, ParticipantLOA participantLOA) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(participantLOA.getNetworkParticipantId());
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);

        ParticipantLOA participantLOAFromDB = getParticipantLOA(carrierNetworkParticipant.getId());
        return participantLOAFromDB.isLoaRequirementsDefined() ? updateParticipantLOA(inttraPrincipal, participantLOA, participantLOAFromDB) :
                addParticipantLOA(inttraPrincipal, participantLOA, participantLOAFromDB);
    }


    public List<CountryBasics> getCountries(InttraPrincipal inttraPrincipal, int networkParticipantId) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);

        ParticipantExcludedCountries participantExcludedCountries = getParticipantExcludedCountries(networkParticipantId);
        // Get Already allocated countries to exclude
        List<ConnectionRuleCountry> countriesAlreadyUsedInOtherRulesForParticipant = connRulesDao.getConnectionRuleCountriesForParticipant(networkParticipantId);
        List<Integer> countryIdsTobeExcluded = new ArrayList<>();
        countryIdsTobeExcluded.addAll(Optional.ofNullable(participantExcludedCountries).map(ParticipantExcludedCountries::getExcludedCountries).orElse(Collections.emptyList()));
        countryIdsTobeExcluded.addAll(countriesAlreadyUsedInOtherRulesForParticipant.stream().map(ConnectionRuleCountry::getId).collect(Collectors.toList()));

        return geographyService.getAllCountryBasics().stream().filter(Objects::nonNull)
                .filter(country -> !CollectionSupport.collectionHas(countryIdsTobeExcluded, country.getId()))
                .collect(Collectors.toList());
    }


    /**
     * Update Participant Attribute 'RequiresLOA'
     * Add new AuditTrail (with the same auditTrailId
     * @param inttraPrincipal
     * @param participantLOARequest
     * @param participantLOAFromDB
     * @return
     */

    private ParticipantLOA updateParticipantLOA(InttraPrincipal inttraPrincipal,
                                                ParticipantLOA participantLOARequest,
                                                ParticipantLOA participantLOAFromDB) {

        participantLOARequest.setParticipantAttributeId(participantLOAFromDB.getParticipantAttributeId()); // Participant Attribute Id is mandatory for Update
        NetworkParticipantAttribute npUpdatedAttribute =
                nParticipantService.updateParticipantAttribute(inttraPrincipal, participantLOARequest.getNetworkParticipantAttribute());
        connAuditTrailService.save(participantLOAFromDB.getAuditTrailId(), inttraPrincipal, Feature.LOA_UPDATES, participantLOAFromDB.getDifference(participantLOARequest));
        NetworkParticipantAttribute npAuditAttribute = nParticipantService.getParticipantAttributes(participantLOARequest.getNetworkParticipantId(), NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey())
                .stream().findFirst().orElse(null);
        return ParticipantLOA.builderFromAttributes(npUpdatedAttribute, npAuditAttribute).build();
    }


    /**
     * Add Participant Attribute 'RequiresLOA'
     * Add new AuditTrail (with the same auditTrailId)
     * Update Participant Attribute 'RequiresLOAAuditID'
     * @param inttraPrincipal
     * @param participantLOARequest
     * @param participantLOAFromDB
     * @return
     */
    private ParticipantLOA addParticipantLOA(InttraPrincipal inttraPrincipal,
                                             ParticipantLOA participantLOARequest,
                                             ParticipantLOA participantLOAFromDB) {
        NetworkParticipantAttribute npAttribute =
                nParticipantService.addParticipantAttribute(inttraPrincipal, participantLOARequest.getNetworkParticipantAttribute());
        ConnectionsAuditTrail auditTrail = connAuditTrailService.save(inttraPrincipal, Feature.LOA_UPDATES, participantLOAFromDB.getDifference(participantLOARequest));
        NetworkParticipantAttribute npAuditAttribute = nParticipantService.addParticipantAttribute(inttraPrincipal, NetworkParticipantAttribute.builder()
                .networkParticipantId(participantLOARequest.getNetworkParticipantId())
                .name(NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey())
                .value(auditTrail.getAuditTrailId())
                .active(true)
                .build());
        return ParticipantLOA.builderFromAttributes(npAttribute, npAuditAttribute).build();
    }


    /**
     * Get Participant ConnectionRules Status
     * Participant ConnectionRules-Status are stored as part of Network Participant Attributes.
     * If no value is set, 'TRUE' is sent back to called.
     * @param inttraPrincipal
     * @param networkParticipantId
     * @return
     */
    public ParticipantConnectionRulesStatus getParticipantConnectionRulesStatus(InttraPrincipal inttraPrincipal, int networkParticipantId) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        return getParticipantConnectionRulesStatus(carrierNetworkParticipant.getId());
    }

    @Transactional
    public ParticipantConnectionRulesStatus setParticipantConnectionRulesStatus(InttraPrincipal inttraPrincipal, ParticipantConnectionRulesStatus participantConnectionRulesStatus) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(participantConnectionRulesStatus.getNetworkParticipantId());
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);
        ParticipantConnectionRulesStatus connectionRulesStatusFromDB = getParticipantConnectionRulesStatus(carrierNetworkParticipant.getId());
        return connectionRulesStatusFromDB.isStatusDefined() ? updateParticipantConnectionRulesStatus(inttraPrincipal, participantConnectionRulesStatus, connectionRulesStatusFromDB) :
                addParticipantConnectionRulesStatus(inttraPrincipal, participantConnectionRulesStatus, connectionRulesStatusFromDB);
    }

    public List<DataField> getParticipantMasterDataFields(InttraPrincipal inttraPrincipal, int networkParticipantId) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant);

        List<DataField> dataFieldList = new ArrayList<>();

        // Add static list
        dataFieldList.addAll(Arrays.asList(BOOKING_NUMBER, TEU_VOLUME, CONTRACT_NUMBER, CUSTOMER_NUMBER, BILL_OF_LADING_NUMBER));

        // Add custom fields list
        ParticipantCustomFields participantCustomFields = getParticipantCustomFields(networkParticipantId);
        if(participantCustomFields != null && participantCustomFields.getCustomFields() != null && participantCustomFields.getCustomFields().hasFieldsDefined()) {
            dataFieldList.addAll(participantCustomFields.getCustomFields().getCustomDataFields(dataFieldList.size()));
        }
        return dataFieldList;
    }

    /**
     * Update Participant Attribute 'EnableConnectionRules'
     * Add new AuditTrail (with the same auditTrailId
     * @param inttraPrincipal
     * @param statusFromRequest
     * @param statusFromDB
     * @return
     */
    private ParticipantConnectionRulesStatus updateParticipantConnectionRulesStatus(InttraPrincipal inttraPrincipal,
                                                                                    ParticipantConnectionRulesStatus statusFromRequest,
                                                                                    ParticipantConnectionRulesStatus statusFromDB) {
        statusFromRequest.setParticipantAttributeId(statusFromDB.getParticipantAttributeId()); // This is mandatory for Update
        NetworkParticipantAttribute npUpdatedAttribute =
                nParticipantService.updateParticipantAttribute(inttraPrincipal, statusFromRequest.getNetworkParticipantAttribute());
        connAuditTrailService.save(statusFromDB.getAuditTrailId(), inttraPrincipal, Feature.ENABLE_CONNECTION_RULE, statusFromDB.getDifference(statusFromRequest));
        NetworkParticipantAttribute npAuditAttribute = nParticipantService.getParticipantAttributes(statusFromRequest.getNetworkParticipantId(), NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey())
                .stream().findFirst().orElse(null);
        return ParticipantConnectionRulesStatus.builderFromAttributes(npUpdatedAttribute, npAuditAttribute).build();
    }

    /**
     * Add Participant Attribute 'EnableConnectionRules'
     * Add new AuditTrail (with the same auditTrailId)
     * Update Participant Attribute 'EnableConnectionRulesAuditId'
     * @param inttraPrincipal
     * @param statusFromRequest
     * @param statusFromDB
     * @return
     */
    private ParticipantConnectionRulesStatus addParticipantConnectionRulesStatus(InttraPrincipal inttraPrincipal,
                                                                                 ParticipantConnectionRulesStatus statusFromRequest,
                                                                                 ParticipantConnectionRulesStatus statusFromDB) {
        NetworkParticipantAttribute npAddedAttribute =
                nParticipantService.addParticipantAttribute(inttraPrincipal, statusFromRequest.getNetworkParticipantAttribute());
        ConnectionsAuditTrail auditTrail = connAuditTrailService.save(inttraPrincipal, Feature.ENABLE_CONNECTION_RULE, statusFromDB.getDifference(statusFromRequest));
        NetworkParticipantAttribute npAuditAttributed = nParticipantService.addParticipantAttribute(inttraPrincipal,
                NetworkParticipantAttribute.builder()
                        .networkParticipantId(statusFromRequest.getNetworkParticipantId())
                        .name(NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey())
                        .value(auditTrail.getAuditTrailId())
                        .active(true)
                        .build());
        return ParticipantConnectionRulesStatus.builderFromAttributes(npAddedAttribute, npAuditAttributed).build();

    }

    private ParticipantConnectionRulesStatus getParticipantConnectionRulesStatus(int networkParticipantId) {
        NetworkParticipantAttribute participantConnectionRulesAtt = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())
                .stream().findFirst().orElse(null);
        if(participantConnectionRulesAtt != null) {
            NetworkParticipantAttribute participantConnectionRulesAuditIdAtt =  nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey())
                    .stream().findFirst().orElse(null);
            return ParticipantConnectionRulesStatus.builderFromAttributes(participantConnectionRulesAtt, participantConnectionRulesAuditIdAtt).build();
        }
        return ParticipantConnectionRulesStatus.getDefaultInstance(networkParticipantId);
    }

    private ParticipantLOA getParticipantLOA(int networkParticipantId) {
        NetworkParticipantAttribute enableLOAAttribute = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.RequiresLOA.getDbKey())
                .stream().findFirst().orElse(null);
        if (enableLOAAttribute != null) {
            NetworkParticipantAttribute enableLOAAuditIdAttribute = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.RequiresLOAAuditId.getDbKey())
                    .stream().findFirst().orElse(null);
            return ParticipantLOA.builderFromAttributes(enableLOAAttribute, enableLOAAuditIdAttribute).build();
        }
        return ParticipantLOA.getDefaultInstance(networkParticipantId);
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

    private ParticipantCustomFields getParticipantCustomFields(int networkParticipantId) {
        List<NetworkParticipantAttribute> customFieldsAttributeList = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey());
        return buildParticipantCustomFields(networkParticipantId, customFieldsAttributeList);
    }

    private ParticipantCustomFields buildParticipantCustomFields(int networkParticipantId, List<NetworkParticipantAttribute> networkParticipantAttributeList) {
        CustomFields customFields = CustomFields.builder().build();
        if (networkParticipantAttributeList != null && !networkParticipantAttributeList.isEmpty()) {
            customFields.setField01(buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_01, networkParticipantAttributeList));
            customFields.setField02(buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_02, networkParticipantAttributeList));
            customFields.setField03(buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_03, networkParticipantAttributeList));
            customFields.setField04(buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_04, networkParticipantAttributeList));
            customFields.setField05(buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_05, networkParticipantAttributeList));
        }
        return ParticipantCustomFields.builder()
                .networkParticipantId(networkParticipantId)
                .customFields(customFields)
                .build();
    }

    private CustomField buildCustomFieldFromParticipantAttribute(String numberedFieldPattern,  List<NetworkParticipantAttribute> participantAttributeList) {
        Optional<NetworkParticipantAttribute> numberedParticipantAttribute = Optional.empty();
        if (participantAttributeList != null && !Strings.isNullOrEmpty(numberedFieldPattern)) {
            numberedParticipantAttribute = participantAttributeList.stream()
                    .filter(pAttribute -> numberedFieldPattern.equalsIgnoreCase(getCustomFieldNumberFromParticipantAttribute(pAttribute)))
                    .findFirst();

         }
        return numberedParticipantAttribute.map(pAttribute -> {
            return CustomField.builder()
                    .displayName(getCustomFieldDisplayNameFromParticipantAttribute(pAttribute))
                    .createdDate(pAttribute.getCreatedDate())
                    .createdBy(pAttribute.getCreatedBy())
                    .lastModifiedDate(pAttribute.getLastModifiedDate())
                    .lastModifiedBy(pAttribute.getLastModifiedBy())
                    .build();
        }).orElse(null);
    }

    /**
     * While building networkparticipantAttribute value for custom field prefix value with "F0(n)"
     * where n represents field number ranging from 1 to 5
     * @param inttraPrincipal
     * @param networkParticipantId
     * @param numberedField
     * @param customField
     * @return
     */
    private NetworkParticipantAttribute buildNetworkParticipantAttributeFromCustomField(InttraPrincipal inttraPrincipal, int networkParticipantId, String numberedField, CustomField customField) {
        if(customField != null && !Strings.isNullOrEmpty(numberedField) && inttraPrincipal != null) {
            NetworkParticipantAttribute participantAttribute = NetworkParticipantAttribute.builder()
                    .networkParticipantId(networkParticipantId)
                    .active(true)
                    .name(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())
                    .value(String.format(CUSTOM_FIELD_VALUE_PATTERN, numberedField, customField.getDisplayName()))
                    .build();
            participantAttribute.addAudit(inttraPrincipal, true);
            return participantAttribute;
        }
        return null;
    }

    /**
     * NetworkAttribute value for Custom Field will be contain "F0(n)|$displayName" in DB where n represents the fieldNumber
     * n ranges from 1 to 5
     * @param networkParticipantAttribute
     * @return
     */
    private String getCustomFieldDisplayNameFromParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        if(networkParticipantAttribute != null && !Strings.isNullOrEmpty(networkParticipantAttribute.getValue())) {
            String[] tempValues = networkParticipantAttribute.getValue().split(PIPELINE_DELIMITER);
            if(tempValues != null && tempValues.length > 1 ) {
                return tempValues[1];
            }
        }
        return null;
    }


    /**
     * NetworkAttribute value for Custom Field will be contain "F0(n)|$displayName" in DB where n represents the fieldNumber
     * n ranges from 1 to 5
     * @param networkParticipantAttribute
     * @return
     */
    private String getCustomFieldNumberFromParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        if(networkParticipantAttribute != null && !Strings.isNullOrEmpty(networkParticipantAttribute.getValue())) {
            String[] tempValues = networkParticipantAttribute.getValue().split(PIPELINE_DELIMITER);
            if(tempValues != null && tempValues.length > 1 ) {
                return tempValues[0];
            }
        }
        return null;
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
        if(!networkParticipant.hasVesselOperatingCarrierRole() && !networkParticipant.hasNonVesselOperatingCarrierRole()) {
            throw new ForbiddenException("This feature is only available for Vessel Operating (VO) & Non-Vessel Operating (NVO) Carriers");
        }
        return networkParticipant;
    }

    private ParticipantExcludedCountries getParticipantExcludedCountries(int networkParticipantId) {
        List<NetworkParticipantAttribute> excludedCountryForConnRulesAttList = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey());
        return buildParticipantExcludedCountries(networkParticipantId, excludedCountryForConnRulesAttList);
    }

    private List<ConnectionRule> findConnectionRules(int networkParticipantId, String ruleName, Boolean status) {
        return connRulesDao.find(networkParticipantId, ruleName, status);
    }

    private List<ConnectionRule> findConnectionRulesByNetworkParticipantId(int networkParticipantId) {
        return connRulesDao.find(networkParticipantId, null, true);
    }

    private ConnectionRule findConnectionRuleById(String ruleId) {
        return connRulesDao.findByRuleId(ruleId).orElseThrow(() -> new NotFoundException("No connection rule was found for id: " + ruleId));
    }
}
