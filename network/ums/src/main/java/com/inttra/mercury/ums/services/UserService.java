package com.inttra.mercury.ums.services;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.user.DeprovisioningRequest;
import com.inttra.mercury.ums.model.user.ProvisioningRequest;
import com.inttra.mercury.ums.model.user.UmsUser;
import com.inttra.mercury.ums.model.user.UserCompany;
import com.inttra.mercury.ums.model.user.UserProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.model.user.UserSelection;
import com.inttra.mercury.ums.model.user.UserSelections;
import com.inttra.mercury.ums.model.user.Users;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.client.UserClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.ums.misc.RequestHelper.getAdminSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.getFirstPrimaryCompanyFromSelections;
import static com.inttra.mercury.ums.misc.RequestHelper.getJsonString;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForPrimaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForRoles;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForSecondaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;
import static com.inttra.mercury.ums.misc.Utils.getAdminWorkFlowId;
import static com.inttra.mercury.ums.misc.Utils.getUserWorkFlowId;
import static com.inttra.mercury.ums.misc.Utils.tryIntParse;
import static com.inttra.mercury.ums.services.options.OptionsBuilder.CONST_ALL_ENTITIES;

/**
 * Service for Users.
 */
@Slf4j
public class UserService {

    private final String IDP_PROVIDER_E2OPEN = "E2OPEN";
    private final List<String> ADMIN_ROLE_LIST = Arrays.asList("NETWORK_ADMIN", "COMPANY_USER_ADMIN");
    private final String ALL_ENTITIES = "ALL_ENTITIES";
    private UserClient userClient;
    private Workflows workflows;
    private OptionsService optionsService;
    private NetworkParticipantService networkParticipantService;
    private static final String NETWORK_ROLE_TYPE = "new";
    private static final String LEGACY_ROLE_TYPE = "legacy";
    private static final String DEFAULT_USER_ROLE_NETWORK_USER = "NETWORK_USER";
    private static final String DEFAULT_USER_ROLE_OS_USER = "OCEANSCHEDULE_USER";

    @Inject
    public UserService(UserClient userClient, WorkflowService workflowService,
                       OptionsService optionsService, NetworkParticipantService networkParticipantService) {
        this.userClient = userClient;
        this.workflows = workflowService.getWorkflows();
        this.optionsService = optionsService;
        this.networkParticipantService = networkParticipantService;
    }


