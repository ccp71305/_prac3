package com.inttra.mercury.registration.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationFetchType;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.services.RegistrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.core.SecurityContext;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RegistrationResource - Unit Tests")
class RegistrationResourceUnitTest {

    @Mock
    private RegistrationService registrationService;

    @Mock
    private SecurityContext securityContext;

    private RegistrationResource registrationResource;
    private InttraPrincipal testPrincipal;

    @BeforeEach
    void setUp() {
        registrationResource = new RegistrationResource(registrationService);
        
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100320");
        testPrincipal.setCompanyId(1000);
        testPrincipal.setCompanyName("Inttra");
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("REGISTRATION_ADMIN", "NETWORK_ADMIN")));
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
    }

    @Test
    @DisplayName("register - with valid registration detail - should return registered detail")
    void register_withValidRegistrationDetail_shouldReturnRegisteredDetail() {
        // Given
        RegistrationDetail inputDetail = createRegistrationDetail("REG-001");
        RegistrationDetail expectedDetail = createRegistrationDetail("REG-001");
        expectedDetail.setRegistrationStatus(RegistrationStatus.SUBMITTED);

        when(registrationService.register(any(InttraPrincipal.class), any(RegistrationDetail.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.register(securityContext, inputDetail);

        // Then
        assertNotNull(result);
        assertEquals("REG-001", result.getRegistrationId());
        assertEquals(RegistrationStatus.SUBMITTED, result.getRegistrationStatus());
        verify(registrationService, times(1)).register(any(InttraPrincipal.class), eq(inputDetail));
    }

    @Test
    @DisplayName("register - with null principal - should not throw")
    void register_withNullPrincipal_shouldNotThrow() {
        // Given
        RegistrationDetail inputDetail = createRegistrationDetail("REG-002");
        when(securityContext.getUserPrincipal()).thenReturn(null);
        when(registrationService.register(any(), any(RegistrationDetail.class)))
                .thenReturn(inputDetail);

        // When & Then
        assertDoesNotThrow(() -> registrationResource.register(securityContext, inputDetail));
    }

    @Test
    @DisplayName("assignUser - with valid assign request - should return updated detail")
    void assignUser_withValidAssignRequest_shouldReturnUpdatedDetail() {
        // Given
        AssignUserRequest assignRequest = createAssignUserRequest("REG-003", "USER-123");
        RegistrationDetail expectedDetail = createRegistrationDetail("REG-003");
        expectedDetail.setAssignedToUserId("USER-123");

        when(registrationService.assignUser(any(InttraPrincipal.class), any(AssignUserRequest.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.assignUser(securityContext, assignRequest);

        // Then
        assertNotNull(result);
        assertEquals("REG-003", result.getRegistrationId());
        assertEquals("USER-123", result.getAssignedToUserId());
        verify(registrationService, times(1)).assignUser(any(InttraPrincipal.class), eq(assignRequest));
    }

    @Test
    @DisplayName("assignUser - with null request - should not throw")
    void assignUser_withNullRequest_shouldNotThrow() {
        // Given
        when(registrationService.assignUser(any(InttraPrincipal.class), any()))
                .thenReturn(createRegistrationDetail("REG-004"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.assignUser(securityContext, null));
    }

    @Test
    @DisplayName("getRegistration - with valid ID - should return registration detail")
    void getRegistration_withValidID_shouldReturnRegistrationDetail() {
        // Given
        String registrationId = "REG-005";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.get(anyString())).thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.getRegistration(securityContext, registrationId);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        verify(registrationService, times(1)).get(eq(registrationId));
    }

    @Test
    @DisplayName("getRegistration - with empty ID - should not throw")
    void getRegistration_withEmptyID_shouldNotThrow() {
        // Given
        when(registrationService.get(anyString())).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> registrationResource.getRegistration(securityContext, ""));
    }

    @Test
    @DisplayName("fetchRegistrations - with ALL type - should return all records")
    void fetchRegistrations_withAllType_shouldReturnAllRecords() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(5);
        when(registrationService.getAllRegistrationRecords()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "ALL");

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(registrationService, times(1)).getAllRegistrationRecords();
    }

    @Test
    @DisplayName("fetchRegistrations - with OPEN type - should return open records")
    void fetchRegistrations_withOpenType_shouldReturnOpenRecords() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(3);
        when(registrationService.getAllOpenedRegistrationRecords()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "OPEN");

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(registrationService, times(1)).getAllOpenedRegistrationRecords();
    }

    @Test
    @DisplayName("fetchRegistrations - with ASSIGNED type - should return assigned records")
    void fetchRegistrations_withAssignedType_shouldReturnAssignedRecords() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(2);
        when(registrationService.getAllAssignedToUserRegistrationRecords(anyString())).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "ASSIGNED");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(registrationService, times(1)).getAllAssignedToUserRegistrationRecords(eq("100320"));
    }

    @Test
    @DisplayName("fetchRegistrations - with UNASSIGNED type - should return unassigned records")
    void fetchRegistrations_withUnassignedType_shouldReturnUnassignedRecords() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(4);
        when(registrationService.getAllUnassignedRegistrationRecords()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "UNASSIGNED");

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        verify(registrationService, times(1)).getAllUnassignedRegistrationRecords();
    }

    @Test
    @DisplayName("fetchRegistrations - with TERMINAL type - should return terminal status records")
    void fetchRegistrations_withTerminalType_shouldReturnTerminalStatusRecords() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(1);
        when(registrationService.getAllRegistrationStatusWithTerminalStatus()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "TERMINAL");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(registrationService, times(1)).getAllRegistrationStatusWithTerminalStatus();
    }

    @Test
    @DisplayName("fetchRegistrations - with lowercase type - should work correctly")
    void fetchRegistrations_withLowercaseType_shouldWorkCorrectly() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(2);
        when(registrationService.getAllRegistrationRecords()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "all");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(registrationService, times(1)).getAllRegistrationRecords();
    }

    @Test
    @DisplayName("fetchRegistrations - with invalid type - should throw IllegalArgumentException")
    void fetchRegistrations_withInvalidType_shouldThrowIllegalArgumentException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
            registrationResource.fetchRegistrations(securityContext, "INVALID_TYPE")
        );
    }

    @Test
    @DisplayName("assignInttraCompanyId - with valid parameters - should return updated detail")
    void assignInttraCompanyId_withValidParameters_shouldReturnUpdatedDetail() {
        // Given
        String registrationId = "REG-006";
        Integer versionNumber = 1;
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);
        expectedDetail.setInttraCompanyId("12345");

        when(registrationService.assignInttraCompanyIdToRegistration(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.assignInttraCompanyId(securityContext, registrationId, versionNumber);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        assertEquals("12345", result.getInttraCompanyId());
        verify(registrationService, times(1)).assignInttraCompanyIdToRegistration(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("assignInttraCompanyId - with null version - should not throw")
    void assignInttraCompanyId_withNullVersion_shouldNotThrow() {
        // Given
        when(registrationService.assignInttraCompanyIdToRegistration(any(InttraPrincipal.class), anyString(), any()))
                .thenReturn(createRegistrationDetail("REG-007"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.assignInttraCompanyId(securityContext, "REG-007", null));
    }

    @Test
    @DisplayName("doCompliance - with valid parameters - should return updated detail")
    void doCompliance_withValidParameters_shouldReturnUpdatedDetail() {
        // Given
        String registrationId = "REG-008";
        Integer versionNumber = 2;
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);
        expectedDetail.setRegistrationStatus(RegistrationStatus.PENDING_OFAC);

        when(registrationService.doComplianceCheck(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.doCompliance(securityContext, registrationId, versionNumber);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        assertEquals(RegistrationStatus.PENDING_OFAC, result.getRegistrationStatus());
        verify(registrationService, times(1)).doComplianceCheck(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("doCompliance - with empty registration ID - should not throw")
    void doCompliance_withEmptyRegistrationID_shouldNotThrow() {
        // Given
        when(registrationService.doComplianceCheck(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail(""));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.doCompliance(securityContext, "", 1));
    }

    @Test
    @DisplayName("approve - with valid parameters - should return approved detail")
    void approve_withValidParameters_shouldReturnApprovedDetail() {
        // Given
        String registrationId = "REG-009";
        Integer versionNumber = 3;
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);
        expectedDetail.setRegistrationStatus(RegistrationStatus.COMPLETED);

        when(registrationService.approve(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.approve(securityContext, registrationId, versionNumber);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        assertEquals(RegistrationStatus.COMPLETED, result.getRegistrationStatus());
        verify(registrationService, times(1)).approve(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("approve - with version zero - should not throw")
    void approve_withVersionZero_shouldNotThrow() {
        // Given
        when(registrationService.approve(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail("REG-010"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.approve(securityContext, "REG-010", 0));
    }

    @Test
    @DisplayName("updateRegistration - with trigger OFAC true - should return updated detail")
    void updateRegistration_withTriggerOfacTrue_shouldReturnUpdatedDetail() {
        // Given
        RegistrationDetail inputDetail = createRegistrationDetail("REG-011");
        RegistrationDetail expectedDetail = createRegistrationDetail("REG-011");
        expectedDetail.setCompanyName("Updated Company");

        when(registrationService.update(any(InttraPrincipal.class), any(RegistrationDetail.class), anyBoolean()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.updateRegistration(securityContext, inputDetail, true);

        // Then
        assertNotNull(result);
        assertEquals("REG-011", result.getRegistrationId());
        assertEquals("Updated Company", result.getCompanyName());
        verify(registrationService, times(1)).update(any(InttraPrincipal.class), eq(inputDetail), eq(true));
    }

    @Test
    @DisplayName("updateRegistration - with trigger OFAC false - should return updated detail")
    void updateRegistration_withTriggerOfacFalse_shouldReturnUpdatedDetail() {
        // Given
        RegistrationDetail inputDetail = createRegistrationDetail("REG-012");
        RegistrationDetail expectedDetail = createRegistrationDetail("REG-012");

        when(registrationService.update(any(InttraPrincipal.class), any(RegistrationDetail.class), anyBoolean()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.updateRegistration(securityContext, inputDetail, false);

        // Then
        assertNotNull(result);
        assertEquals("REG-012", result.getRegistrationId());
        verify(registrationService, times(1)).update(any(InttraPrincipal.class), eq(inputDetail), eq(false));
    }

    @Test
    @DisplayName("updateRegistration - with null detail - should not throw")
    void updateRegistration_withNullDetail_shouldNotThrow() {
        // Given
        when(registrationService.update(any(InttraPrincipal.class), any(), anyBoolean()))
                .thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> registrationResource.updateRegistration(securityContext, null, false));
    }

    @Test
    @DisplayName("declineRegistration - with DDA email type - should return declined detail")
    void declineRegistration_withDdaEmailType_shouldReturnDeclinedDetail() {
        // Given
        String registrationId = "REG-013";
        Integer versionNumber = 1;
        String emailType = "DDA";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);
        expectedDetail.setRegistrationStatus(RegistrationStatus.DECLINED);

        when(registrationService.declineRegistration(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.declineRegistration(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        assertEquals(RegistrationStatus.DECLINED, result.getRegistrationStatus());
        verify(registrationService, times(1)).declineRegistration(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber), eq(EmailType.DDA));
    }

    @Test
    @DisplayName("declineRegistration - with DNR email type - should return declined detail")
    void declineRegistration_withDnrEmailType_shouldReturnDeclinedDetail() {
        // Given
        String registrationId = "REG-014";
        Integer versionNumber = 2;
        String emailType = "DNR";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.declineRegistration(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.declineRegistration(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        verify(registrationService, times(1)).declineRegistration(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber), eq(EmailType.DNR));
    }

    @Test
    @DisplayName("declineRegistration - with DUA email type - should return declined detail")
    void declineRegistration_withDuaEmailType_shouldReturnDeclinedDetail() {
        // Given
        String registrationId = "REG-015";
        Integer versionNumber = 3;
        String emailType = "DUA";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.declineRegistration(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.declineRegistration(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        verify(registrationService, times(1)).declineRegistration(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber), eq(EmailType.DUA));
    }

    @Test
    @DisplayName("declineRegistration - with lowercase email type - should work correctly")
    void declineRegistration_withLowercaseEmailType_shouldWorkCorrectly() {
        // Given
        when(registrationService.declineRegistration(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(createRegistrationDetail("REG-016"));

        // When
        RegistrationDetail result = registrationResource.declineRegistration(securityContext, "REG-016", 1, "dda");

        // Then
        assertNotNull(result);
        verify(registrationService, times(1)).declineRegistration(any(InttraPrincipal.class), anyString(), anyInt(), eq(EmailType.DDA));
    }

    @Test
    @DisplayName("holdRegistration - with valid parameters - should return held detail")
    void holdRegistration_withValidParameters_shouldReturnHeldDetail() {
        // Given
        String registrationId = "REG-017";
        Integer versionNumber = 1;
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);
        expectedDetail.setRegistrationStatus(RegistrationStatus.ON_HOLD);

        when(registrationService.holdRegistration(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.holdRegistration(securityContext, registrationId, versionNumber);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        assertEquals(RegistrationStatus.ON_HOLD, result.getRegistrationStatus());
        verify(registrationService, times(1)).holdRegistration(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("holdRegistration - with negative version - should not throw")
    void holdRegistration_withNegativeVersion_shouldNotThrow() {
        // Given
        when(registrationService.holdRegistration(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail("REG-018"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.holdRegistration(securityContext, "REG-018", -1));
    }

    @Test
    @DisplayName("sendEmail - with WLC type - should send welcome email")
    void sendEmail_withWlcType_shouldSendWelcomeEmail() {
        // Given
        String registrationId = "REG-019";
        Integer versionNumber = 1;
        String emailType = "WLC";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.sendWelcomeEmail(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        verify(registrationService, times(1)).sendWelcomeEmail(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("sendEmail - with ONH type - should send hold email")
    void sendEmail_withOnhType_shouldSendHoldEmail() {
        // Given
        String registrationId = "REG-020";
        Integer versionNumber = 2;
        String emailType = "ONH";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.sendHoldEmail(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        verify(registrationService, times(1)).sendHoldEmail(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("sendEmail - with DDA type - should send declined email")
    void sendEmail_withDdaType_shouldSendDeclinedEmail() {
        // Given
        String registrationId = "REG-021";
        Integer versionNumber = 3;
        String emailType = "DDA";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.sendDeclinedEmail(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        verify(registrationService, times(1)).sendDeclinedEmail(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber), eq(EmailType.DDA));
    }

    @Test
    @DisplayName("sendEmail - with DNR type - should send declined email")
    void sendEmail_withDnrType_shouldSendDeclinedEmail() {
        // Given
        String registrationId = "REG-022";
        Integer versionNumber = 1;
        String emailType = "DNR";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.sendDeclinedEmail(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        verify(registrationService, times(1)).sendDeclinedEmail(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber), eq(EmailType.DNR));
    }

    @Test
    @DisplayName("sendEmail - with DUA type - should send declined email")
    void sendEmail_withDuaType_shouldSendDeclinedEmail() {
        // Given
        String registrationId = "REG-023";
        Integer versionNumber = 2;
        String emailType = "DUA";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.sendDeclinedEmail(any(InttraPrincipal.class), anyString(), anyInt(), any(EmailType.class)))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        verify(registrationService, times(1)).sendDeclinedEmail(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber), eq(EmailType.DUA));
    }

    @Test
    @DisplayName("sendEmail - with APR type - should send approved email")
    void sendEmail_withAprType_shouldSendApprovedEmail() {
        // Given
        String registrationId = "REG-024";
        Integer versionNumber = 3;
        String emailType = "APR";
        RegistrationDetail expectedDetail = createRegistrationDetail(registrationId);

        when(registrationService.sendApprovedEmail(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(expectedDetail);

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, registrationId, versionNumber, emailType);

        // Then
        assertNotNull(result);
        assertEquals(registrationId, result.getRegistrationId());
        verify(registrationService, times(1)).sendApprovedEmail(any(InttraPrincipal.class), eq(registrationId), eq(versionNumber));
    }

    @Test
    @DisplayName("sendEmail - with lowercase email type - should work correctly")
    void sendEmail_withLowercaseEmailType_shouldWorkCorrectly() {
        // Given
        when(registrationService.sendWelcomeEmail(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail("REG-025"));

        // When
        RegistrationDetail result = registrationResource.sendEmail(securityContext, "REG-025", 1, "wlc");

        // Then
        assertNotNull(result);
        verify(registrationService, times(1)).sendWelcomeEmail(any(InttraPrincipal.class), anyString(), anyInt());
    }

    @Test
    @DisplayName("sendEmail - with invalid email type - should throw IllegalArgumentException")
    void sendEmail_withInvalidEmailType_shouldThrowIllegalArgumentException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
            registrationResource.sendEmail(securityContext, "REG-026", 1, "INVALID")
        );
    }

    @Test
    @DisplayName("export - should return all registration details for export")
    void export_shouldReturnAllRegistrationDetailsForExport() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(10);
        when(registrationService.exportRegistrations()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.export();

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(registrationService, times(1)).exportRegistrations();
    }

    @Test
    @DisplayName("export - when service returns empty list - should return empty list")
    void export_whenServiceReturnsEmptyList_shouldReturnEmptyList() {
        // Given
        when(registrationService.exportRegistrations()).thenReturn(Collections.emptyList());

        // When
        List<RegistrationDetail> result = registrationResource.export();

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(registrationService, times(1)).exportRegistrations();
    }

    @Test
    @DisplayName("export - when service returns null - should handle gracefully")
    void export_whenServiceReturnsNull_shouldHandleGracefully() {
        // Given
        when(registrationService.exportRegistrations()).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> registrationResource.export());
    }

    @Test
    @DisplayName("deleteRegistration - with valid ID - should invoke delete service")
    void deleteRegistration_withValidID_shouldInvokeDeleteService() {
        // Given
        String registrationId = "REG-027";

        // When
        assertDoesNotThrow(() -> registrationResource.deleteRegistration(registrationId));

        // Then
        verify(registrationService, times(1)).deleteRegistration(eq(registrationId));
    }

    @Test
    @DisplayName("deleteRegistration - with empty ID - should not throw")
    void deleteRegistration_withEmptyID_shouldNotThrow() {
        // When & Then
        assertDoesNotThrow(() -> registrationResource.deleteRegistration(""));
        verify(registrationService, times(1)).deleteRegistration(eq(""));
    }

    @Test
    @DisplayName("deleteRegistration - with null ID - should not throw")
    void deleteRegistration_withNullID_shouldNotThrow() {
        // When & Then
        assertDoesNotThrow(() -> registrationResource.deleteRegistration(null));
        verify(registrationService, times(1)).deleteRegistration(eq(null));
    }

    @Test
    @DisplayName("constructor - should initialize with service")
    void constructor_shouldInitializeWithService() {
        // When
        RegistrationResource resource = new RegistrationResource(registrationService);

        // Then
        assertNotNull(resource);
    }

    @Test
    @DisplayName("constructor - with null service - should not throw")
    void constructor_withNullService_shouldNotThrow() {
        // When & Then
        assertDoesNotThrow(() -> new RegistrationResource(null));
    }

    @Test
    @DisplayName("fetchRegistrations - with mixed case type - should work correctly")
    void fetchRegistrations_withMixedCaseType_shouldWorkCorrectly() {
        // Given
        List<RegistrationDetail> expectedList = createRegistrationDetailList(1);
        when(registrationService.getAllOpenedRegistrationRecords()).thenReturn(expectedList);

        // When
        List<RegistrationDetail> result = registrationResource.fetchRegistrations(securityContext, "OpEn");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(registrationService, times(1)).getAllOpenedRegistrationRecords();
    }

    @Test
    @DisplayName("assignInttraCompanyId - with large version number - should not throw")
    void assignInttraCompanyId_withLargeVersionNumber_shouldNotThrow() {
        // Given
        when(registrationService.assignInttraCompanyIdToRegistration(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail("REG-028"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.assignInttraCompanyId(securityContext, "REG-028", Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("doCompliance - with version zero - should not throw")
    void doCompliance_withVersionZero_shouldNotThrow() {
        // Given
        when(registrationService.doComplianceCheck(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail("REG-029"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.doCompliance(securityContext, "REG-029", 0));
    }

    @Test
    @DisplayName("approve - with large version number - should not throw")
    void approve_withLargeVersionNumber_shouldNotThrow() {
        // Given
        when(registrationService.approve(any(InttraPrincipal.class), anyString(), anyInt()))
                .thenReturn(createRegistrationDetail("REG-030"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.approve(securityContext, "REG-030", 9999));
    }

    @Test
    @DisplayName("sendEmail - with null version number - should not throw")
    void sendEmail_withNullVersionNumber_shouldNotThrow() {
        // Given
        when(registrationService.sendWelcomeEmail(any(InttraPrincipal.class), anyString(), any()))
                .thenReturn(createRegistrationDetail("REG-031"));

        // When & Then
        assertDoesNotThrow(() -> registrationResource.sendEmail(securityContext, "REG-031", null, "WLC"));
    }

    // Helper methods
    private RegistrationDetail createRegistrationDetail(String registrationId) {
        return RegistrationDetail.builder()
                .registrationId(registrationId)
                .registrationStatus(RegistrationStatus.SUBMITTED)
                .firstName("John")
                .lastName("Doe")
                .businessEmail("john.doe@example.com")
                .companyName("Test Company")
                .submittedOn(OffsetDateTime.now())
                .build();
    }

    private List<RegistrationDetail> createRegistrationDetailList(int count) {
        List<RegistrationDetail> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(createRegistrationDetail("REG-" + i));
        }
        return list;
    }

    private AssignUserRequest createAssignUserRequest(String registrationId, String userId) {
        AssignUserRequest assignUserRequest = new AssignUserRequest();
        assignUserRequest.setRegistrationId(registrationId);
        assignUserRequest.setAssignToUserId(userId);
        assignUserRequest.setAssignToUserName("Test User");
        assignUserRequest.setVersionNumber(1);
        return assignUserRequest;
    }
}
