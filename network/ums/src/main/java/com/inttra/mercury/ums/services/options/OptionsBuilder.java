package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.getAdminSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.getPreviousSelectionsFromEncodedString;

/**
 * Optiona Builder Abstract class.
 */
public abstract class OptionsBuilder {
    public static final String CONST_ALL_ENTITIES = "ALL_ENTITIES";

    /**
     * Get Options format.
     * @param isAdminWorkFlow Is the workflow for Admin. Formats do changes for some attributes depending on the workflow.
     * @return
     */
    protected abstract String getFormat(boolean isAdminWorkFlow);

    /**
     * Build OptionList
     * @param token
     * @param adminSelections
     * @param previousSelections
     * @return List of Options
     */
    public abstract Set<Option> buildOptionList(String token, Selection adminSelections, Selections previousSelections);

    /**
     * Get Options for User.
     * @param token
     * @param user
     * @return Set of Options
     */
    public abstract Set<Option> getOptionForUser(String token, User user);

    /**
     * Get Options
     * @param token
     * @param adminSelectionsEncoded
     * @param previousSelectionsEncoded
     * @param limit
     * @param offSet
     * @param searchText
     * @return Options.
     */
    public Options getOptions(String token,
                              String adminSelectionsEncoded,
                              String previousSelectionsEncoded,
                              Integer limit,
                              Integer offSet,
                              String searchText,
                              boolean isAdminWorkFlow){
        Selection adminSelections = getAdminSelectionsFromEncodedString(adminSelectionsEncoded);
        Selections previousSelections = getPreviousSelectionsFromEncodedString(previousSelectionsEncoded);
        Set<Option> optionSet = buildOptionList(token, adminSelections, previousSelections);
        optionSet = optionSet.stream()
                .filter((Option option) -> option.containsSearchText(searchText))
                .skip(offSet)
                .limit(limit)
                .collect(Collectors.toSet());
        return Options.builder().format(getFormat(isAdminWorkFlow))
                .totalSize(optionSet.size())
                .options(optionSet).build();
    }

    /**
     * Get All Options
     * @param previousSelectionList
     * @param token
     * @return Set of Option
     */
    public abstract Set<Option> getAllOptions(String token, List<String> previousSelectionList);
}
