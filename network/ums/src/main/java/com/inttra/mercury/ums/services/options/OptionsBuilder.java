package com.inttra.mercury.ums.services.options;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.selections.Selections;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;

public abstract class OptionsBuilder {
    protected static final String CONST_ALL = "ALL";

    protected abstract String getFormat();

    public abstract List<Option> buildOptionList(String token, Selections adminSelections, Selections previousSelections, boolean isAdmin);

    public abstract List<Option> getOptionForUser(String token, User user);

    public Options getOptions(String token, String adminSelectionsEncoded, String previousSelectionsEncoded,
                                       Integer limit, Integer offSet, String searchText, boolean isAdmin) {
        Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
        Selections previousSelections = getSelectionsFromEncodedString(previousSelectionsEncoded);
        searchText = !Strings.isNullOrEmpty(searchText) ? searchText.toLowerCase() : null;
        List<Option> resultOptionList = buildOptionList(token, adminSelections, previousSelections, isAdmin);
        resultOptionList = searchInOptions(resultOptionList, searchText).stream()
                                        .skip(offSet)
                                        .limit(limit)
                                        .collect(Collectors.toList());
        return Options.builder().format(getFormat())
                .totalSize(resultOptionList.size())
                .options(resultOptionList).build();
    }

    protected List<Option> searchInOptions(List<Option> optionsList, String searchTextInLowerCase) {
        if(Strings.isNullOrEmpty(searchTextInLowerCase)) {
            return optionsList;
        }
        List<Option> resultOptionList = new ArrayList<>();
        optionsList.forEach(option -> {
            if(option.getId().toLowerCase().contains(searchTextInLowerCase)
                    || option.getName().toLowerCase().contains(searchTextInLowerCase)
                    || (!Strings.isNullOrEmpty(option.getDescription()) ? option.getDescription().toLowerCase().contains(searchTextInLowerCase) : false)) {
                resultOptionList.add(option);
            }
        });
        return optionsList;
    }
}
