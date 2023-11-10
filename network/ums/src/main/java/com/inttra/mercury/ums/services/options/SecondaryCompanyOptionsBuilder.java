package com.inttra.mercury.ums.services.options;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.service.UserService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForPrimaryCompany;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForSecondaryCompany;

/**
 * Options builder for Secondary Company.
 */
public class SecondaryCompanyOptionsBuilder extends OptionsBuilder {

    private NetworkParticipantService networkParticipantService;
    private UserService userService;

    @Inject
    public SecondaryCompanyOptionsBuilder(NetworkParticipantService networkParticipantService, UserService userService) {
        this.networkParticipantService = networkParticipantService;
        this.userService = userService;
    }

    /**
     *  Get Format for SecondaryCompany Option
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
        List<String> adminSelectionParticipantList = getSelectionValuesForSecondaryCompany(adminSelections);
        List<String> previousSelectionCompanyList = getSelectionValuesForPrimaryCompany(previousSelections);
        if (previousSelectionCompanyList == null || previousSelectionCompanyList.isEmpty()) {
            throw new RuntimeException("PrimaryCompanyId(s) is required.");
        }
        Set<Option> resultOptions = getAllOptions(token, previousSelectionCompanyList);
        if (adminSelectionParticipantList != null && !adminSelectionParticipantList.isEmpty()
                && !adminSelectionParticipantList.contains(CONST_ALL_ENTITIES)) {
            resultOptions = resultOptions.stream()
                    .filter(option -> adminSelectionParticipantList.contains(option.getId()))
                    .collect(Collectors.toSet());
        }
        return resultOptions;
    }

    private List<UserCompany> getUserCompanies(int userId) {
        return Optional.ofNullable(userService.getUserCompanies(userId))
                .orElse(Collections.emptyList());
    }

    /**
     * Get related companies.
     * @param primaryCompanyIdList
     * @return List of NetworkParticipant
     */
    private List<NetworkParticipant> getRelatedNetworkParticipantList(List<String> primaryCompanyIdList) {
        List<NetworkParticipant> allRelatedParticipants = new ArrayList<>();
        for (String inttraCompanyId : primaryCompanyIdList) {
            Optional<NetworkParticipant> participantOptional = networkParticipantService.findNetworkParticipant(Integer.parseInt(inttraCompanyId));
            if (!participantOptional.isPresent()) {
                throw new RuntimeException("Invalid inttraCompany : "+ inttraCompanyId);
            }
            final int globalParentId = participantOptional.get().getGlobalParentId() == null ? participantOptional.get().getId() : participantOptional.get().getGlobalParentId();
            NetworkParticipantSearchAttributes networkParticipantSearchAttributes = NetworkParticipantSearchAttributes.builder()
                    .globalParentId(globalParentId)
                    .includeInactive(false)
                    .build();
            allRelatedParticipants.addAll(networkParticipantService.searchNetworkParticipant(networkParticipantSearchAttributes));

            if (globalParentId != 0) {
                Optional<NetworkParticipant> globalParent = networkParticipantService.getNetworkParticipantById(globalParentId);
                if (globalParent.isPresent()) {
                    allRelatedParticipants.add(globalParent.get());
                }
            }
        }

        // Remove primary companyIds
        return allRelatedParticipants.stream()
                .filter(Objects::nonNull)
                .filter(networkParticipant -> !primaryCompanyIdList.contains(networkParticipant.getInttraCompanyId().toString()))
                .collect(Collectors.toList());
    }

    /**
     * Get Options for User.
     * @param token
     * @param user
     * @return Set of Options
     */
    @Override
    public Set<Option> getOptionForUser(String token, User user) {
        List<UserCompany> userCompanies = getUserCompanies(user.getUserId());
        return userCompanies.stream()
                .filter(Objects::nonNull)
                .filter(userCompany -> !userCompany.getPreferred())
                .map(userCompany -> Option.builder()
                        .id(userCompany.getInttraCompanyId().toString())
                        .name(userCompany.getInttraCompanyId().toString())
                        .description(userCompany.getCompanyName())
                        .build())
                .collect(Collectors.toSet());
    }

    /**
     * Get All Options
     *
     * @param previousSelectionList
     * @param token
     * @return Set of Option
     */
    @Override
    public Set<Option> getAllOptions(String token, List<String> previousSelectionList) {
        List<NetworkParticipant> allRelatedParticipants = getRelatedNetworkParticipantList(previousSelectionList);
        return allRelatedParticipants.stream()
                .filter(Objects::nonNull)
                .map(networkParticipant ->
                        Option.builder()
                                .id(networkParticipant.getInttraCompanyId().toString())
                                .name(networkParticipant.getInttraCompanyId().toString())
                                .description(networkParticipant.getName())
                                .build()
                ).collect(Collectors.toSet());
    }
}
