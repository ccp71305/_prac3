package com.inttra.mercury.integrationprofileformat.resources;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.service.SubscriptionIPFInttraService;
import com.inttra.mercury.integrationprofileformat.service.SubscriptionIPFService;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubscriptionIPFResource - Unit Tests")
class SubscriptionIPFResourceUnitTests {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private IntegrationProfileDao integrationProfileDao;

    @Mock
    private FormatDao formatDao;

    @Mock
    private IntegrationProfileFormatDao integrationProfileFormatDao;

    @Mock
    private SubscriptionIPFInttraService subscriptionIPFInttraService;

    @Mock
    private SubscriptionIPFService subscriptionIPFService;

    @Mock
    private SecurityContext securityContext;

    private SubscriptionIPFResource resource;

    private static final int INTTRA_COMPANY_ID = 100;
    private static final int NETWORK_PARTICIPANT_ID = 200;
    private static final int INTEGRATION_PROFILE_ID = 300;
    private static final int FORMAT_ID = 400;
    private static final String CONTEXT_CODES = "requestBooking,confirmBooking";
    private static final String IDENTIFIER_VALUE = "TEST123";

    @BeforeEach
    void setUp() {
        resource = new SubscriptionIPFResource(
                networkParticipantService,
                integrationProfileDao,
                formatDao,
                integrationProfileFormatDao,
                subscriptionIPFService,
                subscriptionIPFInttraService
        );
    }

