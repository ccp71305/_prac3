package com.inttra.mercury.ums.services;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.InttraPrincipal;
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
import com.inttra.mercury.ums.model.user.ProvisioningModificationRequest;
import com.inttra.mercury.ums.model.user.UserAttributeSelection;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.client.UserClient;
import com.inttra.mercury.user.persistence.mercury.model.OfacStatusType;
import com.inttra.mercury.user.service.UserService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.ums.misc.Constants.E2OPEN_IDP_PROVIDER_NAMES;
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
public class UserMgmtService {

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
    private UserService mercuryUserService;

    @Inject
    public UserMgmtService(UserClient userClient, WorkflowService workflowService,
                           OptionsService optionsService, NetworkParticipantService networkParticipantService,
                           UserService mercuryUserService) {
        this.userClient = userClient;
        this.workflows = workflowService.getWorkflows();
        this.optionsService = optionsService;
        this.networkParticipantService = networkParticipantService;
        this.mercuryUserService = mercuryUserService;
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
    public void addUser(InttraPrincipal inttraPrincipal,
                        String token,
                        String currentUser,
                        String adminSelectionEncoded,
                        boolean useOptionsName,
                        String userId,
                        UserProvisioningRequest userProvisioningRequest) {
        log.info(String.format("AddUser using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                "useOptionsName: '%s', userId: '%s', userProvisionRequest: '%s',", currentUser,
                adminSelectionEncoded, useOptionsName, userId, getJsonString(userProvisioningRequest)));
        try {
            User createdUser = mercuryUserService.createSSOUser(inttraPrincipal, getInttraUser(token, userProvisioningRequest, userId), token);
            if(OfacStatusType.OFAC_CHECK_ERROR.name().equalsIgnoreCase(createdUser.getUserOfacStatus())) {
                // remove user as OFAC check Errored Out.
                mercuryUserService.removeUser(createdUser.getUserId());
                throw new ProcessingException("Error during RPS check. User creation rolledback for user : " + userId);
            }
        } catch (Exception ex) {
            log.error("Exception occured during creating SSO user: ", ex);
            throw ex;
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
        log.info(String.format("Update userprofile using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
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

        log.info(String.format("Add new UserSelections using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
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
        log.info(String.format("Delete User Selections using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                        "useOptionsName: '%s', userId: '%s', deprovisioningRequest: '%s',", currentUser,
                adminSelectionsEncoded, useOptionsName, userId, getJsonString(deprovisioningRequest)));

        User user = validateAndGetUser(token, userId);

        /*
         INTTRA app in UMS does not support multiple selections,
         hence removing selections is as good as removing user from the app.
         If selections is added again (in future), user will be freshly created in App.
         */
        userClient.removeUser(token, user.getUserId());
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
        log.info(String.format("GetUserSelections using parameters - currentUser: '%s', adminSelections: '%s', " +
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


    public void modifySelection(String token, String currentUser, String adminSelections, Boolean useOptName, String userLoginName,InttraPrincipal loggedInUser, ProvisioningModificationRequest provisioningModificationRequest) {

        //logging
        log.info(String.format("Add new ProvisioningModificationRequest using parameters: currentUser: '%s', adminSelectionsEncoded: '%s', " +
                        "useOptionsName: '%s', userId: '%s', ModificationRequest: '%s',", currentUser,
                adminSelections, useOptName, userLoginName, getJsonString(provisioningModificationRequest)));

        //getting User details from db based on UserLoginName
        User currentUserObjFromDb = validateAndGetUser(token, userLoginName);

        //getting new user
        User newUserSelectionFromRequest = getInttraUser(token, provisioningModificationRequest.getNewSelections().get(0), userLoginName, currentUserObjFromDb);

        //checking for the Primary company Updates
        if (!newUserSelectionFromRequest.getCompanyId().equals(currentUserObjFromDb.getCompanyId())) {
            throw new ForbiddenException("Primary Company updates are not allowed.");
        }
        //Check for the linked companies

        else {
            mercuryUserService.updateUser(loggedInUser,currentUserObjFromDb.getUserId(),newUserSelectionFromRequest);
        }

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

    //getting primary company id from user selection
    private Integer getPrimaryCompanyIdFromUserSelection(UserSelection userSelection) {
        // Use the new safe method instead of casting
        List<String> primaryCompanies = getPrimaryCompanyValuesFromUserSelection(userSelection);
        if (primaryCompanies == null || primaryCompanies.isEmpty() || !tryIntParse(primaryCompanies.get(0))) {
            throw new BadRequestException("Primary companies are required for user creation.");
        }
        return Integer.parseInt(primaryCompanies.get(0));
    }

    //getting linked companies from the selection
    private Set<Integer> getLinkedCompaniesFromUserSelection(String token, String primaryCompanyId, UserSelection userSelection) {
        List<String> secondaryCompanies = getOptionValuesFromUserSelection(userSelection, AttributeIdValues.SecondaryCompany);
        if (secondaryCompanies.stream().filter(Objects::nonNull).anyMatch(companyId -> !tryIntParse(companyId))) {
            throw new BadRequestException("Invalid format for secondary company id");
        }
        return secondaryCompanies.stream()
                .filter(Objects::nonNull)
                .map(Integer::parseInt)
                .collect(Collectors.toSet());
    }

    //getting optionValues
    private List<String> getOptionValues(String token, String primaryCompanyId, AttributeIdValues attributeIdValues, UserSelection userSelection) {
        List<String> optionValuesFromRequest = getOptionValuesFromUserSelection(userSelection, attributeIdValues);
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

    //getting roles form db for the selection
    private Set<String> getUserRolesFromUserSelection(String token, String primaryCompanyId, UserSelection userSelection) {
        List<String> userRolesFromRequest = getOptionValuesFromUserSelection(userSelection, AttributeIdValues.Role);
        if (userRolesFromRequest == null || userRolesFromRequest.isEmpty()) {
            userRolesFromRequest = new ArrayList<>();
        }
        // Add Default Roles
        userRolesFromRequest.addAll(Arrays.asList(DEFAULT_USER_ROLE_NETWORK_USER, DEFAULT_USER_ROLE_OS_USER));
        return userRolesFromRequest.stream().collect(Collectors.toSet());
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
        return E2OPEN_IDP_PROVIDER_NAMES.stream().anyMatch(idpProviderName -> idpProviderName.equalsIgnoreCase(user.getIdpProvider()));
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

    //getting inttra user with current user
    private User getInttraUser(String token, UserSelection userselection, String userId, User currentUser) {
        if (userselection == null) {
            throw new BadRequestException("User Selection cannot be null");
        }
        // Get primary Company
        Integer primaryCompanyId = getPrimaryCompanyIdFromUserSelection(userselection);
        // Get Secondary company
        Set<Integer> linkedCompanies = getLinkedCompaniesFromUserSelection(token, primaryCompanyId.toString(), userselection);

        // Get Roles
        Set<String> userRolesFromRequest = getUserRolesFromUserSelection(token, primaryCompanyId.toString(), userselection);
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
                .firstName(currentUser.getFirstName())
                .surName(currentUser.getSurName())
                .emailAddress(currentUser.getEmailAddress())
                .loginName(userId)
                .legacyUserId(currentUser.getLegacyUserId())
                .companyId(primaryCompanyId)
                .linkedCompanies(linkedCompanies)
                .roles(networkRoles)
                .legacyRoles(legacyRoles)
                .preferredLanguage(currentUser.getPreferredLanguage())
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

    // New method to extract primary company values from UserSelection
    private List<String> getPrimaryCompanyValuesFromUserSelection(UserSelection userSelection) {
        if (userSelection == null || userSelection.getAttributes() == null) {
            return Collections.emptyList();
        }

        return userSelection.getAttributes().stream()
                .filter(Objects::nonNull)
                .filter(attr -> "primaryCompany".equals(attr.getAttributeId()))
                .map(UserAttributeSelection::getOptions)
                .filter(Objects::nonNull)
                .flatMap(options -> options.stream())
                .filter(Objects::nonNull)
                .map(Option::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // New method to extract option values from UserSelection for any attribute
    private List<String> getOptionValuesFromUserSelection(UserSelection userSelection, AttributeIdValues attributeIdValues) {
        if (userSelection == null || userSelection.getAttributes() == null || attributeIdValues == null) {
            return Collections.emptyList();
        }

        return userSelection.getAttributes().stream()
                .filter(Objects::nonNull)
                .filter(attr -> attributeIdValues.getIdValue().equals(attr.getAttributeId()))
                .map(UserAttributeSelection::getOptions)
                .filter(Objects::nonNull)
                .flatMap(options -> options.stream())
                .filter(Objects::nonNull)
                .map(Option::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // New method to get primary company ID from UserSelection without casting
    private Integer getPrimaryCompanyIdFromUserSelectionNew(UserSelection userSelection) {
        List<String> primaryCompanies = getPrimaryCompanyValuesFromUserSelection(userSelection);
        if (primaryCompanies == null || primaryCompanies.isEmpty() || !tryIntParse(primaryCompanies.get(0))) {
            throw new BadRequestException("Primary companies are required for user creation.");
        }
        return Integer.parseInt(primaryCompanies.get(0));
    }

    private List<String> getAllGlvParticipantCompanyId() {
        List<GLVParticipantModule> glvEnabledParticipantList = networkParticipantService.getAllActiveGLVParticipants();
        return glvEnabledParticipantList.stream()
                .map(GLVParticipantModule::getInttraCompanyId)
                .collect(Collectors.toList());
    }


}
