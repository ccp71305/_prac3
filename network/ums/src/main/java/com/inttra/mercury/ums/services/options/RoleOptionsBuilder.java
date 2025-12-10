package com.inttra.mercury.ums.services.options;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.UserClient;

import jakarta.inject.Inject;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.TreeSet;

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
    public Set<Option> buildOptionList(String token, Selection adminSelections, Selections previousSelections, Integer limit, Integer offset, String searchText) {
        List<String> adminSelectionList = getSelectionValuesForRoles(adminSelections);
        List<String> previousSelectionCompanyList = getSelectionValuesForPrimaryCompany(previousSelections);

        Set<Option> resultOptions = getAllOptions(token, previousSelectionCompanyList, limit, offset, searchText);
        if (adminSelectionList != null && !adminSelectionList.isEmpty() && !adminSelectionList.contains(CONST_ALL_ENTITIES)) {
            resultOptions = resultOptions.stream()
                .filter(option -> adminSelectionList.contains(option.getId()))
                .collect(Collectors.toSet());
        }
        return resultOptions;

    }

    /**
     * Get Options for User.
     * @param token
     * @param user
     * @return Set of Options
     */
    @Override
    public Set<Option> getOptionForUser(String token, User user) {
        List<UserRole> userRoleList = userClient.getRolesForUserId(token, user.getUserId());
        return userRoleList.stream()
                .map(userRole -> Option.builder()
                        .id(userRole.getRole())
                        .name(Strings.isNullOrEmpty(userRole.getName()) ? userRole.getRole() : userRole.getName())
                        .description(userRole.getDescription())
                        .build())
                .sorted(Comparator.comparing(Option::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Get All Options
     *
     * @param previousSelectionList
     * @param token
     * @return Set of Option
     */
    @Override
    public Set<Option> getAllOptions(String token, List<String> previousSelectionList, Integer limit, Integer offset, String searchText) {
        // Optimize: single return, correct null/empty check, LIKE (contains) filter only if searchText is not null/empty
        Comparator<Option> nameComparator = Comparator.comparing(
            Option::getName,
            Comparator.nullsLast(String::compareToIgnoreCase)
        );
        return previousSelectionList.stream()
            .map(primaryCompanyId -> userClient.getUserRolesForCompany(token, primaryCompanyId))
            .flatMap(List::stream)
            .filter(Objects::nonNull)
            .filter(userRole -> {
                if (searchText == null || searchText.trim().isEmpty()) {
                    return true;
                }
                String name = userRole.getName();
                return name != null && name.toLowerCase().contains(searchText.trim().toLowerCase());
            })
            .map(userRole -> Option.builder()
                .id(userRole.getRole())
                .name(userRole.getName())
                .description(userRole.getDescription())
                .build())
            .collect(Collectors.toCollection(() -> new TreeSet<>(nameComparator)));
    }
}
