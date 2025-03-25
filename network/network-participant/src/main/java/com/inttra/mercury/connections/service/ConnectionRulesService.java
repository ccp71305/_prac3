package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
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
import com.inttra.mercury.validator.BeanValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.BASIC_REGEX_VALIDATION;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUser;

@Slf4j
public class ConnectionRulesService implements ConnectionRulesReadService {

    private final String CUSTOM_FIELD_VALUE_PATTERN = "%s|%s";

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

    public List<ConnectionRule> getParticipantConnectionRules(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleName, Boolean status, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        return findConnectionRules(networkParticipantId, ruleName, status);
    }

    public ConnectionRule getConnectionRuleById(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleId, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        ConnectionRule connectionRule = findConnectionRuleById(ruleId);
        if(connectionRule.getNetworkParticipantId() != networkParticipantId) {
            throw new ForbiddenException("NetworkParticipantId on rule does not match with the parameter.");
        }
        return connectionRule;
    }

    public void updateConnectionRuleStatus(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleId, boolean status, List<String> additionalAllowedRoles) {
        ConnectionRule connectionRuleFromDB = getConnectionRuleById(inttraPrincipal, networkParticipantId, ruleId, additionalAllowedRoles); // Already does the validation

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


    public ConnectionRule upsertConnectionRule(InttraPrincipal inttraPrincipal, int networkParticipantId, ConnectionRule connectionRuleToPersist, List<String> additionalAllowedRoles) {
        ConnectionRule connectionRuleFromDB = validateAndGetConnectionRule(inttraPrincipal, networkParticipantId, connectionRuleToPersist,additionalAllowedRoles);
        connectionRuleToPersist.setActive(true);
        boolean newConnectionRule = true;
        List<Field> updatedFields = new ArrayList<>();
        if(!Strings.isNullOrEmpty(connectionRuleToPersist.getRuleId())) {
            // Existing updates.
            connectionRuleToPersist.setAuditTrailId(connectionRuleFromDB.getAuditTrailId());
            updatedFields = connectionRuleFromDB.getDifference(connectionRuleToPersist);
            newConnectionRule = false;
        }
        else {
            // new creation.
            updatedFields.add(Field.builder().name("ruleName").displayName("New Rule").newValue(connectionRuleToPersist.getRuleName()).build());
        }
        return persistConnectionRule(inttraPrincipal, connectionRuleToPersist, updatedFields, newConnectionRule);
    }

    public void deleteConnectionRule(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleId, List<String> additionalAllowedRoles) {
        ConnectionRule connectionRuleFromDB = getConnectionRuleById(inttraPrincipal, networkParticipantId, ruleId, additionalAllowedRoles); // Already does the validation
        connRulesDao.deleteConnectionRule(connectionRuleFromDB.getRuleId());
    }

    @Transactional
    public void deleteConnectionRules(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> ruleIdList, List<String> additionalAllowedRoles) {
        Set<String> connectionRuleIdSet = ruleIdList != null ? ruleIdList.stream().filter(id -> !Strings.isNullOrEmpty(id)).collect(Collectors.toSet()) : Collections.emptySet();
        connectionRuleIdSet.stream().forEach(ruleId -> deleteConnectionRule(inttraPrincipal, networkParticipantId, ruleId, additionalAllowedRoles));
    }

    private ConnectionRule validateAndGetConnectionRule(InttraPrincipal inttraPrincipal, int networkParticipantId, ConnectionRule connectionRuleToPersist, List<String> additionalAllowedRoles) {
        ConnectionRule connectionRuleFromDBForUpd = null;
        List<ConnectionRule> connectionRulesForParticipant = findConnectionRulesByNetworkParticipantId(networkParticipantId);
        if(!Strings.isNullOrEmpty(connectionRuleToPersist.getRuleId())) {
            // Existing record update
            connectionRuleFromDBForUpd = getConnectionRuleById(inttraPrincipal, networkParticipantId, connectionRuleToPersist.getRuleId(), additionalAllowedRoles);
        }

        if (connectionRuleToPersist.getNetworkParticipantId() != networkParticipantId) {
            throw new IllegalArgumentException("NetworkParticipantId in request and payload does not match");
        }
        if (connectionRuleNameExists(connectionRulesForParticipant, connectionRuleFromDBForUpd, connectionRuleToPersist.getRuleName())) {
            throw new IllegalArgumentException("Same rule name found for the given participant");
        }

        // valiate datafields
        validateCustomDataFields(connectionRuleToPersist);
        validateStaticDataFields(connectionRuleToPersist);

        // valid notification
        // if notification is enabled , at least one email address should be provided.
        if (connectionRuleToPersist.isSendNotificationForNewRequests()) {
            if(Optional.ofNullable(connectionRuleToPersist.getNotificationEmailAddresses()).orElse(Collections.emptyList()).stream()
                    .filter(email -> !Strings.isNullOrEmpty(email)).count() <= 0) {
                throw new IllegalArgumentException("Notification is enabled, At least one email address must be provided.");
            }

            if(connectionRuleToPersist.getNotificationEmailAddresses() != null && !connectionRuleToPersist.getNotificationEmailAddresses().isEmpty()) {
                Set<String> invalidEmailAddresses =  connectionRuleToPersist.getNotificationEmailAddresses().stream().filter(str -> !Strings.nullToEmpty(str).matches(BASIC_REGEX_VALIDATION))
                        .collect(Collectors.toSet());
                if(!invalidEmailAddresses.isEmpty()) {
                    throw new IllegalArgumentException("Invalid Email Addresses: " + String.join(", ", invalidEmailAddresses));
                }
            }
        }




        return connectionRuleFromDBForUpd;
    }

    private void validateStaticDataFields(ConnectionRule connectionRuleToPersist) {
        List<DataField> defaultStaticDataFieldList = DataField.getDefaultDataFieldsForSelection();
        if (defaultStaticDataFieldList.size() != connectionRuleToPersist.getStaticDataFields().size()) {
            throw new IllegalArgumentException("Static Fields count does not match");
        }
        connectionRuleToPersist.getStaticDataFields().forEach(staticDataFieldFromReq -> {
           if (!defaultStaticDataFieldList.stream().anyMatch(definedDataField -> definedDataField.hasSameIdentifier(staticDataFieldFromReq))) {
               throw new IllegalArgumentException("Invalid Static field provided.");
           }
        });
    }

    private void validateCustomDataFields(ConnectionRule connectionRuleToPersist) {
        ParticipantCustomFields participantCustomFields = getParticipantCustomFields(connectionRuleToPersist.getNetworkParticipantId());
        if(participantCustomFields == null || participantCustomFields.getDefinedDataFieldList().size() != connectionRuleToPersist.getCustomDataFields().size() ) {
            throw new IllegalArgumentException("Custom Fields count does not match");
        }
        connectionRuleToPersist.getCustomDataFields().forEach(customDataFieldFromReq -> {
            if (customDataFieldFromReq.getCustomFieldId() == null || customDataFieldFromReq.getCustomFieldId() <= 0) {
                throw new IllegalArgumentException("Invalid Custom field provided. Custom FieldId has to be a positive number");
            }
            if (!participantCustomFields.getDefinedDataFieldList().stream().anyMatch(definedDataField -> definedDataField.hasSameIdentifier(customDataFieldFromReq))) {
                throw new IllegalArgumentException("Invalid Custom field provided.");
            }
        });
    }

    private boolean connectionRuleNameExists(List<ConnectionRule> participantConnectionRules, ConnectionRule connectionRuleFromDBForUpd, String newRuleName) {
        return participantConnectionRules.stream()
                .filter(connectionRule -> connectionRuleFromDBForUpd == null ? true : !connectionRule.getRuleId().equalsIgnoreCase(connectionRuleFromDBForUpd.getRuleId()))
                .anyMatch(connectionRule -> newRuleName.equalsIgnoreCase(connectionRule.getRuleName()));
    }


    /**
     * Get Participant Excluded Country list.
     *
     * @param networkParticipantId
     * @param additionalAllowedRoles
     * @return
     */
    public ParticipantExcludedCountries getParticipantExcludedCountries(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> additionalAllowedRoles)  {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        return getParticipantExcludedCountries(carrierNetworkParticipant.getId());
    }

    /**
     * Get Participant defined custom fields
     *
     * @param networkParticipantId
     * @param additionalAllowedRoles
     * @return
     */
    public ParticipantCustomFields getParticipantCustomFields(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        return getParticipantCustomFields(networkParticipantId);
    }

    /**
     * Refresh the Excluded country list for a specific Network Participant.
     *
     * @param pExcludedCountries
     * @param additionalAllowedRoles
     * @return
     */
    @Transactional
    public ParticipantExcludedCountries refreshParticipantExcludedCountries(InttraPrincipal inttraPrincipal, ParticipantExcludedCountries pExcludedCountries, List<String> additionalAllowedRoles) {
        log.info("Refresh Participant Excluded Countries: " + JsonSupport.toJson(pExcludedCountries));
        // Validations
        BeanValidator.validateAndThrow(pExcludedCountries, "Participant Excluded Countries cannot be null"); // request validation
        int networkParticipantId = pExcludedCountries.getNetworkParticipantId();
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        validateCountryIdList(pExcludedCountries.getExcludedCountries());

        List<NetworkParticipantAttribute> excludedCountryForConnRulesAttListFromDB = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey());
        log.info("Existing Attributes count (Exclude country List) : " + excludedCountryForConnRulesAttListFromDB.size());

        Set<Integer> excludedCountriesFromRequest = pExcludedCountries.getExcludedCountries() == null ? Collections.emptySet() : Sets.newHashSet(pExcludedCountries.getExcludedCountries());

        // Remove the ones not found in db
        removeParticipantExcludedCountriesIfAny(excludedCountriesFromRequest, excludedCountryForConnRulesAttListFromDB);

        // Add the ones not found in DB
        addParticipantExcludedCountriesIfAny(inttraPrincipal, networkParticipantId, excludedCountriesFromRequest, excludedCountryForConnRulesAttListFromDB);

        // refresh the connection rules.
        refreshConnectionRulesForExclusionCountryUpdate(inttraPrincipal, networkParticipantId,additionalAllowedRoles);

        return getParticipantExcludedCountries(networkParticipantId);
    }

