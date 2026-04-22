package com.inttra.mercury.networkparticipant.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.EntityType;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.service.IntegrationProfileService;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.NetworkParticipants;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.Reward;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionIdentifierUpdate;
import com.inttra.mercury.networkparticipant.model.export.NetworkParticipantDetails;
import com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.BeanValidator;
import jakarta.ws.rs.core.StreamingOutput;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.validation.constraints.NotNull;
import org.mybatis.guice.transactional.Transactional;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;
import static java.util.Collections.emptyList;

@Slf4j
public class NetworkParticipantService {
    public static final String STATUS_ACTIVE = "Active";
    public static final String ENTITLEMENT_ALREADY_EXISTS_ERROR_MSG = "Entitlement Already Exists";
    private final NetworkParticipantDao networkParticipantDao;
    public static final String STATUS_IN_ACTIVE = "Inactive";
    public static final int MAX_ITERATIONS_FOR_EXPORTS = 40;
    public static final int BATCH_SIZE_FOR_EXPORTS = 500;
    public static final String COMPANY_EXPORT_SHEET_NAME = "Company";
    public static final String FLAG_TRUE = "true";
    public static final String FLAG_FALSE = "false";


    private final EntitlementsDao entitlementsDao;
    private final GLVParticipantDao glvParticipantDao;
    private final IntegrationProfileService integrationProfileService;
    private final AuditTrailService auditTrailService;

    @Inject
    public NetworkParticipantService(NetworkParticipantDao networkParticipantDao, EntitlementsDao entitlementsDao,
                                     GLVParticipantDao glvParticipantDao,
                                     IntegrationProfileService integrationProfileService,
                                     AuditTrailService auditTrailService) {
        this.networkParticipantDao = networkParticipantDao;
        this.entitlementsDao = entitlementsDao;
        this.glvParticipantDao = glvParticipantDao;
        this.integrationProfileService = integrationProfileService;
        this.auditTrailService = auditTrailService;
    }

    public Optional<NetworkParticipant> findNetworkParticipant(final int inttraCompanyId) {
        return Optional.ofNullable(networkParticipantDao.getNetworkParticipantByInttraCompanyId(String.valueOf(inttraCompanyId)));
    }

    public Integer getUserPreferredCompanyId(int userId) {
        return networkParticipantDao.getUserPreferredCompanyId(userId);
    }

    public Optional<NetworkParticipant> getNetworkParticipantById(Integer networkParticipantId) {
        return Optional.ofNullable(networkParticipantDao.getNetworkParticipantById(networkParticipantId));
    }

    public List<NetworkParticipant> getNetworkParticipants(List<Integer> networkParticipantIds) {
        if (networkParticipantIds.isEmpty()) {
            return emptyList();
        }
        return networkParticipantDao.getNetworkParticipants(networkParticipantIds);
    }

    public Optional<NetworkParticipant> getNetworkParticipant(ParticipantIdentifier identifier) {
        if(identifier != null) {
            identifier.validate();
            switch (identifier.getType()) {
                case NetworkParticipantId:
                    return Optional.ofNullable(networkParticipantDao.getNetworkParticipantById(identifier.getNetworkParticipantId()));

                case INTTRACompanyId:
                    return Optional.ofNullable(networkParticipantDao.getNetworkParticipantByInttraCompanyId(identifier.getInttraCompanyId()));

                default:
                    break;
            }
        }
        return Optional.empty();
    }

    public NetworkParticipant getNetworkParticipant(String inttraCompanyId) {
        return networkParticipantDao.getNetworkParticipantByInttraCompanyId(inttraCompanyId);
    }

    public NetworkParticipant addNetworkParticipant(NetworkParticipant participant) {
        if (Strings.isNullOrEmpty(participant.getStatus())) {
            participant.setStatus(STATUS_ACTIVE);
        }

        Optional<Identifier<NetworkParticipantIdentifierType>> companyIdentifier =
                participant.getIdentifier().stream().filter(identifier -> "inttraCompanyId".equals(identifier.getType().name())).findFirst();

        if (companyIdentifier.isPresent()) {
            if(participant.getInttraCompanyId() == null || participant.getInttraCompanyId().equals(0)) {
                participant.setInttraCompanyId(Integer.parseInt(companyIdentifier.get().getValue()));
            } else {
                if (!participant.getInttraCompanyId().equals(Integer.parseInt(companyIdentifier.get().getValue()))) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
            }
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        return networkParticipantDao.addNetworkParticipant(participant);
    }

    public List<NetworkParticipant> searchNetworkParticipant(NetworkParticipantSearchAttributes npSearchAttributes) {
        return networkParticipantDao.getNetworkParticipant(npSearchAttributes);
    }

    public List<NetworkParticipant> searchNetworkParticipantForUMS(NetworkParticipantSearchAttributes npSearchAttributes) {
        return networkParticipantDao.getNetworkParticipantUMS(npSearchAttributes);
    }

    public NetworkParticipants searchNetworkParticipants(@NotNull InttraPrincipal loggedInUser, NetworkParticipantSearchAttributes npSearchAttributes) {
        if(loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID_INTEGER)) {
            npSearchAttributes.setInttraLogin(true);
        }
        else {
            npSearchAttributes.setNetworkParticipantIdsWithAccess(getNetworkParticipantIdsWithAccess(loggedInUser));
        }

        int totalCount = networkParticipantDao.searchNetworkParticipantTotalCount(npSearchAttributes);
        if(totalCount > 0 ) {
            List<NetworkParticipant> results = networkParticipantDao.getNetworkParticipant(npSearchAttributes);
            return NetworkParticipants.builder()
                    .totalRecords(totalCount)
                    .batchSize(results.size())
                    .results(results)
                    .build();
        }
        else {
            return NetworkParticipants.builder()
                    .totalRecords(totalCount)
                    .batchSize(0)
                    .build();
        }
    }

