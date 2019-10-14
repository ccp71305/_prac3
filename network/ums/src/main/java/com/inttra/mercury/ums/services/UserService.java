package com.inttra.mercury.ums.services;

import com.google.common.base.Strings;
import com.inttra.mercury.ums.model.AttributeIdValues;
import com.inttra.mercury.ums.model.AttributeSelection;
import com.inttra.mercury.ums.model.InttraUser;
import com.inttra.mercury.ums.model.Selections;
import com.inttra.mercury.ums.model.UmsUser;
import com.inttra.mercury.ums.model.UserProvisioningRequest;
import com.inttra.mercury.ums.model.UserSelections;
import com.inttra.mercury.ums.services.client.user.UserClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;

@Slf4j
public class UserService {

    private UserClient userClient;

    @Inject
    public UserService(UserClient userClient) {
        this.userClient = userClient;
    }


    public List<String> getAllUsers(String ivUser, String currentUser, String adminSelectionsEncoded, String appRefId) {
        InttraUser adminUser = userClient.getInttraUser(currentUser);
        if(adminUser == null || adminUser.getCompanyId() == null || adminUser.getCompanyId() == 0) {
            throw new RuntimeException("Current admin user not found");
        }

        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("inttraCompanyId", Collections.singletonList(adminUser.getCompanyId().toString()));

        List<InttraUser> managedUsers = userClient.getAllUsers(params);
        List<String> adminselectionCompanyIds = new ArrayList<>();

        if(!Strings.isNullOrEmpty(adminSelectionsEncoded)) {
            Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
            adminselectionCompanyIds.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.PrimaryCompany));
            adminselectionCompanyIds.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.SecondaryCompany));
        }
        Stream<InttraUser> resultUsersStream = managedUsers.stream();
        if(!adminselectionCompanyIds.isEmpty()) {
            resultUsersStream.filter(Objects::nonNull)
                    .filter(user -> adminselectionCompanyIds.contains(user.getCompanyId().toString()));
        }
        return resultUsersStream
                .filter(Objects::nonNull)
                .map(InttraUser::getLoginName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

    }

    public UserSelections getUserSelections(String ivUser, String currentUser, String adminSelectionsEncoded, String appRefId, String userId) {
        InttraUser adminUser = userClient.getInttraUser(currentUser);
        if(adminUser == null || adminUser.getCompanyId() == null || adminUser.getCompanyId() == 0) {
            throw new RuntimeException("Current admin user not found");
        }

        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("inttraCompanyId", Collections.singletonList(adminUser.getCompanyId().toString()));
        params.put("login", Collections.singletonList(userId));
        List<InttraUser> managedUsers = userClient.getAllUsers(params);
        if(managedUsers.isEmpty()) {
            throw new RuntimeException("User not found for userid : " + userId);
        }

        InttraUser inttraUser =  managedUsers.get(0);

        return null;


    }


    public void addUser(UserProvisioningRequest userProvisioningRequest, String useOptionsName, String ivUser, String currentUser, String adminSelectionEncoded, String appRefId, String userId) {
        InttraUser adminUser = userClient.getInttraUser(currentUser);
        if(adminUser == null || adminUser.getCompanyId() == null || adminUser.getCompanyId() == 0) {
            throw new RuntimeException("Current admin user not found");
        }
        userClient.createUser(getInttraUser(userProvisioningRequest));
    }



    private InttraUser getInttraUser(UserProvisioningRequest userProvisioningRequest) {
        UmsUser umsUser = userProvisioningRequest.getUser();
        Integer primaryCompanyId = Integer.parseInt(getSingleAttributeValue(userProvisioningRequest.getSelections(), AttributeIdValues.PrimaryCompany));
        List<String> secandaryCompanies = getAttributeValues(userProvisioningRequest.getSelections(), AttributeIdValues.SecondaryCompany);
        List<Integer> linkedCompanies = secandaryCompanies.stream().filter(Objects::nonNull)
                .map(Integer::parseInt).collect(Collectors.toList());
        return InttraUser.builder()
                .firstName(umsUser.getFirstName())
                .surName(umsUser.getLastName())
                .emailAddress(umsUser.getEmail())
                .loginName(umsUser.getEmail())
                .companyId(primaryCompanyId)
                .linkedCompanies(linkedCompanies)
                .roles(getAttributeValues(userProvisioningRequest.getSelections(), AttributeIdValues.Role))
                .preferredLanguage(umsUser.getPreferredLocale())
                .build();
    }

    private String getSingleAttributeValue(Selections selections, AttributeIdValues attributeIdValue) {
        List<String> selectionAttributeValues = getAttributeValues(selections, attributeIdValue);
        return !selectionAttributeValues.isEmpty() ? selectionAttributeValues.get(0) : null;
    }

    private List<String> getAttributeValues(Selections selections, AttributeIdValues attributeIdValue) {
        if(selections != null) {
            return selections.stream().map(selection -> selection.getAttributes())
                    .flatMap(List::stream).filter(attributeSelection ->  attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                    .filter(Objects::nonNull)
                    .map(AttributeSelection::getOptions)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

}
