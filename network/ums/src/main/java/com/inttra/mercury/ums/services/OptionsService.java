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
import com.inttra.mercury.ums.model.validation.ValidationResponse;
import com.inttra.mercury.ums.model.validation.ValidationResponseAttributeSelection;
import com.inttra.mercury.ums.model.workflows.Workflow;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.client.UserClient;
import com.inttra.mercury.ums.services.options.OptionsBuilder;
import com.inttra.mercury.ums.services.options.OptionsBuilderFactory;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.ums.misc.RequestHelper.getAdminSelectionsFromEncodedString;
import static com.inttra.mercury.ums.misc.RequestHelper.getJsonString;
import static com.inttra.mercury.ums.services.options.OptionsBuilder.CONST_ALL_ENTITIES;

/**
 * Service for Options.
 */
@Slf4j
public class OptionsService {

    private Workflows workflows;
    private NetworkParticipantService networkParticipantService;
    private OptionsBuilderFactory optionsBuilderFactory;
    private UserClient userClient;
    private final int DEFAULT_LIMIT = 10; // default value
    private final int DEFAULT_OFFSET = 0; // default offset


    @Inject
    public OptionsService(WorkflowService workflowService, NetworkParticipantService networkParticipantService,
                          OptionsBuilderFactory optionsBuilderFactory, UserClient userClient) {
        workflows = workflowService.getWorkflows();
        this.networkParticipantService = networkParticipantService;
        this.optionsBuilderFactory = optionsBuilderFactory;
        this.userClient = userClient;
    }

    /**
     *  Get options for the given parameters.
     * @param token
     * @param workflowId
     * @param attributeId
     * @param adminSelectionsEncoded
     * @param limit
     * @param offSet
     * @param searchText
     * @param locale
     * @param previousSelectionsEncoded
     * @return
     */
    public Options getOptions(String token,
                              String workflowId,
                              String attributeId,
                              String adminSelectionsEncoded,
                              Integer limit,
                              Integer offSet,
                              String searchText,
                              String locale,
                              String previousSelectionsEncoded) {

        log.info(String.format("GetOptions using parameters:  workflowId: '%s' ,attributeid: '%s', " +
                "adminSelectionEncoded: '%s', limit: '%s', offset: '%s', searchText : '%s', " +
                "locale: '%s', previousSelectionsEncoded: '%s' ", workflowId, attributeId, adminSelectionsEncoded,
                limit, offSet, searchText, locale, previousSelectionsEncoded));

        // check for defaults
        limit = limit == null ? DEFAULT_LIMIT : limit;
        offSet = offSet == null ? DEFAULT_OFFSET : offSet;
        validateWorkFlow(workflowId, attributeId);
        OptionsBuilder optionsBuilder = optionsBuilderFactory.getOptionsBuilder(attributeId);
        return optionsBuilder.getOptions(token, adminSelectionsEncoded, previousSelectionsEncoded, limit, offSet, searchText, isAdminWorkflow(workflowId));
    }

    /**
     *  Validate Selections
     * @param token
     * @param currentUser
     * @param adminSelectionsEncoded
     * @param useOptionsName
     * @param validationRequest
     */
    public ValidationResponse validateSelections(String token,
                                   String currentUser,
                                   String adminSelectionsEncoded,
                                   boolean useOptionsName,
                                   ValidationRequest validationRequest) {
        log.info(String.format("ValidateSelections using parameters - currentUser: '%s', adminSelections: '%s', " +
                "useOptionsName: '%s', validateRequest: '%s',", currentUser, adminSelectionsEncoded, useOptionsName,
                getJsonString(validationRequest)));
        Workflow workflow = getWorkflowForId(validationRequest.getWorkflowId());
        Selection adminSelections = getAdminSelectionsFromEncodedString(adminSelectionsEncoded);

        // AttributeId - PrimaryCompany
        ValidationResponseAttributeSelection primaryAttributeSelection = ValidationResponseAttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(validateOptions(token, AttributeIdValues.PrimaryCompany, adminSelections, null, useOptionsName, validationRequest))
                .build();

        // AttributeId - SecondaryCompany
        Selections previousSelections = getSelectionsForAttributeId(validationRequest, AttributeIdValues.PrimaryCompany);
        ValidationResponseAttributeSelection secondaryAttributeSelection = ValidationResponseAttributeSelection.builder()
                .attributeId(AttributeIdValues.SecondaryCompany.getIdValue())
                .options(validateOptions(token, AttributeIdValues.SecondaryCompany, adminSelections, previousSelections, useOptionsName, validationRequest))
                .build();

        // AttributeId - Roles
        ValidationResponseAttributeSelection rolesAttributeSelection = ValidationResponseAttributeSelection.builder()
                .attributeId(AttributeIdValues.Role.getIdValue())
                .options(validateOptions(token, AttributeIdValues.Role, adminSelections, previousSelections, useOptionsName, validationRequest))
                .build();

        return ValidationResponse.builder().appRefId(validationRequest.getAppRefId())
                .workflowId(validationRequest.getWorkflowId())
                .attributes(Arrays.asList(primaryAttributeSelection, secondaryAttributeSelection, rolesAttributeSelection))
                .build();
    }

