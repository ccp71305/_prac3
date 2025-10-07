package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.user.service.UserService;
import jakarta.inject.Inject;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionValuesForPrimaryCompany;

/**
 *  Options Builder for PrimaryCompany
 */
public class PrimaryCompanyOptionsBuilder extends OptionsBuilder {

    private NetworkParticipantService networkParticipantService;
    private UserService userService;

    @Inject
    public PrimaryCompanyOptionsBuilder(NetworkParticipantService networkParticipantService, UserService userService) {
        this.networkParticipantService = networkParticipantService;
        this.userService = userService;

    }


    /**
     *  Get Format for Primary Company Option
     * @return
     */
    @Override
    protected String getFormat(boolean isAdminWorkFlow) {
        return Format.SingleValued.getIdValue();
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
        List<String> adminSelectionCompanyIdList = getSelectionValuesForPrimaryCompany(adminSelections);
        Set<Option> resultOptions = getAllOptions(token, Collections.emptyList(),limit, offset, searchText);
        if (!adminSelectionCompanyIdList.isEmpty() && !adminSelectionCompanyIdList.contains(CONST_ALL_ENTITIES)) {
            resultOptions = resultOptions.stream()
                .filter(option -> adminSelectionCompanyIdList.contains(option.getId()))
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
       Optional<NetworkParticipant> networkParticipant =  networkParticipantService.findNetworkParticipant(user.getCompanyId());
       if (!networkParticipant.isPresent()) {
           throw new RuntimeException("Error while fetching options for User. Error: Company not found: "+ user.getCompanyId());
       }
       return ImmutableSet.of(Option.builder()
               .id(networkParticipant.get().getInttraCompanyId().toString())
               .name(networkParticipant.get().getInttraCompanyId().toString())
               .description(networkParticipant.get().getName()).build());
    }
    /**
     * Get All Options for Primary Company
     * @param limit
     * @param offset
     * @param searchText
     * @return List of NetworkParticipant
     */

    public List<NetworkParticipant> getAllOptionsForPrimaryCompany(Integer limit, Integer offset, String searchText) {
        boolean e2ProxyEnabledStatus = userService.getE2ProxyEnabledStatus();
        if (e2ProxyEnabledStatus) {
            NetworkParticipantSearchAttributes.NetworkParticipantSearchAttributesBuilder builder = NetworkParticipantSearchAttributes.builder()
                .includeInactive(false)
                .batchSize(limit)
                .offSet(offset);

            if (searchText != null && !searchText.isEmpty()) {
                String trimmed = searchText.trim();
                try {
                    builder.inttraCompanyId(Integer.parseInt(trimmed));
                } catch (NumberFormatException ex) {
                    builder.name(trimmed).matchExactName(false);
                }
            }
            NetworkParticipantSearchAttributes searchAttributes = builder.build();
            return networkParticipantService.searchNetworkParticipantForUMS(searchAttributes);
        } else {
            List<GLVParticipantModule> resultInttraCompanyIdList = networkParticipantService.getAllActiveGLVParticipants();
            // Filter by searchText if present
            if (searchText != null && !searchText.isEmpty()) {
                String trimmed = searchText.trim();
                try {
                    int searchId = Integer.parseInt(trimmed);
                    resultInttraCompanyIdList = resultInttraCompanyIdList.stream()
                        .filter(glv -> {
                            try {
                                return glv.getInttraCompanyId() != null && Integer.parseInt(glv.getInttraCompanyId()) == searchId;
                            } catch (NumberFormatException e) {
                                return false;
                            }
                        })
                        .collect(Collectors.toList());
                } catch (NumberFormatException ex) {
                    resultInttraCompanyIdList = resultInttraCompanyIdList.stream()
                        .filter(glv -> glv.getName() != null && glv.getName().toLowerCase().contains(trimmed.toLowerCase()))
                        .collect(Collectors.toList());
                }
            }
            // Map GLVParticipantModule to NetworkParticipant
            return resultInttraCompanyIdList.stream()
                .map(glv -> {
                    NetworkParticipant np = new NetworkParticipant();
                    try {
                        np.setInttraCompanyId(glv.getInttraCompanyId() != null ? Integer.parseInt(glv.getInttraCompanyId()) : null);
                    } catch (NumberFormatException e) {
                        np.setInttraCompanyId(null);
                    }
                    np.setName(glv.getName());
                    return np;
                })
                .collect(Collectors.toList());
        }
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
        List<NetworkParticipant> resultInttraCompanyIdList = getAllOptionsForPrimaryCompany(limit, offset, searchText);
        return resultInttraCompanyIdList.stream()
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(NetworkParticipant::getInttraCompanyId))
            .map(networkParticipantModule ->
                Option.builder()
                    .id(networkParticipantModule.getInttraCompanyId().toString())
                    .name(networkParticipantModule.getInttraCompanyId().toString())
                    .description(networkParticipantModule.getName())
                    .build()
            ).collect(Collectors.toSet());
    }
}
