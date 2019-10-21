package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.user.UserClient;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;

public class RoleOptionsBuilder extends OptionsBuilder {

    private UserClient userClient;

    @Inject
    public RoleOptionsBuilder(UserClient userClient) {
        this.userClient = userClient;
    }

    @Override
    protected String getFormat() {
        return Format.MultiValued.getIdValue();
    }

    @Override
    public List<Option> buildOptionList(String token, Selections adminSelections, Selections previousSelections, boolean isAdmin) {
        List<String> adminSelectionList = new ArrayList<>();
        if(isAdmin) {
            adminSelectionList.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.Role));
        }
        List<String> previousSelectionCompanyList = parseSelectionsForAttributeId(previousSelections, AttributeIdValues.PrimaryCompany);
        Set<UserRole> userRoleSet = new HashSet<>();
        for (String primaryCompanyId : previousSelectionCompanyList) {
            userRoleSet.addAll(userClient.getUserRolesForCompany(token, primaryCompanyId));
        }
        List<UserRole> filteredUserRoles = new ArrayList<>();
        if(adminSelectionList.isEmpty()) {
            filteredUserRoles.addAll(userRoleSet);
        } else {
            filteredUserRoles.addAll(userRoleSet.stream()
                    .filter(userRole ->  adminSelectionList.contains(userRole.getRole()))
                    .collect(Collectors.toList()));
        }
        return filteredUserRoles.stream()
                .filter(Objects::nonNull)
                .map(userRole -> Option.builder()
                        .id(userRole.getRole())
                        .name(userRole.getName())
                        .description(userRole.getDescription())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<Option> getOptionForUser(String token, User user) {
        List<UserRole> companyRoles = userClient.getUserRolesForCompany(token, user.getCompanyId().toString());
        Set<String> roles = user.getRoles();
        roles.addAll(user.getLegacyRoles());
        Set<UserRole> userRoles = companyRoles.stream().filter(role -> roles.contains(role.getRole())).collect(Collectors.toSet());
        return userRoles.stream()
                .map(userRole -> Option.builder()
                        .id(userRole.getRole())
                        .name(userRole.getName())
                        .description(userRole.getDescription())
                        .build())
                .collect(Collectors.toList());
    }
}
