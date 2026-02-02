package com.inttra.mercury.geography.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("PartnerCustomLocationResource - Unit Tests")
class PartnerCustomLocationResourceUnitTest {

    @Mock
    private PartnerCustomLocationService partnerCustomLocationService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private PartnerCustomLocationResource resource;

    private User testPrincipal;
    private PartnerCustomLocationRequest testRequest;
    private PartnerCustomLocation testLocation;

    @BeforeEach
    void setUp() {
        // Given: Set up test data
        Set<String> roles = new HashSet<>();
        roles.add("NETWORK_ADMIN");
        
        testPrincipal = User.builder()
                .userId(123)
                .companyId(1000)
                .loginName("testuser")
                .firstName("Test")
                .surName("User")
                .roles(roles)
                .build();
        
        testRequest = new PartnerCustomLocationRequest();
        testRequest.setInttraCompanyId("1000");
        testRequest.setCustomLocationId(100);
        
        testLocation = new PartnerCustomLocation();
        testLocation.setInttraCompanyId("1000");
        testLocation.setCustomLocationId(100);
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
    }

    // addPartnerCustomLocation tests

    @Test
    @DisplayName("addPartnerCustomLocation - with valid request - should return created location")
    void addPartnerCustomLocation_withValidRequest_shouldReturnCreatedLocation() {
        // Given: Mock service to return a valid location
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenReturn(testLocation);

        // When: Call addPartnerCustomLocation
        PartnerCustomLocation result = resource.addPartnerCustomLocation(securityContext, testRequest);

        // Then: Should return the created location
        assertNotNull(result);
        assertEquals("1000", result.getInttraCompanyId());
        assertEquals(100, result.getCustomLocationId());
        verify(partnerCustomLocationService, times(1)).addPartnerCustomLocation(testRequest, "testuser");
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with valid request - should extract username from security context")
    void addPartnerCustomLocation_withValidRequest_shouldExtractUsernameFromSecurityContext() {
        // Given: Mock service
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenReturn(testLocation);

        // When: Call addPartnerCustomLocation
        resource.addPartnerCustomLocation(securityContext, testRequest);

        // Then: Should call service with correct username
        verify(partnerCustomLocationService, times(1)).addPartnerCustomLocation(testRequest, "testuser");
        verify(securityContext, times(1)).getUserPrincipal();
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with IllegalArgumentException - should throw WebApplicationException with BAD_REQUEST")
    void addPartnerCustomLocation_withIllegalArgumentException_shouldThrowWebApplicationExceptionWithBadRequest() {
        // Given: Mock service to throw IllegalArgumentException
        String errorMessage = "Invalid custom location data";
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenThrow(new IllegalArgumentException(errorMessage));

        // When/Then: Should throw WebApplicationException with BAD_REQUEST status
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.addPartnerCustomLocation(securityContext, testRequest)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(errorMessage, exception.getMessage());
        verify(partnerCustomLocationService, times(1)).addPartnerCustomLocation(testRequest, "testuser");
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with IllegalArgumentException - should preserve exception message")
    void addPartnerCustomLocation_withIllegalArgumentException_shouldPreserveExceptionMessage() {
        // Given: Mock service to throw IllegalArgumentException with specific message
        String errorMessage = "Duplicate custom location";
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenThrow(new IllegalArgumentException(errorMessage));

        // When/Then: Should throw WebApplicationException with same message
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.addPartnerCustomLocation(securityContext, testRequest)
        );

        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with valid request - should call service once")
    void addPartnerCustomLocation_withValidRequest_shouldCallServiceOnce() {
        // Given: Mock service
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenReturn(testLocation);

        // When: Call addPartnerCustomLocation
        resource.addPartnerCustomLocation(securityContext, testRequest);

        // Then: Should call service exactly once
        verify(partnerCustomLocationService, times(1)).addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString());
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with different principal name - should pass correct username to service")
    void addPartnerCustomLocation_withDifferentPrincipalName_shouldPassCorrectUsernameToService() {
        // Given: Principal with different name
        Set<String> roles = new HashSet<>();
        roles.add("NETWORK_ADMIN");
        testPrincipal = User.builder()
                .userId(456)
                .companyId(2000)
                .loginName("differentuser")
                .firstName("Different")
                .surName("User")
                .roles(roles)
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenReturn(testLocation);

        // When: Call addPartnerCustomLocation
        resource.addPartnerCustomLocation(securityContext, testRequest);

        // Then: Should pass the correct username
        verify(partnerCustomLocationService, times(1)).addPartnerCustomLocation(testRequest, "differentuser");
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with null request fields - should still call service")
    void addPartnerCustomLocation_withNullRequestFields_shouldStillCallService() {
        // Given: Request with null fields
        PartnerCustomLocationRequest emptyRequest = new PartnerCustomLocationRequest();
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenReturn(testLocation);

        // When: Call addPartnerCustomLocation
        PartnerCustomLocation result = resource.addPartnerCustomLocation(securityContext, emptyRequest);

        // Then: Should call service and return result
        assertNotNull(result);
        verify(partnerCustomLocationService, times(1)).addPartnerCustomLocation(emptyRequest, "testuser");
    }

    @Test
    @DisplayName("addPartnerCustomLocation - with service exception - should propagate as WebApplicationException")
    void addPartnerCustomLocation_withServiceException_shouldPropagateAsWebApplicationException() {
        // Given: Service throws IllegalArgumentException
        when(partnerCustomLocationService.addPartnerCustomLocation(any(PartnerCustomLocationRequest.class), anyString()))
                .thenThrow(new IllegalArgumentException("Service error"));

        // When/Then: Should convert to WebApplicationException
        assertThrows(WebApplicationException.class, () ->
                resource.addPartnerCustomLocation(securityContext, testRequest)
        );
    }

    // getCustomLocation tests

    @Test
    @DisplayName("getCustomLocation - with valid params - should return Optional with CustomLocation")
    void getCustomLocation_withValidParams_shouldReturnOptionalWithCustomLocation() {
        // Given: Mock service to return a CustomLocation
        List<String> companyIds = Arrays.asList("1000", "2000");
        String unlocCode = "USNYC";
        CustomLocation customLocation = new CustomLocation();
        customLocation.setId(1);
        customLocation.setUnlocCode(unlocCode);
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, unlocCode))
                .thenReturn(Optional.of(customLocation));

        // When: Call getCustomLocation
        Optional<CustomLocation> result = resource.getCustomLocation(companyIds, unlocCode);

        // Then: Should return Optional with CustomLocation
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(unlocCode, result.get().getUnlocCode());
        verify(partnerCustomLocationService, times(1)).getCustomLocation(companyIds, unlocCode);
    }

    @Test
    @DisplayName("getCustomLocation - with single company ID - should call service with list")
    void getCustomLocation_withSingleCompanyId_shouldCallServiceWithList() {
        // Given: Single company ID in list
        List<String> companyIds = Collections.singletonList("1000");
        String unlocCode = "USNYC";
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, unlocCode))
                .thenReturn(Optional.empty());

        // When: Call getCustomLocation
        resource.getCustomLocation(companyIds, unlocCode);

        // Then: Should call service with the list
        verify(partnerCustomLocationService, times(1)).getCustomLocation(companyIds, unlocCode);
    }