    /**
     * Get all managed Users.
     * @param token
     * @param currentUser
     * @param adminSelectionsEncoded
     * @return
     */
    public Users getAllManagedUsers(String token,
                                    String currentUser,
                                    String adminSelectionsEncoded) {
        log.debug(String.format("GetManagedUsers using paramters: currentUser: '%s', " +
                "adminSelectionEncoded: '%s',", currentUser, adminSelectionsEncoded));
        Selection adminSelections = getAdminSelectionsFromEncodedString(adminSelectionsEncoded);
        String primaryCompanyId = getFirstPrimaryCompanyFromSelections(adminSelections);
        List<User> managedUsers = getUsersForPrimaryCompany(primaryCompanyId, token);

        List<String> adminselectionCompanyIds = new ArrayList<>();
        adminselectionCompanyIds.addAll(getSelectionValuesForPrimaryCompany(adminSelections));
        adminselectionCompanyIds.addAll(getSelectionValuesForSecondaryCompany(adminSelections));

        Stream<User> resultUsersStream = managedUsers.stream();

        // filter out user created only by UMS
        resultUsersStream = resultUsersStream.filter(Objects::nonNull).filter(this::createdByUMS);

        // filter out adminselections.
        if (!adminselectionCompanyIds.isEmpty()) {
            resultUsersStream = resultUsersStream.filter(Objects::nonNull)
                                .filter(user -> adminselectionCompanyIds.contains(user.getCompanyId().toString()));
        }

        return Users.builder()
                .users(resultUsersStream
                        .filter(Objects::nonNull)
                        .map(User::getLoginName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .build();
    }

    /**
     * Add User.
     * @param token
     * @param currentUser
     * @param adminSelectionEncoded
     * @param useOptionsName
     * @param userId
     * @param userProvisioningRequest
     */
    public void addUser(String token,
                        String currentUser,
                        String adminSelectionEncoded,
                        boolean useOptionsName,
                        String userId,
                        UserProvisioningRequest userProvisioningRequest) {
        log.debug(String.format("AddUser using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                "useOptionsName: '%s', userId: '%s', userProvisionRequest: '%s',", currentUser,
                adminSelectionEncoded, useOptionsName, userId, getJsonString(userProvisioningRequest)));
        try {
            User newUser = userClient.createUser(token, getInttraUser(token, userProvisioningRequest, userId));
            userClient.unlockUser(token, newUser);
        } catch (WebApplicationException ex) {
            if(ex.getResponse() != null && Response.Status.PRECONDITION_FAILED.getStatusCode() == ex.getResponse().getStatus()) {
                log.warn("OFAC Check failed for the user: " + getJsonString(userProvisioningRequest));
            } else {
                throw ex;
            }
        }
    }

    /**
     * Update user profile
     * @param token
     * @param currentUser
     * @param adminSelectionEncoded
     * @param useOptionsName
     * @param userId
     * @param userProvisioningRequest
     */
    public void updateUserProfile(String token,
                                  String currentUser,
                                  String adminSelectionEncoded,
                                  boolean useOptionsName,
                                  String userId,
                                  UserProvisioningRequest userProvisioningRequest) {
        log.debug(String.format("Update userprofile using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                        "useOptionsName: '%s', userId: '%s', userProvisionRequest: '%s',", currentUser,
                adminSelectionEncoded, useOptionsName, userId, getJsonString(userProvisioningRequest)));
        User userFromDB = validateAndGetUser(token, userId);
        User userFromRequest = getInttraUser(token, userProvisioningRequest, userId);
        userFromRequest.setUserId(userFromDB.getUserId());
        userClient.updateUser(token, userFromRequest);
    }

    /**
     * Add new Selections
     * @param token
     * @param currentUser
     * @param adminSelectionsEncoded
     * @param userId
     * @param useOptionsName
     * @param provisioningRequest
     */
    public void addNewSelections(String token,
                                 String currentUser,
                                 String adminSelectionsEncoded,
                                 String userId,
                                 boolean useOptionsName,
                                 ProvisioningRequest provisioningRequest) {

        log.debug(String.format("Add new UserSelections using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                        "useOptionsName: '%s', userId: '%s', provisioningRequest: '%s',", currentUser,
                adminSelectionsEncoded, useOptionsName, userId, getJsonString(provisioningRequest)));

        User user = validateAndGetUser(token, userId);
        Set<UserCompany> companiesTobeLinked = new HashSet<>();
        List<String> primaryCompanyies = getSelectionValuesForPrimaryCompany(provisioningRequest.getSelections());
        List<String> secondaryCompanyList = getSelectionValuesForSecondaryCompany(provisioningRequest.getSelections());
        List<String> roleList = getSelectionValuesForRoles(provisioningRequest.getSelections());
        if (!primaryCompanyies.isEmpty()) {
            /**
             * If primarycompany is provided, then replace the existing linked companies with new set.
             */
            companiesTobeLinked.add(UserCompany.builder().inttraCompanyId(primaryCompanyies.get(0)).preferred(true).build());

        } else {
            /**
             * if primary company is not provided, then just add secondary companys to the existing list.
             */
            companiesTobeLinked.addAll(userClient.getLinkedCompaniesForUser(token, user));
        }
        companiesTobeLinked.addAll(secondaryCompanyList.stream()
                .map(inttraCompanyId -> UserCompany.builder()
                        .inttraCompanyId(inttraCompanyId)
                        .preferred(false).build())
                .collect(Collectors.toList()));
        if (!companiesTobeLinked.isEmpty()) {
            userClient.linkCompanies(token, companiesTobeLinked, user);
        }

        Set<UserRole> rolesToAdd = getRolesToAdd(token, user, roleList);
        rolesToAdd.addAll(userClient.getRolesForUserId(token, user.getUserId())); // Add existing roles.
        userClient.addRoles(token, user.getUserId(), rolesToAdd);
    }

    /**
     * Delete/Remove selections
     * @param token
     * @param currentUser
     * @param adminSelectionsEncoded
     * @param userId
     * @param useOptionsName
     * @param deprovisioningRequest
     */
    public void deleteSelections(String token,
                                 String currentUser,
                                 String adminSelectionsEncoded,
                                 String userId,
                                 boolean useOptionsName,
                                 DeprovisioningRequest deprovisioningRequest) {
        log.debug(String.format("Delete User Selections using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                        "useOptionsName: '%s', userId: '%s', deprovisioningRequest: '%s',", currentUser,
                adminSelectionsEncoded, useOptionsName, userId, getJsonString(deprovisioningRequest)));

        User user = validateAndGetUser(token, userId);
        List<String> roleList = getSelectionValuesForRoles(deprovisioningRequest.getSelections());

        List<UserRole> existingRoles = userClient.getRolesForUserId(token, user.getUserId());
        existingRoles.removeIf(role -> roleList.contains(role.getRole()));
        userClient.addRoles(token, user.getUserId(), existingRoles.stream().collect(Collectors.toSet()));

        List<String> primaryCompanies = getSelectionValuesForPrimaryCompany(deprovisioningRequest.getSelections());
        if (!primaryCompanies.isEmpty()) {
            throw new RuntimeException("Primary company cannot be removed, instead try updating. : " + primaryCompanies.get(0));
        }
        List<String> secondaryCompanyList = getSelectionValuesForSecondaryCompany(deprovisioningRequest.getSelections());
        List<UserCompany> existingCompanies = userClient.getLinkedCompaniesForUser(token, user);
        existingCompanies.removeIf(usercompany -> secondaryCompanyList.contains(usercompany.getInttraCompanyId()));
        userClient.linkCompanies(token, existingCompanies.stream().collect(Collectors.toSet()), user);
    }

    /**
     * Get UserSelections
     * @param token
     * @param currentUser
     * @param adminSelections
     * @param appRefId
     * @param userId
     * @return
     * @throws NotFoundException
     */
    public UserSelections getUserSelections(String token,
                                            String currentUser,
                                            String adminSelections,
                                            String appRefId,
                                            String userId) throws NotFoundException {
        log.debug(String.format("GetUserSelections using parameters - currentUser: '%s', adminSelections: '%s', " +
                "appRefId: '%s', userId: '%s',", currentUser, adminSelections, appRefId, userId));
        User user = validateAndGetUser(token, userId);
        // check if the user was created by UMS
        if (!createdByUMS(user)) {
            throw new NotFoundException("User was not created by UMS");
        }
        String workflowId = isAdminUser(user) ? getAdminWorkFlowId(workflows) : getUserWorkFlowId(workflows);
        UserSelection selection = UserSelection.builder()
                .appRefId(appRefId)
                .workflowId(workflowId)
                .attributes(optionsService.getUserAttributeSelectionsForUser(token, user))
                .build();
        return UserSelections.builder()
                .selections(Collections.singletonList(selection))
                .build();
    }

    private List<User> getUsersForPrimaryCompany(String primaryCompanyId, String token) {
        List<User> companyUsers = new ArrayList<>();
        if (primaryCompanyId == null || primaryCompanyId.equalsIgnoreCase(ALL_ENTITIES)) {
            for (String inttraCompanyId : getAllGlvParticipantCompanyId()) {
                companyUsers.addAll(userClient.getAllUsersForCompanyId(token, Integer.parseInt(inttraCompanyId)));
            }
        } else {
            companyUsers.addAll(userClient.getAllUsersForCompanyId(token, Integer.parseInt(primaryCompanyId)));
        }
        return companyUsers;
    }

    /**
     * Is user part of Admin group
     * @param user
     * @return
     */
    private boolean isAdminUser(User user) {
        Set<String> userRoles = new HashSet<>();
        if(user.getRoles() != null) {
            userRoles.addAll(user.getRoles());
        }
        if(user.getLegacyRoles() != null) {
            userRoles.addAll(user.getLegacyRoles());
        }
        return userRoles.stream().anyMatch(role -> ADMIN_ROLE_LIST.contains(role));
    }

    /**
     * Get Roles to add
     * @param token
     * @param user
     * @param roleList
     * @return
     */
    private Set<UserRole> getRolesToAdd(String token,
                                        User user,
                                        List<String> roleList) {
        List<UserRole> allRolesforUserCompany = userClient.getUserRolesForCompany(token, user.getCompanyId().toString());
        return allRolesforUserCompany.stream()
                .filter(role -> roleList.contains(role.getRole()))
                .collect(Collectors.toSet());
    }

    /**
     * Validate User.
     * @param token
     * @param userId
     * @return
     */
    private User validateAndGetUser(String token, String userId) {
        User user = userClient.getInttraUser(token, userId);
        if (user == null || user.getCompanyId() == null || user.getCompanyId() == 0) {
            throw new NotFoundException("given user not found, userId: " + userId);
        }
        return user;
    }

    private boolean createdByUMS(User user) {
        return IDP_PROVIDER_E2OPEN.equalsIgnoreCase(user.getIdpProvider());
    }

    /**
     *  Get InttraUser
     * @param userProvisioningRequest
     * @return
     */
    private User getInttraUser(String token, UserProvisioningRequest userProvisioningRequest, String userId) {
        UmsUser umsUser = userProvisioningRequest.getUser();

        if(userProvisioningRequest.getSelections() == null) {
            // for updates
            return  User.builder()
                    .firstName(umsUser.getFirstName())
                    .surName(umsUser.getLastName())
                    .emailAddress(umsUser.getEmail())
                    .preferredLanguage(umsUser.getPreferredLocale())
                    .idpProvider(IDP_PROVIDER_E2OPEN)
                    .loginName(userId)
                    .build();
        }

        // Get primary Company
        Integer primaryCompanyId = getPrimaryCompanyIdFromUserProvisioningRequest(userProvisioningRequest);

        // Get Secondary company
        Set<Integer> linkedCompanies = getLinkedCompaniesFromUserProvisioningRequest(token, primaryCompanyId.toString(), userProvisioningRequest);

        // Get Roles
        Set<String> userRolesFromRequest = getUserRolesFromUserProvisioningRequest(token, primaryCompanyId.toString(), userProvisioningRequest);
        List<UserRole> userRoleList = userClient.getUserRolesForCompany(token, primaryCompanyId.toString());
        Set<String> networkRoles = userRoleList.stream()
                .filter(Objects::nonNull)
                .filter(userRole -> NETWORK_ROLE_TYPE.equalsIgnoreCase(userRole.getType()))
                .filter(userRole -> userRolesFromRequest.contains(userRole.getRole()))
                .map(UserRole::getRole)
                .collect(Collectors.toSet());

        Set<String> legacyRoles = userRoleList.stream()
                .filter(Objects::nonNull)
                .filter(userRole -> LEGACY_ROLE_TYPE.equalsIgnoreCase(userRole.getType()))
                .filter(userRole -> userRolesFromRequest.contains(userRole.getRole()))
                .map(UserRole::getRole)
                .collect(Collectors.toSet());


        return User.builder()
                .firstName(umsUser.getFirstName())
                .surName(umsUser.getLastName())
                .emailAddress(umsUser.getEmail())
                .loginName(userId)
                .companyId(primaryCompanyId)
                .linkedCompanies(linkedCompanies)
                .roles(networkRoles)
                .legacyRoles(legacyRoles)
                .preferredLanguage(umsUser.getPreferredLocale())
                .idpProvider(IDP_PROVIDER_E2OPEN)
                .build();
    }

    private Integer getPrimaryCompanyIdFromUserProvisioningRequest(UserProvisioningRequest userProvisioningRequest) {
        // OptionsID and OptionName for Primary & Secondary Company Options is InttraCompanyId
        List<String> primaryCompanies = getSelectionValuesForPrimaryCompany(userProvisioningRequest.getSelections());
        if (primaryCompanies == null && primaryCompanies.isEmpty() && !tryIntParse(primaryCompanies.get(0))) {
            throw new RuntimeException("Primary companies in required for user creation.");
        }
        return Integer.parseInt(primaryCompanies.get(0));
    }

    private Set<Integer> getLinkedCompaniesFromUserProvisioningRequest(String token, String primaryCompanyId, UserProvisioningRequest userProvisioningRequest) {
        List<String> secondaryCompanies = getOptionValues(token, primaryCompanyId, AttributeIdValues.SecondaryCompany, userProvisioningRequest);
        if (secondaryCompanies.stream().filter(Objects::nonNull).anyMatch(companyId -> !tryIntParse(companyId))) {
            throw new RuntimeException("Invalid format for secondary company id");
        }
        return secondaryCompanies.stream()
                .filter(Objects::nonNull)
                .map(Integer::parseInt)
                .collect(Collectors.toSet());
    }

    private Set<String> getUserRolesFromUserProvisioningRequest(String token, String primaryCompanyId, UserProvisioningRequest userProvisioningRequest) {
        List<String> userRolesFromRequest = getOptionValues(token, primaryCompanyId, AttributeIdValues.Role, userProvisioningRequest);
        if (userRolesFromRequest == null || userRolesFromRequest.isEmpty()) {
            userRolesFromRequest = new ArrayList<>();
        }
        // Add Default Roles
        userRolesFromRequest.addAll(Arrays.asList(DEFAULT_USER_ROLE_NETWORK_USER, DEFAULT_USER_ROLE_OS_USER));
        return userRolesFromRequest.stream().collect(Collectors.toSet());
    }

    private List<String> getOptionValues(String token, String primaryCompanyId, AttributeIdValues attributeIdValues, UserProvisioningRequest userProvisioningRequest) {
        List<String> optionValuesFromRequest = parseSelectionsForAttributeId(userProvisioningRequest.getSelections(), attributeIdValues);
        if (optionValuesFromRequest != null && optionValuesFromRequest.contains(CONST_ALL_ENTITIES)) {
            Set<Option> optionsFromService = optionsService.getAllOptionsForAttributeId(token, ImmutableList.of(primaryCompanyId), attributeIdValues.getIdValue());
            optionValuesFromRequest = optionsFromService.stream()
                    .filter(Objects::nonNull)
                    .map(Option::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return optionValuesFromRequest != null ? optionValuesFromRequest : Collections.emptyList();
    }

    private List<String> getAllGlvParticipantCompanyId() {
        List<GLVParticipantModule> glvEnabledParticipantList = networkParticipantService.getAllActiveGLVParticipants();
        return glvEnabledParticipantList.stream()
                .map(GLVParticipantModule::getInttraCompanyId)
                .collect(Collectors.toList());
    }


}