    private void addParticipantExcludedCountriesIfAny(InttraPrincipal inttraPrincipal, int networkParticipantId,
                                                      Set<Integer> excludedCountriesFromRequest,
                                                      List<NetworkParticipantAttribute> excludedCountryForConnRulesAttListFromDB) {
        Set<Integer> countryIdListFromDB = excludedCountryForConnRulesAttListFromDB.stream()
                .filter(Objects::nonNull)
                .map(attribute -> Integer.valueOf(attribute.getValue()))
                .collect(Collectors.toSet());

        // Returns the set of items contained in request and not in DB.
        Set<Integer> countryListTobeAdded = Sets.difference(excludedCountriesFromRequest, countryIdListFromDB);


        if(countryListTobeAdded != null && !countryListTobeAdded.isEmpty()) {
            countryListTobeAdded.stream().map(countryId -> {
                NetworkParticipantAttribute attribute = NetworkParticipantAttribute.builder()
                        .networkParticipantId(networkParticipantId)
                        .name(NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey())
                        .value(countryId.toString())
                        .active(true)
                        .build();
                attribute.addAudit(inttraPrincipal, true);
                return attribute;
            }).forEach(pAttribute -> nParticipantService.addParticipantAttribute(pAttribute));
        }
    }

    private void removeParticipantExcludedCountriesIfAny(Set<Integer> excludedCountriesFromRequest, List<NetworkParticipantAttribute> excludedCountryForConnRulesAttListFromDB) {
        Set<Integer> countryIdListFromDB = excludedCountryForConnRulesAttListFromDB.stream()
                .filter(Objects::nonNull)
                .map(attribute -> Integer.valueOf(attribute.getValue()))
                .collect(Collectors.toSet());

        // Sets.difference - The returned set contains all elements that are contained by countryIdListFromDB
        // and not contained by pExcludedCountries.getExcludedCountries(). -  The removed elements
        Set<Integer> countryListTobeRemoved = Sets.difference(countryIdListFromDB, excludedCountriesFromRequest);

        if(countryListTobeRemoved != null && !countryListTobeRemoved.isEmpty()) {
            List<Integer> networkParticipantAttributeListToDelete = excludedCountryForConnRulesAttListFromDB.stream()
                    .filter(Objects::nonNull)
                    .filter(attribute -> StringUtils.isNumeric(attribute.getValue()))
                    .filter(attribute -> countryListTobeRemoved.contains(Integer.valueOf(attribute.getValue())))
                    .map(NetworkParticipantAttribute::getId)
                    .collect(Collectors.toList());

            nParticipantService.deleteParticipantAttributes(networkParticipantAttributeListToDelete);
        }
    }

