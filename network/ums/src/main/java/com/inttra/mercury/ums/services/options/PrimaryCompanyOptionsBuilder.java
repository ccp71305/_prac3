package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.AttributeIdValues;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Option;
import com.inttra.mercury.ums.model.Selections;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
        return Format.SingleValued.getIdValue();
    }

    @Override
    protected List<Option> buildOptionList(Selections adminSelections, Selections previousSelections, boolean isAdmin) {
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
                                        .name(glvParticipantModule.getName())
                                        .description(glvParticipantModule.getName())
                                        .build()
                ).collect(Collectors.toList());
    }
}