    /**
     * Get UserAttributeSelections for User.
     * @param token
     * @param user
     * @return
     */
    public Set<UserAttributeSelection> getUserAttributeSelectionsForUser(String token, User user) {
        Set<UserAttributeSelection> userAttributeSelectionSet = new HashSet<>();
        userAttributeSelectionSet.add(getUserAttributeSelectionForUser(token, AttributeIdValues.PrimaryCompany, user));
        userAttributeSelectionSet.add(getUserAttributeSelectionForUser(token, AttributeIdValues.SecondaryCompany, user));
        userAttributeSelectionSet.add(getUserAttributeSelectionForUser(token, AttributeIdValues.Role, user));
        return userAttributeSelectionSet;
    }

    /**
     * Get all options for the given attributevalue
     * @param token
     * @param previousSelectionList
     * @param attributeIdValue
     * @return
     */
    public Set<Option> getAllOptionsForAttributeId(String token, List<String> previousSelectionList, String attributeIdValue) {
        return optionsBuilderFactory.getOptionsBuilder(attributeIdValue).getAllOptions(token, previousSelectionList,1000, 0, null);
    }

    /**
     * Get User Attribute Selection for User.
     * @param token
     * @param attributeIdValues
     * @param user
     * @return UserAttributeSelection
     */
    private UserAttributeSelection getUserAttributeSelectionForUser(String token,
                                                                    AttributeIdValues attributeIdValues,
                                                                    User user) {
        return UserAttributeSelection.builder()
                .attributeId(attributeIdValues.getIdValue())
                .options(optionsBuilderFactory.getOptionsBuilder(attributeIdValues.getIdValue())
                        .getOptionForUser(token, user))
                .build();
    }

    /**
     * Validate Options
     * @param token
     * @param attributeIdValue
     * @param adminSelections
     * @param previousSelections
     * @param useOptionsName
     * @param validationRequest
     */
    private List<Option> validateOptions(String token,
                                         AttributeIdValues attributeIdValue,
                                         Selection adminSelections,
                                         Selections previousSelections,
                                         boolean useOptionsName,
                                         ValidationRequest validationRequest) {
        OptionsBuilder optionsBuilder = optionsBuilderFactory.getOptionsBuilder(attributeIdValue.getIdValue());
        //should be removed
        Integer limit = 1000;
        Integer offset = 0;
        String searchText = null;
        Set<Option> optionsFromService = optionsBuilder.buildOptionList(token, adminSelections, previousSelections, limit, offset, searchText);
        Set<String> optionsFromRequest = getOptionValuesForAttributeId(validationRequest, attributeIdValue);
        Set<String> optionValuesFromService = useOptionsName ?
            optionsFromService.stream()
                .map(Option::getName)
                .collect(Collectors.toSet()) :
            optionsFromService.stream()
                .map(Option::getId)
                .collect(Collectors.toSet());

        if (optionsFromRequest.contains(CONST_ALL_ENTITIES)) {
            return optionsFromService.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        } else if (optionsFromRequest.stream().anyMatch(requestOption -> !optionValuesFromService.contains(requestOption))) {
            // if requestoption has things which is not present in options from service
            String optionsFromServiceStr = String.join(", ", optionValuesFromService);
            String optionsFromRequestStr = String.join(", ", optionsFromRequest);

            throw new RuntimeException(String.format("%s selections are no longer valid, given selections: %s \n accepted seclections: %s",
                attributeIdValue.getIdValue(), optionsFromRequestStr, optionsFromServiceStr));
        } else {
            return optionsFromService.stream().filter(Objects::nonNull)
                .filter(option -> useOptionsName ? optionsFromRequest.contains(option.getName()) : optionsFromRequest.contains(option.getId()))
                .collect(Collectors.toList());
        }
    }