    /**
     * Refresh the connection rule when exclusion country list is updated.
     * 1. Get the new Excluded Country List.
     * 2. Check the countryId for each rule. Remove countryId from the rule if it is been found in the exclusion list.
     * 3. If the rule contains no country, remove the connection rule.
     *
     * @param inttraPrincipal
     * @param networkParticipantId
     * @param additionalAllowedRoles
     */
    private void refreshConnectionRulesForExclusionCountryUpdate(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> additionalAllowedRoles) {

        List<NetworkParticipantAttribute> excludedCountryForConnRulesAttListFromDB = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey());
        Set<Integer> excludedCountryIdListFromDB = excludedCountryForConnRulesAttListFromDB.stream()
                .filter(Objects::nonNull)
                .map(attribute -> Integer.valueOf(attribute.getValue()))
                .collect(Collectors.toSet());

        List<ConnectionRule> connectionRules = connRulesDao.find(networkParticipantId);
        if(connectionRules != null && !connectionRules.isEmpty()) {
            for (ConnectionRule connectionRule : connectionRules) {
                if(connectionRule.getCountriesWhereRulesApplied().stream().anyMatch(country -> CollectionSupport.collectionHas(excludedCountryIdListFromDB, country.getId()))) {
                    // this rule has a country (excluded) that needs to be removed.

                    List<ConnectionRuleCountry> connectionRuleCountryList = new ArrayList<>(connectionRule.getCountriesWhereRulesApplied());
                    connectionRuleCountryList.removeIf(country -> CollectionSupport.collectionHas(excludedCountryIdListFromDB, country.getId()));

                    if(connectionRuleCountryList.isEmpty()) {
                        // all the countries in the rule is removed. Hence deleting the rule.
                        deleteConnectionRule(inttraPrincipal, networkParticipantId, connectionRule.getRuleId(), additionalAllowedRoles);
                    }
                    else {
                        connectionRule.setCountriesWhereRulesApplied(connectionRuleCountryList); // set the updated list
                        upsertConnectionRule(inttraPrincipal, networkParticipantId, connectionRule, additionalAllowedRoles);
                    }
                }
            }
        }
    }


        /**
         * Refresh the custom field list for specific network participant
         *
         * @param inttraPrincipal
         * @param participantCustomFields
         * @param additionalAllowedRoles
         * @return
         */
    @Transactional
    public ParticipantCustomFields refreshParticipantCustomFields(InttraPrincipal inttraPrincipal, ParticipantCustomFields participantCustomFields, List<String> additionalAllowedRoles) {
        log.info("Refresh Participant Custom fields: " + JsonSupport.toJson(participantCustomFields));

        // Validations
        BeanValidator.validateAndThrow(participantCustomFields, "Participant Custom fields cannot be null"); // request validation
        int networkParticipantId = participantCustomFields.getNetworkParticipantId();
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);

        List<NetworkParticipantAttribute> customFieldsAttributeListFromRequest = participantCustomFields.getCustomFields().getNetworkParticipantAttributeList(networkParticipantId);
        List<NetworkParticipantAttribute> customFieldsAttributeListFromDB = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey());
        log.info("Existing Attributes count (Custom Fields) : " + customFieldsAttributeListFromDB.size());

        // upsert
        for (NetworkParticipantAttribute customNetworkParticipantAttribute : customFieldsAttributeListFromRequest) {

            // New Ones
            if(customNetworkParticipantAttribute.getId() == 0) {
                customNetworkParticipantAttribute.addAudit(inttraPrincipal, true);
                nParticipantService.addParticipantAttribute(customNetworkParticipantAttribute);
            }

            // existing ones will be updated if the displayname is changed.
            Optional<NetworkParticipantAttribute> matchedAttributeFromDB = customFieldsAttributeListFromDB.stream()
                    .filter(pAttribute -> pAttribute.getId() == customNetworkParticipantAttribute.getId())
                    .findFirst();
            if(matchedAttributeFromDB.isPresent() && !matchedAttributeFromDB.get().getValue().equalsIgnoreCase(customNetworkParticipantAttribute.getValue())) {
                // found attribute By Id, but the value was different (updated) - Hence Update
                nParticipantService.updateParticipantAttribute(customNetworkParticipantAttribute);
            }
        }


        // Delete that was not present in request. // No entry of pAttributeFromDB.getId()  found in request -  Hence delete
        List<NetworkParticipantAttribute> customFieldsAttributeListForDelete = customFieldsAttributeListFromDB.stream()
                .filter(pAttributeFromDB -> !customFieldsAttributeListFromRequest.stream().anyMatch(pAttributeFromRequest -> pAttributeFromDB.getId() == pAttributeFromRequest.getId()))
                .collect(Collectors.toList());
        deleteCustomDataFields(inttraPrincipal, carrierNetworkParticipant.getId(), customFieldsAttributeListForDelete);
        return getParticipantCustomFields(networkParticipantId);
    }

    private void deleteCustomDataFields(InttraPrincipal inttraPrincipal, int carrierNetworkParticipantId, List<NetworkParticipantAttribute> customFieldsAttributeListForDelete) {
        if (!customFieldsAttributeListForDelete.isEmpty()) {
            List<ConnectionRule> connectionRuleListForCarrier = findConnectionRules(carrierNetworkParticipantId, null, true);
            customFieldsAttributeListForDelete.forEach(pAttributeToDelete -> {
                connectionRuleListForCarrier.forEach(connectionRule -> {
                    connRulesDao.deleteCustomFieldFromConnectionRule(connectionRule.getRuleId(), pAttributeToDelete.getId());
                });
                nParticipantService.deleteParticipantAttribute(inttraPrincipal, pAttributeToDelete.getId());
            });
        }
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
        return getParticipantLOA(carrierNetworkParticipant.getId());
    }

    @Transactional
    public ParticipantLOA setParticipantLOA(InttraPrincipal inttraPrincipal, ParticipantLOA participantLOA, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(participantLOA.getNetworkParticipantId());
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);

        ParticipantLOA participantLOAFromDB = getParticipantLOA(carrierNetworkParticipant.getId());
        return participantLOAFromDB.isLoaRequirementsDefined() ? updateParticipantLOA(inttraPrincipal, participantLOA, participantLOAFromDB) :
                addParticipantLOA(inttraPrincipal, participantLOA, participantLOAFromDB);
    }


    public List<CountryBasics> getCountries(InttraPrincipal inttraPrincipal, int networkParticipantId, String ruleId, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);

        List<Integer> countryIdsTobeExcluded = new ArrayList<>();

        // Get Already allocated countries to exclude
        List<ConnectionRuleCountry> countriesAlreadyUsedInOtherRulesForParticipant = connRulesDao.getConnectionRuleCountriesForParticipant(networkParticipantId);
        countryIdsTobeExcluded.addAll(countriesAlreadyUsedInOtherRulesForParticipant.stream()
                .filter(Objects::nonNull)
                .filter(connectionRuleCountry -> connectionRuleCountry.getId() > 0)
                .map(ConnectionRuleCountry::getId).collect(Collectors.toList()));


        // Get Carrier Excluded Countries
        ParticipantExcludedCountries participantExcludedCountries = getParticipantExcludedCountries(networkParticipantId);
        countryIdsTobeExcluded.addAll(Optional.ofNullable(participantExcludedCountries).map(ParticipantExcludedCountries::getExcludedCountries).orElse(Collections.emptyList()));

        List<CountryBasics> countries = geographyService.getAllCountryBasics();

        // remove 'excluded' and 'already used' countries
        countries = countries.stream().filter(Objects::nonNull)
                .filter(country -> !CollectionSupport.collectionHas(countryIdsTobeExcluded, country.getId()))
                .collect(Collectors.toList());

        // if ruleId is provided, add the countries from the ruleId with Selected - true
        if (!Strings.isNullOrEmpty(ruleId)) {
            Optional<ConnectionRule> connectionRule = connRulesDao.findByRuleId(ruleId);
            if (connectionRule.isPresent()) {
                final List<CountryBasics> selectedCountries = connectionRule.get().getCountriesWhereRulesApplied().stream()
                        .map(crCountry -> crCountry.getCountryBasics(true)).collect(Collectors.toList());
                countries.addAll(selectedCountries);
            }
        }
        return countries;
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

    @Override
    public Optional<ConnectionRule> getConnectionRuleForPartnerShip(CompanyInfo customerCompanyInfo, int carrierNetworkParticipantId) {
        ParticipantConnectionRulesStatus connectionRulesStatus = getParticipantConnectionRulesStatus(carrierNetworkParticipantId);
        if(connectionRulesStatus != null && connectionRulesStatus.isStatus()) {
            return findConnectionRules(carrierNetworkParticipantId, null, true)
                    .stream().filter(Objects::nonNull).filter(connectionRule -> connectionRule.matchesCustomerRegisteredAddress(customerCompanyInfo))
                    .findFirst();
        }
        return Optional.empty();
    }

    @Override
    public Optional<ConnectionRule> getConnectionRuleById(String connectionRuleId) {
        return connRulesDao.findByRuleId(connectionRuleId);
    }


    /**
     * Get Participant ConnectionRules Status
     * Participant ConnectionRules-Status are stored as part of Network Participant Attributes.
     * If no value is set, 'TRUE' is sent back to called.
     *
     * @param inttraPrincipal
     * @param networkParticipantId
     * @param additionalAllowedRoles
     * @return
     */
    public ParticipantConnectionRulesStatus getParticipantConnectionRulesStatus(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        return getParticipantConnectionRulesStatus(carrierNetworkParticipant.getId());
    }

    @Transactional
    public ParticipantConnectionRulesStatus setParticipantConnectionRulesStatus(InttraPrincipal inttraPrincipal, ParticipantConnectionRulesStatus participantConnectionRulesStatus, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(participantConnectionRulesStatus.getNetworkParticipantId());
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant, additionalAllowedRoles);
        ParticipantConnectionRulesStatus connectionRulesStatusFromDB = getParticipantConnectionRulesStatus(carrierNetworkParticipant.getId());
        return connectionRulesStatusFromDB.isStatusDefined() ? updateParticipantConnectionRulesStatus(inttraPrincipal, participantConnectionRulesStatus, connectionRulesStatusFromDB) :
                addParticipantConnectionRulesStatus(inttraPrincipal, participantConnectionRulesStatus, connectionRulesStatusFromDB);
    }

    public List<DataField> getParticipantMasterDataFields(InttraPrincipal inttraPrincipal, int networkParticipantId, List<String> additionalAllowedRoles) {
        NetworkParticipant carrierNetworkParticipant = validateAndGetCarrierNetworkParticipant(networkParticipantId);
        validateLoggedInUser(inttraPrincipal, carrierNetworkParticipant,additionalAllowedRoles);

        List<DataField> dataFieldList = new ArrayList<>();

        // Add static list
        dataFieldList.addAll(DataField.getDefaultDataFieldsForSelection());

        // Add custom fields list
        ParticipantCustomFields participantCustomFields = getParticipantCustomFields(networkParticipantId);
        if(participantCustomFields != null && participantCustomFields.getCustomFields() != null && participantCustomFields.getCustomFields().hasFieldsDefined()) {
            dataFieldList.addAll(participantCustomFields.getCustomFields().getCustomDataFields(dataFieldList.size()));
        }
        return dataFieldList.stream().sorted(Comparator.comparingInt(DataField::getOrder)).collect(Collectors.toList());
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

    public ParticipantConnectionRulesStatus getParticipantConnectionRulesStatus(int networkParticipantId) {
        NetworkParticipantAttribute participantConnectionRulesAtt = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.EnableConnectionRules.getDbKey())
                .stream().findFirst().orElse(null);
        if(participantConnectionRulesAtt != null) {
            NetworkParticipantAttribute participantConnectionRulesAuditIdAtt =  nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.EnableConnectionRulesAuditId.getDbKey())
                    .stream().findFirst().orElse(null);
            return ParticipantConnectionRulesStatus.builderFromAttributes(participantConnectionRulesAtt, participantConnectionRulesAuditIdAtt).build();
        }
        return ParticipantConnectionRulesStatus.getDefaultInstance(networkParticipantId);
    }

    public ParticipantLOA getParticipantLOA(int networkParticipantId) {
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
        return ParticipantCustomFields.builder()
                .networkParticipantId(networkParticipantId)
                .customFields(CustomFields.builderFromNetworkParticipantAttributes(customFieldsAttributeList).build())
                .build();
    }


    /**
     * While building networkparticipantAttribute value for custom field prefix value with "F0(n)"
     * where n represents field number ranging from 1 to 5
     * @param networkParticipantId
     * @param numberedField
     * @param customField
     * @return
     */
    private Optional<NetworkParticipantAttribute> buildNetworkParticipantAttributeFromCustomField(int networkParticipantId, String numberedField, CustomField customField) {
        if(customField != null && !Strings.isNullOrEmpty(numberedField)) {
            NetworkParticipantAttribute participantAttribute = NetworkParticipantAttribute.builder()
                    .networkParticipantId(networkParticipantId)
                    .active(true)
                    .name(NetworkParticipantAttributeType.CustomFieldForCarrierConnectionRule.getDbKey())
                    .value(String.format(CUSTOM_FIELD_VALUE_PATTERN, numberedField, customField.getDisplayName()))
                    .build();
            return Optional.ofNullable(participantAttribute);
        }
        return Optional.empty();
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
        if(!networkParticipant.hasVesselOperatingCarrierFunction() && !networkParticipant.hasNonVesselOperatingCarrierFunction()) {
            throw new ForbiddenException("This feature is only available for Vessel Operating (VO) & Non-Vessel Operating (NVO) Carriers");
        }
        return networkParticipant;
    }

    private ParticipantExcludedCountries getParticipantExcludedCountries(int networkParticipantId) {
        List<NetworkParticipantAttribute> excludedCountryForConnRulesAttList = nParticipantService.getParticipantAttributes(networkParticipantId, NetworkParticipantAttributeType.ExcludedCountryForCarrierConnectionRule.getDbKey());
        return buildParticipantExcludedCountries(networkParticipantId, excludedCountryForConnRulesAttList);
    }

    public List<ConnectionRule> findConnectionRules(int networkParticipantId, String ruleName, Boolean status) {
        return connRulesDao.find(networkParticipantId, ruleName, status);
    }

    public List<ConnectionRule> findConnectionRulesByNetworkParticipantId(int networkParticipantId) {
        return connRulesDao.find(networkParticipantId);
    }

    private ConnectionRule findConnectionRuleById(String ruleId) {
        return connRulesDao.findByRuleId(ruleId).orElseThrow(() -> new NotFoundException("No connection rule was found for id: " + ruleId));
    }
}
