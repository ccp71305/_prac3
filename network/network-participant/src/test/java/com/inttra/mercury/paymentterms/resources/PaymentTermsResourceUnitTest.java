package com.inttra.mercury.paymentterms.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.paymentterms.model.CompanyPaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermsPopup;
import com.inttra.mercury.paymentterms.model.UserPaymentTerms;
import com.inttra.mercury.paymentterms.service.PaymentTermsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for PaymentTermsResource
 * Tests all public endpoints and private validation methods
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentTermsResource Unit Tests")
class PaymentTermsResourceUnitTest {

    @Mock
    private PaymentTermsService paymentTermsService;

    @Mock
    private MercuryCompanyService mercuryCompanyService;

    @Mock
    private SecurityContext securityContext;

    private PaymentTermsResource paymentTermsResource;
    private InttraPrincipal testPrincipal;
    private User testUser;

    @BeforeEach
    void setUp() {
        paymentTermsResource = new PaymentTermsResource(paymentTermsService, mercuryCompanyService);
        
        // Create InttraPrincipal with getName() override
        testPrincipal = new InttraPrincipal() {
            @Override
            public String getName() {
                return "Test User";
            }
        };
        testPrincipal.setId("12345");
        testPrincipal.setCompanyId(1000); // INTTRA_COMPANY_ID value
        
        // Create test user
        testUser = User.builder()
                .userId(100)
                .legacyUserId(200)
                .companyId(1000) // INTTRA_COMPANY_ID value
                .legacyUser(false)
                .firstName("Test")
                .surName("User")
                .build();
    }

    // ==================== enrollCompany Tests ====================

    @Test
    @DisplayName("enrollCompany should enroll company when authorized and validation passes")
    void enrollCompany_withValidData_shouldEnrollCompany() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1000")
                .enrolledDate(new Date())
                .deadlineDate(new Date(System.currentTimeMillis() + 86400000))
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        networkParticipant.setStatus("Active");
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1000")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(null);

        // When
        CompanyPaymentTerms result = paymentTermsResource.enrollCompany(securityContext, paymentTerms);

