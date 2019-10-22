package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.selections.Selections;

import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;

/**
 * Optiona Builder Abstract class.
 */
public abstract class OptionsBuilder {
    protected static final String CONST_ALL = "ALL";

    /**
     * Get Options Format.
     * @return
     */
    protected abstract String getFormat();

    /**
     * Build OptionList
     * @param token
     * @param adminSelections
     * @param previousSelections
     * @return List of Options
     */
    public abstract Set<Option> buildOptionList(String token, Selections adminSelections, Selections previousSelections);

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
                              String searchText) {
        Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
        Selections previousSelections = getSelectionsFromEncodedString(previousSelectionsEncoded);
        Set<Option> optionSet = buildOptionList(token, adminSelections, previousSelections);
        optionSet = optionSet.stream()
                .filter((Option option) -> option.containsSearchText(searchText))
                .skip(offSet)
                .limit(limit)
                .collect(Collectors.toSet());
        return Options.builder().format(getFormat())
                .totalSize(optionSet.size())
                .options(optionSet).build();
    }
}
