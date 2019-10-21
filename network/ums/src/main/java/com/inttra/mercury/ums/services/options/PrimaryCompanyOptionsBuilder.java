package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.selections.Selections;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.parseSelectionsForAttributeId;

public class PrimaryCompanyOptionsBuilder extends OptionsBuilder {

    private NetworkParticipantService networkParticipantService;

    @Inject
    public PrimaryCompanyOptionsBuilder(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }


    @Override
    protected String getFormat() {
        return Format.MultiValued.getIdValue();
    }

    @Override
    public List<Option> buildOptionList(String token, Selections adminSelections, Selections previousSelections, boolean isAdmin) {
        List<String> adminSelectionCompanyIdList = new ArrayList<>();
        if(isAdmin) {
            adminSelectionCompanyIdList.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.PrimaryCompany));
        }
        List<GLVParticipantModule> resultInttraCompanyIdList = networkParticipantService.getAllActiveGLVParticipants();
        if(!adminSelectionCompanyIdList.isEmpty() && !adminSelectionCompanyIdList.contains(CONST_ALL)) {
            resultInttraCompanyIdList = resultInttraCompanyIdList.stream()
                    .filter(glvParticipantModule -> adminSelectionCompanyIdList.contains(glvParticipantModule.getInttraCompanyId()))
                    .collect(Collectors.toList());
        }

        return resultInttraCompanyIdList.stream()
                .filter(Objects::nonNull)
                .map(glvParticipantModule ->
                                Option.builder()
                                        .id(glvParticipantModule.getInttraCompanyId())
                                        .name(glvParticipantModule.getInttraCompanyId())
                                        .description(glvParticipantModule.getName())
                                        .build()
                ).collect(Collectors.toList());
    }

    @Override
    public List<Option> getOptionForUser(String token, User user) {
       Optional<NetworkParticipant> networkParticipant =  networkParticipantService.findNetworkParticipant(user.getCompanyId());
       if(!networkParticipant.isPresent()) {
           throw new RuntimeException("Company not found: "+ user.getCompanyId());
       }
       return Collections.singletonList(Option.builder()
                                                .id(networkParticipant.get().getInttraCompanyId().toString())
                                                .name(networkParticipant.get().getInttraCompanyId().toString())
                                                .description(networkParticipant.get().getName()).build());
    }
}
