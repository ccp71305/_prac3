package com.inttra.mercury.ums.services;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.ProvisioningRequest;
import com.inttra.mercury.ums.model.user.UmsUser;
import com.inttra.mercury.ums.model.user.UserProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserSelections;
import com.inttra.mercury.ums.services.client.user.UserClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;

@Slf4j
public class UserService {

    private final String IDP_PROVIDER = "E2OPEN";

    private UserClient userClient;
    private WorkflowService workflowService;
    private OptionsService optionsService;

    @Inject
    public UserService(UserClient userClient, WorkflowService workflowService, OptionsService optionsService) {
        this.userClient = userClient;
        this.workflowService = workflowService;
        this.optionsService = optionsService;
    }


    public List<String> getAllUsers(String ivUser, String currentUser, String adminSelectionsEncoded, String appRefId) {
        User adminUser = validateAndGetCurrentUser(currentUser);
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
        return resultUsersStream
                .filter(Objects::nonNull)
                .map(User::getLoginName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

    }

    public UserSelections getUserSelections(String ivUser, String currentUser, String adminSelectionsEncoded, String appRefId, String userId) {
        User adminUser = validateAndGetCurrentUser(currentUser);
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("inttraCompanyId", Collections.singletonList(adminUser.getCompanyId().toString()));
        params.put("login", Collections.singletonList(userId));
        List<User> managedUsers = userClient.getAllUsers(params);
        if(managedUsers.isEmpty()) {
            throw new RuntimeException("User not found for userid : " + userId);
        }

        User inttraUser =  managedUsers.get(0);

        return null;
    }


    public void addUser(String ivUser, String currentUser, String adminSelectionEncoded, String appRefId, boolean useOptionsName,  String userId, UserProvisioningRequest userProvisioningRequest) {
        validateAndGetCurrentUser(currentUser);
        if(isUserPresent(userId)) {
            throw new RuntimeException("UserId is already taken. " + userId);
        }
        userClient.createUser(getInttraUser(userProvisioningRequest));
    }

    public void updateUserProfile(UserProvisioningRequest userProvisioningRequest, String useOptionsName, String ivUser, String currentUser, String adminSelectionEncoded, String appRefId, String userId) {
        validateAndGetCurrentUser(currentUser);
        if(!isUserPresent(userId)) {
            throw new RuntimeException("No user found with userid: " + userId);
        }
        userClient.updateUser(getInttraUser(userProvisioningRequest));
    }

    public void updateSelections(String ivUser, String currentUser, String adminSelectionsEncoded, String userId, boolean useOptionsName, ProvisioningRequest provisioningRequest) {
        User adminUser = validateAndGetCurrentUser(currentUser);
        if(!isUserPresent(userId)) {
            throw new RuntimeException("No user found with userid: " + userId);
        }
        provisioningRequest.getSelections().stream().map(Selection::getAttributes)
    }

    private boolean isUserPresent(String userId) {
        User user = userClient.getInttraUser(userId);
        return user != null;
    }

    private User validateAndGetCurrentUser(String currentUser) {
        User adminUser = userClient.getInttraUser(currentUser);
        if(adminUser == null || adminUser.getCompanyId() == null || adminUser.getCompanyId() == 0) {
            throw new RuntimeException("Current admin user not found");
        }
        return adminUser;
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