    private List<Integer> getNetworkParticipantIdsWithAccess(@NotNull InttraPrincipal loggedInUser) {
        List<Integer> networkParticipantIdWithAccess = new ArrayList<>();
        NetworkParticipant loggedInUserNp = getNetworkParticipant(loggedInUser.getCompanyId().toString());
        if(loggedInUserNp == null) {
            throw new NotFoundException("NetworkParticipant not found for company: " + String.valueOf(loggedInUser.getCompanyId()));
        }
        if(CollectionSupport.collectionHas(loggedInUser.getAllRoles(), COMPANY_USER_ADMIN_ROLE)) {
            /**
             * Company Admin User
             * Fetch all the child networkParticipants that can accessed by this loggedIn user.
             */

            networkParticipantIdWithAccess.addAll(getChildrenNetworkParticipantIds(loggedInUserNp.getId()));
            networkParticipantIdWithAccess.add(loggedInUserNp.getId());
        }
        else {
            /**
             * regular non-admin & non-inttra user.
             * Can only access current networkParticipant
             */
            networkParticipantIdWithAccess.add(loggedInUserNp.getId());
        }

        return networkParticipantIdWithAccess;
    }

    public NetworkParticipant upsertNetworkParticipant(NetworkParticipant participant) {
        if (participant.getIdentifier() != null) {
            for (Identifier<NetworkParticipantIdentifierType> identifier : participant.getIdentifier()) {
                if (NetworkParticipantIdentifierType.scacCode.equals(identifier.getType())) {
                    validateAndNormalizeScacCode(identifier, participant);
                }
            }
        }
        return networkParticipantDao.upsertNetworkParticipant(participant);
    }

    /**
     * Validates and normalizes the SCAC code identifier for a participant.
     * - Ensures only carrier roles can have SCAC codes.
     * - Trims and uppercases the value.
     * - Checks for spaces and length constraints.
     * Throws IllegalArgumentException if validation fails.
     */
    private void validateAndNormalizeScacCode(Identifier<NetworkParticipantIdentifierType> identifier, NetworkParticipant participant) {
        // Validate carrier functions
        if (!(participant.hasCarrierFunctions())) {
            log.error("Attempted to add SCAC code '{}' for non-carrier companyId '{}'",
                    identifier.getValue(), participant.getInttraCompanyId());
            throw new IllegalArgumentException("SCAC code is not allowed for non-carrier roles.");
        }
        // Trim leading/trailing spaces before validation
        String trimmedValue = identifier.getValue() != null ? identifier.getValue().trim() : null;
        if (trimmedValue != null && trimmedValue.contains(" ")) {
            log.error("SCAC code '{}' contains spaces for companyId '{}'",
                    trimmedValue, participant.getInttraCompanyId());
            throw new IllegalArgumentException("SCAC Code must not contain spaces.");
        }
        // Validate SCAC code length
        if (trimmedValue != null && trimmedValue.length() > 35) {
            log.error("SCAC code '{}' exceeds max length 35 for companyId '{}'",
                    trimmedValue, participant.getInttraCompanyId());
            throw new IllegalArgumentException("SCAC Code cannot exceed 35 characters.");
        }
        // Convert to uppercase
        if (trimmedValue != null) {
            String upperCaseValue = trimmedValue.toUpperCase();
            identifier.setValue(upperCaseValue);
        }
    }

    public static int getGlobalParentId(NetworkParticipant participant) {
        return participant.getGlobalParentId() == null ? participant.getId() : participant.getGlobalParentId();
    }

    public void deleteNetworkParticipant(int id) {
        networkParticipantDao.deleteNetworkParticipant(id);
    }

    public List<Entitlement> getEntitlements(String inttraCompanyId) {
        NetworkParticipant nParticipant = Optional.ofNullable(getNetworkParticipant(inttraCompanyId)).orElseThrow(() -> new NotFoundException("No NetworkParticipant found with the given inttraCompanyId: " + inttraCompanyId));
        return getEntitlements(nParticipant.getId());
    }

    public List<Entitlement> getEntitlementsByGlobalId(Integer globalId) {
        return entitlementsDao.getAllEntitlements();
    }

