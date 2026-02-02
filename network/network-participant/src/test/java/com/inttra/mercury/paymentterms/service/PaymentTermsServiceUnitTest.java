package com.inttra.mercury.paymentterms.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.paymentterms.model.CompanyPaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermStatusType;
import com.inttra.mercury.paymentterms.model.PaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermsPopup;
import com.inttra.mercury.paymentterms.model.UserPaymentTerms;
import com.inttra.mercury.paymentterms.persistence.PaymentTermsDao;
import com.inttra.mercury.user.service.MercuryUserService;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("PaymentTermsService - Unit Tests")
class PaymentTermsServiceUnitTest {

    @Mock
    private PaymentTermsDao paymentTermsDao;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private MercuryUserService mercuryUserService;

    private PaymentTermsService service;

    private InttraPrincipal testPrincipal;
    private User testUser;
    private Date testDate;

    @BeforeEach
    void setUp() throws ParseException {
        service = new PaymentTermsService(paymentTermsDao, auditTrailService, mercuryUserService);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        testDate = sdf.parse("2026-01-15");

        testPrincipal = new InttraPrincipal() {
            @Override
            public String getName() {
                return "Test User";
            }
        };
        testPrincipal.setId("100");

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .legacyUser(false)
                .loginName("testuser")
                .build();
    }

    // enrollCompany tests

    @Test
    @DisplayName("enrollCompany - valid input - should enroll company successfully")
    void enrollCompany_validInput_shouldEnrollSuccessfully() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .paymentTermsAccepted(false)
                .build();

        // When
        CompanyPaymentTerms result = service.enrollCompany(companyPaymentTerms, testPrincipal);

