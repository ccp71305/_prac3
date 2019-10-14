package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.ums.model.AttributeIdValues;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Option;
import com.inttra.mercury.ums.model.Selections;
import com.inttra.mercury.ums.model.UserRole;
import com.inttra.mercury.ums.services.client.roles.RolesClient;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;

public class RoleOptionsBuilder extends OptionsBuilder {

    private RolesClient rolesClient;

    @Inject
    public RoleOptionsBuilder(RolesClient rolesClient) {
        this.rolesClient = rolesClient;
    }

    @Override
    protected String getFormat() {
        return Format.MultiValued.getIdValue();
    }

    @Override
    protected List<Option> buildOptionList(Selections adminSelections, Selections previousSelections, boolean isAdmin) {
        List<String> adminSelectionList = new ArrayList<>();
        if(isAdmin) {
            adminSelectionList.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.SecondaryCompany));
        }
        List<String> previousSelectionCompanyList = parseSelectionsForAttributeId(adminSelections, AttributeIdValues.PrimaryCompany);
        Set<UserRole> userRoleSet = new HashSet<>();
        for (String primaryCompanyId : previousSelectionCompanyList) {
            userRoleSet.addAll(rolesClient.getUserRoles(primaryCompanyId));
        }
        List<UserRole> filteredUserRoles = new ArrayList<>();
        if(adminSelectionList.isEmpty()) {
            filteredUserRoles.addAll(userRoleSet);
        } else {
            filteredUserRoles.addAll(userRoleSet.stream()
                    .filter(userRole ->  adminSelectionList.contains(userRole.getUserId()))
                    .collect(Collectors.toList()));
        }
        return filteredUserRoles.stream()
                .filter(Objects::nonNull)
                .map(userRole -> Option.builder()
                        .id(String.valueOf(userRole.getUserId()))
                        .name(userRole.getName())
                        .description(userRole.getDescription())
                        .build())
                .collect(Collectors.toList());
    }
}