    public List<Entitlement> getEntitlementsByNetworkParticipantId(int networkParticipantId) {
        // validate if the NetworkParticipantId is valid.
        getNetworkParticipantById(networkParticipantId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Network Participant Identifier"));

        return entitlementsDao.getAllEntitlements();
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {

        // validate if the NetworkParticipantId is valid.
        getNetworkParticipantById(networkParticipantId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Network Participant Identifier"));

        List<Entitlement> entitlements = new ArrayList<>();
        entitlements.addAll(entitlementsDao.getEntitlements(networkParticipantId)); // Entitlements from DB

        //Add default Entitlement
        Entitlement.getDefaultEntitlements().forEach(defaultEntitlement -> {
            if(!entitlements.stream().anyMatch(entitlement -> defaultEntitlement.getModule().equals(entitlement.getModule()))) {
                entitlements.add(defaultEntitlement);
            }
        });

        //Add SubEntitlements
        entitlements.forEach(entitlement -> {
            entitlement.setSubModules(getSubModuleEntitlements(networkParticipantId, entitlement.getModule(), false));
        });

        return entitlements.stream().distinct().collect(Collectors.toList());
    }

    public void addEntitlement(Entitlement entitlement) {
        List<Entitlement> entitlements = entitlementsDao.getEntitlements(entitlement.getNetworkParticipantId());

        for (Entitlement existingEntitlement : entitlements) {
            if (existingEntitlement.getModule().equals(entitlement.getModule())) {
                throw new WebApplicationException(ENTITLEMENT_ALREADY_EXISTS_ERROR_MSG, Response.Status.BAD_REQUEST);
            }
        }

        entitlementsDao.addEntitlement(entitlement);

        if(entitlement.getSubModules() != null && !entitlement.getSubModules().isEmpty()) {
            entitlement.getSubModules().forEach(sme -> addSubModuleEntitlement(entitlement.getModule(), sme, true));
        }
    }

    @Transactional
    public SubModuleEntitlement addSubModuleEntitlement(InttraPrincipal loggedInUser, ModuleType moduleType, SubModuleEntitlement subModuleEntitlement) {
        subModuleEntitlement.setLastModifiedDate(new Date());
        subModuleEntitlement.setLastModifiedBy(loggedInUser.getId());
        SubModuleEntitlement persistedSubModuleEntitlement = addSubModuleEntitlement(moduleType, subModuleEntitlement, false);
        auditTrailService.addAuditTrail(buildSubModuleEntitlementAuditTrail(loggedInUser, moduleType,
                null, persistedSubModuleEntitlement));
        return persistedSubModuleEntitlement;
    }

    private SubModuleEntitlement addSubModuleEntitlement(ModuleType moduleType, SubModuleEntitlement subModuleEntitlement, boolean ignoreIfFound) {
        validateAndPrepSubModuleEntitlement(moduleType, subModuleEntitlement);
        Entitlement moduleSpecificEntitlement = getEntitlements(subModuleEntitlement.getNetworkParticipantId())
                .stream().filter(entitlement ->  moduleType.equals(entitlement.getModule()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Entitlement must be first added."));

       Optional<SubModuleEntitlement> subModuleEntitlementFromDB = Optional.ofNullable(moduleSpecificEntitlement)
               .map(Entitlement::getSubModules).stream().flatMap(List::stream)
               .filter(sme -> sme.getSubModule().equalsIgnoreCase(subModuleEntitlement.getSubModule()))
               .findFirst();
       if(subModuleEntitlementFromDB.isEmpty()) {
           entitlementsDao.insertSubModuleEntitlement(subModuleEntitlement);
       }
       else if(!ignoreIfFound) {
           throw new IllegalArgumentException("SubModule Entitlement is already present.");
       }
       return entitlementsDao.getSubModuleEntitlementById(subModuleEntitlement.getId());
    }

    public List<SubModuleEntitlement> getSubModuleEntitlements(ModuleType moduleType, ParticipantIdentifier participantIdentifier, boolean fromParent) {
        NetworkParticipant nParticipant = getNetworkParticipant(participantIdentifier)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Network Participant Identifier"));
        return getSubModuleEntitlements(nParticipant.getId(), moduleType, fromParent);
    }

    private List<SubModuleEntitlement> getSubModuleEntitlements(int networkParticipantId, ModuleType moduleType, boolean fromParent) {
        List<SubModuleEntitlement> entitlements = entitlementsDao.getSubModuleEntitlements(networkParticipantId, moduleType, fromParent);
        
        // Deduplicate by submoduleId, prioritizing entries where globalParent=true
        if (fromParent && entitlements != null && !entitlements.isEmpty()) {
            Map<Integer, SubModuleEntitlement> dedupMap = new HashMap<>();
            for (SubModuleEntitlement entitlement : entitlements) {
                Integer submoduleId = entitlement.getSubmoduleId();
                SubModuleEntitlement existing = dedupMap.get(submoduleId);
                
                // Keep this entitlement if: no existing entry OR this one is from globalParent
                if (existing == null || (entitlement.isGlobalParent() && !existing.isGlobalParent())) {
                    dedupMap.put(submoduleId, entitlement);
                }
            }
            return new ArrayList<>(dedupMap.values());
        }
        
        return entitlements;
    }

    private List<SubModuleEntitlement> getSubModuleEntitlementsForGlobalId(int globalId, ModuleType moduleType) {
        return entitlementsDao.getSubModuleEntitlementsForGlobalId(globalId, moduleType);
    }

    @Transactional
    public void deleteSubModuleEntitlement(InttraPrincipal loggedInUser, ModuleType moduleType, int subModuleEntitlementId) {
        SubModuleEntitlement subModuleEntitlement = getSubModuleEntitlementById(subModuleEntitlementId)
                .orElseThrow(() -> new NotFoundException("No SubModuleEntitlement was found"));
        auditTrailService.addAuditTrail(buildSubModuleEntitlementAuditTrail(loggedInUser, moduleType, subModuleEntitlement, null));
        entitlementsDao.deleteSubModuleEntitlement(subModuleEntitlementId);
    }

    public Optional<SubModuleEntitlement> getSubModuleEntitlementById(int subModuleEntitlementId) {
        return Optional.ofNullable(entitlementsDao.getSubModuleEntitlementById(subModuleEntitlementId));
    }

    private AuditTrail buildSubModuleEntitlementAuditTrail(InttraPrincipal loggedInUser, ModuleType moduleType,
                                                           SubModuleEntitlement before, SubModuleEntitlement after) {
        SubModuleEntitlement entitlementForAudit = after != null ? after : before;
        NetworkParticipant previousEntity = NetworkParticipant.builder()
            .id(entitlementForAudit.getNetworkParticipantId())
            .build();
        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put("action", after == null ? "DELETE" : "ADD");
        additionalInfo.put("moduleType", moduleType.name());
        additionalInfo.put("submoduleId", entitlementForAudit.getSubmoduleId());
        additionalInfo.put("subModule", entitlementForAudit.getSubModule());
        additionalInfo.put("globalParent", entitlementForAudit.isGlobalParent());

        return AuditTrail.builder()
                .type(NetworkParticipant.class)
                .displayName(EntityType.NetworkParticipant.getTypeCode())
                .entityId(String.valueOf(entitlementForAudit.getNetworkParticipantId()))
                .attributeName(moduleType.name() + " Submodule Entitlement")
                .previousValue(after == null ? entitlementForAudit.getSubModule() + " [" + entitlementForAudit.getSubmoduleId() + "]" : "")
                .newValue(after == null ? "" : entitlementForAudit.getSubModule() + " [" + entitlementForAudit.getSubmoduleId() + "]")
                .createdById(loggedInUser.getId())
                .createdByName(loggedInUser.getName())
                .previousEntity(previousEntity)
                .additionalInfo(additionalInfo)
                .build();
    }

    private void validateAndPrepSubModuleEntitlement(ModuleType moduleType, SubModuleEntitlement subModuleEntitlement) {
        Optional.ofNullable(networkParticipantDao.getNetworkParticipantById(subModuleEntitlement.getNetworkParticipantId()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid NetworkParticipant Id"));
        SubModule filteredSubModule = entitlementsDao.getAllSubmodules().stream()
                .filter(sm -> moduleType.equals(sm.getModule()))
                .filter(Objects::nonNull)
                .filter(subModule -> subModule.getSubModule().equalsIgnoreCase(subModuleEntitlement.getSubModule()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Give Submodule does not match with the system configuration"));
        subModuleEntitlement.setSubmoduleId(filteredSubModule.getId());
    }

    public void migrateModule(ParticipantModule participantModule) {
        networkParticipantDao.migrateModule(participantModule);
    }

    public void unmigrateModule(int id, String module) {
        networkParticipantDao.unmigrateModule(id, module);
    }

    // GLV entitlement methods --Start

    /**
     * get all active GLV enabled inttracompanyid.
     * @return List of inttraCompanyIds (String)
     */
    public List<GLVParticipantModule> getAllActiveGLVParticipants() {
        return glvParticipantDao.getAllActiveGLVParticipants();
    }

    /**
     * Add new InttraCompanyId as GLVParticipant
     * @param inttraCompanyId InttraCompanyid as String
     * @param lastModifiedBy LastModified Id as String
     */
    public void addToGlvParticipant(String inttraCompanyId, String lastModifiedBy) {
        try{
            Integer inttraCompanyIdInt = Integer.parseInt(inttraCompanyId);
            Optional<NetworkParticipant> networkParticipant = findNetworkParticipant(inttraCompanyIdInt);
            if(!networkParticipant.isPresent()) {
                throw new RuntimeException("InttraCompanyId does not exists: " + inttraCompanyId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Invalid inttraCompanyId " + inttraCompanyId, e);
        }

        if (glvParticipantDao.getGLVParticipant(inttraCompanyId).isPresent()) {
           throw new RuntimeException("GLVParticipant in already present.");
        }

        glvParticipantDao.addGLVParticipant(GLVParticipantModule.builder()
                .inttraCompanyId(inttraCompanyId)
                .active(true)
                .lastModifiedDate(new Date())
                .lastModifiedBy(lastModifiedBy).build());
    }

    /**
     * Update active flag on GLVParticipant
     * @param inttraCompanyId InttraCompanyId as String
     * @param active Boolean flag
     * @param lastModifiedBy LastModified Id as String
     */
    public void updateGLVStatus(String inttraCompanyId, boolean active, String lastModifiedBy) {
        Optional<GLVParticipantModule> glvParticipantModule = glvParticipantDao.getGLVParticipant(inttraCompanyId);
        if(!glvParticipantModule.isPresent()) {
            throw new RuntimeException("GLVParticipant not found: "+ inttraCompanyId);
        }
        GLVParticipantModule glvModule = glvParticipantModule.get();
        glvModule.setActive(active);
        glvModule.setLastModifiedDate(new Date());
        glvModule.setLastModifiedBy(lastModifiedBy);
        glvParticipantDao.updateGLVParticipant(glvModule);
    }

    /**
     * Delete GLV participant.
     * @param inttraCompanyId InttraCompanyId as String
     */
    public void deleteGLVParticipant(String inttraCompanyId) {
        Optional<GLVParticipantModule> glvParticipantModule =  glvParticipantDao.getGLVParticipant(inttraCompanyId);
        if (!glvParticipantModule.isPresent()) {
            throw new WebApplicationException(String.format("Error while deleting GLVParticipant for company %s, Error: GLVParticipant not found.", inttraCompanyId),
                    Response.Status.BAD_REQUEST);
        }
        glvParticipantDao.deleteGLVParticipants(inttraCompanyId);
    }

    // GLV entitlement methods --End

    public boolean isValidGLVInttraCompanyId(String inttraCompanyId) {
        Optional<GLVParticipantModule> result =  glvParticipantDao.getGLVParticipant(inttraCompanyId);
        return result.isPresent() ? result.get().isActive() : false;
    }

    public List<ParticipantHierarchy> getAllChildren(Integer inttraCompanyId){
        return networkParticipantDao.getAllChildren(inttraCompanyId);
    }

    public String getLanguageName(String languageCode) {
        return networkParticipantDao.getLanguageName(languageCode);
    }

    public void mapInttraGlobalCompany(String inttraCompanyId) {
        Optional<GLVParticipantModule> glvParticipantModule =  glvParticipantDao.getGLVParticipant(inttraCompanyId);
        if (!glvParticipantModule.isPresent()) {
            throw new WebApplicationException(String.format("Error while deleting GLVParticipant for company %s, Error: GLVParticipant not found.", inttraCompanyId),
                    Response.Status.BAD_REQUEST);
        }
        glvParticipantDao.deleteGLVParticipants(inttraCompanyId);
    }

    public Reward getReward(String inttraCompanyId) {
        return networkParticipantDao.getReward(inttraCompanyId);
    }

    public List<Entitlement> getAllAvailableEntitlements() {
        List<Entitlement> entitlements = Optional.ofNullable(entitlementsDao.getAllEntitlements())
                .orElse(Collections.emptyList())
                .stream()
            .filter(e -> NetworkParticipantConstants.DEFAULT_VISIBLE_ENTITLEMENTS.contains(e.getModule()))
                .collect(Collectors.toList());
        entitlements.forEach(entitlement -> entitlement.setSubModules(getAvailableSubModuleEntitlements(entitlement.getModule())));
        return entitlements;
    }

    public List<Entitlement> getAllEntitlements() {
        return entitlementsDao.getAllEntitlements();
    }

    private List<SubModuleEntitlement> getAvailableSubModuleEntitlements(ModuleType moduleType) {
        return Optional.ofNullable(entitlementsDao.getSubmodules(moduleType))
            .orElse(Collections.emptyList())
            .stream()
                .filter(Objects::nonNull)
                .filter(SubModule::isActive)
                .map(subModule -> SubModuleEntitlement.builder()
                        .submoduleId(subModule.getId())
                        .subModule(subModule.getSubModule())
                        .lastModifiedDate(subModule.getLastModifiedDate())
                        .lastModifiedBy(subModule.getLastModifiedBy())
                        .build())
                .collect(Collectors.toList());
    }

    public List<Entitlement> getEntitlementsByEdiId(String ediId) {
        validateByIntegrationProfileAttribute("ediId", ediId);
        return entitlementsDao.getAllEntitlements();
    }

    public List<Entitlement> getEntitlementsByFtpId(String mftId) {
        validateByIntegrationProfileAttribute("mftId", mftId);
        return entitlementsDao.getFtpEntitlements();
    }

    private void validateByIntegrationProfileAttribute(@NotEmpty String attributeCode, String attributeValue) {
        if(Strings.isNullOrEmpty(attributeValue)){
            throw new IllegalArgumentException(String.format("%s should not be empty", attributeCode));
        }
        List<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(IntegrationProfile.buildWithAttribute(attributeCode, attributeValue).build());
        if(result == null || result.isEmpty()){
            throw new IllegalArgumentException(String.format("Invalid %s", attributeCode));
        }
    }


    public NetworkParticipantAttribute addParticipantAttribute(InttraPrincipal inttraPrincipal, NetworkParticipantAttribute networkParticipantAttribute) {
        NetworkParticipantAttribute copyObj = JsonSupport.deepCopy(networkParticipantAttribute);
        copyObj.addAudit(inttraPrincipal, true);
        BeanValidator.validateAndThrow(networkParticipantAttribute);
        return networkParticipantDao.addParticipantAttribute(copyObj);
    }

    public NetworkParticipantAttribute addParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        BeanValidator.validateAndThrow(networkParticipantAttribute);
        return networkParticipantDao.addParticipantAttribute(networkParticipantAttribute);
    }

    public NetworkParticipantAttribute updateParticipantAttribute(InttraPrincipal inttraPrincipal, NetworkParticipantAttribute networkParticipantAttribute) {
        NetworkParticipantAttribute copyObj = JsonSupport.deepCopy(networkParticipantAttribute);
        BeanValidator.validateAndThrow(copyObj);
        copyObj.addAudit(inttraPrincipal, false);
        return updateParticipantAttribute(copyObj);
    }

    public NetworkParticipantAttribute updateParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        BeanValidator.validateAndThrow(networkParticipantAttribute);
        if(networkParticipantDao.getParticipantAttributeById(networkParticipantAttribute.getId()) == null) {
            throw new NotFoundException("No Participant Attribute found of Id " + networkParticipantAttribute.getId());
        }
        return networkParticipantDao.updateParticipantAttribute(networkParticipantAttribute);
    }

    public void deleteParticipantAttribute(InttraPrincipal inttraPrincipal, int participantAttributeId) {
        if(networkParticipantDao.getParticipantAttributeById(participantAttributeId) == null) {
            throw new NotFoundException("No Participant Attribute found of Id " + participantAttributeId);
        }
        networkParticipantDao.deleteParticipantAttribute(participantAttributeId);
        log.info(String.format("Delete participant attribute invoked : Id - %s by : %s ", participantAttributeId, inttraPrincipal.calcFullName()));
    }

    public void deleteParticipantAttributes(List<Integer> participantAttributeIdList) {
        networkParticipantDao.deleteParticipantAttributes(participantAttributeIdList);
    }

    public List<NetworkParticipantAttribute> getParticipantAttributesByNetworkParticipantId(int networkParticipantId) {
        List<NetworkParticipantAttribute> results = networkParticipantDao.getParticipantAttributesByNetworkParticipantId(networkParticipantId);
        return results != null ? results : Collections.emptyList();
    }

    public List<NetworkParticipantAttribute> getParticipantAttributes(int networkParticipantId, String attributeName) {
        List<NetworkParticipantAttribute> results = networkParticipantDao.getParticipantAttributes(networkParticipantId, attributeName);
        return results != null ? results : Collections.emptyList();
    }

    public NetworkParticipantAttribute getNetworkParticipantAttributeById(int participantAttributeId) {
        return networkParticipantDao.getParticipantAttributeById(participantAttributeId);
    }

    public boolean doesNetworkParticipantExists(int networkParticipantId) {
        return networkParticipantDao.doesNetworkParticipantExist(networkParticipantId);
    }

    public boolean doesNetworkParticipantExists(String inttraCompanyId) {
        return networkParticipantDao.doesNetworkParticipantExist(inttraCompanyId);
    }

    public List<Entitlement> getFtpEntitlements() {
        return entitlementsDao.getFtpEntitlements();
    }

    public List<NetworkParticipant> getNetworkParticipantChildren(int parentNetworkParticipantId) {
        return networkParticipantDao.getNetworkParticipantChildren(parentNetworkParticipantId);
    }
    public List<NetworkParticipant> getActiveNetworkParticipantChildren(int parentNetworkParticipantId) {
        List<NetworkParticipant> activeChildrenNetworkParticipant = networkParticipantDao.getActiveNetworkParticipantChildren(parentNetworkParticipantId);
        return activeChildrenNetworkParticipant;
    }

    public List<Integer> getChildrenNetworkParticipantIds(int parentNetworkParticipantId) {
        return networkParticipantDao.getChildrenNetworkParticipantIds(parentNetworkParticipantId);
    }

    public Map<String, String> getSubmoduleEntitlements(ModuleType moduleType, int networkParticipantId) {
        List<SubModule> subModules = entitlementsDao.getSubmodules(moduleType);
        List<SubModuleEntitlement> subModuleEntitlementList = entitlementsDao.getSubModuleEntitlements(networkParticipantId, moduleType, true, false);
        Map<String, String> subModuleEntitlments = new HashMap<>();
        subModules.stream()
                .filter(Objects::nonNull)
                .filter(SubModule::isActive)
                .forEach(subModule -> {
                    subModuleEntitlments.put(subModule.getSubModule(), String.valueOf(subModuleEntitlementList.stream().anyMatch(sme -> subModule.getSubModule().equalsIgnoreCase(sme.getSubModule()))));
                });
        return subModuleEntitlments;
    }

    public SubscriptionIPF getSubscriptionIPF(String ipfId) {
        return networkParticipantDao.getSubscriptionIPF(ipfId);
    }

    public StreamingOutput exportFile(@NotNull InttraPrincipal loggedInUser, NetworkParticipantSearchAttributes searchAttribute) {
        /*
         * 1. create excel writer
         * 2. writing data in worksheet in chunks.
         * 3. if search result is empty, braking while loop - no more data to write in sheet.
         * 4. if search result is not empty, creating result sheet and writing using excel writer.
         * 5. assign next offset = current offset + result size.
         * 6. call excelWriter.getWorkBookAsStreaming() to write workbook as streaming.
         * */

        if(loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID_INTEGER)) {
            searchAttribute.setInttraLogin(true);
        }
        else {
            searchAttribute.setNetworkParticipantIdsWithAccess(getNetworkParticipantIdsWithAccess(loggedInUser));
        }

        ExcelWriter excelWriter = new ExcelWriter();

        // we are writing subscription data in worksheet in chunks
        int counter = 0;        //counter for not iterate more than limit and avoid infinite iteration
        searchAttribute.setOffSet(0);
        searchAttribute.setBatchSize(BATCH_SIZE_FOR_EXPORTS);

        while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
            counter++;
            List<NetworkParticipantDetails> npList = networkParticipantDao.getNetworkParticipantDetails(searchAttribute);

            if (npList.isEmpty() && counter == 1) {
                throw new WebApplicationException("No records found to export.", Response.Status.BAD_REQUEST);
            } else if (npList.isEmpty())  {
                break;
            }

            ResultSheet resultSheet = ResultSheet.builder()
                    .name(COMPANY_EXPORT_SHEET_NAME)
                    .rowsOffSet(searchAttribute.getOffSet() + 1)  // Row offset set is DB offset + 1 // due to we are entering header in sheet
                    .results(Collections.unmodifiableList(npList))
                    .headerClass(NetworkParticipantDetails.class)
                    .addHeaders((searchAttribute.getOffSet() == 0))
                    .build();
            excelWriter.writeToSheet(resultSheet);
            searchAttribute.setOffSet(searchAttribute.getOffSet() + npList.size());

        }

        return excelWriter.getWorkBookAsStreaming();
    }

    public void insertNetworkFunction(int networkParticipantId, InttraPrincipal loggedInUser, NetworkFunctionIdentifierUpdate networkFunction) {
        // Validate the function code using the enum helper method
        if (!NetworkFunctionCodeType.isValidFunctionCode(String.valueOf(networkFunction.getFunctionCode()))) {
            throw new WebApplicationException(String.format("Provided FunctionCode: %s is not Valid", networkFunction.getFunctionCode()), Response.Status.BAD_REQUEST);
        }
        // Get NetworkParticipant by id
        NetworkParticipant networkParticipantFromDb =networkParticipantDao.selectById(networkParticipantId);

        // Fixed null check - check the object itself first, then its properties
        if (networkParticipantFromDb == null) {
            throw new NotFoundException("No NetworkParticipant found with the given NetworkParticipantId: " + networkParticipantId);
        }

        // Get all NetworkFunctions for the participant from DB
        List<NetworkFunctionIdentifierUpdate> allNetworkFunctionsFromDB = networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId);

        // Check if the function code already exists for the participant
        for (NetworkFunctionIdentifierUpdate nfFromDB : allNetworkFunctionsFromDB) {
            if(nfFromDB.getFunctionCode().equals(networkFunction.getFunctionCode())) {
                throw new WebApplicationException(String.format("NetworkFunction with functionCode: %s already exists for networkParticipantId: %s",
                    networkFunction.getFunctionCode(), networkParticipantFromDb.getId()), Response.Status.BAD_REQUEST);
            }
        }

        // Set audit fields for the new network function
        networkFunction.setActive(true); // Always set active flag to true, ignoring payload value
        networkFunction.setLastModifiedBy(loggedInUser.getId());
        networkFunction.setLastModifiedDateUtc(new Date());
        networkFunction.setNetworkParticipantId(networkParticipantFromDb.getId());

        log.info("Inserting Network Function for networkParticipantId: {}, functionCode: {}",
            networkFunction.getNetworkParticipantId(), networkFunction.getFunctionCode());

        // Use the new insert method from the mapper
        networkParticipantDao.insertNetworkFunction(networkFunction);

        log.info("Successfully inserted NetworkFunction for networkParticipantId: {}, functionCode: {}",
            networkFunction.getNetworkParticipantId(), networkFunction.getFunctionCode());
    }


    public List<NetworkFunctionIdentifierUpdate> updateNetworkFunction(int networkParticipantId, InttraPrincipal loggedInUser, List<NetworkFunctionIdentifierUpdate> newFunctions) {
        if(newFunctions ==null || newFunctions.isEmpty()){
            throw new WebApplicationException("No NetworkFunctions provided in the payload for update", Response.Status.BAD_REQUEST);
        }
        // Get NetworkParticipant by id
        NetworkParticipant networkParticipantFromDb = networkParticipantDao.selectById(networkParticipantId);

        if (networkParticipantFromDb == null) {
            throw new NotFoundException("No NetworkParticipant found with the given NetworkParticipantId: " + networkParticipantId);
        }

        // Validate all function codes in the payload
        for (NetworkFunctionIdentifierUpdate nf : newFunctions) {
            if (!NetworkFunctionCodeType.isValidFunctionCode(String.valueOf(nf.getFunctionCode()))) {
                throw new WebApplicationException(String.format("Provided FunctionCode: %s is not Valid", nf.getFunctionCode()), Response.Status.BAD_REQUEST);
            }
        }

        // Check for duplicate function codes in payload
        long distinctCount = newFunctions.stream()
            .map(nf -> nf.getFunctionCode())
            .distinct()
            .count();
        if (distinctCount < newFunctions.size()) {
            throw new WebApplicationException("Duplicate function codes found in payload", Response.Status.BAD_REQUEST);
        }

        // Get all existing NetworkFunctions for the participant from DB
        List<NetworkFunctionIdentifierUpdate> allNetworkFunctionsFromDB = networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId);

        log.info("Updating Network Functions for networkParticipantId: {} - Deleting {} existing functions, Inserting {} new functions",
            networkParticipantId, allNetworkFunctionsFromDB.size(), newFunctions.size());

        // Delete all existing network functions
        for (NetworkFunctionIdentifierUpdate existingNf : allNetworkFunctionsFromDB) {
            networkParticipantDao.deleteNetworkFunction(networkParticipantId, String.valueOf(existingNf.getFunctionCode()));
        }

        // Insert all new network functions from payload
        for (NetworkFunctionIdentifierUpdate newNf : newFunctions) {
            // Set audit fields and active flag for each new network function
            newNf.setActive(true); // Always set active flag to true
            newNf.setLastModifiedBy(loggedInUser.getId());
            newNf.setLastModifiedDateUtc(new Date());
            newNf.setNetworkParticipantId(networkParticipantFromDb.getId());
            
            networkParticipantDao.insertNetworkFunction(newNf);
            log.info("Inserted NetworkFunction: {} for networkParticipantId: {}", newNf.getFunctionCode(), networkParticipantId);
        }

        log.info("Successfully updated NetworkFunctions for networkParticipantId: {}", networkParticipantId);
        
        // Get all inserted network functions from DB and return
        return networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId);
    }

    public void deleteNetworkFunction(Integer networkParticipantId, String functionCode) {
        // Check for NP present for given inttraCompanyId
        if(networkParticipantId == null){
            throw new NotFoundException("InttraCompanyId Cannot Be Empty");
        }

        // Trim leading and trailing spaces from function code
        String trimmedFunctionCode = functionCode != null ? functionCode.trim() : null;

        //Check provided function code is valid (case-insensitive)
        if (!NetworkFunctionCodeType.isValidFunctionCode(trimmedFunctionCode)) {
            throw new WebApplicationException(String.format("Provided FunctionCode: %s is not Valid", functionCode), Response.Status.BAD_REQUEST);
        }

        // Get the properly cased function code for DAO operations
        String properCasedFunctionCode = NetworkFunctionCodeType.getFunctionCodeCaseInsensitive(trimmedFunctionCode);

        // Get NetworkParticipant by id
        NetworkParticipant networkParticipant =networkParticipantDao.selectById(networkParticipantId);


        if (networkParticipant == null || Strings.isNullOrEmpty(String.valueOf(networkParticipantId))) {
            throw new NotFoundException("No NetworkParticipant found with the given networkParticipantId: " + networkParticipantId);
        }

        // Get all NetworkFunctions for the participant
        List<NetworkFunctionIdentifierUpdate> allNetworkFunctionsFromDB = networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId);
        if (allNetworkFunctionsFromDB.isEmpty()) {
            throw new NotFoundException("No NetworkFunction found with the given networkParticipantId: " + networkParticipantId);
        }

        //check if network function is having only one function code
        if(allNetworkFunctionsFromDB.size() == 1){
            throw new WebApplicationException("Cannot delete the only NetworkFunction associated with the NetworkParticipantId: " + networkParticipantId, Response.Status.BAD_REQUEST);
        }

        boolean isFunctioncodePresent = false;
        for(NetworkFunctionIdentifierUpdate eachNF : allNetworkFunctionsFromDB){

            if(String.valueOf(eachNF.getFunctionCode()).equals(properCasedFunctionCode)){
                // Delete the requested Network Function
                isFunctioncodePresent = true;
            }
        }

        if(isFunctioncodePresent){
            log.info("Delete Network Function for networkParticipantId: {}, functionCode: {}", networkParticipantId, properCasedFunctionCode);
            networkParticipantDao.deleteNetworkFunction(networkParticipant.getId(), properCasedFunctionCode);
        }
        else {
            log.error("No NetworkFunction found with the given functionCode: {} for networkParticipantId: {}", properCasedFunctionCode, networkParticipantId);
            throw new WebApplicationException(String.format("NetworkFunction with functionCode: %s not found for networkParticipantId: %s",
                properCasedFunctionCode, networkParticipantId));
        }
    }
}