        // Then
        assertNotNull(result);
        assertEquals(PaymentTermStatusType.ENROLLED.getStatus(), result.getEnrollmentStatus());
        assertEquals("Test User", result.getCreatedBy());
        assertEquals("Test User", result.getLastModifiedBy());
        assertNotNull(result.getCreatedDate());
        assertNotNull(result.getLastModifiedDate());
        verify(paymentTermsDao, times(1)).enrollCompany(any(CompanyPaymentTerms.class));
        verify(auditTrailService, times(1)).addAuditTrail(any());
    }

    @Test
    @DisplayName("enrollCompany - with accepted terms - should set accepted flag")
    void enrollCompany_withAcceptedTerms_shouldSetAcceptedFlag() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .paymentTermsAccepted(true)
                .build();

        // When
        CompanyPaymentTerms result = service.enrollCompany(companyPaymentTerms, testPrincipal);

        // Then
        assertTrue(result.isPaymentTermsAccepted());
        verify(paymentTermsDao).enrollCompany(companyPaymentTerms);
    }

    // contextSwitchAllowed tests

    @Test
    @DisplayName("contextSwitchAllowed - with valid userId and no deadline elapsed - should return true")
    void contextSwitchAllowed_withValidUserIdAndNoDeadlineElapsed_shouldReturnTrue() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date futureDate = sdf.parse("2026-12-31");

        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(futureDate)
                .companyTermsAccepted(false)
                .userTermsAccepted(false)
                .build();

        testUser.setLegacyUser(false);
        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        boolean result = service.contextSwitchAllowed(1000, 1, 500);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("contextSwitchAllowed - with deadline elapsed - should return false")
    void contextSwitchAllowed_withDeadlineElapsed_shouldReturnFalse() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date pastDate = sdf.parse("2025-01-01");

        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2024-12-01"))
                .deadlineDate(pastDate)
                .companyTermsAccepted(false)
                .userTermsAccepted(false)
                .build();

        testUser.setLegacyUser(false);
        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        PaymentTermsPopup popup = PaymentTermsPopup.builder()
                .displayPaymentTerms(true)
                .deadlineElapsed(true)
                .build();

        // When
        boolean result = service.contextSwitchAllowed(1000, 1, 500);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("contextSwitchAllowed - with null userId and unenrolled company - should return true")
    void contextSwitchAllowed_withNullUserIdAndUnenrolledCompany_shouldReturnTrue() {
        // Given
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.UNENROLLED.getStatus())
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);

        // When
        boolean result = service.contextSwitchAllowed(1000, null, 500);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("contextSwitchAllowed - with null userId and deadline passed - should return false")
    void contextSwitchAllowed_withNullUserIdAndDeadlinePassed_shouldReturnFalse() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date pastDate = sdf.parse("2025-01-01");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .deadlineDate(pastDate)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);

        // When
        boolean result = service.contextSwitchAllowed(1000, null, 500);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("contextSwitchAllowed - with zero userId - should check company payment terms")
    void contextSwitchAllowed_withZeroUserId_shouldCheckCompanyPaymentTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date futureDate = sdf.parse("2026-12-31");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .deadlineDate(futureDate)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);

        // When
        boolean result = service.contextSwitchAllowed(1000, 0, 500);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("contextSwitchAllowed - with accepted company terms - should return true")
    void contextSwitchAllowed_withAcceptedCompanyTerms_shouldReturnTrue() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date pastDate = sdf.parse("2025-01-01");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .status("Accepted - All Users")
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .deadlineDate(pastDate)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);

        // When
        boolean result = service.contextSwitchAllowed(1000, null, 500);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("contextSwitchAllowed - with null company payment terms - should return true")
    void contextSwitchAllowed_withNullCompanyPaymentTerms_shouldReturnTrue() {
        // Given
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(null);

        // When
        boolean result = service.contextSwitchAllowed(1000, null, 500);

        // Then
        assertTrue(result);
    }

    // getPaymentTerms tests

    @Test
    @DisplayName("getPaymentTerms - with null payment terms - should return false for display and deadline")
    void getPaymentTerms_withNullPaymentTerms_shouldReturnFalseForDisplayAndDeadline() {
        // Given
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(null);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertNotNull(result);
        assertFalse(result.isDisplayPaymentTerms());
        assertFalse(result.isDeadlineElapsed());
    }

    @Test
    @DisplayName("getPaymentTerms - with user terms accepted - should return false for display")
    void getPaymentTerms_withUserTermsAccepted_shouldReturnFalseForDisplay() {
        // Given
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .userTermsAccepted(true)
                .companyTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertFalse(result.isDisplayPaymentTerms());
        assertFalse(result.isDeadlineElapsed());
    }

    @Test
    @DisplayName("getPaymentTerms - with company terms accepted - should return false for display")
    void getPaymentTerms_withCompanyTermsAccepted_shouldReturnFalseForDisplay() {
        // Given
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .userTermsAccepted(false)
                .companyTermsAccepted(true)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertFalse(result.isDisplayPaymentTerms());
        assertFalse(result.isDeadlineElapsed());
    }

    @Test
    @DisplayName("getPaymentTerms - with enrolled status and enrolled date in past - should display terms")
    void getPaymentTerms_withEnrolledStatusAndEnrolledDateInPast_shouldDisplayTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date pastDate = sdf.parse("2025-01-01");
        Date futureDate = sdf.parse("2026-12-31");

        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(pastDate)
                .deadlineDate(futureDate)
                .userTermsAccepted(false)
                .companyTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertTrue(result.isDisplayPaymentTerms());
        assertFalse(result.isDeadlineElapsed());
    }

    @Test
    @DisplayName("getPaymentTerms - with enrolled status and deadline in past - should set deadline elapsed")
    void getPaymentTerms_withEnrolledStatusAndDeadlineInPast_shouldSetDeadlineElapsed() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date pastEnrolledDate = sdf.parse("2025-01-01");
        Date pastDeadlineDate = sdf.parse("2025-12-31");

        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(pastEnrolledDate)
                .deadlineDate(pastDeadlineDate)
                .userTermsAccepted(false)
                .companyTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertTrue(result.isDisplayPaymentTerms());
        assertTrue(result.isDeadlineElapsed());
    }

    @Test
    @DisplayName("getPaymentTerms - with enrolled date same as current date - should display terms")
    void getPaymentTerms_withEnrolledDateSameAsCurrentDate_shouldDisplayTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date today = new Date();
        Date futureDate = sdf.parse("2026-12-31");

        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(today)
                .deadlineDate(futureDate)
                .userTermsAccepted(false)
                .companyTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertTrue(result.isDisplayPaymentTerms());
    }

    @Test
    @DisplayName("getPaymentTerms - with deadline same as current date - should set deadline elapsed")
    void getPaymentTerms_withDeadlineSameAsCurrentDate_shouldSetDeadlineElapsed() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date pastDate = sdf.parse("2025-01-01");
        Date today = new Date();

        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(pastDate)
                .deadlineDate(today)
                .userTermsAccepted(false)
                .companyTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        PaymentTermsPopup result = service.getPaymentTerms(1, 1000, false);

        // Then
        assertTrue(result.isDisplayPaymentTerms());
        assertTrue(result.isDeadlineElapsed());
    }

    // getCompanyPaymentTerms tests

    @Test
    @DisplayName("getCompanyPaymentTerms - valid networkParticipantId - should return company payment terms")
    void getCompanyPaymentTerms_validNetworkParticipantId_shouldReturnCompanyPaymentTerms() {
        // Given
        CompanyPaymentTerms expected = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(expected);

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTerms(500);

        // Then
        assertNotNull(result);
        assertEquals(500, result.getNetworkParticipantId());
        verify(paymentTermsDao).getCompanyPaymentTerms(500);
    }

    @Test
    @DisplayName("getCompanyPaymentTerms - null result - should return null")
    void getCompanyPaymentTerms_nullResult_shouldReturnNull() {
        // Given
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(null);

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTerms(500);

        // Then
        assertNull(result);
    }

    // getCompanyPaymentTermDetails tests

    @Test
    @DisplayName("getCompanyPaymentTermDetails - with null company payment terms - should return null")
    void getCompanyPaymentTermDetails_withNullCompanyPaymentTerms_shouldReturnNull() {
        // Given
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(null);

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTermDetails(500);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getCompanyPaymentTermDetails - with payment terms accepted - should set status to accepted all users")
    void getCompanyPaymentTermDetails_withPaymentTermsAccepted_shouldSetStatusToAcceptedAllUsers() {
        // Given
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(true)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(null);

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTermDetails(500);

        // Then
        assertEquals("Accepted - All Users", result.getStatus());
    }

    @Test
    @DisplayName("getCompanyPaymentTermDetails - with user terms accepted - should set status to accepted individual users")
    void getCompanyPaymentTermDetails_withUserTermsAccepted_shouldSetStatusToAcceptedIndividualUsers() {
        // Given
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .build();

        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .userId(1)
                .paymentTermsAccepted(true)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(List.of(userPaymentTerms));

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTermDetails(500);

        // Then
        assertEquals("Accepted - Individual Users", result.getStatus());
        assertNotNull(result.getUserPaymentTermsList());
        assertEquals(1, result.getUserPaymentTermsList().size());
    }

    @Test
    @DisplayName("getCompanyPaymentTermDetails - with blank status and enrolled - should set enrollment status")
    void getCompanyPaymentTermDetails_withBlankStatusAndEnrolled_shouldSetEnrollmentStatus() {
        // Given
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .userId(1)
                .paymentTermsAccepted(false)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(List.of(userPaymentTerms));

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTermDetails(500);

        // Then
        assertEquals(PaymentTermStatusType.ENROLLED.getStatus(), result.getStatus());
    }

    @Test
    @DisplayName("getCompanyPaymentTermDetails - with unenrolled status - should set unenrolled status")
    void getCompanyPaymentTermDetails_withUnenrolledStatus_shouldSetUnenrolledStatus() {
        // Given
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .enrollmentStatus(PaymentTermStatusType.UNENROLLED.getStatus())
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(new ArrayList<>());

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTermDetails(500);

        // Then
        assertEquals(PaymentTermStatusType.UNENROLLED.getStatus(), result.getStatus());
    }

    @Test
    @DisplayName("getCompanyPaymentTermDetails - with empty user payment terms list - should still populate list")
    void getCompanyPaymentTermDetails_withEmptyUserPaymentTermsList_shouldStillPopulateList() {
        // Given
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(Collections.emptyList());

        // When
        CompanyPaymentTerms result = service.getCompanyPaymentTermDetails(500);

        // Then
        assertNotNull(result.getUserPaymentTermsList());
        assertTrue(result.getUserPaymentTermsList().isEmpty());
    }

    // acceptPaymentTerms tests

    @Test
    @DisplayName("acceptPaymentTerms - with null company payment terms - should throw exception")
    void acceptPaymentTerms_withNullCompanyPaymentTerms_shouldThrowException() {
        // Given
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(null);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(null);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser)
        );

        assertEquals("Company not enrolled or in Un-Enrolled state.", exception.getMessage());
    }

    @Test
    @DisplayName("acceptPaymentTerms - with unenrolled company - does not throw due to enum comparison bug")
    void acceptPaymentTerms_withUnenrolledCompany_doesNotThrowDueToEnumComparisonBug() throws ParseException {
        // Given
        // Note: Source code has a bug at line 160 - compares String with enum without .getStatus()
        // This test verifies the buggy behavior (exception NOT thrown)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();
        
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.UNENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(null);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .legacyUser(false)
                .roles(Set.of("USER"))
                .build();

        // When - Due to bug, it continues execution instead of throwing
        assertDoesNotThrow(() -> 
            service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser)
        );
    }

    @Test
    @DisplayName("acceptPaymentTerms - with null user payment terms - should insert new user payment terms")
    void acceptPaymentTerms_withNullUserPaymentTerms_shouldInsertNewUserPaymentTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(null);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("USER"))
                .build();

        // When
        PaymentTermsPopup result = service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        assertNotNull(result);
        verify(paymentTermsDao).insertUserPaymentTerms(any(UserPaymentTerms.class));
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    @DisplayName("acceptPaymentTerms - with existing unaccepted user payment terms - should update user payment terms")
    void acceptPaymentTerms_withExistingUnacceptedUserPaymentTerms_shouldUpdateUserPaymentTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        UserPaymentTerms existingUserPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(false)
                .acceptedDate(null)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(existingUserPaymentTerms);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("USER"))
                .build();

        // When
        service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        verify(paymentTermsDao).updateUserPaymentTerms(any(UserPaymentTerms.class));
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    @DisplayName("acceptPaymentTerms - with company user admin role and unaccepted company terms - should accept company terms")
    void acceptPaymentTerms_withCompanyUserAdminRoleAndUnacceptedCompanyTerms_shouldAcceptCompanyTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        UserPaymentTerms existingUserPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(new Date())
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(existingUserPaymentTerms);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .legacyUser(false)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();

        // When
        service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        verify(paymentTermsDao).toggleCompanyPaymentTermsAcceptance(any(CompanyPaymentTerms.class));
        verify(auditTrailService, times(1)).addAuditTrail(any()); // Only company audit, user already accepted
    }

    @Test
    @DisplayName("acceptPaymentTerms - with company user admin role and already accepted company terms - should log warning")
    void acceptPaymentTerms_withCompanyUserAdminRoleAndAlreadyAcceptedCompanyTerms_shouldLogWarning() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(true)
                .build();

        UserPaymentTerms existingUserPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(new Date())
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(existingUserPaymentTerms);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();

        // When
        service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        verify(paymentTermsDao, never()).toggleCompanyPaymentTermsAcceptance(any());
    }

    @Test
    @DisplayName("acceptPaymentTerms - with already accepted user terms - should not update")
    void acceptPaymentTerms_withAlreadyAcceptedUserTerms_shouldNotUpdate() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        UserPaymentTerms existingUserPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(new Date())
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(existingUserPaymentTerms);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("USER"))
                .build();

        // When
        service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        verify(paymentTermsDao, never()).updateUserPaymentTerms(any());
        verify(paymentTermsDao, never()).insertUserPaymentTerms(any());
    }

    @Test
    @DisplayName("acceptPaymentTerms - with null roles - should only process user terms")
    void acceptPaymentTerms_withNullRoles_shouldOnlyProcessUserTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(null);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(null)
                .build();

        // When
        service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        verify(paymentTermsDao).insertUserPaymentTerms(any(UserPaymentTerms.class));
        verify(paymentTermsDao, never()).toggleCompanyPaymentTermsAcceptance(any());
    }

    @Test
    @DisplayName("acceptPaymentTerms - with empty roles - should only process user terms")
    void acceptPaymentTerms_withEmptyRoles_shouldOnlyProcessUserTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        PaymentTerms paymentTerms = PaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .enrolledDate(sdf.parse("2026-01-01"))
                .deadlineDate(sdf.parse("2026-02-01"))
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(null);

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Collections.emptySet())
                .build();

        // When
        service.acceptPaymentTerms(1, 1000, false, testPrincipal, testUser);

        // Then
        verify(paymentTermsDao).insertUserPaymentTerms(any(UserPaymentTerms.class));
        verify(paymentTermsDao, never()).toggleCompanyPaymentTermsAcceptance(any());
    }

    // unacceptUserPaymentTerms tests

    @Test
    @DisplayName("unacceptUserPaymentTerms - with invalid userId - should throw exception")
    void unacceptUserPaymentTerms_withInvalidUserId_shouldThrowException() {
        // Given
        when(mercuryUserService.getUserById(999)).thenThrow(new WebApplicationException("User not found"));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unacceptUserPaymentTerms(testPrincipal, 999)
        );

        assertEquals("Invalid userId.", exception.getMessage());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with null user - should throw exception")
    void unacceptUserPaymentTerms_withNullUser_shouldThrowException() {
        // Given
        when(mercuryUserService.getUserById(1)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unacceptUserPaymentTerms(testPrincipal, 1)
        );

        assertEquals("Invalid userId.", exception.getMessage());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with company admin and null company payment terms - should throw exception")
    void unacceptUserPaymentTerms_withCompanyAdminAndNullCompanyPaymentTerms_shouldThrowException() {
        // Given
        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();
        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unacceptUserPaymentTerms(testPrincipal, 1)
        );

        assertEquals("No Enrollment found for User Company.", exception.getMessage());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with company admin and unenrolled company - should throw exception")
    void unacceptUserPaymentTerms_withCompanyAdminAndUnenrolledCompany_shouldThrowException() {
        // Given
        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.UNENROLLED.getStatus())
                .build();

        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unacceptUserPaymentTerms(testPrincipal, 1)
        );

        assertEquals("User Company is in Un-Enrolled state.", exception.getMessage());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with company admin and accepted company terms - should unaccept company terms")
    void unacceptUserPaymentTerms_withCompanyAdminAndAcceptedCompanyTerms_shouldUnacceptCompanyTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date acceptedDate = sdf.parse("2026-01-10");

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .loginName("testuser")
                .legacyUser(false)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .lastModifiedBy("Previous User")
                .networkParticipantId(500)
                .build();

        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .lastModifiedBy("Test User")
                .build();

        PaymentTerms paymentTerms = PaymentTerms.builder().build();

        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(userPaymentTerms);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        UserPaymentTerms result = service.unacceptUserPaymentTerms(testPrincipal, 1);

        // Then
        assertNotNull(result);
        verify(paymentTermsDao).unAcceptCompanyPaymentTerms(any(CompanyPaymentTerms.class));
        verify(paymentTermsDao).updateUserPaymentTerms(any(UserPaymentTerms.class));
        verify(auditTrailService, times(2)).addAuditTrail(any());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with company admin and company terms not accepted - should log warning")
    void unacceptUserPaymentTerms_withCompanyAdminAndCompanyTermsNotAccepted_shouldLogWarning() {
        // Given
        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .legacyUser(false)
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .acceptedDate(null)
                .build();

        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(new Date())
                .lastModifiedBy("Test User")
                .build();

        PaymentTerms paymentTerms = PaymentTerms.builder().build();

        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(userPaymentTerms);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        service.unacceptUserPaymentTerms(testPrincipal, 1);

        // Then
        verify(paymentTermsDao, never()).unAcceptCompanyPaymentTerms(any());
        verify(paymentTermsDao).updateUserPaymentTerms(any(UserPaymentTerms.class));
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with null user payment terms and not company admin - should throw exception")
    void unacceptUserPaymentTerms_withNullUserPaymentTermsAndNotCompanyAdmin_shouldThrowException() {
        // Given
        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("USER"))
                .build();
        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(null);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unacceptUserPaymentTerms(testPrincipal, 1)
        );

        assertEquals("UserPaymentTerms not accepted yet.", exception.getMessage());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with unaccepted user payment terms and not company admin - should throw exception")
    void unacceptUserPaymentTerms_withUnacceptedUserPaymentTermsAndNotCompanyAdmin_shouldThrowException() {
        // Given
        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("USER"))
                .build();
        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(false)
                .build();

        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(userPaymentTerms);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unacceptUserPaymentTerms(testPrincipal, 1)
        );

        assertEquals("UserPaymentTerms not accepted yet.", exception.getMessage());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with accepted user payment terms - should unaccept user terms")
    void unacceptUserPaymentTerms_withAcceptedUserPaymentTerms_shouldUnacceptUserTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date acceptedDate = sdf.parse("2026-01-10");

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .roles(Set.of("USER"))
                .build();
        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .id(100)
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .lastModifiedBy("Test User")
                .build();

        PaymentTerms paymentTerms = PaymentTerms.builder().build();

        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(userPaymentTerms);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        UserPaymentTerms result = service.unacceptUserPaymentTerms(testPrincipal, 1);

        // Then
        assertNotNull(result);
        verify(paymentTermsDao).updateUserPaymentTerms(any(UserPaymentTerms.class));
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    @DisplayName("unacceptUserPaymentTerms - with company admin and null user payment terms - should only unaccept company terms")
    void unacceptUserPaymentTerms_withCompanyAdminAndNullUserPaymentTerms_shouldOnlyUnacceptCompanyTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date acceptedDate = sdf.parse("2026-01-10");

        testUser = User.builder()
                .userId(1)
                .companyId(1000)
                .networkParticipantId(500)
                .loginName("testuser")
                .roles(Set.of("COMPANY_USER_ADMIN"))
                .build();
        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .lastModifiedBy("Previous User")
                .networkParticipantId(500)
                .build();

        PaymentTerms paymentTerms = PaymentTerms.builder().build();

        when(mercuryUserService.getUserById(1)).thenReturn(testUser);
        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(companyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTerms(1, false)).thenReturn(null);
        when(paymentTermsDao.getPaymentTerms(1, 1000, false)).thenReturn(paymentTerms);

        // When
        UserPaymentTerms result = service.unacceptUserPaymentTerms(testPrincipal, 1);

        // Then
        assertNull(result);
        verify(paymentTermsDao).unAcceptCompanyPaymentTerms(any(CompanyPaymentTerms.class));
        verify(paymentTermsDao, never()).updateUserPaymentTerms(any());
        verify(auditTrailService).addAuditTrail(any());
    }

    // unEnrollCompanyPaymentTerms tests

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms - with accepted company payment terms - should throw exception")
    void unEnrollCompanyPaymentTerms_withAcceptedCompanyPaymentTerms_shouldThrowException() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date acceptedDate = sdf.parse("2026-01-10");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(existingCompanyPaymentTerms);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unEnrollCompanyPaymentTerms(companyPaymentTerms, testPrincipal, "Enrolled")
        );

        assertEquals("CompanyPaymentTerms in Accepted State. Cannot Un-Enroll.", exception.getMessage());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms - with accepted user payment terms - should throw exception")
    void unEnrollCompanyPaymentTerms_withAcceptedUserPaymentTerms_shouldThrowException() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .acceptedDate(null)
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .build();

        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .userId(1)
                .paymentTermsAccepted(true)
                .acceptedDate(sdf.parse("2026-01-10"))
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(existingCompanyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(List.of(userPaymentTerms));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.unEnrollCompanyPaymentTerms(companyPaymentTerms, testPrincipal, "Enrolled")
        );

        assertEquals("UserPaymentTerms in Accepted state. Cannot Un-Enroll.", exception.getMessage());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms - with no accepted terms - should unEnroll successfully")
    void unEnrollCompanyPaymentTerms_withNoAcceptedTerms_shouldUnEnrollSuccessfully() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .acceptedDate(null)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(existingCompanyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(Collections.emptyList());

        // When
        CompanyPaymentTerms result = service.unEnrollCompanyPaymentTerms(companyPaymentTerms, testPrincipal, "Enrolled");

        // Then
        assertNotNull(result);
        assertEquals(PaymentTermStatusType.UNENROLLED.getStatus(), result.getEnrollmentStatus());
        assertEquals("Test User", result.getLastModifiedBy());
        verify(paymentTermsDao).unEnrollCompanyPaymentTerms(any(CompanyPaymentTerms.class));
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms - with null user payment terms list - should unEnroll successfully")
    void unEnrollCompanyPaymentTerms_withNullUserPaymentTermsList_shouldUnEnrollSuccessfully() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .acceptedDate(null)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(existingCompanyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(null);

        // When
        CompanyPaymentTerms result = service.unEnrollCompanyPaymentTerms(companyPaymentTerms, testPrincipal, "Enrolled");

        // Then
        assertNotNull(result);
        verify(paymentTermsDao).unEnrollCompanyPaymentTerms(any(CompanyPaymentTerms.class));
    }

    @Test
    @DisplayName("unEnrollCompanyPaymentTerms - with unaccepted user payment terms - should unEnroll successfully")
    void unEnrollCompanyPaymentTerms_withUnacceptedUserPaymentTerms_shouldUnEnrollSuccessfully() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .paymentTermsAccepted(false)
                .acceptedDate(null)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .build();

        UserPaymentTerms userPaymentTerms = UserPaymentTerms.builder()
                .userId(1)
                .paymentTermsAccepted(false)
                .build();

        when(paymentTermsDao.getCompanyPaymentTerms(500)).thenReturn(existingCompanyPaymentTerms);
        when(paymentTermsDao.getUserPaymentTermsForCompany(500)).thenReturn(List.of(userPaymentTerms));

        // When
        CompanyPaymentTerms result = service.unEnrollCompanyPaymentTerms(companyPaymentTerms, testPrincipal, "Enrolled");

        // Then
        assertNotNull(result);
        verify(paymentTermsDao).unEnrollCompanyPaymentTerms(any(CompanyPaymentTerms.class));
    }

    // unacceptCompanyPaymentTerms tests

    @Test
    @DisplayName("unacceptCompanyPaymentTerms - valid input - should unaccept company payment terms")
    void unacceptCompanyPaymentTerms_validInput_shouldUnacceptCompanyPaymentTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date acceptedDate = sdf.parse("2026-01-10");
        Date enrolledDate = sdf.parse("2026-01-01");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .lastModifiedBy("Previous User")
                .enrolledDate(enrolledDate)
                .build();

        // When
        service.unacceptCompanyPaymentTerms(companyPaymentTerms, testPrincipal, acceptedDate);

        // Then
        verify(paymentTermsDao).unAcceptCompanyPaymentTerms(any(CompanyPaymentTerms.class));
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    @DisplayName("unacceptCompanyPaymentTerms - should set payment terms accepted to false")
    void unacceptCompanyPaymentTerms_shouldSetPaymentTermsAcceptedToFalse() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date acceptedDate = sdf.parse("2026-01-10");
        Date enrolledDate = sdf.parse("2026-01-01");

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .paymentTermsAccepted(true)
                .acceptedDate(acceptedDate)
                .lastModifiedBy("Previous User")
                .enrolledDate(enrolledDate)
                .build();

        ArgumentCaptor<CompanyPaymentTerms> captor = ArgumentCaptor.forClass(CompanyPaymentTerms.class);

        // When
        service.unacceptCompanyPaymentTerms(companyPaymentTerms, testPrincipal, acceptedDate);

        // Then
        verify(paymentTermsDao).unAcceptCompanyPaymentTerms(captor.capture());
        CompanyPaymentTerms captured = captor.getValue();
        assertFalse(captured.isPaymentTermsAccepted());
        assertNull(captured.getAcceptedDate());
        assertEquals("Test User", captured.getLastModifiedBy());
        assertNotNull(captured.getLastModifiedDate());
    }

    // updateCompanyPaymentTerms tests

    @Test
    @DisplayName("updateCompanyPaymentTerms - valid input - should update company payment terms")
    void updateCompanyPaymentTerms_validInput_shouldUpdateCompanyPaymentTerms() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(sdf.parse("2026-01-15"))
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .paymentTermsAccepted(false)
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        // When
        CompanyPaymentTerms result = service.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms, testPrincipal);

        // Then
        assertNotNull(result);
        assertEquals("Test User", result.getLastModifiedBy());
        assertNotNull(result.getLastModifiedDate());
        assertEquals(10, result.getId());
        verify(paymentTermsDao).updateCompanyPaymentTermsById(any(CompanyPaymentTerms.class));
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    @DisplayName("updateCompanyPaymentTerms - with deadline before enrolled date - should throw exception")
    void updateCompanyPaymentTerms_withDeadlineBeforeEnrolledDate_shouldThrowException() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-02-01");
        Date deadlineDate = sdf.parse("2026-01-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> 
            service.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms, testPrincipal)
        );

        assertEquals("Deadline date should not be earlier than Enrollment date.", exception.getMessage());
    }

    @Test
    @DisplayName("updateCompanyPaymentTerms - with null enrolled date - should use existing enrolled date")
    void updateCompanyPaymentTerms_withNullEnrolledDate_shouldUseExistingEnrolledDate() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(sdf.parse("2026-01-15"))
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(null)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        // When
        CompanyPaymentTerms result = service.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms, testPrincipal);

        // Then
        assertEquals(enrolledDate, result.getEnrolledDate());
        verify(paymentTermsDao).updateCompanyPaymentTermsById(any(CompanyPaymentTerms.class));
    }

    @Test
    @DisplayName("updateCompanyPaymentTerms - with null deadline date - should use existing deadline date")
    void updateCompanyPaymentTerms_withNullDeadlineDate_shouldUseExistingDeadlineDate() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(null)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        // When
        CompanyPaymentTerms result = service.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms, testPrincipal);

        // Then
        assertEquals(deadlineDate, result.getDeadlineDate());
        verify(paymentTermsDao).updateCompanyPaymentTermsById(any(CompanyPaymentTerms.class));
    }

    @Test
    @DisplayName("updateCompanyPaymentTerms - with blank enrollment status - should use existing enrollment status")
    void updateCompanyPaymentTerms_withBlankEnrollmentStatus_shouldUseExistingEnrollmentStatus() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus("")
                .build();

        // When
        CompanyPaymentTerms result = service.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms, testPrincipal);

        // Then
        assertEquals(PaymentTermStatusType.ENROLLED.getStatus(), result.getEnrollmentStatus());
        verify(paymentTermsDao).updateCompanyPaymentTermsById(any(CompanyPaymentTerms.class));
    }

    @Test
    @DisplayName("updateCompanyPaymentTerms - with null enrollment status - should use existing enrollment status")
    void updateCompanyPaymentTerms_withNullEnrollmentStatus_shouldUseExistingEnrollmentStatus() throws ParseException {
        // Given
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date enrolledDate = sdf.parse("2026-01-01");
        Date deadlineDate = sdf.parse("2026-02-01");

        CompanyPaymentTerms existingCompanyPaymentTerms = CompanyPaymentTerms.builder()
                .id(10)
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus())
                .build();

        CompanyPaymentTerms companyPaymentTerms = CompanyPaymentTerms.builder()
                .networkParticipantId(500)
                .enrolledDate(enrolledDate)
                .deadlineDate(deadlineDate)
                .enrollmentStatus(null)
                .build();

        // When
        CompanyPaymentTerms result = service.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms, testPrincipal);

        // Then
        assertEquals(PaymentTermStatusType.ENROLLED.getStatus(), result.getEnrollmentStatus());
        verify(paymentTermsDao).updateCompanyPaymentTermsById(any(CompanyPaymentTerms.class));
    }
}
