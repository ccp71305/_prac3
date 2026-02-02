package com.inttra.mercury.ums.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.ums.model.ErrorResponse;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.user.DeprovisioningRequest;
import com.inttra.mercury.ums.model.user.DeprovisioningResponse;
import com.inttra.mercury.ums.model.user.ProvisioningRequest;
import com.inttra.mercury.ums.model.user.ProvisioningModificationRequest;
import com.inttra.mercury.ums.model.user.UserProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserSelections;
import com.inttra.mercury.ums.model.user.Users;
import com.inttra.mercury.ums.model.validation.ValidationRequest;
import com.inttra.mercury.ums.model.validation.ValidationResponse;
import com.inttra.mercury.ums.model.workflows.Workflows;
import com.inttra.mercury.ums.services.OptionsService;
import com.inttra.mercury.ums.services.UserMgmtService;
import com.inttra.mercury.ums.services.WorkflowService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.Enumeration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UMSServiceResource - Unit Tests")
class UMSServiceResourceUnitTest {

    @Mock
    private WorkflowService workflowService;

    @Mock
    private OptionsService optionsService;

    @Mock
    private UserMgmtService userMgmtService;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private UMSServiceResource umsServiceResource;

    private InttraPrincipal testPrincipal;

    @BeforeEach
    void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("testUser");
        testPrincipal.setCompanyId(1000);
        
