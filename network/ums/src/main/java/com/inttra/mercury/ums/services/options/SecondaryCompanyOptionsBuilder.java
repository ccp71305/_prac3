package com.inttra.mercury.ums.services.options;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.AttributeIdValues;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Option;
import com.inttra.mercury.ums.model.Selections;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class SecondaryCompanyOptionsBuilder extends OptionsBuilder {

    private NetworkParticipantService networkParticipantService;

    @Inject
    public SecondaryCompanyOptionsBuilder(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    @Override
    protected String getFormat() {
        return Format.MultiValued.getIdValue();
    }

    @Override
    protected List<Option> buildOptionList(Selections adminSelections, Selections previousSelections, boolean isAdmin) {
        List<String> adminSelectionParticipantList = new ArrayList<>();
        List<String> previousSelectionCompanyList = parseSelectionsForAttributeId(adminSelections, AttributeIdValues.PrimaryCompany);
        if(previousSelectionCompanyList == null || previousSelectionCompanyList.isEmpty()) {
            throw new RuntimeException("PrimaryCompanyId(s) is required.");
        }
        if(isAdmin) {
            adminSelectionParticipantList.addAll(parseSelectionsForAttributeId(adminSelections, AttributeIdValues.SecondaryCompany));
        }

        List<NetworkParticipant> allRelatedParticipants = getRelatedNetworkParticipantList(previousSelectionCompanyList);
        if(!adminSelectionParticipantList.isEmpty()) {
            List<NetworkParticipant> filteredList = new ArrayList<>();
            for (String secondaryCompanyId : adminSelectionParticipantList) {
                filteredList.addAll(allRelatedParticipants.stream().filter(networkParticipant -> secondaryCompanyId.equals(networkParticipant.getInttraCompanyId().toString()))
                        .collect(Collectors.toList()));
            }
            allRelatedParticipants = filteredList;
        }

        return allRelatedParticipants.stream()
                .filter(Objects::nonNull)
                .map(networkParticipant ->
                        Option.builder()
                                .id(networkParticipant.getInttraCompanyId().toString())
                                .name(networkParticipant.getName())
                                .description(networkParticipant.getName())
                                .build()
                ).collect(Collectors.toList());

    }

    private List<NetworkParticipant> getRelatedNetworkParticipantList(List<String> primaryCompanyIdList) {
        List<NetworkParticipant> allRelatedParticipants = new ArrayList<>();
        for (String inttraCompanyId : primaryCompanyIdList) {
            Optional<NetworkParticipant> participantOptional = networkParticipantService.findNetworkParticipant(Integer.parseInt(inttraCompanyId));
            if(!participantOptional.isPresent()) {
                throw new RuntimeException("Invalid inttraCompany : "+ inttraCompanyId);
            }
            final int globalParentId = participantOptional.get().getGlobalParentId() == null ? participantOptional.get().getId() : participantOptional.get().getGlobalParentId();
            allRelatedParticipants.addAll(networkParticipantService.searchNetworkParticipant(null, null, null, null, null, null,
                    globalParentId, false));

            if (globalParentId != 0) {
                Optional<NetworkParticipant> globalParent = networkParticipantService.getNetworkParticipantById(globalParentId);
                if (globalParent.isPresent()) {
                    allRelatedParticipants.add(globalParent.get());
                }
            }
        }
        return allRelatedParticipants;
    }
}
