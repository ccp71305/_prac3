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
import com.inttra.mercury.ums.services.client.roles.RolesClient;
import com.inttra.mercury.ums.services.client.user.UserClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValueForPrimaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForRoles;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForSecondayCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;
import static com.inttra.mercury.ums.misc.Utils.getAdminWorkFlowId;
import static com.inttra.mercury.ums.misc.Utils.getUserWorkFlowId;

@Slf4j
public class UserService {

    private final String IDP_PROVIDER = "E2OPEN";
    private final List<String> ADMIN_ROLE_LIST = Arrays.asList("NETWORK_ADMIN", "COMPANY_USER_ADMIN");

    private UserClient userClient;
    private RolesClient rolesClient;
    private Workflows workflows;
    private OptionsService optionsService;

    @Inject
    public UserService(UserClient userClient, RolesClient rolesClient, WorkflowService workflowService, OptionsService optionsService) {
        this.userClient = userClient;
        this.workflows = workflowService.getWorkflows();
        this.optionsService = optionsService;
    }


    public Users getAllManagedUsers(String ivUser, String currentUser, String adminSelectionsEncoded, String appRefId) {
        User adminUser = validateAndGetUser(currentUser);
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("inttraCompanyId", Collections.singletonList(adminUser.getCompanyId().toString()));

        List<User> managedUsers = userClient.getAllUsers(params);
        List<String> adminselectionCompanyIds = new ArrayList<>();

        if(!Strings.isNullOrEmpty(adminSelectionsEncoded)) {
            Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
            adminselectionCompanyIds.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.PrimaryCompany));
            adminselectionCompanyIds.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.SecondaryCompany));
        }
        Stream<User> resultUsersStream = managedUsers.stream();
        if(!adminselectionCompanyIds.isEmpty()) {
            resultUsersStream.filter(Objects::nonNull)
                    .filter(user -> adminselectionCompanyIds.contains(user.getCompanyId().toString()));
        }

        return Users.builder()
                .users(resultUsersStream
                        .filter(Objects::nonNull)
                        .map(User::getLoginName)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList()))
                .build();
    }

    public void addUser(String ivUser, String currentUser, String adminSelectionEncoded, String appRefId, boolean useOptionsName,  String userId, UserProvisioningRequest userProvisioningRequest) {
        validateAndGetUser(currentUser);
        validateAndGetUser(userId);
        userClient.createUser(getInttraUser(userProvisioningRequest));
    }

    public void updateUserProfile(String ivUser, String currentUser, String adminSelectionEncoded, String appRefId, boolean useOptionsName,  String userId, UserProvisioningRequest userProvisioningRequest) {
        validateAndGetUser(currentUser);
        validateAndGetUser(userId);
        userClient.updateUser(getInttraUser(userProvisioningRequest));
    }

    public void addNewSelections(String ivUser, String currentUser, String adminSelectionsEncoded, String userId, boolean useOptionsName, ProvisioningRequest provisioningRequest) {
        validateAndGetUser(currentUser);
        User user = validateAndGetUser(userId);
        List<UserCompany> companiesTobeLinked = new ArrayList<>();
        String primaryCompany = getSelectionValueForPrimaryCompany(provisioningRequest.getSelections());
        List<String> secondaryCompanyList = getSelectionValuesForSecondayCompany(provisioningRequest.getSelections());
        List<String> roleList = getSelectionValuesForRoles(provisioningRequest.getSelections());
        if(!Strings.isNullOrEmpty(primaryCompany)) {
            /**
             * If primarycompany is provided, then replace the existing linked companies with new set.
             */
            companiesTobeLinked.add(UserCompany.builder().inttraCompanyId(primaryCompany).preferred(true).build());

        } else {
            /**
             * if primary company is not provided, then just add secondary companys to the existing list.
             */
            companiesTobeLinked.addAll(userClient.getLinkedCompaniesForUser(user));
        }
        companiesTobeLinked.addAll(secondaryCompanyList.stream()
                .map(inttraCompanyId -> UserCompany.builder()
                        .inttraCompanyId(inttraCompanyId)
                        .preferred(false).build())
                .collect(Collectors.toList()));

        if(!companiesTobeLinked.isEmpty()) {
            userClient.linkCompanies(companiesTobeLinked, user);
        }

        List<UserRole> rolesToAdd = getRolesToAdd(user, roleList);
        rolesToAdd.addAll(rolesClient.getRolesForUserId(user.getUserId())); // Add existing roles.
        rolesClient.addRoles(user.getUserId(),rolesToAdd);
    }

    public void deleteSelections(String ivUser, String currentUser, String adminSelectionsEncoded, String userId, boolean useOptionsName, DeprovisioningRequest deprovisioningRequest) {
        validateAndGetUser(currentUser);
        User user = validateAndGetUser(userId);
        List<String> roleList = getSelectionValuesForRoles(deprovisioningRequest.getSelections());

        List<UserRole> existingRoles = rolesClient.getRolesForUserId(user.getUserId());
        existingRoles.removeIf(role -> roleList.contains(role.getRole()));
        rolesClient.addRoles(user.getUserId(), existingRoles);

        String primaryCompany = getSelectionValueForPrimaryCompany(deprovisioningRequest.getSelections());
        if(!Strings.isNullOrEmpty(primaryCompany)) {
            throw new RuntimeException("Primary company cannot be removed, instead try updating. : "+ primaryCompany);
        }
        List<String> secondaryCompanyList = getSelectionValuesForSecondayCompany(deprovisioningRequest.getSelections());

        List<UserCompany> existingCompanies = userClient.getLinkedCompaniesForUser(user);
        existingCompanies.removeIf(usercompany -> secondaryCompanyList.contains(usercompany.getInttraCompanyId()));
        userClient.linkCompanies(existingCompanies, user);
    }

    public UserSelections getUserSelections(String ivUser, String currentUser, String adminSelections, String appRefId, String userId) throws NotFoundException {
        validateAndGetUser(currentUser);
        User user = validateAndGetUser(userId);
        String workflowId = isAdminUser(user) ? getAdminWorkFlowId(workflows) : getUserWorkFlowId(workflows);
        UserSelection selection = UserSelection.builder().appRefId(appRefId).workflowId(workflowId).attributes(optionsService.getUserAttributeSelectionsForUser(user)).build();
        return UserSelections.builder().selections(Collections.singletonList(selection)).build();
    }

    private boolean isAdminUser(User user) {
        Set<String> userRoles = user.getRoles();
        userRoles.addAll(user.getLegacyRoles());
        return userRoles.stream().anyMatch(role -> ADMIN_ROLE_LIST.contains(role));
    }

    private List<UserRole> getRolesToAdd(User user, List<String> roleList) {
        List<UserRole> allRolesforUserCompany = rolesClient.getUserRolesForCompany(user.getCompanyId().toString());
        return allRolesforUserCompany.stream().filter(role -> roleList.contains(role.getRole())).collect(Collectors.toList());
    }


    private User validateAndGetUser(String userId) {
        User user = userClient.getInttraUser(userId);
        if(user == null || user.getCompanyId() == null || user.getCompanyId() == 0) {
            throw new NotFoundException("given user not found, userId: " + userId);
        }
        return user;
    }



    private User getInttraUser(UserProvisioningRequest userProvisioningRequest) {
        UmsUser umsUser = userProvisioningRequest.getUser();

        // OptionsID and OptionName for Primary & Secondary Company Options is InttraCompanyId
        Integer primaryCompanyId = userProvisioningRequest.getSelections() == null ? null : Integer.parseInt(getSingleAttributeValue(userProvisioningRequest.getSelections(), AttributeIdValues.PrimaryCompany));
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

    private String getSingleAttributeValue(Selections selections, AttributeIdValues attributeIdValue) {
        Set<String> selectionAttributeValues = getAttributeValues(selections, attributeIdValue);
        return !selectionAttributeValues.isEmpty() ? selectionAttributeValues.toArray()[0].toString(): null;
    }

    private Set<String> getAttributeValues(Selections selections, AttributeIdValues attributeIdValue) {
        if(selections != null) {
            return selections.stream().map(selection -> selection.getAttributes())
                    .flatMap(List::stream).filter(attributeSelection ->  attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                    .filter(Objects::nonNull)
                    .map(AttributeSelection::getOptions)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }
}