        // Setup common request mocking
        when(httpServletRequest.getMethod()).thenReturn("GET");
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("http://test.com/ums/test"));
        when(httpServletRequest.getQueryString()).thenReturn("param=value");
        when(httpServletRequest.getHeaderNames()).thenReturn(Collections.emptyEnumeration());
        when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer token123");
        when(httpServletRequest.getHeader("current-user")).thenReturn("testuser@test.com");
    }

    // ==================== getWorkflows Tests ====================

    @Test
    @DisplayName("getWorkflows - successful retrieval - should return workflows")
    void getWorkflows_successfulRetrieval_shouldReturnWorkflows() {
        Workflows expectedWorkflows = new Workflows();
        when(workflowService.getWorkflows()).thenReturn(expectedWorkflows);

        Workflows result = umsServiceResource.getWorkflows(httpServletRequest);

        assertNotNull(result);
        assertEquals(expectedWorkflows, result);
        verify(workflowService, times(1)).getWorkflows();
    }

    @Test
    @DisplayName("getWorkflows - service throws exception - should throw WebApplicationException")
    void getWorkflows_serviceThrowsException_shouldThrowWebApplicationException() {
        when(workflowService.getWorkflows()).thenThrow(new RuntimeException("Service error"));

        assertThrows(WebApplicationException.class, () ->
                umsServiceResource.getWorkflows(httpServletRequest)
        );
    }

    // ==================== getOptions Tests ====================

    @Test
    @DisplayName("getOptions - successful retrieval - should return options")
    void getOptions_successfulRetrieval_shouldReturnOptions() {
        Options expectedOptions = new Options();
        when(optionsService.getOptions(anyString(), anyString(), anyString(), anyString(),
                anyInt(), anyInt(), anyString(), anyString(), anyString()))
                .thenReturn(expectedOptions);

        Response response = umsServiceResource.getOptions(httpServletRequest,
                "workflow1", "attr1", "app1", 10, 0, "search", "en", "prev", "admin");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(expectedOptions, response.getEntity());
        verify(optionsService, times(1)).getOptions(anyString(), anyString(), anyString(),
                anyString(), anyInt(), anyInt(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("getOptions - IllegalArgumentException - should return BAD_REQUEST")
    void getOptions_illegalArgumentException_shouldReturnBadRequest() {
        when(optionsService.getOptions(anyString(), anyString(), anyString(), anyString(),
                anyInt(), anyInt(), anyString(), anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Invalid argument"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.getOptions(httpServletRequest, "workflow1", "attr1", "app1",
                        10, 0, "search", "en", "prev", "admin")
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getOptions - generic exception - should return INTERNAL_SERVER_ERROR")
    void getOptions_genericException_shouldReturnInternalServerError() {
        when(optionsService.getOptions(anyString(), anyString(), anyString(), anyString(),
                anyInt(), anyInt(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Service error"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.getOptions(httpServletRequest, "workflow1", "attr1", "app1",
                        10, 0, "search", "en", "prev", "admin")
        );

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== validateSelection Tests ====================

    @Test
    @DisplayName("validateSelection - successful validation - should return OK")
    void validateSelection_successfulValidation_shouldReturnOk() {
        ValidationRequest validationRequest = new ValidationRequest();
        ValidationResponse expectedResponse = new ValidationResponse();
        
        when(optionsService.validateSelections(anyString(), anyString(), anyString(),
                anyBoolean(), any(ValidationRequest.class)))
                .thenReturn(expectedResponse);

        Response response = umsServiceResource.validateSelection(httpServletRequest,
                "admin", "app1", true, validationRequest);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(expectedResponse, response.getEntity());
    }

    @Test
    @DisplayName("validateSelection - with null useOptionName - should default to false")
    void validateSelection_withNullUseOptionName_shouldDefaultToFalse() {
        ValidationRequest validationRequest = new ValidationRequest();
        ValidationResponse expectedResponse = new ValidationResponse();
        
        when(optionsService.validateSelections(anyString(), anyString(), anyString(),
                eq(false), any(ValidationRequest.class)))
                .thenReturn(expectedResponse);

        Response response = umsServiceResource.validateSelection(httpServletRequest,
                "admin", "app1", null, validationRequest);

        assertNotNull(response);
        verify(optionsService, times(1)).validateSelections(anyString(), anyString(),
                anyString(), eq(false), any(ValidationRequest.class));
    }

    @Test
    @DisplayName("validateSelection - SecurityException - should return FORBIDDEN")
    void validateSelection_securityException_shouldReturnForbidden() {
        ValidationRequest validationRequest = new ValidationRequest();
        
        when(optionsService.validateSelections(anyString(), anyString(), anyString(),
                anyBoolean(), any(ValidationRequest.class)))
                .thenThrow(new SecurityException("Access denied"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.validateSelection(httpServletRequest, "admin", "app1",
                        true, validationRequest)
        );

        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
        ErrorResponse errorResponse = (ErrorResponse) exception.getResponse().getEntity();
        assertNotNull(errorResponse);
        assertEquals("invalidIvuser", errorResponse.getErrors().get(0));
    }

    @Test
    @DisplayName("validateSelection - WebApplicationException - should propagate exception")
    void validateSelection_webApplicationException_shouldPropagateException() {
        ValidationRequest validationRequest = new ValidationRequest();
        WebApplicationException originalException = new WebApplicationException(
                Response.status(Response.Status.BAD_REQUEST).build());
        
        when(optionsService.validateSelections(anyString(), anyString(), anyString(),
                anyBoolean(), any(ValidationRequest.class)))
                .thenThrow(originalException);

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.validateSelection(httpServletRequest, "admin", "app1",
                        true, validationRequest)
        );

        assertEquals(originalException, exception);
    }

    @Test
    @DisplayName("validateSelection - generic exception - should return BAD_REQUEST with selection error")
    void validateSelection_genericException_shouldReturnBadRequestWithSelectionError() {
        ValidationRequest validationRequest = new ValidationRequest();
        
        when(optionsService.validateSelections(anyString(), anyString(), anyString(),
                anyBoolean(), any(ValidationRequest.class)))
                .thenThrow(new RuntimeException("Validation failed"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.validateSelection(httpServletRequest, "admin", "app1",
                        true, validationRequest)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== getManagedUsers Tests ====================

    @Test
    @DisplayName("getManagedUsers - successful retrieval - should return users")
    void getManagedUsers_successfulRetrieval_shouldReturnUsers() {
        Users expectedUsers = new Users();
        
        when(userMgmtService.getAllManagedUsers(anyString(), anyString(), anyString()))
                .thenReturn(expectedUsers);

        Users result = umsServiceResource.getManagedUsers(httpServletRequest, "admin", "app1");

        assertNotNull(result);
        assertEquals(expectedUsers, result);
        verify(userMgmtService, times(1)).getAllManagedUsers(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("getManagedUsers - service throws exception - should throw WebApplicationException with BAD_REQUEST")
    void getManagedUsers_serviceThrowsException_shouldThrowWebApplicationExceptionWithBadRequest() {
        when(userMgmtService.getAllManagedUsers(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Service error"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.getManagedUsers(httpServletRequest, "admin", "app1")
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        ErrorResponse errorResponse = (ErrorResponse) exception.getResponse().getEntity();
        assertNotNull(errorResponse);
    }

    // ==================== getUserSelections Tests ====================

    @Test
    @DisplayName("getUserSelections - successful retrieval - should return user selections")
    void getUserSelections_successfulRetrieval_shouldReturnUserSelections() {
        UserSelections expectedSelections = new UserSelections();
        
        when(userMgmtService.getUserSelections(anyString(), anyString(), anyString(),
                anyString(), anyString()))
                .thenReturn(expectedSelections);

        UserSelections result = umsServiceResource.getUserSelections(httpServletRequest,
                "admin", "app1", "user123");

        assertNotNull(result);
        assertEquals(expectedSelections, result);
        verify(userMgmtService, times(1)).getUserSelections(anyString(), anyString(),
                anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("getUserSelections - NotFoundException - should return NOT_FOUND")
    void getUserSelections_notFoundException_shouldReturnNotFound() {
        when(userMgmtService.getUserSelections(anyString(), anyString(), anyString(),
                anyString(), anyString()))
                .thenThrow(new NotFoundException("User not found"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.getUserSelections(httpServletRequest, "admin", "app1", "user123")
        );

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        ErrorResponse errorResponse = (ErrorResponse) exception.getResponse().getEntity();
        assertNotNull(errorResponse);
        assertEquals("userNotFound", errorResponse.getErrors().get(0));
    }

    @Test
    @DisplayName("getUserSelections - generic exception - should return BAD_REQUEST")
    void getUserSelections_genericException_shouldReturnBadRequest() {
        when(userMgmtService.getUserSelections(anyString(), anyString(), anyString(),
                anyString(), anyString()))
                .thenThrow(new RuntimeException("Service error"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.getUserSelections(httpServletRequest, "admin", "app1", "user123")
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        ErrorResponse errorResponse = (ErrorResponse) exception.getResponse().getEntity();
        assertNotNull(errorResponse);
        assertEquals("userNotFound", errorResponse.getErrors().get(0));
    }

    // ==================== createUserOrUpdateUserProfile Tests ====================

    @Test
    @DisplayName("createUserOrUpdateUserProfile - with selections - should add user")
    void createUserOrUpdateUserProfile_withSelections_shouldAddUser() {
        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setSelections(Collections.emptyList());
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        Response response = umsServiceResource.createUserOrUpdateUserProfile(httpServletRequest,
                securityContext, true, "admin", "app1", "user123", request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(userMgmtService, times(1)).addUser(any(InttraPrincipal.class), anyString(),
                anyString(), anyString(), anyBoolean(), anyString(), any(UserProvisioningRequest.class));
    }

    @Test
    @DisplayName("createUserOrUpdateUserProfile - without selections - should update user profile")
    void createUserOrUpdateUserProfile_withoutSelections_shouldUpdateUserProfile() {
        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setSelections(null);
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        Response response = umsServiceResource.createUserOrUpdateUserProfile(httpServletRequest,
                securityContext, false, "admin", "app1", "user123", request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(userMgmtService, times(1)).updateUserProfile(anyString(), anyString(),
                anyString(), anyBoolean(), anyString(), any(UserProvisioningRequest.class));
    }

    @Test
    @DisplayName("createUserOrUpdateUserProfile - with null useOptionName - should default to false")
    void createUserOrUpdateUserProfile_withNullUseOptionName_shouldDefaultToFalse() {
        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setSelections(Collections.emptyList());
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        Response response = umsServiceResource.createUserOrUpdateUserProfile(httpServletRequest,
                securityContext, null, "admin", "app1", "user123", request);

        assertNotNull(response);
        verify(userMgmtService, times(1)).addUser(any(InttraPrincipal.class), anyString(),
                anyString(), anyString(), eq(false), anyString(), any(UserProvisioningRequest.class));
    }

    @Test
    @DisplayName("createUserOrUpdateUserProfile - NotFoundException - should return NOT_FOUND")
    void createUserOrUpdateUserProfile_notFoundException_shouldReturnNotFound() {
        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setSelections(Collections.emptyList());
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        doThrow(new NotFoundException("User not found")).when(userMgmtService)
                .addUser(any(InttraPrincipal.class), anyString(), anyString(), anyString(),
                        anyBoolean(), anyString(), any(UserProvisioningRequest.class));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.createUserOrUpdateUserProfile(httpServletRequest, securityContext,
                        true, "admin", "app1", "user123", request)
        );

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("createUserOrUpdateUserProfile - generic exception - should return BAD_REQUEST")
    void createUserOrUpdateUserProfile_genericException_shouldReturnBadRequest() {
        UserProvisioningRequest request = new UserProvisioningRequest();
        request.setSelections(Collections.emptyList());
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        doThrow(new RuntimeException("Service error")).when(userMgmtService)
                .addUser(any(InttraPrincipal.class), anyString(), anyString(), anyString(),
                        anyBoolean(), anyString(), any(UserProvisioningRequest.class));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.createUserOrUpdateUserProfile(httpServletRequest, securityContext,
                        true, "admin", "app1", "user123", request)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== addSelectionsToUser Tests ====================

    @Test
    @DisplayName("addSelectionsToUser - successful addition - should return OK")
    void addSelectionsToUser_successfulAddition_shouldReturnOk() {
        ProvisioningRequest provisioningRequest = new ProvisioningRequest();

        Response response = umsServiceResource.addSelectionsToUser(httpServletRequest,
                true, "admin", "user123", provisioningRequest);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(userMgmtService, times(1)).addNewSelections(anyString(), anyString(),
                anyString(), anyString(), anyBoolean(), any(ProvisioningRequest.class));
    }

    @Test
    @DisplayName("addSelectionsToUser - with null useOptionName - should default to false")
    void addSelectionsToUser_withNullUseOptionName_shouldDefaultToFalse() {
        ProvisioningRequest provisioningRequest = new ProvisioningRequest();

        Response response = umsServiceResource.addSelectionsToUser(httpServletRequest,
                null, "admin", "user123", provisioningRequest);

        assertNotNull(response);
        verify(userMgmtService, times(1)).addNewSelections(anyString(), anyString(),
                anyString(), anyString(), eq(false), any(ProvisioningRequest.class));
    }

    @Test
    @DisplayName("addSelectionsToUser - service throws exception - should return BAD_REQUEST with error selections")
    void addSelectionsToUser_serviceThrowsException_shouldReturnBadRequestWithErrorSelections() {
        ProvisioningRequest provisioningRequest = new ProvisioningRequest();
        
        doThrow(new RuntimeException("Service error")).when(userMgmtService)
                .addNewSelections(anyString(), anyString(), anyString(), anyString(),
                        anyBoolean(), any(ProvisioningRequest.class));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.addSelectionsToUser(httpServletRequest, true, "admin",
                        "user123", provisioningRequest)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== modifySelection Tests ====================

    @Test
    @DisplayName("modifySelection - successful modification - should return OK")
    void modifySelection_successfulModification_shouldReturnOk() {
        ProvisioningModificationRequest modificationRequest = new ProvisioningModificationRequest();
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        Response response = umsServiceResource.modifySelection(httpServletRequest, securityContext,
                "admin", true, "user123", modificationRequest);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(userMgmtService, times(1)).modifySelection(anyString(), anyString(), anyString(),
                anyBoolean(), anyString(), any(InttraPrincipal.class),
                any(ProvisioningModificationRequest.class));
    }

    @Test
    @DisplayName("modifySelection - with null useOptionName - should default to false")
    void modifySelection_withNullUseOptionName_shouldDefaultToFalse() {
        ProvisioningModificationRequest modificationRequest = new ProvisioningModificationRequest();
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        Response response = umsServiceResource.modifySelection(httpServletRequest, securityContext,
                "admin", null, "user123", modificationRequest);

        assertNotNull(response);
        verify(userMgmtService, times(1)).modifySelection(anyString(), anyString(), anyString(),
                eq(false), anyString(), any(InttraPrincipal.class),
                any(ProvisioningModificationRequest.class));
    }

    @Test
    @DisplayName("modifySelection - service throws exception - should return BAD_REQUEST with error response")
    void modifySelection_serviceThrowsException_shouldReturnBadRequestWithErrorResponse() {
        ProvisioningModificationRequest modificationRequest = new ProvisioningModificationRequest();
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        doThrow(new RuntimeException("Modification error")).when(userMgmtService)
                .modifySelection(anyString(), anyString(), anyString(), anyBoolean(), anyString(),
                        any(InttraPrincipal.class), any(ProvisioningModificationRequest.class));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.modifySelection(httpServletRequest, securityContext, "admin",
                        true, "user123", modificationRequest)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        ErrorResponse errorResponse = (ErrorResponse) exception.getResponse().getEntity();
        assertNotNull(errorResponse);
    }

    // ==================== deleteSelections Tests ====================

    @Test
    @DisplayName("deleteSelections - successful deletion - should return OK with deprovisioning response")
    void deleteSelections_successfulDeletion_shouldReturnOkWithDeprovisioningResponse() {
        DeprovisioningRequest deprovisioningRequest = new DeprovisioningRequest();

        Response response = umsServiceResource.deleteSelections(httpServletRequest,
                true, "admin", "user123", deprovisioningRequest);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        DeprovisioningResponse deprovisioningResponse = (DeprovisioningResponse) response.getEntity();
        assertNotNull(deprovisioningResponse);
        assertEquals(true, deprovisioningResponse.getUserDeprovisioned());
        verify(userMgmtService, times(1)).deleteSelections(anyString(), anyString(),
                anyString(), anyString(), anyBoolean(), any(DeprovisioningRequest.class));
    }

    @Test
    @DisplayName("deleteSelections - with null useOptionName - should default to false")
    void deleteSelections_withNullUseOptionName_shouldDefaultToFalse() {
        DeprovisioningRequest deprovisioningRequest = new DeprovisioningRequest();

        Response response = umsServiceResource.deleteSelections(httpServletRequest,
                null, "admin", "user123", deprovisioningRequest);

        assertNotNull(response);
        verify(userMgmtService, times(1)).deleteSelections(anyString(), anyString(),
                anyString(), anyString(), eq(false), any(DeprovisioningRequest.class));
    }

    @Test
    @DisplayName("deleteSelections - service throws exception - should return BAD_REQUEST")
    void deleteSelections_serviceThrowsException_shouldReturnBadRequest() {
        DeprovisioningRequest deprovisioningRequest = new DeprovisioningRequest();
        
        doThrow(new RuntimeException("Deletion error")).when(userMgmtService)
                .deleteSelections(anyString(), anyString(), anyString(), anyString(),
                        anyBoolean(), any(DeprovisioningRequest.class));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                umsServiceResource.deleteSelections(httpServletRequest, true, "admin",
                        "user123", deprovisioningRequest)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== parseRequest Tests (private method - tested via public methods) ====================

    @Test
    @DisplayName("parseRequest - with headers - should parse correctly")
    void parseRequest_withHeaders_shouldParseCorrectly() {
        Enumeration<String> headerNames = Collections.enumeration(Collections.singletonList("X-Custom-Header"));
        when(httpServletRequest.getHeaderNames()).thenReturn(headerNames);
        when(httpServletRequest.getHeader("X-Custom-Header")).thenReturn("custom-value");
        when(workflowService.getWorkflows()).thenReturn(new Workflows());

        // Call a method that uses parseRequest
        umsServiceResource.getWorkflows(httpServletRequest);

        // Verify the method was called (parseRequest is private but gets called)
        verify(httpServletRequest, times(1)).getMethod();
        verify(httpServletRequest, times(1)).getRequestURL();
    }

    @Test
    @DisplayName("parseRequest - with exception getting method - should handle gracefully")
    void parseRequest_withExceptionGettingMethod_shouldHandleGracefully() {
        when(httpServletRequest.getMethod()).thenThrow(new RuntimeException("Error getting method"));
        when(workflowService.getWorkflows()).thenReturn(new Workflows());

        // Should not throw exception even if parseRequest encounters error
        Workflows result = umsServiceResource.getWorkflows(httpServletRequest);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("parseRequest - with exception getting headers - should handle gracefully")
    void parseRequest_withExceptionGettingHeaders_shouldHandleGracefully() {
        when(httpServletRequest.getHeaderNames()).thenThrow(new RuntimeException("Error getting headers"));
        when(workflowService.getWorkflows()).thenReturn(new Workflows());

        // Should not throw exception even if parseRequest encounters error
        Workflows result = umsServiceResource.getWorkflows(httpServletRequest);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("parseRequest - with ignored headers - should not include them")
    void parseRequest_withIgnoredHeaders_shouldNotIncludeThem() {
        // Setup headers including some that should be ignored
        Enumeration<String> headerNames = Collections.enumeration(
                java.util.Arrays.asList("Authorization", "Accept", "X-Custom-Header"));
        when(httpServletRequest.getHeaderNames()).thenReturn(headerNames);
        when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer token");
        when(httpServletRequest.getHeader("Accept")).thenReturn("application/json");
        when(httpServletRequest.getHeader("X-Custom-Header")).thenReturn("custom-value");
        when(workflowService.getWorkflows()).thenReturn(new Workflows());

        umsServiceResource.getWorkflows(httpServletRequest);

        // Verify the method processed the request
        verify(httpServletRequest, times(1)).getHeaderNames();
    }

    // ==================== Edge Cases and Additional Coverage ====================

    @Test
    @DisplayName("getOptions - with null limit and offset - should handle gracefully")
    void getOptions_withNullLimitAndOffset_shouldHandleGracefully() {
        Options expectedOptions = new Options();
        when(optionsService.getOptions(anyString(), anyString(), anyString(), anyString(),
                isNull(), isNull(), anyString(), anyString(), anyString()))
                .thenReturn(expectedOptions);

        Response response = umsServiceResource.getOptions(httpServletRequest,
                "workflow1", "attr1", "app1", null, null, "search", "en", "prev", "admin");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("getManagedUsers - with null adminSelections - should handle gracefully")
    void getManagedUsers_withNullAdminSelections_shouldHandleGracefully() {
        Users expectedUsers = new Users();
        when(userMgmtService.getAllManagedUsers(anyString(), anyString(), isNull()))
                .thenReturn(expectedUsers);

        Users result = umsServiceResource.getManagedUsers(httpServletRequest, null, "app1");

        assertNotNull(result);
        verify(userMgmtService, times(1)).getAllManagedUsers(anyString(), anyString(), isNull());
    }
}
