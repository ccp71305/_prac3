package com.inttra.mercury.ums.services;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selections;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForPrimaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForRoles;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForSecondaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;
import static com.inttra.mercury.ums.misc.Utils.getAdminWorkFlowId;
import static com.inttra.mercury.ums.misc.Utils.getUserWorkFlowId;

/**
 * Service for Users.
 */
@Slf4j
public class UserService {

    private final String IDP_PROVIDER = "E2OPEN";
    private final List<String> ADMIN_ROLE_LIST = Arrays.asList("NETWORK_ADMIN", "COMPANY_USER_ADMIN");
    private UserClient userClient;
    private Workflows workflows;
    private OptionsService optionsService;

    @Inject
    public UserService(UserClient userClient, WorkflowService workflowService, OptionsService optionsService) {
        this.userClient = userClient;
        this.workflows = workflowService.getWorkflows();
        this.optionsService = optionsService;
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
        User adminUser = validateAndGetUser(token, currentUser);
        List<User> managedUsers = userClient.getAllUsersForCompanyId(token, adminUser.getCompanyId());
        List<String> adminselectionCompanyIds = new ArrayList<>();

        if (!Strings.isNullOrEmpty(adminSelectionsEncoded)) {
            Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
            adminselectionCompanyIds.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.PrimaryCompany));
            adminselectionCompanyIds.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.SecondaryCompany));
        }
        Stream<User> resultUsersStream = managedUsers.stream();
        if (!adminselectionCompanyIds.isEmpty()) {
            resultUsersStream.filter(Objects::nonNull)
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
        validateAndGetUser(token, currentUser);
        validateAndGetUser(token, userId);
        userClient.createUser(token, getInttraUser(userProvisioningRequest));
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
        validateAndGetUser(token, currentUser);
        validateAndGetUser(token, userId);
        userClient.updateUser(token, getInttraUser(userProvisioningRequest));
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
        validateAndGetUser(token, currentUser);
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
        validateAndGetUser(token, currentUser);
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
        validateAndGetUser(token, currentUser);
        User user = validateAndGetUser(token, userId);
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

    /**
     * Is user part of Admin group
     * @param user
     * @return
     */
    private boolean isAdminUser(User user) {
        Set<String> userRoles = user.getRoles();
        userRoles.addAll(user.getLegacyRoles());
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

    /**
     *  Get InttraUser
     * @param userProvisioningRequest
     * @return
     */
    private User getInttraUser(UserProvisioningRequest userProvisioningRequest) {
        UmsUser umsUser = userProvisioningRequest.getUser();
        // OptionsID and OptionName for Primary & Secondary Company Options is InttraCompanyId
        Integer primaryCompanyId = userProvisioningRequest.getSelections() == null ? null :
                Integer.parseInt(getSingleAttributeValue(userProvisioningRequest.getSelections(), AttributeIdValues.PrimaryCompany));
        Set<String> secondaryCompanies = getAttributeValues(userProvisioningRequest.getSelections(), AttributeIdValues.SecondaryCompany);
        Set<Integer> linkedCompanies = secondaryCompanies.stream().filter(Objects::nonNull)
                .map(Integer::parseInt).collect(Collectors.toSet());
        return User.builder()
                .firstName(umsUser.getFirstName())
                .surName(umsUser.getLastName())
                .emailAddress(umsUser.getEmail())
                .loginName(umsUser.getEmail())
                .companyId(primaryCompanyId)
                .linkedCompanies(linkedCompanies)
                .roles(getAttributeValues(userProvisioningRequest.getSelections(), AttributeIdValues.Role))
                .preferredLanguage(umsUser.getPreferredLocale())
                .idpProvider(IDP_PROVIDER)
                .build();
    }

    /**
     * Get first available value in Selections for a give attributevalue
     * @param selections
     * @param attributeIdValue
     * @return
     */
    private String getSingleAttributeValue(Selections selections, AttributeIdValues attributeIdValue) {
        Set<String> selectionAttributeValues = getAttributeValues(selections, attributeIdValue);
        return !selectionAttributeValues.isEmpty() ? selectionAttributeValues.toArray()[0].toString() : null;
    }

    /**
     * Get Attribute values.
     * @param selections
     * @param attributeIdValue
     * @return
     */
    private Set<String> getAttributeValues(Selections selections, AttributeIdValues attributeIdValue) {
        if (selections != null) {
            return selections.stream()
                    .map(selection -> selection.getAttributes())
                    .flatMap(Set::stream)
                    .filter(attributeSelection -> attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                    .filter(Objects::nonNull)
                    .map(AttributeSelection::getOptions)
                    .flatMap(Set::stream)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }
}
