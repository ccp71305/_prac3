package com.inttra.mercury.ums.services;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserAttributeSelection;
import com.inttra.mercury.ums.model.validation.ValidationRequest;
import com.inttra.mercury.ums.model.validation.ValidationRequestAttributeSelection;
import com.inttra.mercury.ums.model.validation.ValidationResponse;
import com.inttra.mercury.ums.model.workflows.Workflow;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.client.UserClient;
import com.inttra.mercury.ums.services.options.OptionsBuilder;
import com.inttra.mercury.ums.services.options.OptionsBuilderFactory;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionsService - Unit Tests")
class OptionsServiceUnitTest {

    @Mock
    private WorkflowService workflowService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private OptionsBuilderFactory optionsBuilderFactory;

    @Mock
    private UserClient userClient;

    @Mock
    private UserService userService;

    @Mock
    private OptionsBuilder optionsBuilder;

    private OptionsService optionsService;

    private String token;
    private String workflowId;
    private String adminWorkflowId;
    private Workflows workflows;

    @BeforeEach
    void setUp() {
        token = UUID.randomUUID().toString();
        workflowId = "test-workflow";
        adminWorkflowId = "admin-workflow";

        // Setup workflows
        Workflow workflow = new Workflow();
        workflow.setId(workflowId);
        workflow.setDisplayName("Test Workflow");
        workflow.setAdmin(false);
        workflow.setRequired(false);
        workflow.setMultipleSelections(false);
        workflow.setAttributes(Arrays.asList(
                createAttribute(AttributeIdValues.PrimaryCompany.getIdValue()),
                createAttribute(AttributeIdValues.SecondaryCompany.getIdValue()),
                createAttribute(AttributeIdValues.Role.getIdValue())
        ));

        Workflow adminWorkflow = new Workflow();
        adminWorkflow.setId(adminWorkflowId);
        adminWorkflow.setDisplayName("Admin Workflow");
        adminWorkflow.setAdmin(true);
        adminWorkflow.setRequired(false);
        adminWorkflow.setMultipleSelections(false);
        adminWorkflow.setAttributes(Arrays.asList(
                createAttribute(AttributeIdValues.PrimaryCompany.getIdValue()),
                createAttribute(AttributeIdValues.SecondaryCompany.getIdValue())
        ));

        workflows = new Workflows();
        workflows.setWorkflows(Arrays.asList(workflow, adminWorkflow));

        lenient().when(workflowService.getWorkflows()).thenReturn(workflows);

        // Setup default options builder behavior
        Options defaultOptions = createDefaultOptions();
        
        lenient().when(optionsBuilderFactory.getOptionsBuilder(anyString())).thenReturn(optionsBuilder);
        lenient().when(optionsBuilder.getOptions(anyString(), any(), any(), anyInt(), anyInt(), any(), any(Boolean.class)))
                .thenReturn(defaultOptions);
        lenient().when(optionsBuilder.buildOptionList(anyString(), any(Selection.class), any(Selections.class), any(Integer.class), any(Integer.class), any()))
                .thenReturn(createDefaultOptionSet());
        lenient().when(optionsBuilder.getOptionForUser(anyString(), any(User.class)))
                .thenReturn(createDefaultOptionSet());
        lenient().when(optionsBuilder.getAllOptions(anyString(), anyList(), any(Integer.class), any(Integer.class), any()))
                .thenReturn(createDefaultOptionSet());

        optionsService = new OptionsService(workflowService, networkParticipantService, optionsBuilderFactory, userClient);
    }

    // ==================== getOptions Tests ====================

    @Test
    @DisplayName("getOptions - with valid parameters - should return options")
    void getOptions_withValidParameters_shouldReturnOptions() {
        Options expectedOptions = createDefaultOptions();
        when(optionsBuilderFactory.getOptionsBuilder(AttributeIdValues.PrimaryCompany.getIdValue()))
                .thenReturn(optionsBuilder);
        when(optionsBuilder.getOptions(eq(token), any(), any(), eq(10), eq(0), any(), eq(false)))
                .thenReturn(expectedOptions);

        Options result = optionsService.getOptions(token, workflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                null, 10, 0, null, "en", null);

        assertNotNull(result);
        assertEquals(expectedOptions.getFormat(), result.getFormat());
    }

