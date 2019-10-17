package com.inttra.mercury.ums.services;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.attribute.Attribute;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserAttributeSelection;
import com.inttra.mercury.ums.model.validation.ValidationRequest;
import com.inttra.mercury.ums.model.validation.ValidationRequestAttributeSelection;
import com.inttra.mercury.ums.model.workflows.Workflow;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.client.user.UserClient;
import com.inttra.mercury.ums.services.options.OptionsBuilder;
import com.inttra.mercury.ums.services.options.OptionsBuilderFactory;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.getSelectionsFromEncodedString;

@Slf4j
public class OptionsService {

    private Workflows workflows;
    private NetworkParticipantService networkParticipantService;
    private OptionsBuilderFactory optionsBuilderFactory;
    private UserClient userClient;
    private final int DEFAULT_LIMIT = 10;
    private final int DEFAULT_OFFSET = 0;


    @Inject
    public OptionsService(WorkflowService workflowService, NetworkParticipantService networkParticipantService,
                          OptionsBuilderFactory optionsBuilderFactory, UserClient userClient) {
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

    public void validateSelections(String ivUser, String currentUser, String adminSelectionsEncoded, String appRefId, boolean useOptionsName, ValidationRequest validationRequest) {
        User adminUser = validateAndGetCurrentUser(currentUser);
        Workflow workflow = getWorkflowForId(validationRequest.getSelection().getWorkflowId());

        Selections adminSelections = getSelectionsFromEncodedString(adminSelectionsEncoded);
        List<Option> optionListFromService = null;
        List<String> optionFromRequest = null;

        // AttributeId - PrimaryCompany
        validateOptions(AttributeIdValues.PrimaryCompany, adminSelections, null, useOptionsName, workflow.isAdmin(), validationRequest);

        // AttributeId - SecondaryCompany
        Selections previousSelections = getSelectionsForAttributeId(validationRequest, AttributeIdValues.PrimaryCompany);
        validateOptions(AttributeIdValues.SecondaryCompany, adminSelections, previousSelections, useOptionsName, workflow.isAdmin(), validationRequest);

        // AttributeId - Roles
        validateOptions(AttributeIdValues.Role, adminSelections, previousSelections, useOptionsName, workflow.isAdmin(), validationRequest);

    }

    public List<UserAttributeSelection> getUserAttributeSelectionsForUser(User user) {
        List<UserAttributeSelection> attributeSelectionList = new ArrayList<>();
        attributeSelectionList.add(getUserAttributeSelectionForUser(AttributeIdValues.PrimaryCompany, user));
        attributeSelectionList.add(getUserAttributeSelectionForUser(AttributeIdValues.SecondaryCompany, user));
        attributeSelectionList.add(getUserAttributeSelectionForUser(AttributeIdValues.Role, user));
        return attributeSelectionList;
    }

    private UserAttributeSelection getUserAttributeSelectionForUser(AttributeIdValues attributeIdValues, User user) {
        return UserAttributeSelection.builder()
                .attributeId(attributeIdValues.getIdValue())
                .options(optionsBuilderFactory.getOptionsBuilder(attributeIdValues.getIdValue()).getOptionForUser(user))
                .build();
    }

    private void validateOptions(AttributeIdValues attributeIdValue, Selections adminSelections, Selections previousSelections, boolean useOptionsName, boolean isAdmin,  ValidationRequest validationRequest) {
        OptionsBuilder optionsBuilder = optionsBuilderFactory.getOptionsBuilder(attributeIdValue.getIdValue());
        List<Option> optionsFromService = optionsBuilder.buildOptionList(adminSelections, previousSelections, isAdmin);
        List<String> optionFromRequest = getOptionValuesForAttributeId(validationRequest, attributeIdValue);

        List<String> optionValuesFromService = useOptionsName ? optionsFromService.stream().map(Option::getName).collect(Collectors.toList()) :
                optionsFromService.stream().map(Option::getId).collect(Collectors.toList());

        // create a copy of request options.
        List<String> copyOfRequestOptions = new ArrayList<>();
        copyOfRequestOptions.addAll(optionFromRequest);

        // remove all the matching options from service. If matched copyOfRequestOptions should be empty.
        copyOfRequestOptions.removeAll(optionValuesFromService);

        if(!copyOfRequestOptions.isEmpty()) {
            String optionsFromServiceStr = String.join(", ", optionValuesFromService);
            String optionsFromRequestStr = String.join(", ", optionFromRequest);

            throw new RuntimeException(String.format("%s selections are no longer valid, given selections: %s \n accepted seclections: %s",
                    attributeIdValue.getIdValue(), optionsFromRequestStr, optionsFromServiceStr));
        }

    }

    private List<String> getOptionValuesForAttributeId(ValidationRequest validationRequest, AttributeIdValues attributeIdValue) {
        if(validationRequest != null && validationRequest.getSelection() != null && validationRequest.getSelection().getAttributes() != null) {
            return validationRequest.getSelection().getAttributes().stream()
                        .filter(attributeSelection -> attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                        .map(ValidationRequestAttributeSelection::getOptions)
                        .filter(Objects::nonNull)
                        .flatMap(List::stream).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }


    private Selections getSelectionsForAttributeId(ValidationRequest validationRequest, AttributeIdValues attributeIdValue) {
        if(validationRequest != null && validationRequest.getSelection() != null && validationRequest.getSelection().getAttributes() != null) {
            List<AttributeSelection> attributeSelectionList =  validationRequest.getSelection().getAttributes().stream()
                    .filter(attributeSelection -> attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                    .map(reqAttributeSelection -> AttributeSelection.builder().attributeId(reqAttributeSelection.getAttributeId()).options(reqAttributeSelection.getOptions()).build())
                    .collect(Collectors.toList());
            Selection selection = Selection.builder().appRefId(validationRequest.getSelection().getAppRefId())
                    .workflowId(validationRequest.getSelection().getWorkflowId())
                    .attributes(attributeSelectionList).build();

            Selections selections = new Selections();
            selections.add(selection);
            return selections;
        }
        return new Selections();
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

    private User validateAndGetCurrentUser(String currentUser) {
        User adminUser = userClient.getInttraUser(currentUser);
        if(adminUser == null || adminUser.getCompanyId() == null || adminUser.getCompanyId() == 0) {
            throw new RuntimeException("Current admin user not found");
        }
        return adminUser;
    }

    private Workflow getWorkflowForId(String workflowId) {
        return workflows.getWorkflows().stream().filter(wf -> workflowId.equals(wf.getId()))
                .findFirst().orElseThrow(() -> new RuntimeException("Invalid workflowId"));
    }
}
