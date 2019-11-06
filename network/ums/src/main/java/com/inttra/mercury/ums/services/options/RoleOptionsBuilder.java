package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.UserClient;

import javax.inject.Inject;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForPrimaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForRoles;

public class RoleOptionsBuilder extends OptionsBuilder {

    private UserClient userClient;

    @Inject
    public RoleOptionsBuilder(UserClient userClient) {
        this.userClient = userClient;
    }

    /**
     *  Get Format for Role Option
     * @return
     */
    @Override
    protected String getFormat(boolean isAdminWorkFlow) {
        return Format.MultiValued.getIdValue();
    }

    /**
     * Build OptionList
     * @param token
     * @param adminSelections
     * @param previousSelections
     * @return List of Options
     */
    @Override
    public Set<Option> buildOptionList(String token, Selection adminSelections, Selections previousSelections) {
        List<String> adminSelectionList = getSelectionValuesForRoles(adminSelections);
        List<String> previousSelectionCompanyList = getSelectionValuesForPrimaryCompany(previousSelections);
        Set<UserRole> userRoleSet =previousSelectionCompanyList.stream()
                .map(primartCompanyId -> userClient.getUserRolesForCompany(token, primartCompanyId))
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if(adminSelectionList != null && !adminSelectionList.isEmpty() && !adminSelectionList.contains(CONST_ALL_ENTITIES)) {
            userRoleSet = userRoleSet.stream()
                    .filter(userRole -> adminSelectionList.contains(userRole.getRole()))
                    .collect(Collectors.toSet());
        }
        return userRoleSet.stream()
                .filter(Objects::nonNull)
                .map(userRole -> Option.builder()
                        .id(userRole.getRole())
                        .name(userRole.getName())
                        .description(userRole.getDescription())
                        .build())
                .collect(Collectors.toSet());
    }

    /**
     * Get Options for User.
     * @param token
     * @param user
     * @return Set of Options
     */
    @Override
    public Set<Option> getOptionForUser(String token, User user) {
        List<UserRole> companyRoles = userClient.getUserRolesForCompany(token, user.getCompanyId().toString());
        Set<String> roles = new HashSet<>();
        if(user.getRoles() != null) {
            roles.addAll(user.getRoles());
        }
        if(user.getLegacyRoles() != null) {
            roles.addAll(user.getLegacyRoles());
        }
        Set<UserRole> userRoles = companyRoles.stream().filter(role -> roles.contains(role.getRole())).collect(Collectors.toSet());
        return userRoles.stream()
                .map(userRole -> Option.builder()
                        .id(userRole.getRole())
                        .name(userRole.getName())
                        .description(userRole.getDescription())
                        .build())
                .collect(Collectors.toSet());
    }
}