    /**
     * Get optionValues for AttributeIdValue
     * @param validationRequest
     * @param attributeIdValue
     * @return Set of Option values
     */
    private Set<String> getOptionValuesForAttributeId(ValidationRequest validationRequest, AttributeIdValues attributeIdValue) {
        if (validationRequest != null && validationRequest.getAttributes() != null) {
            return validationRequest.getAttributes().stream()
                        .filter(attributeSelection -> attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                        .map(ValidationRequestAttributeSelection::getOptions)
                        .filter(Objects::nonNull)
                        .flatMap(Set::stream)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    /**
     * Get selections for AttributeIdValue
     * @param validationRequest
     * @param attributeIdValue
     * @return Selections
     */
    private Selections getSelectionsForAttributeId(ValidationRequest validationRequest, AttributeIdValues attributeIdValue) {
        if (validationRequest != null && validationRequest.getAttributes() != null) {
            Set<AttributeSelection> attributeSelectionSet =  validationRequest.getAttributes().stream()
                    .filter(attributeSelection -> attributeIdValue.getIdValue().equals(attributeSelection.getAttributeId()))
                    .map(reqAttributeSelection -> AttributeSelection.builder()
                            .attributeId(reqAttributeSelection.getAttributeId())
                            .options(reqAttributeSelection.getOptions())
                            .build())
                    .collect(Collectors.toSet());
            Selection selection = Selection.builder()
                    .appRefId(validationRequest.getAppRefId())
                    .workflowId(validationRequest.getWorkflowId())
                    .attributes(attributeSelectionSet)
                    .build();
            return Selections.builder()
                    .selections(Collections.singletonList(selection))
                    .build();
        }
        throw new RuntimeException("Invalid validation request");
    }

    /**
     * Validate request parameters
     * @param workflowId
     * @param attributeId
     */
    private void validateWorkFlow(String workflowId, String attributeId) {
        if (Strings.isNullOrEmpty(workflowId)) {
            throw new IllegalArgumentException("WorkflowId cannot be empty");
        }
        if (Strings.isNullOrEmpty(attributeId)) {
            throw new IllegalArgumentException("AttributeId cannot be empty");
        }
        Workflow workFlow = getWorkflowForId(workflowId);
        if (!workFlow.getAttributes().stream()
                .map(Attribute::getId)
                .anyMatch(att -> attributeId.equals(att))) {
            throw new IllegalArgumentException(String.format("Given attributeId : %s is not found in workflow with workflowId: %s ", attributeId, workflowId));
        }
    }

    /**
     * Get CurrentUser.
     * @param token
     * @param currentUser
     * @return User
     */
    private User validateAndGetCurrentUser(String token, String currentUser) {
        User adminUser = userClient.getInttraUser(token, currentUser);
        if (adminUser == null || adminUser.getCompanyId() == null || adminUser.getCompanyId() == 0) {
            throw new RuntimeException("Current admin user not found");
        }
        return adminUser;
    }

    /**
     * Get workflow for id
     * @param workflowId
     * @return workflow
     */
    private Workflow getWorkflowForId(String workflowId) {
        if (workflows == null) {
            throw new RuntimeException("Workflows is not loaded");
        }
        return workflows.getWorkflows().stream().filter(wf -> workflowId.equals(wf.getId()))
                .findFirst().orElseThrow(() -> new RuntimeException("No workflow found for the given workflowid : " + workflowId));
    }

    private boolean isAdminWorkflow(String workFlowId) {
        if (workflows == null) {
            throw new IllegalStateException("Workflows is not loaded");
        }
        return workflows.getWorkflows().stream()
                .filter(wf -> workFlowId.equalsIgnoreCase(wf.getId()))
                .filter(Objects::nonNull)
                .map(Workflow::isAdmin)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No workflow found for the given workflowid : " + workFlowId));
    }
}