        // Then
        assertNotNull(result);
        verify(paymentTermsService).enrollCompany(eq(paymentTerms), eq(testPrincipal));
        assertEquals(10, paymentTerms.getNetworkParticipantId());
    }

    @Test
    @DisplayName("enrollCompany should throw UNAUTHORIZED when companyId does not match INTTRA_COMPANY_ID")
    void enrollCompany_withUnauthorizedCompany_shouldThrowUnauthorized() {
        // Given
        testPrincipal.setCompanyId(999);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("999")
                .enrolledDate(new Date())
                .deadlineDate(new Date())
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when inttraCompanyId is blank")
    void enrollCompany_withBlankInttraCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("")
                .enrolledDate(new Date())
                .deadlineDate(new Date())
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when enrolledDate is null")
    void enrollCompany_withNullEnrolledDate_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(null)
                .deadlineDate(new Date())
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when deadlineDate is null")
    void enrollCompany_withNullDeadlineDate_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(new Date())
                .deadlineDate(null)
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when deadlineDate is before enrolledDate")
    void enrollCompany_withDeadlineBeforeEnrollment_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        Date enrolledDate = new Date();
        Date deadlineDate = new Date(enrolledDate.getTime() - 86400000); // 1 day earlier
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when inttraCompanyId is not numeric")
    void enrollCompany_withNonNumericInttraCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("ABC")
                .enrolledDate(new Date())
                .deadlineDate(new Date())
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when NetworkParticipant is not found")
    void enrollCompany_withInvalidInttraCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(new Date())
                .deadlineDate(new Date())
                .build();
                
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1")).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw BAD_REQUEST when company is Inactive")
    void enrollCompany_withInactiveCompany_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1000")
                .enrolledDate(new Date())
                .deadlineDate(new Date())
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        networkParticipant.setStatus("Inactive");
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1000")).thenReturn(networkParticipant);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("enrollCompany should throw CONFLICT when company already enrolled")
    void enrollCompany_withExistingEnrollment_shouldThrowConflict() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(new Date())
                .deadlineDate(new Date())
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        networkParticipant.setStatus("Active");
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(existingTerms);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.enrollCompany(securityContext, paymentTerms));
        assertEquals(Response.Status.CONFLICT.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== updateEnrollment Tests ====================

    @Test
    @DisplayName("updateEnrollment should update when authorized and valid data provided")
    void updateEnrollment_withValidData_shouldUpdateEnrollment() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1000")
                .networkParticipantId(10)
                .enrolledDate(new Date())
                .deadlineDate(new Date(System.currentTimeMillis() + 86400000))
                .enrollmentStatus("Enrolled")
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1000")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(existingTerms);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When
        CompanyPaymentTerms result = paymentTermsResource.updateEnrollment(securityContext, paymentTerms);

        // Then
        assertNotNull(result);
        verify(paymentTermsService).updateCompanyPaymentTerms(eq(paymentTerms), eq(existingTerms), eq(testPrincipal));
    }

    @Test
    @DisplayName("updateEnrollment should throw UNAUTHORIZED when companyId does not match")
    void updateEnrollment_withUnauthorizedCompany_shouldThrowUnauthorized() {
        // Given
        testPrincipal.setCompanyId(999);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("999")
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateEnrollment should throw BAD_REQUEST when all fields are null")
    void updateEnrollment_withAllNullFields_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(null)
                .deadlineDate(null)
                .enrollmentStatus(null)
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateEnrollment should throw BAD_REQUEST when all fields are blank")
    void updateEnrollment_withBlankEnrollmentStatus_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrolledDate(null)
                .deadlineDate(null)
                .enrollmentStatus("")
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateEnrollment should throw BAD_REQUEST when enrollmentStatus is invalid")
    void updateEnrollment_withInvalidEnrollmentStatus_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrollmentStatus("INVALID_STATUS")
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateEnrollment should accept ENROLLED status")
    void updateEnrollment_withEnrolledStatus_shouldUpdate() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1000")
                .networkParticipantId(10)
                .enrollmentStatus("Enrolled")
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1000")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(existingTerms);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When & Then
        assertDoesNotThrow(() -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
    }

    @Test
    @DisplayName("updateEnrollment should accept UNENROLLED status")
    void updateEnrollment_withUnenrolledStatus_shouldUpdate() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1000")
                .networkParticipantId(10)
                .enrollmentStatus("Un-Enrolled")
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1000")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(existingTerms);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When & Then
        assertDoesNotThrow(() -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
    }

    @Test
    @DisplayName("updateEnrollment should throw BAD_REQUEST when no enrollment found")
    void updateEnrollment_withNoExistingEnrollment_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        CompanyPaymentTerms paymentTerms = CompanyPaymentTerms.builder()
                .inttraCompanyId("1")
                .enrollmentStatus("ENROLLED")
                .build();
                
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("1")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.updateEnrollment(securityContext, paymentTerms));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== getPaymentTerms Tests ====================

    @Test
    @DisplayName("getPaymentTerms should return payment terms for non-legacy user")
    void getPaymentTerms_withNonLegacyUser_shouldReturnPaymentTerms() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testUser);
        
        PaymentTermsPopup expectedPopup = PaymentTermsPopup.builder()
                .displayPaymentTerms(true)
                .build();
        
        when(paymentTermsService.getPaymentTerms(100, 1000, false)).thenReturn(expectedPopup);

        // When
        PaymentTermsPopup result = paymentTermsResource.getPaymentTerms(securityContext);

        // Then
        assertNotNull(result);
        assertTrue(result.isDisplayPaymentTerms());
        verify(paymentTermsService).getPaymentTerms(100, 1000, false);
    }

    @Test
    @DisplayName("getPaymentTerms should return payment terms for legacy user")
    void getPaymentTerms_withLegacyUser_shouldReturnPaymentTerms() {
        // Given
        User legacyUser = User.builder()
                .userId(100)
                .legacyUserId(200)
                .companyId(1000)
                .legacyUser(true)
                .firstName("Test")
                .surName("User")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(legacyUser);
        
        PaymentTermsPopup expectedPopup = PaymentTermsPopup.builder()
                .displayPaymentTerms(false)
                .build();
        
        when(paymentTermsService.getPaymentTerms(200, 1000, true)).thenReturn(expectedPopup);

        // When
        PaymentTermsPopup result = paymentTermsResource.getPaymentTerms(securityContext);

        // Then
        assertNotNull(result);
        verify(paymentTermsService).getPaymentTerms(200, 1000, true);
    }

    // ==================== isContextSwitchAllowed Tests ====================

    @Test
    @DisplayName("isContextSwitchAllowed should return true when context switch is allowed")
    void isContextSwitchAllowed_whenAllowed_shouldReturnTrue() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.contextSwitchAllowed(5, 100, 10)).thenReturn(true);

        // When
        Boolean result = paymentTermsResource.isContextSwitchAllowed(securityContext, 5, 100);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("isContextSwitchAllowed should throw FORBIDDEN when context switch not allowed")
    void isContextSwitchAllowed_whenNotAllowed_shouldThrowForbidden() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.contextSwitchAllowed(5, 100, 10)).thenReturn(false);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.isContextSwitchAllowed(securityContext, 5, 100));
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("isContextSwitchAllowed should throw BAD_REQUEST when switchCompanyId is null")
    void isContextSwitchAllowed_withNullCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.isContextSwitchAllowed(securityContext, null, 100));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("isContextSwitchAllowed should throw BAD_REQUEST when NetworkParticipant not found")
    void isContextSwitchAllowed_withInvalidCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.isContextSwitchAllowed(securityContext, 5, 100));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("isContextSwitchAllowed should work with null switchUserId")
    void isContextSwitchAllowed_withNullUserId_shouldReturnTrue() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.contextSwitchAllowed(5, null, 10)).thenReturn(true);

        // When
        Boolean result = paymentTermsResource.isContextSwitchAllowed(securityContext, 5, null);

        // Then
        assertTrue(result);
    }

    // ==================== acceptPaymentTerms Tests ====================

    @Test
    @DisplayName("acceptPaymentTerms should accept terms for non-legacy user")
    void acceptPaymentTerms_withNonLegacyUser_shouldAcceptTerms() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testUser);
        
        PaymentTermsPopup expectedPopup = PaymentTermsPopup.builder()
                .displayPaymentTerms(false)
                .build();
        
        when(paymentTermsService.acceptPaymentTerms(100, 1000, false, testUser, testUser))
                .thenReturn(expectedPopup);

        // When
        PaymentTermsPopup result = paymentTermsResource.acceptPaymentTerms(securityContext);

        // Then
        assertNotNull(result);
        verify(paymentTermsService).acceptPaymentTerms(100, 1000, false, testUser, testUser);
    }

    @Test
    @DisplayName("acceptPaymentTerms should accept terms for legacy user")
    void acceptPaymentTerms_withLegacyUser_shouldAcceptTerms() {
        // Given
        User legacyUser = User.builder()
                .userId(100)
                .legacyUserId(200)
                .companyId(1000)
                .legacyUser(true)
                .firstName("Test")
                .surName("User")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(legacyUser);
        
        PaymentTermsPopup expectedPopup = PaymentTermsPopup.builder()
                .displayPaymentTerms(false)
                .build();
        
        when(paymentTermsService.acceptPaymentTerms(200, 1000, true, legacyUser, legacyUser))
                .thenReturn(expectedPopup);

        // When
        PaymentTermsPopup result = paymentTermsResource.acceptPaymentTerms(securityContext);

        // Then
        assertNotNull(result);
        verify(paymentTermsService).acceptPaymentTerms(200, 1000, true, legacyUser, legacyUser);
    }

    // ==================== unacceptUserPaymentTerms Tests ====================

    @Test
    @DisplayName("unacceptUserPaymentTerms should unaccept when authorized")
    void unacceptUserPaymentTerms_withAuthorization_shouldUnaccept() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        UserPaymentTerms expectedTerms = UserPaymentTerms.builder()
                .userId(50)
                .lastModifiedBy("Test User")
                .build();
        
        when(paymentTermsService.unacceptUserPaymentTerms(testPrincipal, 50)).thenReturn(expectedTerms);

        // When
        UserPaymentTerms result = paymentTermsResource.unacceptUserPaymentTerms(securityContext, 50);

        // Then
        assertNotNull(result);
        assertEquals(50, result.getUserId());
        verify(paymentTermsService).unacceptUserPaymentTerms(testPrincipal, 50);
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms should throw UNAUTHORIZED when companyId does not match")
    void unacceptUserPaymentTerms_withUnauthorizedCompany_shouldThrowUnauthorized() {
        // Given
        testPrincipal.setCompanyId(999);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptUserPaymentTerms(securityContext, 50));
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms should throw BAD_REQUEST when userId is 0")
    void unacceptUserPaymentTerms_withZeroUserId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptUserPaymentTerms(securityContext, 0));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== unEnrollCompanyPaymentTerms Tests ====================

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms should unenroll when authorized and valid")
    void unEnrollCompanyPaymentTerms_withValidData_shouldUnenroll() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .enrollmentStatus("ENROLLED")
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When
        CompanyPaymentTerms result = paymentTermsResource.unEnrollCompanyPaymentTerms(securityContext, "5");

        // Then
        assertNotNull(result);
        verify(paymentTermsService).unEnrollCompanyPaymentTerms(existingTerms, testPrincipal, "ENROLLED");
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms should throw UNAUTHORIZED when companyId does not match")
    void unEnrollCompanyPaymentTerms_withUnauthorizedCompany_shouldThrowUnauthorized() {
        // Given
        testPrincipal.setCompanyId(999);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unEnrollCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms should throw BAD_REQUEST when inttraCompanyId is blank")
    void unEnrollCompanyPaymentTerms_withBlankCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unEnrollCompanyPaymentTerms(securityContext, ""));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms should throw BAD_REQUEST when inttraCompanyId is not numeric")
    void unEnrollCompanyPaymentTerms_withNonNumericCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unEnrollCompanyPaymentTerms(securityContext, "ABC"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms should throw BAD_REQUEST when NetworkParticipant not found")
    void unEnrollCompanyPaymentTerms_withInvalidCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unEnrollCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms should throw BAD_REQUEST when no enrollment found")
    void unEnrollCompanyPaymentTerms_withNoEnrollment_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unEnrollCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== unacceptCompanyPaymentTerms Tests ====================

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should unaccept when authorized and terms are accepted")
    void unacceptCompanyPaymentTerms_withValidData_shouldUnaccept() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .acceptedDate(new Date())
                .paymentTermsAccepted(true)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When
        CompanyPaymentTerms result = paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "5");

        // Then
        assertNotNull(result);
        verify(paymentTermsService).unacceptCompanyPaymentTerms(eq(existingTerms), eq(testPrincipal), any(Date.class));
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw UNAUTHORIZED when companyId does not match")
    void unacceptCompanyPaymentTerms_withUnauthorizedCompany_shouldThrowUnauthorized() {
        // Given
        testPrincipal.setCompanyId(999);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw BAD_REQUEST when inttraCompanyId is blank")
    void unacceptCompanyPaymentTerms_withBlankCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, ""));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw BAD_REQUEST when inttraCompanyId is not numeric")
    void unacceptCompanyPaymentTerms_withNonNumericCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "ABC"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw BAD_REQUEST when NetworkParticipant not found")
    void unacceptCompanyPaymentTerms_withInvalidCompanyId_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw BAD_REQUEST when no enrollment found")
    void unacceptCompanyPaymentTerms_withNoEnrollment_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw BAD_REQUEST when terms not accepted yet")
    void unacceptCompanyPaymentTerms_withTermsNotAccepted_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .acceptedDate(null)
                .paymentTermsAccepted(false)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms should throw BAD_REQUEST when acceptedDate is null")
    void unacceptCompanyPaymentTerms_withNullAcceptedDate_shouldThrowBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(10);
        
        CompanyPaymentTerms existingTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .acceptedDate(null)
                .paymentTermsAccepted(true)
                .build();
        
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId("5")).thenReturn(networkParticipant);
        when(paymentTermsService.getCompanyPaymentTerms(10)).thenReturn(existingTerms);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> paymentTermsResource.unacceptCompanyPaymentTerms(securityContext, "5"));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ==================== getPaymentTermsSummary Tests ====================

    @Test
    @DisplayName("getPaymentTermsSummary should return payment terms summary")
    void getPaymentTermsSummary_shouldReturnSummary() {
        // Given
        CompanyPaymentTerms expectedTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .build();
        
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(expectedTerms);

        // When
        CompanyPaymentTerms result = paymentTermsResource.getPaymentTermsSummary(securityContext, 10);

        // Then
        assertNotNull(result);
        assertEquals(10, result.getNetworkParticipantId());
        verify(paymentTermsService).getCompanyPaymentTermDetails(10);
    }

    @Test
    @DisplayName("getPaymentTermsSummary should return null when no terms found")
    void getPaymentTermsSummary_withNoTerms_shouldReturnNull() {
        // Given
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(null);

        // When
        CompanyPaymentTerms result = paymentTermsResource.getPaymentTermsSummary(securityContext, 10);

        // Then
        assertEquals(null, result);
    }

    // ==================== getPaymentTermsDetails Tests ====================

    @Test
    @DisplayName("getPaymentTermsDetails should return payment terms details")
    void getPaymentTermsDetails_shouldReturnDetails() {
        // Given
        CompanyPaymentTerms expectedTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(10)
                .build();
        
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(expectedTerms);

        // When
        CompanyPaymentTerms result = paymentTermsResource.getPaymentTermsDetails(securityContext, 10);

        // Then
        assertNotNull(result);
        assertEquals(10, result.getNetworkParticipantId());
        verify(paymentTermsService).getCompanyPaymentTermDetails(10);
    }

    @Test
    @DisplayName("getPaymentTermsDetails should return null when no terms found")
    void getPaymentTermsDetails_withNoTerms_shouldReturnNull() {
        // Given
        when(paymentTermsService.getCompanyPaymentTermDetails(10)).thenReturn(null);

        // When
        CompanyPaymentTerms result = paymentTermsResource.getPaymentTermsDetails(securityContext, 10);

        // Then
        assertEquals(null, result);
    }
}
