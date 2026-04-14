package com.inttra.mercury.networkparticipant.service;

import com.google.common.base.Strings;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.ArrayList;
import java.util.Set;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsAdmin;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsINTTRAAdmin;

@Slf4j
public class CompanyService {

    private static final String COMPANY_NAME_EXISTS_MSG = "Company name already exists.";
    private static final String EMAIL_VALIDATION_REGX = "^(.+)@(.+)(\\..+)$";
    private static final String PRIMARY_VALIDATION_REGX_FOR_STR = "^(\\+){0,1}([0-9- ()]){1,35}$";
    private static final String COMPANY_NOT_FOUND_MSG = "Company is not found for given id.";
    private static final String COMPANY_NAME_NOT_VALID_MSG = "Company's current & updated name is same. Please give another new name for Company.";
    private static final String COMPANY_NAME_LENGTH_NOT_VALID_MSG = "Updated company name length is more than 80 character. Please give another name for Company.";
    private static final String ADDRESS_NOT_PART_OF_COMPANY_MSG =  "Address is not matched with company address. Please check.";

    private final InttraCompanyService inttraCompanyService;
    private final MercuryCompanyService mercuryCompanyService;

    private final UserService userService;
    private final NetworkParticipantDao networkParticipantDao;

    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE = "Inactive";

    protected ComplianceScreeningService complianceScreeningService;

    protected GeographyService geographyService;

    private final AuditTrailService auditTrailService;
    private final NetworkParticipantNotificationService notificationService;

    @Inject
    public CompanyService(InttraCompanyService inttraCompanyService,
                          MercuryCompanyService mercuryCompanyService,
                          ComplianceScreeningService  complianceScreeningService,
                          GeographyService geographyService,
                          UserService userService,
                          NetworkParticipantDao networkParticipantDao,
                          AuditTrailService auditTrailService,
                          NetworkParticipantNotificationService networkParticipantNotificationService) {
        this.inttraCompanyService = inttraCompanyService;
        this.mercuryCompanyService = mercuryCompanyService;
        this.complianceScreeningService = complianceScreeningService;
        this.geographyService = geographyService;
        this.userService = userService;
        this.networkParticipantDao = networkParticipantDao;
        this.auditTrailService = auditTrailService;
        this.notificationService = networkParticipantNotificationService;
    }

    public long getNextInttraCompanyId() {
        return inttraCompanyService.getNextInttraCompanyId();
    }

    @Transactional
    public void createCompany(InttraPrincipal loggedInUser, CompanyCreationRequest companyCreationRequest) {

        /**\
         * For Transactional purposes, Always start in the below order
         * 1. Create Network participant in Networks
         * 2. Create Company in Oracle
         *
         * if NP fails -> NP will be rolled back
         * If Oracle fails -> Oracle  + NP will be rolled back.
         */
        try {
            mercuryCompanyService.createNetworkParticipant(loggedInUser, companyCreationRequest);
            inttraCompanyService.createInttraCompany(loggedInUser, companyCreationRequest);
        }
        catch (Exception ex) {
            log.error("Error during company creation.", ex);
            throw new ProcessingException(ex.getMessage());
        }
    }

    @Transactional
    public NetworkParticipant updateCompanyStatus(Integer networkParticipantId, InttraPrincipal inttraPrincipal, String status) {
        try {
            if (status == null || status.isEmpty()) {
                throw new WebApplicationException("Status is required.", Response.Status.BAD_REQUEST);
            }
            if (!(status.equalsIgnoreCase(STATUS_ACTIVE) || status.equalsIgnoreCase(STATUS_INACTIVE))) {
                throw new WebApplicationException(String.format("Invalid value for Status: %s", status), Response.Status.BAD_REQUEST);
            }
            NetworkParticipant networkParticipant = mercuryCompanyService.updateCompanyStatus(networkParticipantId, inttraPrincipal, status);
            inttraCompanyService.updateCompanyStatus(networkParticipant.getInttraCompanyId(), inttraPrincipal, status);
            return networkParticipant;
        } catch (Exception ex) {
            log.error("Error during company status update.", ex);
            throw ex;
        }
    }

    @Transactional
    @Deprecated
    public NetworkParticipant updateCompanyName(NetworkParticipant networkParticipant, InttraPrincipal inttraPrincipal, boolean ofacOverride) {
        if (networkParticipant != null && networkParticipant.getId() > 0) {
            validateCompanyName(networkParticipant);

            /**
             * Access Validation
             * Validate if the loggedIn User is either inttra admin or company admin
             * Check for parent child relation-ship between the logged-User Np and Networkparticipant that is updated
             */
            NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
            validateCompanyRelationship(loggedInUserNp, networkParticipant);

            //ION-889
            if(!ofacOverride) {
                performOfacCheck(networkParticipant);
            }

            networkParticipant.setLastModifiedDateUtc(new Date());
            networkParticipant.setLastModifiedBy(inttraPrincipal.getId());

            NetworkParticipant updatedNetworkParticipant = mercuryCompanyService.updateCompanyName(networkParticipant);
            inttraCompanyService.updateCompanyName(networkParticipant, inttraPrincipal);
            return updatedNetworkParticipant;
        }
        throw new WebApplicationException(Response.Status.BAD_REQUEST);
    }