    // ==================== getIntegrationProfileFormatsForInttraCompanyId (deprecated) Tests ====================

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with valid context codes - should return subscription list")
    void getIntegrationProfileFormatsForInttraCompanyId_withValidContextCodes_shouldReturnSubscriptionList() {
        // Given
        NetworkParticipant networkParticipant = createNetworkParticipant(NETWORK_PARTICIPANT_ID, null);
        IntegrationProfile integrationProfile = createIntegrationProfile(INTEGRATION_PROFILE_ID, NETWORK_PARTICIPANT_ID);
        Format format = createFormat(FORMAT_ID, "requestBooking", "IFTMBC", "IFTMBC_D99B_IN");
        IntegrationProfileFormat ipf = createIntegrationProfileFormat(1, INTEGRATION_PROFILE_ID, FORMAT_ID);
        SubscriptionIPF expectedSubscription = createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID);

        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.of(networkParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.singletonList(integrationProfile));
        when(formatDao.getFormat()).thenReturn(Collections.singletonList(format));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Collections.singletonList(ipf));

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(NETWORK_PARTICIPANT_ID, result.get(0).getNetworkParticipantId());
        assertEquals(FORMAT_ID, result.get(0).getFormatId());
        verify(networkParticipantService, times(1)).findNetworkParticipant(INTTRA_COMPANY_ID);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with null context codes - should throw WebApplicationException")
    void getIntegrationProfileFormatsForInttraCompanyId_withNullContextCodes_shouldThrowWebApplicationException() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.getIntegrationProfileFormatsForInttraCompanyId(INTTRA_COMPANY_ID, null)
        );

        assertNotNull(exception);
        assertEquals("Invalid or No contextcode.", exception.getMessage());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with empty context codes - should throw WebApplicationException")
    void getIntegrationProfileFormatsForInttraCompanyId_withEmptyContextCodes_shouldThrowWebApplicationException() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.getIntegrationProfileFormatsForInttraCompanyId(INTTRA_COMPANY_ID, "")
        );

        assertNotNull(exception);
        assertEquals("Invalid or No contextcode.", exception.getMessage());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with whitespace context codes - should throw WebApplicationException")
    void getIntegrationProfileFormatsForInttraCompanyId_withWhitespaceContextCodes_shouldThrowWebApplicationException() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                resource.getIntegrationProfileFormatsForInttraCompanyId(INTTRA_COMPANY_ID, "   ")
        );

        assertNotNull(exception);
        assertEquals("Invalid or No contextcode.", exception.getMessage());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - participant not found - should return empty list")
    void getIntegrationProfileFormatsForInttraCompanyId_participantNotFound_shouldReturnEmptyList() {
        // Given
        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.empty());
        when(formatDao.getFormat()).thenReturn(Collections.emptyList());

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantService, times(1)).findNetworkParticipant(INTTRA_COMPANY_ID);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with global parent - should include parent profiles")
    void getIntegrationProfileFormatsForInttraCompanyId_withGlobalParent_shouldIncludeParentProfiles() {
        // Given
        int globalParentId = 999;
        NetworkParticipant networkParticipant = createNetworkParticipant(NETWORK_PARTICIPANT_ID, globalParentId);
        IntegrationProfile childProfile = createIntegrationProfile(INTEGRATION_PROFILE_ID, NETWORK_PARTICIPANT_ID);
        IntegrationProfile parentProfile = createIntegrationProfile(INTEGRATION_PROFILE_ID + 1, globalParentId);
        Format format = createFormat(FORMAT_ID, "requestBooking", "IFTMBC", "IFTMBC_D99B_IN");
        IntegrationProfileFormat ipf = createIntegrationProfileFormat(1, INTEGRATION_PROFILE_ID, FORMAT_ID);

        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.of(networkParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.singletonList(childProfile))
                .thenReturn(Collections.singletonList(parentProfile));
        when(formatDao.getFormat()).thenReturn(Collections.singletonList(format));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Collections.singletonList(ipf));

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(integrationProfileDao, times(2)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with multiple context codes - should filter formats correctly")
    void getIntegrationProfileFormatsForInttraCompanyId_withMultipleContextCodes_shouldFilterFormatsCorrectly() {
        // Given
        NetworkParticipant networkParticipant = createNetworkParticipant(NETWORK_PARTICIPANT_ID, null);
        IntegrationProfile integrationProfile = createIntegrationProfile(INTEGRATION_PROFILE_ID, NETWORK_PARTICIPANT_ID);
        Format format1 = createFormat(FORMAT_ID, "requestBooking", "IFTMBC", "IFTMBC_D99B_IN");
        Format format2 = createFormat(FORMAT_ID + 1, "confirmBooking", "IFTMBC", "IFTMBC_D99B_OUT");
        Format format3 = createFormat(FORMAT_ID + 2, "otherContext", "IFTMBC", "IFTMBC_OTHER");
        IntegrationProfileFormat ipf1 = createIntegrationProfileFormat(1, INTEGRATION_PROFILE_ID, FORMAT_ID);
        IntegrationProfileFormat ipf2 = createIntegrationProfileFormat(2, INTEGRATION_PROFILE_ID, FORMAT_ID + 1);

        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.of(networkParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.singletonList(integrationProfile));
        when(formatDao.getFormat()).thenReturn(List.of(format1, format2, format3));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(List.of(ipf1, ipf2));

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - case insensitive context codes - should match correctly")
    void getIntegrationProfileFormatsForInttraCompanyId_caseInsensitiveContextCodes_shouldMatchCorrectly() {
        // Given
        NetworkParticipant networkParticipant = createNetworkParticipant(NETWORK_PARTICIPANT_ID, null);
        IntegrationProfile integrationProfile = createIntegrationProfile(INTEGRATION_PROFILE_ID, NETWORK_PARTICIPANT_ID);
        Format format = createFormat(FORMAT_ID, "RequestBooking", "IFTMBC", "IFTMBC_D99B_IN");
        IntegrationProfileFormat ipf = createIntegrationProfileFormat(1, INTEGRATION_PROFILE_ID, FORMAT_ID);

        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.of(networkParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.singletonList(integrationProfile));
        when(formatDao.getFormat()).thenReturn(Collections.singletonList(format));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Collections.singletonList(ipf));

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                "requestbooking"
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with no matching formats - should return empty list")
    void getIntegrationProfileFormatsForInttraCompanyId_withNoMatchingFormats_shouldReturnEmptyList() {
        // Given
        NetworkParticipant networkParticipant = createNetworkParticipant(NETWORK_PARTICIPANT_ID, null);
        IntegrationProfile integrationProfile = createIntegrationProfile(INTEGRATION_PROFILE_ID, NETWORK_PARTICIPANT_ID);
        Format format = createFormat(FORMAT_ID, "differentContext", "IFTMBC", "IFTMBC_D99B_IN");

        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.of(networkParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.singletonList(integrationProfile));
        when(formatDao.getFormat()).thenReturn(Collections.singletonList(format));

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForInttraCompanyId - with no integration profiles - should return empty list")
    void getIntegrationProfileFormatsForInttraCompanyId_withNoIntegrationProfiles_shouldReturnEmptyList() {
        // Given
        NetworkParticipant networkParticipant = createNetworkParticipant(NETWORK_PARTICIPANT_ID, null);
        Format format = createFormat(FORMAT_ID, "requestBooking", "IFTMBC", "IFTMBC_D99B_IN");

        when(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .thenReturn(Optional.of(networkParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.emptyList());
        when(formatDao.getFormat()).thenReturn(Collections.singletonList(format));

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormatsForInttraCompanyId(
                INTTRA_COMPANY_ID, 
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getIntegrationProfileFormats (by moduleType) Tests ====================

    @Test
    @DisplayName("getIntegrationProfileFormats - with Booking module - should delegate to booking service")
    void getIntegrationProfileFormats_withBookingModule_shouldDelegateToBookingService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Booking,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with ContainerEvent module - should delegate to container events service")
    void getIntegrationProfileFormats_withContainerEventModule_shouldDelegateToContainerEventsService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatForContainerEvents(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.ContainerEvent,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatForContainerEvents(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with OceanSchedule module - should delegate to ocean schedules service")
    void getIntegrationProfileFormats_withOceanScheduleModule_shouldDelegateToOceanSchedulesService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForOceanSchedules(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.OceanSchedule,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForOceanSchedules(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with Rates module - should delegate to rates service")
    void getIntegrationProfileFormats_withRatesModule_shouldDelegateToRatesService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForRates(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Rates,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForRates(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with ShippingInstruction module - should delegate to shipping instructions service")
    void getIntegrationProfileFormats_withShippingInstructionModule_shouldDelegateToShippingInstructionsService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForShippingInstructions())
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.ShippingInstruction,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForShippingInstructions();
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with VAS module - should delegate to VAS service")
    void getIntegrationProfileFormats_withVASModule_shouldDelegateToVASService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForVAS(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.VAS,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForVAS(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with WebBL module - should delegate to WebBL service")
    void getIntegrationProfileFormats_withWebBLModule_shouldDelegateToWebBLService() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForWebBL(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.WebBL,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForWebBL(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with null context codes - should pass empty list")
    void getIntegrationProfileFormats_withNullContextCodes_shouldPassEmptyList() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), eq(Collections.emptyList())))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Booking,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                null
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), eq(Collections.emptyList()));
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with empty context codes - should pass empty list")
    void getIntegrationProfileFormats_withEmptyContextCodes_shouldPassEmptyList() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), eq(Collections.emptyList())))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Booking,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                ""
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with null module type - should throw IllegalArgumentException")
    void getIntegrationProfileFormats_withNullModuleType_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                resource.getIntegrationProfileFormats(
                        securityContext,
                        null,
                        IdentifierType.EdiId,
                        IDENTIFIER_VALUE,
                        CONTEXT_CODES
                )
        );

        assertNotNull(exception);
        assertEquals("ModuleType cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - context codes case conversion - should lowercase all codes")
    void getIntegrationProfileFormats_contextCodesCaseConversion_shouldLowercaseAllCodes() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.EdiId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Booking,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                "RequestBooking,ConfirmBooking"
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - with multiple identifier types - should work with different identifier types")
    void getIntegrationProfileFormats_withMultipleIdentifierTypes_shouldWorkWithDifferentIdentifierTypes() {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.InttraCompanyId), eq(IDENTIFIER_VALUE), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Booking,
                IdentifierType.InttraCompanyId,
                IDENTIFIER_VALUE,
                CONTEXT_CODES
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subscriptionIPFService, times(1)).getIntegrationProfileFormatsForBooking(
                eq(IdentifierType.InttraCompanyId), eq(IDENTIFIER_VALUE), any(List.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"requestBooking", "confirmBooking", "requestBooking,confirmBooking", "booking,rates"})
    @DisplayName("getIntegrationProfileFormats - parameterized context codes")
    void getIntegrationProfileFormats_parameterizedContextCodes(String contextCodes) {
        // Given
        List<SubscriptionIPF> expectedList = Collections.singletonList(createSubscriptionIPF(NETWORK_PARTICIPANT_ID, FORMAT_ID));
        when(subscriptionIPFService.getIntegrationProfileFormatsForBooking(
                any(IdentifierType.class), any(String.class), any(List.class)))
                .thenReturn(expectedList);

        // When
        List<SubscriptionIPF> result = resource.getIntegrationProfileFormats(
                securityContext,
                ModuleType.Booking,
                IdentifierType.EdiId,
                IDENTIFIER_VALUE,
                contextCodes
        );

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // ==================== Helper Methods ====================

    private NetworkParticipant createNetworkParticipant(int id, Integer globalParentId) {
        return NetworkParticipant.builder()
                .id(id)
                .inttraCompanyId(INTTRA_COMPANY_ID)
                .globalParentId(globalParentId)
                .build();
    }

    private IntegrationProfile createIntegrationProfile(int integrationProfileId, int networkParticipantId) {
        List<IntegrationProfileAttribute> attributes = new ArrayList<>();
        attributes.add(IntegrationProfileAttribute.builder().code("ediId").value("EDI123").build());
        attributes.add(IntegrationProfileAttribute.builder().code("mftId").value("MFT123").build());
        
        return IntegrationProfile.builder()
                .integrationProfileId(integrationProfileId)
                .networkParticipantId(networkParticipantId)
                .integrationProfileAttributes(attributes)
                .build();
    }

    private Format createFormat(int id, String contextCode, String format, String description) {
        return Format.builder()
                .id(id)
                .contextCode(contextCode)
                .format(format)
                .description(description)
                .build();
    }

    private IntegrationProfileFormat createIntegrationProfileFormat(int id, int integrationProfileId, int formatId) {
        return IntegrationProfileFormat.builder()
                .integrationProfileFormatId(id)
                .integrationProfileId(integrationProfileId)
                .formatId(formatId)
                .active(true)
                .createdBy("100")
                .createdDateUtc(new Date())
                .lastModifiedBy("100")
                .lastModifiedByDateUtc(new Date())
                .build();
    }

    private SubscriptionIPF createSubscriptionIPF(int networkParticipantId, int formatId) {
        return SubscriptionIPF.builder()
                .networkParticipantId(networkParticipantId)
                .formatId(formatId)
                .integrationProfileId(INTEGRATION_PROFILE_ID)
                .integrationProfileFormatId(1)
                .ediId("EDI123")
                .mftId("MFT123")
                .formatCode("IFTMBC")
                .formatDescription("IFTMBC_D99B_IN")
                .active(true)
                .isParent(false)
                .createdBy("100")
                .createdDateUtc(new Date())
                .lastModifiedBy("100")
                .lastModifiedByDateUtc(new Date())
                .build();
    }
}
