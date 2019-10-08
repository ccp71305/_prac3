package com.inttra.mercury.sso.ums.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.sso.ums.model.AttributeType;
import com.inttra.mercury.sso.ums.model.Options;
import com.inttra.mercury.sso.ums.model.Selections;
import com.inttra.mercury.sso.ums.model.Workflow;
import com.inttra.mercury.sso.ums.model.Workflows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Base64;

@Slf4j
public class OptionsService {

    private final ObjectMapper om = new ObjectMapper();
    private Workflows workflows;

    @Inject
    public OptionsService(WorkflowService workflowService) {
        workflows = workflowService.getWorkflows();
    }

    public Options getOptions(String workflowId, String attributeId, String adminSelectionsEncoded,
                              String appRefId, Integer limit, Integer offSet, String searchText,
                              String locale, String previousSelectionsEncoded) throws IOException {

        log.debug("getoptions started for workflowId: " + workflowId);

        Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
        Selections previousSelections = getSelectionsFromEncodedString(previousSelectionsEncoded);

        Workflow getWorkFlow = getWorkFlowForId(workflowId);

        AttributeType attributeType = AttributeType.getAttributeTypeFromString(attributeId);



    }



    private Selections getSelectionsFromEncodedString(String encodeSelectionsString) throws IOException {
        if (StringUtils.isEmpty(encodeSelectionsString)) {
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
}