    @Transactional
    public Identifier<NetworkParticipantIdentifierType> createOrUpdateNetworkIdentifier(InttraPrincipal inttraPrincipal, int networkParticipantId, Identifier<NetworkParticipantIdentifierType> identifier) {
        NetworkParticipant npBefore = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        if (npBefore == null) {
            throw new IllegalArgumentException("No NetworkParticipant found with id : " + networkParticipantId);
        }

        /**
         * Access Validation
         * 1. Validate if the loggedIn User is either INTTRA admin or Company User Admin
         * 2. Check for parent-child relationship between the logged-in user's NP and the NP being updated
         * 3. COMPANY_USER_ADMIN can only update governmentTaxId identifier type
         */
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        validateCompanyRelationship(loggedInUserNp, npBefore);

        if (!loggedInUserNp.isINTTRA() && !NetworkParticipantIdentifierType.governmentTaxId.equals(identifier.getType())) {
            throw new ForbiddenException("Logged user is not allowed to perform this action.");
        }

        if (identifier == null || identifier.getType() == null || Strings.isNullOrEmpty(identifier.getValue())) {
            throw new IllegalArgumentException("Identifier Type and Value are required.");
        }
        
        if (NetworkParticipantIdentifierType.wt_enterprise_code.equals(identifier.getType())) {
            // validate for WT Enterprise Code format
            // Value should be "INTTRACompanyID-WTCODE"
            String prefix = npBefore.getInttraCompanyId() + "-";
            if (!identifier.getValue().startsWith(prefix)) {
                // set the prefix if not present
                identifier.setValue(prefix + identifier.getValue().trim());    
            }
        }

        // Get previous value for the specific identifier type
        Identifier<NetworkParticipantIdentifierType> prevIdentifier = null;
        if (npBefore.getIdentifier() != null) {
            prevIdentifier = npBefore.getIdentifier().stream()
                .filter(id -> id.getType().equals(identifier.getType()))
                .findFirst()
                .orElse(null);
        }

        mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, identifier, npBefore);

        /**
         * Only Update Government Tax Id to Oracle.
         * Remaining fields are only applicable to Networks as of March 2023.
         */
        if (NetworkParticipantIdentifierType.governmentTaxId.equals(identifier.getType())) {
            inttraCompanyService.updateGovernmentTaxId(inttraPrincipal, identifier.getValue(), npBefore.getInttraCompanyId());
        }

