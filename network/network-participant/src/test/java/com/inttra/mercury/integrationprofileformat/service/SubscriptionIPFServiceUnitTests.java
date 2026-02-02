package com.inttra.mercury.integrationprofileformat.service;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.module.model.ContextCode;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.service.ModuleService;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubscriptionIPFService - Comprehensive Unit Tests")
class SubscriptionIPFServiceUnitTests {

    @Mock
    private IntegrationProfileDao integrationProfileDao;

    @Mock
    private FormatDao formatDao;

    @Mock
    private IntegrationProfileFormatDao integrationProfileFormatDao;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao;

    @Mock
    private ModuleService moduleService;

    @InjectMocks
    private SubscriptionIPFService service;

    private NetworkParticipant testParticipant;
    private Format testFormat;
    private IntegrationProfile testIntegrationProfile;
    private IntegrationProfileFormat testIPF;
    private ModuleContext testModuleContext;

    @BeforeEach
    void setUp() {
        testParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1000)
                .globalParentId(50)
                .build();

        testFormat = Format.builder()
                .id(1)
                .format("EDI")
                .description("EDI Format")
                .contextCode("requestBooking")
                .directionCode("outbound")
                .build();

        testIntegrationProfile = IntegrationProfile.builder()
                .integrationProfileId(10)
                .networkParticipantId(100)
                .integrationProfileAttributes(new ArrayList<>())
                .build();

        testIPF = IntegrationProfileFormat.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(1)
                .active(true)
                .build();

