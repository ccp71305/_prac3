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
import java.util.HashSet;
import java.util.LinkedHashSet;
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
    public Set<Option> buildOptionList(String token, Selection adminSelections, Selections previousSelections, Integer limit, Integer offset, String searchText) {
        List<String> adminSelectionParticipantList = getSelectionValuesForSecondaryCompany(adminSelections);
        List<String> previousSelectionCompanyList = getSelectionValuesForPrimaryCompany(previousSelections);
        if (previousSelectionCompanyList == null || previousSelectionCompanyList.isEmpty()) {
            throw new RuntimeException("PrimaryCompanyId(s) is required.");
        }
        Set<Option> resultOptions = getAllOptions(token, previousSelectionCompanyList, limit, offset, searchText);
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
    private List<NetworkParticipant> getRelatedNetworkParticipantList(List<String> primaryCompanyIdList, Integer limit, Integer offset, String searchText) {
        if (primaryCompanyIdList == null || primaryCompanyIdList.isEmpty()) {
            return Collections.emptyList();
        }

        // Convert to Set for O(1) lookup performance when filtering
        Set<String> primaryCompanyIdSet = new HashSet<>(primaryCompanyIdList);
        Set<NetworkParticipant> allRelatedParticipants = new LinkedHashSet<>(); // Use LinkedHashSet to maintain order and avoid duplicates
        Set<Integer> processedGlobalParentIds = new HashSet<>(); // Track processed global parents to avoid duplicates

        // Pre-trim and parse search text once
        Integer searchCompanyId = null;
        String searchName = null;
        if (searchText != null && !searchText.trim().isEmpty()) {
            String trimmed = searchText.trim();
            try {
                searchCompanyId = Integer.parseInt(trimmed);
            } catch (NumberFormatException ex) {
                searchName = trimmed;
            }
        }

        for (String inttraCompanyId : primaryCompanyIdList) {
            try {
                int companyId = Integer.parseInt(inttraCompanyId);
                NetworkParticipant participant = networkParticipantService.findNetworkParticipant(companyId)
                    .orElseThrow(() -> new RuntimeException("Invalid inttraCompany: " + inttraCompanyId));

                int globalParentId = Optional.ofNullable(participant.getGlobalParentId())
                    .orElse(participant.getId());

                // Add global parent if not already processed and not zero
                if (globalParentId != 0 && processedGlobalParentIds.add(globalParentId)) {
                    networkParticipantService.getNetworkParticipantById(globalParentId)
                        .filter(globalParent -> !primaryCompanyIdSet.contains(globalParent.getInttraCompanyId().toString()))
                        .ifPresent(allRelatedParticipants::add);
                }

                // Build search attributes with pre-parsed search criteria
                NetworkParticipantSearchAttributes searchAttributes = buildSearchAttributes(
                    globalParentId, limit, offset, searchCompanyId, searchName);

                // Add related participants, filtering out primary companies during collection
                networkParticipantService.searchNetworkParticipantForUMS(searchAttributes)
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(np -> !primaryCompanyIdSet.contains(np.getInttraCompanyId().toString()))
                    .forEach(allRelatedParticipants::add);

            } catch (NumberFormatException ex) {
                throw new RuntimeException("Invalid inttraCompany format: " + inttraCompanyId, ex);
            }
        }

        return new ArrayList<>(allRelatedParticipants);
    }

    /**
     * Build NetworkParticipantSearchAttributes with pre-parsed search criteria.
     */
    private NetworkParticipantSearchAttributes buildSearchAttributes(int globalParentId, Integer limit,
                                                                     Integer offset, Integer searchCompanyId, String searchName) {
        NetworkParticipantSearchAttributes.NetworkParticipantSearchAttributesBuilder builder =
            NetworkParticipantSearchAttributes.builder()
                .globalParentId(globalParentId)
                .batchSize(limit)
                .offSet(offset)
                .includeInactive(false);

        if (searchCompanyId != null) {
            builder.inttraCompanyId(searchCompanyId);
        } else if (searchName != null) {
            builder.name(searchName).matchExactName(false);
        }

        return builder.build();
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
    public Set<Option> getAllOptions(String token, List<String> previousSelectionList, Integer limit, Integer offset, String searchText) {
        List<NetworkParticipant> allRelatedParticipants = getRelatedNetworkParticipantList(previousSelectionList, limit, offset, searchText);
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