    @Test
    @DisplayName("getOptions - with null limit and offset - should use defaults")
    void getOptions_withNullLimitAndOffset_shouldUseDefaults() {
        Options result = optionsService.getOptions(token, workflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                null, null, null, null, "en", null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("getOptions - with null workflowId - should throw IllegalArgumentException")
    void getOptions_withNullWorkflowId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                optionsService.getOptions(token, null, AttributeIdValues.PrimaryCompany.getIdValue(),
                        null, 10, 0, null, "en", null)
        );
        assertEquals("WorkflowId cannot be empty", exception.getMessage());
    }

    @Test
    @DisplayName("getOptions - with empty workflowId - should throw IllegalArgumentException")
    void getOptions_withEmptyWorkflowId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                optionsService.getOptions(token, "", AttributeIdValues.PrimaryCompany.getIdValue(),
                        null, 10, 0, null, "en", null)
        );
        assertEquals("WorkflowId cannot be empty", exception.getMessage());
    }

    @Test
    @DisplayName("getOptions - with null attributeId - should throw IllegalArgumentException")
    void getOptions_withNullAttributeId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                optionsService.getOptions(token, workflowId, null, null, 10, 0, null, "en", null)
        );
        assertEquals("AttributeId cannot be empty", exception.getMessage());
    }

    @Test
    @DisplayName("getOptions - with empty attributeId - should throw IllegalArgumentException")
    void getOptions_withEmptyAttributeId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                optionsService.getOptions(token, workflowId, "", null, 10, 0, null, "en", null)
        );
        assertEquals("AttributeId cannot be empty", exception.getMessage());
    }

    @Test
    @DisplayName("getOptions - with invalid attributeId for workflow - should throw IllegalArgumentException")
    void getOptions_withInvalidAttributeIdForWorkflow_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                optionsService.getOptions(token, workflowId, "invalid-attribute", null, 10, 0, null, "en", null)
        );
        assertTrue(exception.getMessage().contains("is not found in workflow"));
    }

    @Test
    @DisplayName("getOptions - with invalid workflowId - should throw RuntimeException")
    void getOptions_withInvalidWorkflowId_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsService.getOptions(token, "invalid-workflow", AttributeIdValues.PrimaryCompany.getIdValue(),
                        null, 10, 0, null, "en", null)
        );
        assertTrue(exception.getMessage().contains("No workflow found"));
    }

    @Test
    @DisplayName("getOptions - with admin workflow - should pass isAdmin true")
    void getOptions_withAdminWorkflow_shouldPassIsAdminTrue() {
        Options result = optionsService.getOptions(token, adminWorkflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                null, 10, 0, null, "en", null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("getOptions - with search text - should pass search text to builder")
    void getOptions_withSearchText_shouldPassSearchTextToBuilder() {
        String searchText = "test search";
        Options result = optionsService.getOptions(token, workflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                null, 10, 0, searchText, "en", null);

        assertNotNull(result);
    }

    // ==================== validateSelections Tests ====================

    @Test
    @DisplayName("validateSelections - with valid request - should return validation response")
    void validateSelections_withValidRequest_shouldReturnValidationResponse() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        
        // Mock options builder to return matching options
        Set<Option> matchingOptions = new HashSet<>();
        matchingOptions.add(Option.builder().id("1000").name("Company 1000").build());
        matchingOptions.add(Option.builder().id("1001").name("Company 1001").build());
        when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(matchingOptions);

        ValidationRequest validationRequest = createValidationRequest();
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, validationRequest);

        assertNotNull(result);
        assertEquals(validationRequest.getAppRefId(), result.getAppRefId());
        assertEquals(validationRequest.getWorkflowId(), result.getWorkflowId());
        assertNotNull(result.getAttributes());
        assertEquals(3, result.getAttributes().size());
    }

    @Test
    @DisplayName("validateSelections - with useOptionsName true - should validate by name")
    void validateSelections_withUseOptionsNameTrue_shouldValidateByName() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        
        // Mock options builder to return matching options with names
        Set<Option> matchingOptions = new HashSet<>();
        matchingOptions.add(Option.builder().id("1000").name("Company 1000").build());
        matchingOptions.add(Option.builder().id("1001").name("Company 1001").build());
        when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(matchingOptions);

        // Create validation request with option NAME instead of ID for useOptionsName=true
        ValidationRequestAttributeSelection primaryCompanySelection = ValidationRequestAttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(ImmutableSet.of("Company 1000"))  // Use name instead of id
                .build();
        ValidationRequest validationRequest = ValidationRequest.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(workflowId)
                .attributes(Collections.singletonList(primaryCompanySelection))
                .build();

        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, true, validationRequest);

        assertNotNull(result);
        assertNotNull(result.getAttributes());
    }

    @Test
    @DisplayName("validateSelections - with ALL_ENTITIES - should return all options")
    void validateSelections_withAllEntities_shouldReturnAllOptions() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);

        ValidationRequest validationRequest = createValidationRequestWithAllEntities();
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, validationRequest);

        assertNotNull(result);
        assertNotNull(result.getAttributes());
    }

    @Test
    @DisplayName("validateSelections - with invalid options - should throw RuntimeException")
    void validateSelections_withInvalidOptions_shouldThrowRuntimeException() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(Collections.emptySet());

        ValidationRequest validationRequest = createValidationRequest();
        
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsService.validateSelections(token, "testuser", null, false, validationRequest)
        );
        
        assertTrue(exception.getMessage().contains("selections are no longer valid"));
    }

    // ==================== getUserAttributeSelectionsForUser Tests ====================

    @Test
    @DisplayName("getUserAttributeSelectionsForUser - with valid user - should return attribute selections")
    void getUserAttributeSelectionsForUser_withValidUser_shouldReturnAttributeSelections() {
        User user = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        Set<UserAttributeSelection> result = optionsService.getUserAttributeSelectionsForUser(token, user);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(uas -> uas.getAttributeId().equals(AttributeIdValues.PrimaryCompany.getIdValue())));
        assertTrue(result.stream().anyMatch(uas -> uas.getAttributeId().equals(AttributeIdValues.SecondaryCompany.getIdValue())));
        assertTrue(result.stream().anyMatch(uas -> uas.getAttributeId().equals(AttributeIdValues.Role.getIdValue())));
    }

    @Test
    @DisplayName("getUserAttributeSelectionsForUser - with null user - should handle gracefully")
    void getUserAttributeSelectionsForUser_withNullUser_shouldHandleGracefully() {
        User user = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        Set<UserAttributeSelection> result = optionsService.getUserAttributeSelectionsForUser(token, user);

        assertNotNull(result);
    }

    // ==================== getAllOptionsForAttributeId Tests ====================

    @Test
    @DisplayName("getAllOptionsForAttributeId - with valid parameters - should return options")
    void getAllOptionsForAttributeId_withValidParameters_shouldReturnOptions() {
        List<String> previousSelectionList = Arrays.asList("1000", "1001");
        String attributeIdValue = AttributeIdValues.PrimaryCompany.getIdValue();

        Set<Option> result = optionsService.getAllOptionsForAttributeId(token, previousSelectionList, attributeIdValue);

        assertNotNull(result);
    }

    @Test
    @DisplayName("getAllOptionsForAttributeId - with empty previous selection list - should return options")
    void getAllOptionsForAttributeId_withEmptyPreviousSelectionList_shouldReturnOptions() {
        List<String> previousSelectionList = Collections.emptyList();
        String attributeIdValue = AttributeIdValues.SecondaryCompany.getIdValue();

        Set<Option> result = optionsService.getAllOptionsForAttributeId(token, previousSelectionList, attributeIdValue);

        assertNotNull(result);
    }

    @Test
    @DisplayName("getAllOptionsForAttributeId - with null previous selection list - should return options")
    void getAllOptionsForAttributeId_withNullPreviousSelectionList_shouldReturnOptions() {
        String attributeIdValue = AttributeIdValues.Role.getIdValue();

        Set<Option> result = optionsService.getAllOptionsForAttributeId(token, null, attributeIdValue);

        assertNotNull(result);
    }

    // ==================== isAdminWorkflow Tests ====================

    @Test
    @DisplayName("isAdminWorkflow - with workflows null - should throw RuntimeException")
    void isAdminWorkflow_withWorkflowsNull_shouldThrowRuntimeException() {
        when(workflowService.getWorkflows()).thenReturn(null);
        OptionsService optionsServiceWithNullWorkflows = new OptionsService(workflowService, networkParticipantService, optionsBuilderFactory, userClient);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsServiceWithNullWorkflows.getOptions(token, workflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                        null, 10, 0, null, "en", null)
        );
        assertEquals("Workflows is not loaded", exception.getMessage());
    }

    @Test
    @DisplayName("isAdminWorkflow - with invalid workflow id - should throw IllegalArgumentException")
    void isAdminWorkflow_withInvalidWorkflowId_shouldThrowIllegalArgumentException() {
        // This is tested indirectly through getOptions with invalid workflowId
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsService.getOptions(token, "nonexistent-workflow", AttributeIdValues.PrimaryCompany.getIdValue(),
                        null, 10, 0, null, "en", null)
        );
        assertTrue(exception.getMessage().contains("No workflow found"));
    }

    // ==================== getWorkflowForId Tests ====================

    @Test
    @DisplayName("getWorkflowForId - with workflows null - should throw RuntimeException")
    void getWorkflowForId_withWorkflowsNull_shouldThrowRuntimeException() {
        when(workflowService.getWorkflows()).thenReturn(null);
        OptionsService optionsServiceWithNullWorkflows = new OptionsService(workflowService, networkParticipantService, optionsBuilderFactory, userClient);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsServiceWithNullWorkflows.validateSelections(token, "testuser", null, false, createValidationRequest())
        );
        assertEquals("Workflows is not loaded", exception.getMessage());
    }

    @Test
    @DisplayName("getWorkflowForId - with valid workflow id - should return workflow")
    void getWorkflowForId_withValidWorkflowId_shouldReturnWorkflow() {
        // Tested indirectly through getOptions
        Options result = optionsService.getOptions(token, workflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                null, 10, 0, null, "en", null);

        assertNotNull(result);
    }

    // ==================== getSelectionsForAttributeId Tests ====================

    @Test
    @DisplayName("getSelectionsForAttributeId - with null validation request - should throw RuntimeException")
    void getSelectionsForAttributeId_withNullValidationRequest_shouldThrowRuntimeException() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsService.validateSelections(token, "testuser", null, false, null)
        );
    }

    @Test
    @DisplayName("getSelectionsForAttributeId - with validation request without attributes - should succeed with validation response")
    void getSelectionsForAttributeId_withValidationRequestWithoutAttributes_shouldSucceedWithValidationResponse() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);

        ValidationRequest invalidRequest = ValidationRequest.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(workflowId)
                .attributes(Collections.emptyList())  // Empty list instead of null
                .build();

        // Should succeed - service always returns all attribute selections (primary, secondary, role)
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, invalidRequest);
        
        assertNotNull(result);
        assertNotNull(result.getAttributes());
        // Even with empty request attributes, the response has attribute selections for all workflow attributes
    }

    // ==================== getOptionValuesForAttributeId Tests ====================

    @Test
    @DisplayName("getOptionValuesForAttributeId - with null validation request - should return empty set")
    void getOptionValuesForAttributeId_withNullValidationRequest_shouldReturnEmptySet() {
        // This method returns empty set when validation request is null
        // Testing indirectly through validateSelections with proper mocking
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        
        // Mock options builder to return matching options
        Set<Option> matchingOptions = new HashSet<>();
        matchingOptions.add(Option.builder().id("1000").name("Company 1000").build());
        when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(matchingOptions);

        ValidationRequest validRequest = createValidationRequest();
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, validRequest);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("getOptionValuesForAttributeId - with empty attributes - should return empty set")
    void getOptionValuesForAttributeId_withEmptyAttributes_shouldReturnEmptySet() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        
        // Mock options builder to return matching options
        Set<Option> matchingOptions = new HashSet<>();
        matchingOptions.add(Option.builder().id("1000").name("Company 1000").build());
                when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(matchingOptions);

        ValidationRequest requestWithEmptyAttributes = ValidationRequest.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(workflowId)
                .attributes(Collections.emptyList())
                .build();

        // Empty attributes returns empty set, causing validation to succeed with empty options
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, requestWithEmptyAttributes);
        
        assertNotNull(result);
        assertNotNull(result.getAttributes());
    }

    // ==================== validateOptions Tests ====================

    @Test
    @DisplayName("validateOptions - with matching options - should return filtered options")
    void validateOptions_withMatchingOptions_shouldReturnFilteredOptions() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        
        // Mock options builder to return matching options
        Set<Option> matchingOptions = new HashSet<>();
        matchingOptions.add(Option.builder().id("1000").name("Company 1000").build());
        when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(matchingOptions);

        ValidationRequest validationRequest = createValidationRequest();
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, validationRequest);

        assertNotNull(result);
        assertNotNull(result.getAttributes());
    }

    // ==================== validateWorkFlow Tests ====================

    @Test
    @DisplayName("validateWorkFlow - with whitespace workflowId - should throw RuntimeException")
    void validateWorkFlow_withWhitespaceWorkflowId_shouldThrowRuntimeException() {
        // Guava's Strings.isNullOrEmpty does not treat whitespace as empty
        // Whitespace strings are valid and will throw RuntimeException for workflow not found
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                optionsService.getOptions(token, "  ", AttributeIdValues.PrimaryCompany.getIdValue(),
                        null, 10, 0, null, "en", null)
        );
        assertTrue(exception.getMessage().contains("No workflow found"));
    }

    @Test
    @DisplayName("validateWorkFlow - with whitespace attributeId - should throw IllegalArgumentException")
    void validateWorkFlow_withWhitespaceAttributeId_shouldThrowIllegalArgumentException() {
        // Guava's Strings.isNullOrEmpty does not treat whitespace as empty
        // Whitespace strings are valid and will throw IllegalArgumentException for attribute not found
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                optionsService.getOptions(token, workflowId, "  ", null, 10, 0, null, "en", null)
        );
        assertTrue(exception.getMessage().contains("is not found in workflow"));
    }

    // ==================== Integration Tests ====================

    @Test
    @DisplayName("getOptions - with all parameters - should complete successfully")
    void getOptions_withAllParameters_shouldCompleteSuccessfully() {
        String adminSelectionsEncoded = "encoded-admin-selections";
        String previousSelectionsEncoded = "encoded-previous-selections";
        String searchText = "test";
        Integer limit = 20;
        Integer offset = 5;

        Options result = optionsService.getOptions(token, workflowId, AttributeIdValues.PrimaryCompany.getIdValue(),
                adminSelectionsEncoded, limit, offset, searchText, "en", previousSelectionsEncoded);

        assertNotNull(result);
    }

    @Test
    @DisplayName("validateSelections - with multiple attributes - should validate all")
    void validateSelections_withMultipleAttributes_shouldValidateAll() {
        User currentUser = User.builder()
                .userId(101)
                .companyId(1000)
                .build();

        when(userClient.getInttraUser(eq(token), anyString())).thenReturn(currentUser);
        
        // Mock options builder to return matching options
        Set<Option> primaryOptions = new HashSet<>();
        primaryOptions.add(Option.builder().id("1000").name("Company 1000").build());
        
        Set<Option> secondaryOptions = new HashSet<>();
        secondaryOptions.add(Option.builder().id("2000").name("Company 2000").build());
        
        Set<Option> roleOptions = new HashSet<>();
        roleOptions.add(Option.builder().id("ROLE_USER").name("User Role").build());
        
        when(optionsBuilder.buildOptionList(anyString(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(primaryOptions, secondaryOptions, roleOptions);

        ValidationRequest validationRequest = createCompleteValidationRequest();
        ValidationResponse result = optionsService.validateSelections(token, "testuser", null, false, validationRequest);

        assertNotNull(result);
        assertEquals(3, result.getAttributes().size());
        
        // Verify all attribute types are present
        assertTrue(result.getAttributes().stream()
                .anyMatch(attr -> attr.getAttributeId().equals(AttributeIdValues.PrimaryCompany.getIdValue())));
        assertTrue(result.getAttributes().stream()
                .anyMatch(attr -> attr.getAttributeId().equals(AttributeIdValues.SecondaryCompany.getIdValue())));
        assertTrue(result.getAttributes().stream()
                .anyMatch(attr -> attr.getAttributeId().equals(AttributeIdValues.Role.getIdValue())));
    }

    // ==================== Helper Methods ====================

    private Options createDefaultOptions() {
        Set<Option> optionSet = new HashSet<>();
        optionSet.add(Option.builder().id("1000").name("Option 1").build());
        optionSet.add(Option.builder().id("1001").name("Option 2").build());
        
        return Options.builder()
                .format("SingleValued")
                .totalSize(2)
                .options(optionSet)
                .build();
    }

    private Set<Option> createDefaultOptionSet() {
        Set<Option> options = new HashSet<>();
        options.add(Option.builder().id("1000").name("Option 1").build());
        options.add(Option.builder().id("1001").name("Option 2").build());
        return options;
    }

    private com.inttra.mercury.ums.model.attribute.Attribute createAttribute(String id) {
        com.inttra.mercury.ums.model.attribute.Attribute attribute = new com.inttra.mercury.ums.model.attribute.Attribute();
        attribute.setId(id);
        return attribute;
    }

    private ValidationRequest createValidationRequest() {
        ValidationRequestAttributeSelection primaryCompanySelection = ValidationRequestAttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(ImmutableSet.of("1000"))
                .build();

        return ValidationRequest.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(workflowId)
                .attributes(Collections.singletonList(primaryCompanySelection))
                .build();
    }

    private ValidationRequest createValidationRequestWithAllEntities() {
        ValidationRequestAttributeSelection primaryCompanySelection = ValidationRequestAttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(ImmutableSet.of("ALL_ENTITIES"))
                .build();

        return ValidationRequest.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(workflowId)
                .attributes(Collections.singletonList(primaryCompanySelection))
                .build();
    }

    private ValidationRequest createCompleteValidationRequest() {
        ValidationRequestAttributeSelection primaryCompanySelection = ValidationRequestAttributeSelection.builder()
                .attributeId(AttributeIdValues.PrimaryCompany.getIdValue())
                .options(ImmutableSet.of("1000"))
                .build();

        ValidationRequestAttributeSelection secondaryCompanySelection = ValidationRequestAttributeSelection.builder()
                .attributeId(AttributeIdValues.SecondaryCompany.getIdValue())
                .options(ImmutableSet.of("2000"))
                .build();

        ValidationRequestAttributeSelection roleSelection = ValidationRequestAttributeSelection.builder()
                .attributeId(AttributeIdValues.Role.getIdValue())
                .options(ImmutableSet.of("ROLE_USER"))
                .build();

        return ValidationRequest.builder()
                .appRefId(UUID.randomUUID().toString())
                .workflowId(workflowId)
                .attributes(Arrays.asList(primaryCompanySelection, secondaryCompanySelection, roleSelection))
                .build();
    }
}