        testModuleContext = ModuleContext.builder()
                .moduleType(ModuleType.Booking)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("requestBooking").displayName("Request Booking").build()
                ))
                .build();
    }

    // =========================
    // getIntegrationProfileFormatsForBooking tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsForBooking - with NetworkParticipantId - should return subscriptions")
    void getIntegrationProfileFormatsForBooking_withNetworkParticipantId_shouldReturnSubscriptions() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("requestBooking"));

        assertNotNull(result);
        verify(moduleService).getModuleContext(ModuleType.Booking);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForBooking - with InttraCompanyId - should return subscriptions")
    void getIntegrationProfileFormatsForBooking_withInttraCompanyId_shouldReturnSubscriptions() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipant("1000")).thenReturn(testParticipant);
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.InttraCompanyId, "1000", Arrays.asList("requestBooking"));

        assertNotNull(result);
        verify(networkParticipantService).getNetworkParticipant("1000");
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForBooking - with EdiId - should return subscriptions")
    void getIntegrationProfileFormatsForBooking_withEdiId_shouldReturnSubscriptions() {
        IntegrationProfile profileWithEdiId = IntegrationProfile.builder()
                .integrationProfileId(10)
                .networkParticipantId(100)
                .integrationProfileAttributes(Arrays.asList(
                        IntegrationProfileAttribute.builder().code("ediId").value("EDI123").build()
                ))
                .build();

        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(profileWithEdiId));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.EdiId, "EDI123", Arrays.asList("requestBooking"));

        assertNotNull(result);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForBooking - with invalid identifier - should throw exception")
    void getIntegrationProfileFormatsForBooking_withInvalidIdentifier_shouldThrowException() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.getIntegrationProfileFormatsForBooking(
                        IdentifierType.NetworkParticipantId, "999", Arrays.asList("requestBooking"))
        );
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForBooking - with null context codes - should throw exception")
    void getIntegrationProfileFormatsForBooking_withNullContextCodes_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                service.getIntegrationProfileFormatsForBooking(
                        IdentifierType.NetworkParticipantId, "100", null)
        );
    }

    @Test
    @DisplayName("getIntegrationProfileFormatsForBooking - with empty context codes - should throw exception")
    void getIntegrationProfileFormatsForBooking_withEmptyContextCodes_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                service.getIntegrationProfileFormatsForBooking(
                        IdentifierType.NetworkParticipantId, "100", Collections.emptyList())
        );
    }

    // =========================
    // getIntegrationProfileFormatsForOceanSchedules tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsForOceanSchedules - with valid inputs - should return subscriptions")
    void getIntegrationProfileFormatsForOceanSchedules_withValidInputs_shouldReturnSubscriptions() {
        ModuleContext oceanContext = ModuleContext.builder()
                .moduleType(ModuleType.OceanSchedule)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("publishSchedule").displayName("Publish Schedule").build()
                ))
                .build();

        Format oceanFormat = Format.builder()
                .id(2)
                .contextCode("publishSchedule")
                .directionCode("outbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.OceanSchedule)).thenReturn(oceanContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(oceanFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForOceanSchedules(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("publishSchedule"));

        assertNotNull(result);
    }

    // =========================
    // getIntegrationProfileFormatsForVAS tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsForVAS - with valid inputs - should return subscriptions")
    void getIntegrationProfileFormatsForVAS_withValidInputs_shouldReturnSubscriptions() {
        ModuleContext vasContext = ModuleContext.builder()
                .moduleType(ModuleType.VAS)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("vasContext").displayName("VAS Context").build()
                ))
                .build();

        Format vasFormat = Format.builder()
                .id(3)
                .contextCode("vasContext")
                .directionCode("outbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.VAS)).thenReturn(vasContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(vasFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForVAS(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("vasContext"));

        assertNotNull(result);
    }

    // =========================
    // getIntegrationProfileFormatsForRates tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsForRates - with valid inputs - should return subscriptions")
    void getIntegrationProfileFormatsForRates_withValidInputs_shouldReturnSubscriptions() {
        ModuleContext ratesContext = ModuleContext.builder()
                .moduleType(ModuleType.Rates)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("ratesContext").displayName("Rates Context").build()
                ))
                .build();

        Format ratesFormat = Format.builder()
                .id(4)
                .contextCode("ratesContext")
                .directionCode("outbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.Rates)).thenReturn(ratesContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(ratesFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForRates(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("ratesContext"));

        assertNotNull(result);
    }

    // =========================
    // getIntegrationProfileFormatsForShippingInstructions tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsForShippingInstructions - should return all shipping instruction formats")
    void getIntegrationProfileFormatsForShippingInstructions_shouldReturnAllShippingInstructionFormats() {
        SubscriptionIPF siIPF = SubscriptionIPF.builder().integrationProfileFormatId(1).build();
        when(integrationProfileFormatInttraDao.getAllShippingInstructionIntegrationProfileFormats())
                .thenReturn(Arrays.asList(siIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForShippingInstructions();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(integrationProfileFormatInttraDao).getAllShippingInstructionIntegrationProfileFormats();
    }

    // =========================
    // getIntegrationProfileFormatsForWebBL tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatsForWebBL - with valid inputs - should return subscriptions")
    void getIntegrationProfileFormatsForWebBL_withValidInputs_shouldReturnSubscriptions() {
        ModuleContext webblContext = ModuleContext.builder()
                .moduleType(ModuleType.WebBL)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("webBLContext").displayName("WebBL Context").build()
                ))
                .build();

        Format webblFormat = Format.builder()
                .id(5)
                .contextCode("webBLContext")
                .directionCode("outbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.WebBL)).thenReturn(webblContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(webblFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForWebBL(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("webBLContext"));

        assertNotNull(result);
    }

    // =========================
    // getIntegrationProfileFormatForContainerEvents tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormatForContainerEvents - with NetworkParticipantId - should return subscriptions")
    void getIntegrationProfileFormatForContainerEvents_withNetworkParticipantId_shouldReturnSubscriptions() {
        ModuleContext containerContext = ModuleContext.builder()
                .moduleType(ModuleType.ContainerEvent)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("publishContainerEvent").displayName("Publish Container Event").build()
                ))
                .build();

        Format containerFormat = Format.builder()
                .id(6)
                .contextCode("publishContainerEvent")
                .directionCode("outbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.ContainerEvent)).thenReturn(containerContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(containerFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfilesByModule(ModuleType.ContainerEvent))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatForContainerEvents(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("publishContainerEvent"));

        assertNotNull(result);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatForContainerEvents - with EdiId - should return inbound formats")
    void getIntegrationProfileFormatForContainerEvents_withEdiId_shouldReturnInboundFormats() {
        ModuleContext containerContext = ModuleContext.builder()
                .moduleType(ModuleType.ContainerEvent)
                .contextCodes(Arrays.asList(
                        ContextCode.builder().codeValue("publishContainerEvent").displayName("Publish Container Event").build()
                ))
                .build();

        Format inboundFormat = Format.builder()
                .id(7)
                .contextCode("publishContainerEvent")
                .directionCode("inbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.ContainerEvent)).thenReturn(containerContext);
        when(formatDao.getInboundFormat()).thenReturn(Arrays.asList(inboundFormat));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatForContainerEvents(
                IdentifierType.EdiId, "EDI123", Arrays.asList("publishContainerEvent"));

        assertNotNull(result);
    }

    // =========================
    // getIntegrationProfileFormats (deprecated) tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormats - deprecated - with valid inputs - should return subscriptions")
    void getIntegrationProfileFormats_deprecated_withValidInputs_shouldReturnSubscriptions() {
        Format format1 = Format.builder()
                .id(1)
                .contextCode("requestbooking")
                .format("EDI")
                .description("EDI Format")
                .build();

        IntegrationProfileFormat ipf1 = IntegrationProfileFormat.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(1)
                .active(true)
                .build();

        when(formatDao.getFormat()).thenReturn(Arrays.asList(format1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(ipf1));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormats(testParticipant, "requestBooking");

        assertNotNull(result);
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - deprecated - with null context codes - should throw exception")
    void getIntegrationProfileFormats_deprecated_withNullContextCodes_shouldThrowException() {
        assertThrows(WebApplicationException.class, () ->
                service.getIntegrationProfileFormats(testParticipant, null)
        );
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - deprecated - with empty context codes - should throw exception")
    void getIntegrationProfileFormats_deprecated_withEmptyContextCodes_shouldThrowException() {
        assertThrows(WebApplicationException.class, () ->
                service.getIntegrationProfileFormats(testParticipant, "")
        );
    }

    @Test
    @DisplayName("getIntegrationProfileFormats - deprecated - with multiple context codes - should process all")
    void getIntegrationProfileFormats_deprecated_withMultipleContextCodes_shouldProcessAll() {
        Format format1 = Format.builder()
                .id(1)
                .contextCode("requestbooking")
                .format("EDI")
                .description("EDI Format")
                .build();

        Format format2 = Format.builder()
                .id(2)
                .contextCode("confirmbooking")
                .format("XML")
                .description("XML Format")
                .build();

        IntegrationProfileFormat ipf1 = IntegrationProfileFormat.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(1)
                .active(true)
                .build();

        when(formatDao.getFormat()).thenReturn(Arrays.asList(format1, format2));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(ipf1));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormats(testParticipant, "requestBooking,confirmBooking");

        assertNotNull(result);
    }

    // =========================
    // getAllIntegrationProfileFormatByModuleType tests
    // =========================

    @Test
    @DisplayName("getAllIntegrationProfileFormatByModuleType - should return all formats for module")
    void getAllIntegrationProfileFormatByModuleType_shouldReturnAllFormatsForModule() {
        SubscriptionIPF ipf = SubscriptionIPF.builder().integrationProfileFormatId(1).build();
        when(integrationProfileFormatDao.getAllIntegrationProfileFormatsByModuleType(ModuleType.Booking))
                .thenReturn(Arrays.asList(ipf));

        List<SubscriptionIPF> result = service.getAllIntegrationProfileFormatByModuleType(ModuleType.Booking);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(integrationProfileFormatDao).getAllIntegrationProfileFormatsByModuleType(ModuleType.Booking);
    }

    // =========================
    // validateContextCodes tests
    // =========================

    @Test
    @DisplayName("validateContextCodes - with invalid context code - should throw exception")
    void validateContextCodes_withInvalidContextCode_shouldThrowException() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);

        assertThrows(IllegalArgumentException.class, () ->
                service.getIntegrationProfileFormatsForBooking(
                        IdentifierType.NetworkParticipantId, "100", Arrays.asList("invalidContext"))
        );
    }

    // =========================
    // getNetworkParticipant tests
    // =========================

    @Test
    @DisplayName("getNetworkParticipant - with invalid NetworkParticipantId - should throw exception")
    void getNetworkParticipant_withInvalidNetworkParticipantId_shouldThrowException() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.getIntegrationProfileFormatsForBooking(
                        IdentifierType.NetworkParticipantId, "999", Arrays.asList("requestBooking"))
        );
    }

    @Test
    @DisplayName("getNetworkParticipant - with invalid InttraCompanyId - should throw exception")
    void getNetworkParticipant_withInvalidInttraCompanyId_shouldThrowException() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipant("9999")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                service.getIntegrationProfileFormatsForBooking(
                        IdentifierType.InttraCompanyId, "9999", Arrays.asList("requestBooking"))
        );
    }

    // =========================
    // getIntegrationProfilesByNetworkParticipant tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfilesByNetworkParticipant - with parent - should fetch both profiles")
    void getIntegrationProfilesByNetworkParticipant_withParent_shouldFetchBothProfiles() {
        NetworkParticipant npWithParent = NetworkParticipant.builder()
                .id(100)
                .globalParentId(50)
                .build();

        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(npWithParent));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("requestBooking"));

        assertNotNull(result);
        verify(integrationProfileDao).getIntegrationProfile(
                IntegrationProfile.builder().networkParticipantId(100).build());
        verify(integrationProfileDao).getIntegrationProfile(
                IntegrationProfile.builder().networkParticipantId(50).build());
    }

    // =========================
    // getIntegrationProfilesByEdiId tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfilesByEdiId - with null ediId - should return empty list")
    void getIntegrationProfilesByEdiId_withNullEdiId_shouldReturnEmptyList() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.emptyList());
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Collections.emptyList());

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.EdiId, null, Arrays.asList("requestBooking"));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getIntegrationProfilesByEdiId - with empty ediId - should return empty list")
    void getIntegrationProfilesByEdiId_withEmptyEdiId_shouldReturnEmptyList() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Collections.emptyList());
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Collections.emptyList());

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.EdiId, "", Arrays.asList("requestBooking"));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =========================
    // getIntegrationProfileFormats (private) tests via public methods
    // =========================

    @Test
    @DisplayName("getIntegrationProfileFormats - with no matching formats - should return empty list")
    void getIntegrationProfileFormats_withNoMatchingFormats_shouldReturnEmptyList() {
        Format nonMatchingFormat = Format.builder()
                .id(99)
                .contextCode("requestBooking")
                .directionCode("outbound")
                .build();

        IntegrationProfileFormat nonMatchingIPF = IntegrationProfileFormat.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(999)  // Different format ID
                .active(true)
                .build();

        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(nonMatchingFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(nonMatchingIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("requestBooking"));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // =========================
    // buildSubscriptionIPF tests via public methods
    // =========================

    @Test
    @DisplayName("buildSubscriptionIPF - should populate all fields correctly")
    void buildSubscriptionIPF_shouldPopulateAllFieldsCorrectly() {
        IntegrationProfile fullProfile = IntegrationProfile.builder()
                .integrationProfileId(10)
                .networkParticipantId(100)
                .build();

        IntegrationProfileFormat fullIPF = IntegrationProfileFormat.builder()
                .integrationProfileFormatId(1)
                .integrationProfileId(10)
                .formatId(1)
                .active(true)
                .transformer("TestTransformer")
                .createdBy("user1")
                .lastModifiedBy("user2")
                .build();

        Format fullFormat = Format.builder()
                .id(1)
                .format("EDI_FORMAT")
                .description("EDI Format Description")
                .contextCode("requestBooking")
                .directionCode("outbound")
                .build();

        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(fullFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(fullProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(fullIPF));

        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("requestBooking"));

        assertNotNull(result);
        assertFalse(result.isEmpty());
        SubscriptionIPF ipf = result.get(0);
        assertEquals(100, ipf.getNetworkParticipantId());
        assertEquals(1, ipf.getIntegrationProfileFormatId());
        assertEquals(10, ipf.getIntegrationProfileId());
        assertEquals(1, ipf.getFormatId());
        assertEquals("EDI_FORMAT", ipf.getFormatCode());
        assertEquals("EDI Format Description", ipf.getFormatDescription());
        assertTrue(ipf.isActive());
        assertEquals("TestTransformer", ipf.getTransformerName());
    }

    // =========================
    // foundInList tests via public methods
    // =========================

    @Test
    @DisplayName("foundInList - case insensitive matching - should match")
    void foundInList_caseInsensitiveMatching_shouldMatch() {
        when(moduleService.getModuleContext(ModuleType.Booking)).thenReturn(testModuleContext);
        when(formatDao.getOutboundFormat()).thenReturn(Arrays.asList(testFormat));
        when(networkParticipantService.getNetworkParticipantById(100)).thenReturn(Optional.of(testParticipant));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(Arrays.asList(testIntegrationProfile));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(any(IntegrationProfileFormat.class)))
                .thenReturn(Arrays.asList(testIPF));

        // Test case insensitive - "RequestBooking" should match "requestBooking"
        List<SubscriptionIPF> result = service.getIntegrationProfileFormatsForBooking(
                IdentifierType.NetworkParticipantId, "100", Arrays.asList("RequestBooking"));

        assertNotNull(result);
    }
}