    @Test
    @DisplayName("getCustomLocation - with empty result - should return empty Optional")
    void getCustomLocation_withEmptyResult_shouldReturnEmptyOptional() {
        // Given: Service returns empty Optional
        List<String> companyIds = Arrays.asList("1000");
        String unlocCode = "USNYC";
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, unlocCode))
                .thenReturn(Optional.empty());

        // When: Call getCustomLocation
        Optional<CustomLocation> result = resource.getCustomLocation(companyIds, unlocCode);

        // Then: Should return empty Optional
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getCustomLocation - with IllegalArgumentException - should throw WebApplicationException with BAD_REQUEST")
    void getCustomLocation_withIllegalArgumentException_shouldThrowWebApplicationExceptionWithBadRequest() {
        // Given: Service throws IllegalArgumentException
        List<String> companyIds = Arrays.asList("1000");
        String unlocCode = "INVALID";
        String errorMessage = "Invalid unlocCode";
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, unlocCode))
                .thenThrow(new IllegalArgumentException(errorMessage));

        // When/Then: Should throw WebApplicationException with BAD_REQUEST
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.getCustomLocation(companyIds, unlocCode)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    @DisplayName("getCustomLocation - with null unlocCode - should call service")
    void getCustomLocation_withNullUnlocCode_shouldCallService() {
        // Given: Null unlocCode
        List<String> companyIds = Arrays.asList("1000");
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, null))
                .thenReturn(Optional.empty());

        // When: Call getCustomLocation
        resource.getCustomLocation(companyIds, null);

        // Then: Should call service with null unlocCode
        verify(partnerCustomLocationService, times(1)).getCustomLocation(companyIds, null);
    }

    @Test
    @DisplayName("getCustomLocation - with multiple company IDs - should pass all to service")
    void getCustomLocation_withMultipleCompanyIds_shouldPassAllToService() {
        // Given: Multiple company IDs
        List<String> companyIds = Arrays.asList("1000", "2000", "3000");
        String unlocCode = "USNYC";
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, unlocCode))
                .thenReturn(Optional.empty());

        // When: Call getCustomLocation
        resource.getCustomLocation(companyIds, unlocCode);

        // Then: Should pass all company IDs to service
        verify(partnerCustomLocationService, times(1)).getCustomLocation(companyIds, unlocCode);
    }

    @Test
    @DisplayName("getCustomLocation - with exception message - should preserve in WebApplicationException")
    void getCustomLocation_withExceptionMessage_shouldPreserveInWebApplicationException() {
        // Given: Service throws exception with specific message
        List<String> companyIds = Arrays.asList("1000");
        String unlocCode = "USNYC";
        String errorMessage = "Custom location not found for given parameters";
        
        when(partnerCustomLocationService.getCustomLocation(companyIds, unlocCode))
                .thenThrow(new IllegalArgumentException(errorMessage));

        // When/Then: Exception message should be preserved
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.getCustomLocation(companyIds, unlocCode)
        );

        assertEquals(errorMessage, exception.getMessage());
    }

    // deletePartnerCustomLocation tests

    @Test
    @DisplayName("deletePartnerCustomLocation - with valid IDs - should call service")
    void deletePartnerCustomLocation_withValidIds_shouldCallService() {
        // Given: Valid inttraCompanyId and customLocationId
        int inttraCompanyId = 1000;
        int customLocationId = 100;

        // When: Call deletePartnerCustomLocation
        resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId);

        // Then: Should call service with correct parameters
        verify(partnerCustomLocationService, times(1))
                .deletePartnerCustomLocation(inttraCompanyId, customLocationId, "testuser");
        verify(securityContext, times(1)).getUserPrincipal();
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - should extract username from security context")
    void deletePartnerCustomLocation_shouldExtractUsernameFromSecurityContext() {
        // Given: Valid parameters
        int inttraCompanyId = 1000;
        int customLocationId = 100;

        // When: Call deletePartnerCustomLocation
        resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId);

        // Then: Should extract username and pass to service
        verify(partnerCustomLocationService, times(1))
                .deletePartnerCustomLocation(inttraCompanyId, customLocationId, "testuser");
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - with different username - should pass correct username")
    void deletePartnerCustomLocation_withDifferentUsername_shouldPassCorrectUsername() {
        // Given: Different principal
        Set<String> roles = new HashSet<>();
        roles.add("NETWORK_ADMIN");
        User differentPrincipal = User.builder()
                .userId(789)
                .companyId(3000)
                .loginName("adminuser")
                .firstName("Admin")
                .surName("User")
                .roles(roles)
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(differentPrincipal);
        
        int inttraCompanyId = 1000;
        int customLocationId = 100;

        // When: Call deletePartnerCustomLocation
        resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId);

        // Then: Should pass the different username
        verify(partnerCustomLocationService, times(1))
                .deletePartnerCustomLocation(inttraCompanyId, customLocationId, "adminuser");
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - with zero inttraCompanyId - should call service")
    void deletePartnerCustomLocation_withZeroInttraCompanyId_shouldCallService() {
        // Given: Zero inttraCompanyId
        int inttraCompanyId = 0;
        int customLocationId = 100;

        // When: Call deletePartnerCustomLocation
        resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId);

        // Then: Should call service with zero ID
        verify(partnerCustomLocationService, times(1))
                .deletePartnerCustomLocation(0, customLocationId, "testuser");
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - with zero customLocationId - should call service")
    void deletePartnerCustomLocation_withZeroCustomLocationId_shouldCallService() {
        // Given: Zero customLocationId
        int inttraCompanyId = 1000;
        int customLocationId = 0;

        // When: Call deletePartnerCustomLocation
        resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId);

        // Then: Should call service with zero custom location ID
        verify(partnerCustomLocationService, times(1))
                .deletePartnerCustomLocation(inttraCompanyId, 0, "testuser");
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - with negative IDs - should call service")
    void deletePartnerCustomLocation_withNegativeIds_shouldCallService() {
        // Given: Negative IDs
        int inttraCompanyId = -1;
        int customLocationId = -100;

        // When: Call deletePartnerCustomLocation
        resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId);

        // Then: Should call service with negative IDs
        verify(partnerCustomLocationService, times(1))
                .deletePartnerCustomLocation(-1, -100, "testuser");
    }

    @Test
    @DisplayName("deletePartnerCustomLocation - void method - should complete without throwing")
    void deletePartnerCustomLocation_voidMethod_shouldCompleteWithoutThrowing() {
        // Given: Valid parameters
        int inttraCompanyId = 1000;
        int customLocationId = 100;

        // When/Then: Should not throw exception
        assertDoesNotThrow(() ->
                resource.deletePartnerCustomLocation(securityContext, inttraCompanyId, customLocationId)
        );
    }
}
