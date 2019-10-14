package com.inttra.mercury.ums.services;

import com.google.common.base.Strings;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Attribute;
import com.inttra.mercury.ums.model.Options;
import com.inttra.mercury.ums.model.Workflow;
import com.inttra.mercury.ums.model.Workflows;
import com.inttra.mercury.ums.services.options.OptionsBuilder;
import com.inttra.mercury.ums.services.options.OptionsBuilderFactory;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;

@Slf4j
public class OptionsService {

    private Workflows workflows;
    private NetworkParticipantService networkParticipantService;
    private OptionsBuilderFactory optionsBuilderFactory;
    private final int DEFAULT_LIMIT = 10;
    private final int DEFAULT_OFFSET = 0;


    @Inject
    public OptionsService(WorkflowService workflowService, NetworkParticipantService networkParticipantService,
                          OptionsBuilderFactory optionsBuilderFactory) {
        workflows = workflowService.getWorkflows();
        this.networkParticipantService = networkParticipantService;
        this.optionsBuilderFactory = optionsBuilderFactory;
    }

    public Options getOptions(String workflowId, String attributeId, String adminSelectionsEncoded,
                              String appRefId, Integer limit, Integer offSet, String searchText,
                              String locale, String previousSelectionsEncoded, Boolean isAdmin) {

        log.debug("getoptions for workflowId: " + workflowId);

        limit = limit == null ? DEFAULT_LIMIT : limit;
        offSet = offSet == null ? DEFAULT_OFFSET : offSet;
        isAdmin = isAdmin == null ? false : isAdmin;

        validateWorkFlow(workflowId, attributeId, isAdmin);
        OptionsBuilder optionsBuilder = optionsBuilderFactory.getOptionsBuilder(attributeId);
        return optionsBuilder.getOptions(adminSelectionsEncoded, previousSelectionsEncoded, limit, offSet, searchText, isAdmin);
    }

    private void validateWorkFlow(String workflowId, String attributeId, boolean isAdmin) {

        if(Strings.isNullOrEmpty(workflowId)) {
            throw new RuntimeException("WorkflowId cannot be empty");
        }

        if(Strings.isNullOrEmpty(attributeId)) {
            throw new RuntimeException("AttributeId cannot be empty");
        }

        Workflow workFlow = getWorkFlowForId(workflowId);
        if(workFlow == null) {
            throw new RuntimeException("No workflow found for the given workflowid : " + workflowId);
        }

        if(workFlow.isAdmin() != isAdmin) {
            throw new RuntimeException(String.format("Given isAdmin flag '%s' does not match with workflow : %s", isAdmin, workFlow.isAdmin()));
        }

        if(workFlow.getAttributes().stream().map(Attribute::getId).anyMatch(att -> attributeId.equals(att))) {
            throw new RuntimeException(String.format("Given attributeId : %s is not found in workflow with workflowId: %s ", attributeId, workflowId));
        }


    }

    private Workflow getWorkFlowForId(String workflowId) {
        Workflow workflow = null;
        if(workflows != null && workflows.getWorkflows() != null) {
            workflow = workflows.getWorkflows().stream()
                    .filter(wf -> wf.getId().equalsIgnoreCase(workflowId))
                    .findFirst().orElse(null);
        }
        return workflow;
    }


}
