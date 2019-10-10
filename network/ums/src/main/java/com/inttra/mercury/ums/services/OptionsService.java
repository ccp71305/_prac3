package com.inttra.mercury.ums.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.AttributeIdValues;
import com.inttra.mercury.ums.model.AttributeSelection;
import com.inttra.mercury.ums.model.Options;
import com.inttra.mercury.ums.model.Selection;
import com.inttra.mercury.ums.model.Selections;
import com.inttra.mercury.ums.model.Workflow;
import com.inttra.mercury.ums.model.Workflows;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class OptionsService {

    private final ObjectMapper om = new ObjectMapper();
    private Workflows workflows;
    private NetworkParticipantService networkParticipantService;
    private static final String CONST_ALL = "ALL";

    @Inject
    public OptionsService(WorkflowService workflowService, NetworkParticipantService networkParticipantService) {
        workflows = workflowService.getWorkflows();
        this.networkParticipantService = networkParticipantService;
    }

    public Options getOptions(String workflowId, String attributeId, String adminSelectionsEncoded,
                              String appRefId, Integer limit, Integer offSet, String searchText,
                              String locale, String previousSelectionsEncoded, boolean isAdmin) throws IOException {

        log.debug("getoptions started for workflowId: " + workflowId);

        Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
        Selections previousSelections = getSelectionsFromEncodedString(previousSelectionsEncoded);

        Workflow getWorkFlow = getWorkFlowForId(workflowId);

        AttributeIdValues attributeIdValues = AttributeIdValues.getAttributeTypeFromString(attributeId);


        return null;

    }



    private Selections getSelectionsFromEncodedString(String encodeSelectionsString) throws IOException {
        if (Strings.isNullOrEmpty(encodeSelectionsString)) {
            return null;
        }
        String jsonString = String.valueOf(Base64.getDecoder().decode(encodeSelectionsString.getBytes()));
        return om.readValue(jsonString, Selections.class);
    }

    private Workflow getWorkFlowForId(String workflowId) {
        Workflow workflow = null;
        if(workflows != null && workflows.getWorkflows() != null) {
            workflow = workflows.getWorkflows().stream().filter(wf -> wf.getId().equalsIgnoreCase(workflowId))
                    .findFirst().orElse(null);
        }

        if(workflow == null) {
            throw new RuntimeException("No workflow found for the given workflowid : " + workflowId);
        }

        return workflow;
    }

    private List<String> getGLVParticipants(boolean isAdmin, Selections adminSelections) {
        List<String> participantCompanyList = parseSelectionsForPrimaryCompanyId(adminSelections);
        if(participantCompanyList.contains(CONST_ALL)) {
            List<String> resultInttraCompanyIdList = networkParticipantService.getAllActiveGLVParticipants();
            resultInttraCompanyIdList.add(CONST_ALL);
            return resultInttraCompanyIdList;
        }
        return participantCompanyList.stream().filter(Objects::nonNull)
                .filter(inttraCompanyId -> networkParticipantService.isValidGLVInttraCompanyId(inttraCompanyId))
                .collect(Collectors.toList());

    }

    private List<String> parseSelectionsForPrimaryCompanyId(Selections selections) {
        if(selections != null) {
            return selections.stream().filter(Objects::nonNull).map(Selection::getAttributes)
                    .filter(Objects::nonNull).flatMap(List::stream).filter(Objects::nonNull)
                    .filter(attributeSelection -> AttributeIdValues.PrimaryCompany.getIdValue().equalsIgnoreCase(attributeSelection.getAttributeId()))
                    .map(AttributeSelection::getOptions).filter(Objects::nonNull)
                    .flatMap(List::stream).collect(Collectors.toList());
        }
        return Collections.singletonList(CONST_ALL);
    }
}
