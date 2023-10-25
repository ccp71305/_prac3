package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import jakarta.inject.Inject;
import java.util.Collections;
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

    @Inject
    public PrimaryCompanyOptionsBuilder(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }


    /**
     *  Get Format for Primary Company Option
     * @return
     */
    @Override
    protected String getFormat(boolean isAdminWorkFlow) {
        return isAdminWorkFlow ? Format.MultiValued.getIdValue() : Format.SingleValued.getIdValue();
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
        List<String> adminSelectionCompanyIdList = getSelectionValuesForPrimaryCompany(adminSelections);
        Set<Option> resultOptions = getAllOptions(token, Collections.emptyList());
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
     * Get All Options
     *
     * @param previousSelectionList
     * @param token
     * @return Set of Option
     */
    @Override
    public Set<Option> getAllOptions(String token, List<String> previousSelectionList) {
        List<GLVParticipantModule> resultInttraCompanyIdList = networkParticipantService.getAllActiveGLVParticipants();
        return resultInttraCompanyIdList.stream()
                .filter(Objects::nonNull)
                .map(glvParticipantModule ->
                        Option.builder()
                                .id(glvParticipantModule.getInttraCompanyId())
                                .name(glvParticipantModule.getInttraCompanyId())
                                .description(glvParticipantModule.getName())
                                .build()
                ).collect(Collectors.toSet());
    }
}