        NetworkParticipant npAfter = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);

        // Get new value for the specific identifier type
        Identifier<NetworkParticipantIdentifierType> newIdentifier = null;
        if (npAfter.getIdentifier() != null) {
            newIdentifier = npAfter.getIdentifier().stream()
                .filter(id -> id.getType().equals(identifier.getType()))
                .findFirst()
                .orElse(null);
        }

        // Write audit trail only for the updated identifier
        if (newIdentifier != null || prevIdentifier != null) {
            AuditTrail auditTrail = AuditTrail.builder()
                .type(NetworkParticipant.class)
                .displayName("Network Participant")
                .entityId(String.valueOf(networkParticipantId))
                .attributeName(identifier.getType().name())
                .previousValue(prevIdentifier != null ? prevIdentifier.getValue() : null)
                .newValue(newIdentifier != null ? newIdentifier.getValue() : null)
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new java.util.Date())
                .previousEntity(npBefore)
                .build();
            auditTrailService.addAuditTrail(auditTrail);
        }

        return mercuryCompanyService.getIdentifier(networkParticipantId, identifier.getType());
    }

    /**
     * Getting the immediate parentnetworkparticipant for the given networkparticipantID.
     * @param inttraPrincipal
     * @param networkParticipantId
     * @return Parent Network Participant
     */

    public NetworkParticipant getParent(InttraPrincipal inttraPrincipal, int networkParticipantId){
        Optional.ofNullable(mercuryCompanyService.getNetworkParticipantById(networkParticipantId)).orElseThrow(() -> new IllegalArgumentException("Invalid NetworkParticipant Id"));
        return mercuryCompanyService.getParentNetworkParticipant(networkParticipantId).orElse(null);
    }

    @Transactional
    public NetworkParticipant updateParent(InttraPrincipal inttraPrincipal, int networkParticipantId, int parentNetworkParticipantId) {
        /**
         * Validate if the loggedIn User is an inttra admin
         * Checking the participant is valid or not.
         * remove the immediate parent for the given NP and assign the given parentNp as a parent
         * remove the grandparents and assign the parentNp's grandparents as your grandparents
         * Get all children and update their grandparent Hierarchy.
         * find the global networkParticipant based on the company level
         * Assign that Global Np to the given Np as a global parent
         * update the global parent for the given Np's children.
         */

        validateLoggedInUserAsINTTRAAdmin(inttraPrincipal);
        if(networkParticipantId == parentNetworkParticipantId){
            throw new IllegalArgumentException("Both Network Participants can't be same.");
        }
        NetworkParticipant networkParticipant = mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(networkParticipantId, "Invalid NetworkParticipant Id");
        NetworkParticipant newParentNetworkParticipant = mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(parentNetworkParticipantId, "Invalid Parent Id");

        if(newParentNetworkParticipant.getInttraCompanyId() == null || newParentNetworkParticipant.getInttraCompanyId()  <= 0) {
            throw new IllegalArgumentException("Invalid Parent company configuration, missing inttraCompany Id");
        }

        /**
         * Getting the parent network participant for the newParentNetworkParticipant.
         * checking whether the given network participant and parent network participant are same or not
         * if same, then interchanging between parent and child company is not possible
         * for example : child parent companylevel
         *                x    y         1
         *                y    z         1
         *                x    z         2
         * now interchanging between x and y is not possible like : y x 1 (not possible)
         * Now for x adding z as an immediate parent should not be allowed, Interchanging between x and z is not possible
         */

        List<ParticipantHierarchy> myExistingAllParent = mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId());
        for (ParticipantHierarchy phe : myExistingAllParent) {
            NetworkParticipant cNetworkParticipant = mercuryCompanyService.getNetworkParticipantById(phe.getParentNetworkParticipantId());
            if(cNetworkParticipant != null && newParentNetworkParticipant != null && cNetworkParticipant.getId() == newParentNetworkParticipant.getId()){
                throw new IllegalArgumentException("Interchanging with in the hierarchy (parent & child) is not possible");
            }
        }

        List<ParticipantHierarchy> myExistingChildren = mercuryCompanyService.getAllChildren(networkParticipant.getId());
        for(ParticipantHierarchy phe : myExistingChildren){
            NetworkParticipant cNetworkParticipant = mercuryCompanyService.getNetworkParticipantById((phe.getChildNetworkParticipantId()));
            if(cNetworkParticipant != null && newParentNetworkParticipant != null && cNetworkParticipant.getId() == newParentNetworkParticipant.getId()){
                throw new IllegalArgumentException("Interchanging with in the hierarchy (parent & child) is not possible");
            }
        }


        Optional<NetworkParticipant> existingParentNetworkParticipant = mercuryCompanyService.getParentNetworkParticipant(networkParticipant.getId());
        if (existingParentNetworkParticipant.isEmpty()  || existingParentNetworkParticipant.get().getInttraCompanyId() != newParentNetworkParticipant.getInttraCompanyId()) {

            // Remove Immediate parent and update with the new one.
            updateCompanyParentAtLevel(inttraPrincipal, networkParticipant, newParentNetworkParticipant, 1);  // 1 represents immediate parent

            //update grandParents for my children
            List<ParticipantHierarchy> myChildren = mercuryCompanyService.getAllChildren(networkParticipant.getId());
            List<ParticipantHierarchy> myNewAllParent = mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId());
            updateGrandParentForChildrenCompanies(inttraPrincipal, myChildren,  myNewAllParent);

            //Update global parent
            Integer rootParentNetworkParticipantId = myNewAllParent.stream()
                                                    .sorted(Comparator.comparing(ParticipantHierarchy::getCompanyLevel).reversed())
                                                    .findFirst()
                                                    .map(ParticipantHierarchy::getParentNetworkParticipantId)
                                                    .orElse(null);
            updateGlobalParentCompany(inttraPrincipal, networkParticipantId, rootParentNetworkParticipantId, myChildren, myNewAllParent);

        }
        return mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
    }


    /**
     * Remove Company Parent Hierarchy
     * @param inttraPrincipal
     * @param networkParticipantId
     * @throws IllegalAccessException
     */
    @Transactional
    public void removeParent(InttraPrincipal inttraPrincipal, int networkParticipantId) throws IllegalAccessException {
        /**
         * Validate if the loggedIn User is an inttra admin
         * remove the immediate parent for the given NP
         * remove the grandparents
         * for all children, remove the grandparents
         */
        validateLoggedInUserAsINTTRAAdmin(inttraPrincipal);
        NetworkParticipant networkParticipant = mercuryCompanyService.getActiveNetworkParticipantByIdOrThrow(networkParticipantId,  "Invalid NetworkParticipantId");
        // Delete User Company Links for the given company and its children companies
        deleteUserCompanyLinks( networkParticipant);

        int immediateParentLevel = 1;
        removeCompanyParent(inttraPrincipal, networkParticipant, immediateParentLevel); // 1 immediate company level
        removeGrandParents(inttraPrincipal, networkParticipant, immediateParentLevel);

        updateGlobalNetworkParticipant(inttraPrincipal, networkParticipant.getId(), null);

        List<ParticipantHierarchy> myChildren = mercuryCompanyService.getAllChildren(networkParticipant.getId());
        for (ParticipantHierarchy phc : myChildren) {
            NetworkParticipant cNetworkParticipant = mercuryCompanyService.getNetworkParticipantById(phc.getChildNetworkParticipantId());
            removeGrandParents(inttraPrincipal, cNetworkParticipant, phc.getCompanyLevel());
            updateGlobalNetworkParticipant(inttraPrincipal, cNetworkParticipant.getId(), networkParticipantId);
        }
    }

    private void deleteUserCompanyLinks(NetworkParticipant networkParticipant) {
        // Get all users linked to the parent company with preferred = 0
        List<UserCompany> userCompaniesWithPreferredZero = new ArrayList<>();
        Set<Integer> parentCompanyIdsInHierarchyIncludingActualNP = mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId()).stream()
                .map(ParticipantHierarchy::getParentInttraCompanyId)
                .collect(Collectors.toSet());
        log.info("Parent company IDs in hierarchy: {}", parentCompanyIdsInHierarchyIncludingActualNP);

        // Collect all company IDs in the hierarchy (the participant and all its children)
        Set<Integer> childrenCompanyIdsInHierarchyIncludingActualNP = mercuryCompanyService.getAllChildren(networkParticipant.getId()).stream()
                .map(ParticipantHierarchy::getChildInttraCompanyId)
                .collect(Collectors.toSet());
        childrenCompanyIdsInHierarchyIncludingActualNP.add(networkParticipant.getInttraCompanyId());
        log.info("Children company IDs in hierarchy (including actual NP): {}", childrenCompanyIdsInHierarchyIncludingActualNP);

        childrenCompanyIdsInHierarchyIncludingActualNP.forEach(childInttraCompany -> {
            userCompaniesWithPreferredZero.addAll(userService.getPreferredOneUserDetailsForInttraCompanyId(childInttraCompany));
        });
        log.info("Found {} users with preferred=1 in removed company hierarchy", userCompaniesWithPreferredZero.size());

        // Filter to find which user-company links should be deleted
        List<Integer> userCompanyIdsToBeDeleted = userCompaniesWithPreferredZero.stream()
                .flatMap(userCompany -> {
                    List<UserCompany> linkedUsers = userService.getLinkedUserByUserId(userCompany.getUserId());
                    return linkedUsers != null ? linkedUsers.stream() : Stream.empty();
                })
                .filter(userCompanyCreatedForParentCompany ->
                        parentCompanyIdsInHierarchyIncludingActualNP.contains(userCompanyCreatedForParentCompany.getInttraCompanyId()))
                .map(UserCompany::getId)
                .collect(Collectors.toList());

        if (!userCompanyIdsToBeDeleted.isEmpty()) {
            log.info("Deleting UserCompany links with IDs: {}", userCompanyIdsToBeDeleted);
            userCompanyIdsToBeDeleted.forEach(id -> userService.deleteUserCompanyById(id));
        }

        // get all parent company Ids
        List<Integer> parentCompanyIds = mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId()).stream()
                .map(ParticipantHierarchy::getParentInttraCompanyId)
                .toList();

        List<UserCompany> userCompaniesWithPreferredOneForParentCompanyId = new ArrayList<>();
        parentCompanyIds.forEach(parentCompany -> {
            userCompaniesWithPreferredOneForParentCompanyId.addAll(userService.getPreferredOneUserDetailsForInttraCompanyId(parentCompany));
        });

        if (!userCompaniesWithPreferredOneForParentCompanyId.isEmpty()) {
            List<Integer> userCompanyIdsToBeDeletedForParentCompany = userCompaniesWithPreferredOneForParentCompanyId.stream()
                    .flatMap(userCompany -> {
                        List<UserCompany> linkedUsers = userService.getLinkedUserByUserId(userCompany.getUserId());
                        return linkedUsers != null ? linkedUsers.stream() : Stream.empty();
                    })
                    .filter(userCompanyCreatedForParentCompany ->
                            childrenCompanyIdsInHierarchyIncludingActualNP.contains(userCompanyCreatedForParentCompany.getInttraCompanyId()))
                    .map(UserCompany::getId)
                    .collect(Collectors.toList());

            if (!userCompanyIdsToBeDeletedForParentCompany.isEmpty()) {
                log.info("Deleting UserCompany links with IDs: {}", userCompanyIdsToBeDeletedForParentCompany);
                userCompanyIdsToBeDeletedForParentCompany.forEach(id -> userService.deleteUserCompanyById(id));
            }
        }

        // BLOCK 3: Handle adjacent/sibling companies (bidirectional cleanup)
        // Check siblings at ALL parent levels, not just immediate siblings
        if (!parentCompanyIdsInHierarchyIncludingActualNP.isEmpty()) {
            
            // Collect ALL sibling hierarchies at ALL parent levels
            Set<Integer> allSiblingHierarchyCompanyIds = new HashSet<>();
            
            // For each parent company in the hierarchy, find its siblings and their descendants
            List<ParticipantHierarchy> allParents = mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId());
            for (ParticipantHierarchy parentHierarchy : allParents) {
                int parentInttraCompanyId = parentHierarchy.getParentInttraCompanyId();
                log.info("Block 3: Checking siblings for parent company {}", parentInttraCompanyId);
                
                // Get the parent of this parent to find its siblings
                List<ParticipantHierarchy> grandparents = mercuryCompanyService.getAllParents(parentInttraCompanyId);
                if (!grandparents.isEmpty()) {
                    // Get the immediate grandparent
                    int grandparentInttraCompanyId = mercuryCompanyService.getFirstParent(parentInttraCompanyId);
                    log.info("Block 3: Found grandparent {} for parent {}", grandparentInttraCompanyId, parentInttraCompanyId);
                    
                    // Get all children of grandparent (these are siblings of the parent)
                    List<Integer> parentSiblings = mercuryCompanyService.getfirstLevelChildren(grandparentInttraCompanyId);
                    log.info("Block 3: Children of grandparent {}: {}", grandparentInttraCompanyId, parentSiblings);
                    
                    // Exclude the parent itself to get only siblings
                    parentSiblings.remove(Integer.valueOf(parentInttraCompanyId));
                    
                    // For each sibling, add it and all its descendants
                    for (Integer siblingCompanyId : parentSiblings) {
                        // Skip if this sibling is in the removed hierarchy or parent hierarchy
                        if (childrenCompanyIdsInHierarchyIncludingActualNP.contains(siblingCompanyId) || 
                            parentCompanyIdsInHierarchyIncludingActualNP.contains(siblingCompanyId)) {
                            continue;
                        }
                        
                        allSiblingHierarchyCompanyIds.add(siblingCompanyId);
                        NetworkParticipant siblingNP = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(siblingCompanyId));
                        if (siblingNP != null) {
                            List<ParticipantHierarchy> siblingChildren = mercuryCompanyService.getAllChildren(siblingNP.getId());
                            log.info("Block 3: Sibling {} (of parent {}) has {} descendants", 
                                    siblingCompanyId, parentInttraCompanyId, siblingChildren.size());
                            siblingChildren.forEach(child -> allSiblingHierarchyCompanyIds.add(child.getChildInttraCompanyId()));
                        }
                    }
                }
            }
            
            // Also check immediate siblings of the removed company itself
            int immediateParentInttraCompanyId = mercuryCompanyService.getFirstParent(networkParticipant.getInttraCompanyId());
            log.info("Block 3: Processing immediate siblings. Parent company ID: {}", immediateParentInttraCompanyId);
            
            List<Integer> immediateChildrenIds = mercuryCompanyService.getfirstLevelChildren(immediateParentInttraCompanyId);
            log.info("Block 3: Immediate children of parent {}: {}", immediateParentInttraCompanyId, immediateChildrenIds);
            
            // Remove the actual company to get only immediate sibling companies
            List<Integer> immediateSiblingCompanyIds = new ArrayList<>(immediateChildrenIds);
            immediateSiblingCompanyIds.remove(Integer.valueOf(networkParticipant.getInttraCompanyId()));
            
            // Add immediate siblings and their descendants
            for (Integer siblingCompanyId : immediateSiblingCompanyIds) {
                allSiblingHierarchyCompanyIds.add(siblingCompanyId);
                NetworkParticipant siblingNP = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(siblingCompanyId));
                if (siblingNP != null) {
                    List<ParticipantHierarchy> allSiblingChildren = mercuryCompanyService.getAllChildren(siblingNP.getId());
                    log.info("Block 3: Immediate sibling {} has {} descendants", siblingCompanyId, allSiblingChildren.size());
                    allSiblingChildren.forEach(child -> allSiblingHierarchyCompanyIds.add(child.getChildInttraCompanyId()));
                }
            }
            
            log.info("Block 3: All sibling hierarchy company IDs (at all levels): {}", allSiblingHierarchyCompanyIds);
            log.info("Block 3: Removed company hierarchy IDs: {}", childrenCompanyIdsInHierarchyIncludingActualNP);

            if (!allSiblingHierarchyCompanyIds.isEmpty()) {
                // Collect ALL user-company links that need to be deleted (bidirectional)
                Set<Integer> userCompanyIdsToDelete = new HashSet<>();

                // DIRECTION 1: Delete links from sibling hierarchies to removed company hierarchy
                log.info("Block 3 Direction 1: Processing sibling hierarchy -> removed hierarchy");
                for (Integer siblingCompanyId : allSiblingHierarchyCompanyIds) {
                    List<UserCompany> usersInSiblingCompany = userService.getPreferredOneUserDetailsForInttraCompanyId(siblingCompanyId);
                    log.debug("Block 3 Direction 1: Company {} has {} users with preferred=1", siblingCompanyId, usersInSiblingCompany.size());
                    
                    for (UserCompany userCompany : usersInSiblingCompany) {
                        List<UserCompany> allLinkedUsers = userService.getLinkedUserByUserId(userCompany.getUserId());
                        if (allLinkedUsers != null) {
                            for (UserCompany linkedUser : allLinkedUsers) {
                                // If this linked user belongs to the removed company hierarchy, mark for deletion
                                if (childrenCompanyIdsInHierarchyIncludingActualNP.contains(linkedUser.getInttraCompanyId())) {
                                    log.debug("Block 3 Direction 1: Marking UC ID {} for deletion (User {} from sibling company {} linked to removed company {})",
                                            linkedUser.getId(), userCompany.getUserId(), siblingCompanyId, linkedUser.getInttraCompanyId());
                                    userCompanyIdsToDelete.add(linkedUser.getId());
                                }
                            }
                        }
                    }
                }

                // DIRECTION 2: Delete links from removed company hierarchy to sibling hierarchies
                log.info("Block 3 Direction 2: Processing removed hierarchy -> sibling hierarchy");
                for (Integer removedCompanyId : childrenCompanyIdsInHierarchyIncludingActualNP) {
                    List<UserCompany> usersInRemovedCompany = userService.getPreferredOneUserDetailsForInttraCompanyId(removedCompanyId);
                    log.debug("Block 3 Direction 2: Company {} has {} users with preferred=1", removedCompanyId, usersInRemovedCompany.size());
                    
                    for (UserCompany userCompany : usersInRemovedCompany) {
                        List<UserCompany> allLinkedUsers = userService.getLinkedUserByUserId(userCompany.getUserId());
                        if (allLinkedUsers != null) {
                            for (UserCompany linkedUser : allLinkedUsers) {
                                // If this linked user belongs to any sibling hierarchy, mark for deletion
                                if (allSiblingHierarchyCompanyIds.contains(linkedUser.getInttraCompanyId())) {
                                    log.debug("Block 3 Direction 2: Marking UC ID {} for deletion (User {} from removed company {} linked to sibling company {})",
                                            linkedUser.getId(), userCompany.getUserId(), removedCompanyId, linkedUser.getInttraCompanyId());
                                    userCompanyIdsToDelete.add(linkedUser.getId());
                                }
                            }
                        }
                    }
                }

                // Perform the deletions
                if (!userCompanyIdsToDelete.isEmpty()) {
                    log.info("Block 3: Deleting {} UserCompany links between removed and sibling hierarchies: {}", 
                            userCompanyIdsToDelete.size(), userCompanyIdsToDelete);
                    userCompanyIdsToDelete.forEach(id -> userService.deleteUserCompanyById(id));
                } else {
                    log.info("Block 3: No cross-hierarchy links found to delete between removed and sibling companies");
                }
            } else {
                log.info("Block 3: No sibling hierarchies found at any level");
            }
        } else {
            log.info("=== BLOCK 3: SKIPPED - No parent companies found for company {}", networkParticipant.getInttraCompanyId());
        }
    }

    private void updateCompanyParentAtLevel(InttraPrincipal inttraPrincipal,  NetworkParticipant networkParticipant, NetworkParticipant parentNetworkParticipant, int immediateParentLevel) {
        removeCompanyParent(inttraPrincipal, networkParticipant, immediateParentLevel);
        insertCompanyParent(inttraPrincipal, parentNetworkParticipant, networkParticipant, immediateParentLevel);

        // Update GrandParents for the company
        List<ParticipantHierarchy> myNewGrandParents = mercuryCompanyService.getAllParents(parentNetworkParticipant.getInttraCompanyId());
        updateGrandParentHierarchy(inttraPrincipal, networkParticipant, immediateParentLevel, myNewGrandParents);
    }

    private ParticipantHierarchy insertCompanyParent(InttraPrincipal inttraPrincipal, NetworkParticipant parentNetworkParticipant, NetworkParticipant childNetworkParticipant, int companyLevel) {

        // Get previous value
        ParticipantHierarchy participantHierarchyBeforeUpdate = mercuryCompanyService.getParticipantHierarchy(childNetworkParticipant.getInttraCompanyId(), companyLevel);

        // Build Updated Value
        ParticipantHierarchy myParent = ParticipantHierarchy.builder()
                .parentNetworkParticipantId(parentNetworkParticipant.getId())
                .parentInttraCompanyId(parentNetworkParticipant.getInttraCompanyId())
                .childNetworkParticipantId(childNetworkParticipant.getId())
                .childInttraCompanyId(childNetworkParticipant.getInttraCompanyId())
                .companyLevel(companyLevel)
                .build();

        // insert parent into both mercury and inttra
        inttraCompanyService.insertParent(myParent.getParentInttraCompanyId(), myParent.getChildInttraCompanyId(), myParent.getCompanyLevel());
        mercuryCompanyService.insertParent(myParent.getParentInttraCompanyId(), myParent.getChildInttraCompanyId(), myParent.getCompanyLevel());
        addAuditTrailForParticipantHierarchy(inttraPrincipal,participantHierarchyBeforeUpdate, myParent);

        return myParent;
    }

    private void updateGrandParentForChildrenCompanies(InttraPrincipal inttraPrincipal, List<ParticipantHierarchy> myChildren, List<ParticipantHierarchy> myNewAllParent) {
        for (ParticipantHierarchy phc : myChildren) {
            NetworkParticipant cNetworkParticipant = mercuryCompanyService.getNetworkParticipantById(phc.getChildNetworkParticipantId());
            updateGrandParentHierarchy(inttraPrincipal, cNetworkParticipant, phc.getCompanyLevel(), myNewAllParent);
        }
    }

    private void updateGlobalParentCompany(InttraPrincipal inttraPrincipal, int networkParticipantId, int rootParentNetworkParticipantId,
                                           List<ParticipantHierarchy> myChildren, List<ParticipantHierarchy> myNewAllParent) {
        if (rootParentNetworkParticipantId > 0) {
            updateGlobalNetworkParticipant(inttraPrincipal, networkParticipantId, rootParentNetworkParticipantId);

            //Update global parent to the given networkParticipant children
            for (ParticipantHierarchy phc : myChildren) {
                updateGlobalNetworkParticipant(inttraPrincipal, phc.getChildNetworkParticipantId(), rootParentNetworkParticipantId);
            }

            //Update global parent to the given networkParticipant parents
            for(ParticipantHierarchy phg : myNewAllParent){
                // Update for all parents except the root one.
                if(phg.getParentNetworkParticipantId()  != rootParentNetworkParticipantId) {
                    updateGlobalNetworkParticipant(inttraPrincipal, phg.getParentNetworkParticipantId(), rootParentNetworkParticipantId);
                }
            }
        }
    }

    private void updateGlobalNetworkParticipant(InttraPrincipal inttraPrincipal, int networkParticipantId , Integer globalParentNetworkParticipantId) {

        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        NetworkParticipant oldGlobalParentParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipant.getGlobalParentId());
        NetworkParticipant newGlobalParentParticipant = mercuryCompanyService.getNetworkParticipantById(globalParentNetworkParticipantId);
        if((oldGlobalParentParticipant == null && newGlobalParentParticipant != null) || (oldGlobalParentParticipant != null && newGlobalParentParticipant == null) || (oldGlobalParentParticipant != null && newGlobalParentParticipant != null && oldGlobalParentParticipant.getId() != newGlobalParentParticipant.getId())) {
            mercuryCompanyService.updateGlobalParent(networkParticipant.getId(), globalParentNetworkParticipantId);
            addAuditTrailForGlobalParent(inttraPrincipal, networkParticipant, oldGlobalParentParticipant, newGlobalParentParticipant);
        }
    }
    private void addAuditTrailForGlobalParent(InttraPrincipal inttraPrincipal, NetworkParticipant networkParticipant, NetworkParticipant oldGlobalParentParticipant, NetworkParticipant newGlobalParentParticipant){
        String oldGlobalNetworkParentParticipant = oldGlobalParentParticipant != null ? oldGlobalParentParticipant.getName() + " (" + oldGlobalParentParticipant.getInttraCompanyId() + ")": null;
        String newGlobalNetworkParentParticipant = newGlobalParentParticipant != null ? newGlobalParentParticipant.getName() + " (" + newGlobalParentParticipant.getInttraCompanyId() + ")": null;
        AuditTrail auditTrail = AuditTrail.builder()
                .type(NetworkParticipant.class)
                .displayName("Network Participant")
                .entityId(String.valueOf(networkParticipant.getId()))
                .attributeName("Global Parent Id")
                .previousValue(oldGlobalNetworkParentParticipant)
                .newValue(newGlobalNetworkParentParticipant)
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(networkParticipant)
                .build();
        auditTrailService.addAuditTrail(auditTrail);
    }

    /**
     * Here we update the grandparents based on the company level.
     * removing old grandparents which is greater than its company level.
     * adding new grandparents
     */

    private void updateGrandParentHierarchy(InttraPrincipal inttraPrincipal, NetworkParticipant networkParticipant, int immediateParentLevel, List<ParticipantHierarchy> newGrandParents) {
        removeGrandParents(inttraPrincipal, networkParticipant, immediateParentLevel);
        if(newGrandParents != null && !newGrandParents.isEmpty()) {
            int index = 1;

            // IMP: Always Sort Grand Parents based in asc order by the company Level
            List<ParticipantHierarchy> newGrandParentsSorted = newGrandParents.stream().sorted(Comparator.comparing(ParticipantHierarchy::getCompanyLevel)).collect(Collectors.toList());
            for (ParticipantHierarchy myGParent : newGrandParentsSorted) {
                int grandParentCompanyLevel = immediateParentLevel + index; // Grandparent level is incrementally greater than provided parent level
                NetworkParticipant pNetworkParticipant = mercuryCompanyService.getNetworkParticipantById(myGParent.getParentNetworkParticipantId());
                insertCompanyParent(inttraPrincipal, pNetworkParticipant, networkParticipant, grandParentCompanyLevel);
                index++; // increment the index
            }
        }
    }

    private void removeCompanyParent(InttraPrincipal inttraPrincipal, NetworkParticipant networkParticipant, int companyLevel) {
        // Remove company parent only
        ParticipantHierarchy participantHierarchyBeforeUpdate = mercuryCompanyService.getParticipantHierarchy(networkParticipant.getInttraCompanyId(), companyLevel);
        inttraCompanyService.removeParent(networkParticipant.getInttraCompanyId(), companyLevel);
        mercuryCompanyService.removeParent(networkParticipant.getInttraCompanyId(), companyLevel);
        addAuditTrailForParticipantHierarchy(inttraPrincipal,participantHierarchyBeforeUpdate, null);
    }

    private void removeGrandParents(InttraPrincipal inttraPrincipal, NetworkParticipant networkParticipant, Integer companyLevel){
        // Remove grandparents
        List<ParticipantHierarchy> myGrandParents = Optional.ofNullable(mercuryCompanyService.getAllParents(networkParticipant.getInttraCompanyId())).orElse(Collections.emptyList())
                .stream().filter(participantHierarchy ->  participantHierarchy.getCompanyLevel() > companyLevel)
                .sorted(Comparator.comparing(ParticipantHierarchy::getCompanyLevel))
                .collect(Collectors.toList());

        //remove grandparents for its children
        for (ParticipantHierarchy phg : myGrandParents) {
            NetworkParticipant cNetworkParticipant = mercuryCompanyService.getNetworkParticipantById(phg.getChildNetworkParticipantId());
            removeCompanyParent(inttraPrincipal, cNetworkParticipant, phg.getCompanyLevel());
        }
    }

    private void addAuditTrailForParticipantHierarchy(InttraPrincipal inttraPrincipal, ParticipantHierarchy before, ParticipantHierarchy after) {
        List<AuditTrail> auditTrailList = new ArrayList<>();
        if(before != null || after != null) {
            if(before == null) {
                auditTrailList = after.getAuditTrailsOnCreation(inttraPrincipal);
            }
            else if(after == null) {
                auditTrailList = before.getAuditTrailsOnDeletion(inttraPrincipal);
            }
            else {
                auditTrailList = before.getAuditTrailsOnUpdate(inttraPrincipal, after);
            }
            auditTrailService.addAuditTrails(auditTrailList);
        }
    }

    @Deprecated
    public Address updateCompanyAddress(Address address, Integer networkParticipantId, InttraPrincipal inttraPrincipal, boolean ofacOverride) {

        if (address != null && networkParticipantId != null) {
            NetworkParticipant np = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
            validateCompanyAddress(address, np);

            /**
             * Access Validation
             * Validate if the loggedIn User is either inttra admin or company admin
             * Check for parent child relation-ship between the logged-User Np and Networkparticipant that is updated
             */
            NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
            validateCompanyRelationship(loggedInUserNp, np);


            //ION-889
            if(!ofacOverride) {
                performOfacCheck(np);
            }

            address.setLastModifiedDateUtc(new Date());
            address.setLastModifiedBy(inttraPrincipal.getId());

            Address updatedAddress = mercuryCompanyService.updateCompanyAddress(address, networkParticipantId);

            inttraCompanyService.updateCompanyAddress(address, np.getInttraCompanyId());
            return updatedAddress;
        }
        throw new WebApplicationException(Response.Status.BAD_REQUEST);
    }


    /**
     * Update name and address of the company.
     * @param inttraPrincipal
     * @param networkParticipantToUpdate
     * @param ofacOverride
     * @return updated networkParticipantId
     * @throws IllegalAccessException
     */
    @Transactional
    public NetworkParticipant updateCompanyNameAndAddress(InttraPrincipal inttraPrincipal,
                                                          NetworkParticipant networkParticipantToUpdate,
                                                          boolean ofacOverride) throws IllegalAccessException {

        // Fetcht the NetworkParticipant before the updates.
        NetworkParticipant networkParticipantBeforeUpdate = mercuryCompanyService.getNetworkParticipantById(networkParticipantToUpdate.getId());

        // Validate name and address
        if(networkParticipantBeforeUpdate == null) {
            throw new IllegalArgumentException("Invalid NetworkParticipant Id");
        }

        if(networkParticipantBeforeUpdate.getPrimaryAddress() == null) {
            throw new IllegalArgumentException("Primary address cannot be empty");
        }

        // check if the name & address is updated.
        boolean updateNameRequired = !networkParticipantBeforeUpdate.hasSameName(networkParticipantToUpdate);
        boolean updateAddressRequired = !networkParticipantBeforeUpdate.hasSameAddress(networkParticipantToUpdate);
        if(!updateNameRequired && !updateAddressRequired) {
            throw new IllegalArgumentException("Name and address are same. Nothing to be updated.");
        }
        /**
         * Access Validation
         * Validate if the loggedIn User is either inttra admin or company admin
         * Check for parent child relation-ship between the logged-User Np and Networkparticipant that is updated
         */
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        validateCompanyRelationship(loggedInUserNp, networkParticipantToUpdate);

        // Validate the name
        validateCompanyName(networkParticipantToUpdate);

        if(!ofacOverride) {
            performOfacCheck(networkParticipantToUpdate);
        }

        NetworkParticipant updatedNetworkParticipant = updateCompanyNameAndAddress(inttraPrincipal,
                                                                                  networkParticipantToUpdate,
                                                                                  updateNameRequired,
                                                                                  updateAddressRequired);

        auditTrailService.addAuditTrails(networkParticipantBeforeUpdate.getAuditTrailsOnUpdate(inttraPrincipal, updatedNetworkParticipant));

        notificationService.notifyNetworkParticipantNameAndAddressUpdates(inttraPrincipal, updatedNetworkParticipant);

        return updatedNetworkParticipant;
    }

    public Map<String, Boolean> notifyCompanyNameAndAddressChange(InttraPrincipal loggedInUser, int networkParticipantId) {
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);
        return notificationService.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, networkParticipant);
    }

    @Transactional
    private NetworkParticipant updateCompanyNameAndAddress(InttraPrincipal inttraPrincipal,
                                                           NetworkParticipant networkParticipantToUpdate,
                                                           boolean updateName,
                                                           boolean updateAddress) {
        if(updateName) {
            networkParticipantToUpdate.setLastModifiedDateUtc(new Date());
            networkParticipantToUpdate.setLastModifiedBy(inttraPrincipal.getId());
            mercuryCompanyService.updateCompanyName(networkParticipantToUpdate);
            inttraCompanyService.updateCompanyName(networkParticipantToUpdate, inttraPrincipal);
        }

        if(updateAddress) {
            Address address = networkParticipantToUpdate.getPrimaryAddress();
            address.setLastModifiedDateUtc(new Date());
            address.setLastModifiedBy(inttraPrincipal.getId());
            mercuryCompanyService.updateCompanyAddress(address, networkParticipantToUpdate.getId());
            inttraCompanyService.updateCompanyAddress(address, networkParticipantToUpdate.getInttraCompanyId());
        }
        return mercuryCompanyService.getNetworkParticipantById(networkParticipantToUpdate.getId());
    }



    private void performOfacCheck(NetworkParticipant networkParticipant) {
            NPComplianceRequest npComplianceRequest = buildNpComplianceRequest(networkParticipant);
            if (null != npComplianceRequest) {
                NPComplianceResponse npComplianceResponse = complianceScreeningService.doCompliance(npComplianceRequest);
                if (npComplianceResponse.getRpsStatus().equals(RpsStatus.HOLD)) {
                    throw new WebApplicationException("Company Name & Address OFAC Check Failed", Response.Status.PRECONDITION_FAILED);
                }
            }
    }


    private void validateCompanyName(NetworkParticipant networkParticipant) {
        NetworkParticipant np = mercuryCompanyService.getNetworkParticipantById(networkParticipant.getId());
        if (np == null) {
            throw new WebApplicationException(COMPANY_NOT_FOUND_MSG, Response.Status.BAD_REQUEST);
        } else if (networkParticipant.getName().length() > 80) {
            throw new WebApplicationException(COMPANY_NAME_LENGTH_NOT_VALID_MSG, Response.Status.BAD_REQUEST);
        }
    }

    private void validateCompanyAddress(Address address, NetworkParticipant np) {

        if (np == null) {
            throw new WebApplicationException(COMPANY_NOT_FOUND_MSG, Response.Status.BAD_REQUEST);
        } else if (!isAddressPartOfCompany(address, np)) {
            throw new WebApplicationException(ADDRESS_NOT_PART_OF_COMPANY_MSG, Response.Status.BAD_REQUEST);
        }
    }

    private boolean isAddressPartOfCompany(Address address, NetworkParticipant np) {
        if (np.getAddress().size() > 0){
            for (Address a: np.getAddress()) {
                if (a.getId() == address.getId()) {
                    return true;
                }
            }
        }
        return false;
    }

    private NPComplianceRequest buildNpComplianceRequest(NetworkParticipant networkParticipant) {
        Address address = networkParticipant.getPrimaryAddress();
        Country paramCountry = new Country();
        paramCountry.setStandardName(address.getCountry());
        Country country = geographyService.getCountry(paramCountry);
        if(country != null) {
            String countryCode = country.getISOAlpha2Code();
            return NPComplianceRequest.builder()
                    .inttraCompanyId(String.valueOf(networkParticipant.getInttraCompanyId()))
                    .companyName(networkParticipant.getName())
                    .address(com.inttra.mercury.compliance.model.Request.Address.builder()
                            .addressLine1(address.getStreet1())
                            .addressLine2(address.getStreet2())
                            .addressLine3(address.getStreet3())
                            .cityName(address.getCity())
                            .countryCode(countryCode)
                            .postalCode(address.getPostalCode())
                            .build()).build();
        }
        else{
            throw new WebApplicationException("Invalid Country",Response.Status.BAD_REQUEST);
        }
    }

    private void validateCompanyRelationship(NetworkParticipant parentNetworkParticipant, NetworkParticipant relatedNetworkParticipant) {
        if(parentNetworkParticipant.isINTTRA()) {
            return;
        }

        if(parentNetworkParticipant.getId() == relatedNetworkParticipant.getId()) {
            return;
        }

        if(mercuryCompanyService.checkIfParentChildRelationshipExists(parentNetworkParticipant.getId(), relatedNetworkParticipant.getId())) {
            return;
        }
        throw new ForbiddenException(String.format("User from %s is not allowed to perform the action on %s", parentNetworkParticipant.getInttraCompanyId(), relatedNetworkParticipant.getInttraCompanyId()));
    }

    public Contact updateCompanyContact(InttraPrincipal inttraPrincipal, Contact contacttoUpdate, int networkParticipantIdToUpdate) {
        NetworkParticipant networkParticipantBeforeUpdate = mercuryCompanyService.getNetworkParticipantById(networkParticipantIdToUpdate);

//      validating NP ID for Inactive and also present
        if(networkParticipantBeforeUpdate == null || networkParticipantBeforeUpdate.getStatus().equals("inactive") ) {
            throw new IllegalArgumentException("Invalid NetworkParticipant Id ");
        }

//      checking contact is empty or not
        if(contacttoUpdate == null){
            throw new IllegalArgumentException("Contact attribute cannot be null");
        }

        contacttoUpdate.setNetworkParticipantId(networkParticipantIdToUpdate);

//      Email validation
        if(!Strings.isNullOrEmpty(contacttoUpdate.getEmailAddress()) && !validateEmail(contacttoUpdate,EMAIL_VALIDATION_REGX)){
            throw new IllegalArgumentException("Email is not valid Email = "+contacttoUpdate.getEmailAddress());
        }

        if(!validatePhoneForStringValues(contacttoUpdate)){
            throw new IllegalArgumentException("Character are not allowed in Primary Phone Number");
        }

//      Checking for the Same contact for update
        if(networkParticipantBeforeUpdate.hasSameContact(contacttoUpdate)){
            throw new IllegalArgumentException("Contact is same .Nothing to Update");
        }

        contacttoUpdate.setFax(Strings.emptyToNull(contacttoUpdate.getFax()));
        contacttoUpdate.setEmailAddress(Strings.emptyToNull(contacttoUpdate.getEmailAddress()));

//      company admin and network admin
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, mercuryCompanyService.getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        validateCompanyRelationship(loggedInUserNp, networkParticipantBeforeUpdate);

//      getting the contact which is for the update
        NetworkParticipant updatedNP = updateCompanyContactPrep(inttraPrincipal,
                networkParticipantIdToUpdate,
                contacttoUpdate);

//      audittrial
        auditTrailService.addAuditTrails(networkParticipantBeforeUpdate.getAuditTrailsOnUpdate(inttraPrincipal, updatedNP));

        return updatedNP.getContact();
    }

    private Boolean validatePhoneForStringValues(Contact contacttoUpdate) {
        return Pattern.compile(PRIMARY_VALIDATION_REGX_FOR_STR)
                .matcher(contacttoUpdate.getPrimaryPhone())
                .matches();
    }

    private NetworkParticipant updateCompanyContactPrep(InttraPrincipal inttraPrincipal,int networkParticipantIdToUpdate,Contact contactToUpdate){
        mercuryCompanyService.updateCompanyContact(inttraPrincipal,contactToUpdate,networkParticipantIdToUpdate);
        return  mercuryCompanyService.getNetworkParticipantById(networkParticipantIdToUpdate);
    }
    private boolean validateEmail(Contact contact,String EMAILVALIDATION_REGX){
        return Pattern.compile(EMAILVALIDATION_REGX)
                .matcher(contact.getEmailAddress())
                .matches();
    }

}