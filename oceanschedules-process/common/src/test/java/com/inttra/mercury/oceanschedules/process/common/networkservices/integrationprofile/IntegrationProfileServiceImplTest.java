package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.Status;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfileList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class IntegrationProfileServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    private ServiceDefinition serviceDefinition;
    private IntegrationProfileServiceImpl integrationProfileService;

    private static final String SERVICE_URI = "https://integration-profile.example.com/api";
    private static final String PROFILE_ID = "profile-123";
    private static final String MTF_ID = "mtf-456";
    private static final String EDI_ID = "edi-789";

    @Before
    public void setUp() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("integrationProfile");
        serviceDefinition.setUri(SERVICE_URI);

        integrationProfileService = new IntegrationProfileServiceImpl(serviceDefinition, networkServiceClient);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        IntegrationProfileServiceImpl service = new IntegrationProfileServiceImpl(serviceDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testConstructor_WithDifferentServiceDefinition() {
        // Arrange
        ServiceDefinition customDefinition = new ServiceDefinition();
        customDefinition.setName("custom-integration-profile");
        customDefinition.setUri("https://custom.example.com");

        // Act
        IntegrationProfileServiceImpl service = new IntegrationProfileServiceImpl(customDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    // ===== getIntegrationProfile Tests - Success Cases =====

    @Test
    public void testGetIntegrationProfile_WithMtfIdOnly_ReturnsProfile() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .build();
        
        IntegrationProfile expectedProfile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(expectedProfile);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        Optional<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(params);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedProfile.getIntegrationProfileId(), result.get().getIntegrationProfileId());
        assertEquals(expectedProfile.getName(), result.get().getName());
    }

    @Test
    public void testGetIntegrationProfile_WithMtfId_PassesCorrectParameters() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("mftId"));
        assertEquals(MTF_ID, capturedParams.getFirst("mftId"));
        assertFalse(capturedParams.containsKey("ediId"));
        assertFalse(capturedParams.containsKey("status"));
    }

    @Test
    public void testGetIntegrationProfile_WithEdiIdOnly_ReturnsProfile() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .ediId(EDI_ID)
            .build();
        
        IntegrationProfile expectedProfile = createIntegrationProfile(2, "Profile 2", Status.Active);
        IntegrationProfileList profileList = createProfileList(expectedProfile);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        Optional<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(params);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedProfile.getIntegrationProfileId(), result.get().getIntegrationProfileId());
    }

    @Test
    public void testGetIntegrationProfile_WithEdiId_PassesCorrectParameters() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .ediId(EDI_ID)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("ediId"));
        assertEquals(EDI_ID, capturedParams.getFirst("ediId"));
        assertFalse(capturedParams.containsKey("mftId"));
        assertFalse(capturedParams.containsKey("status"));
    }

    @Test
    public void testGetIntegrationProfile_WithStatusOnly_ReturnsProfile() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .status(Status.Active)
            .build();
        
        IntegrationProfile expectedProfile = createIntegrationProfile(3, "Profile 3", Status.Active);
        IntegrationProfileList profileList = createProfileList(expectedProfile);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        Optional<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(params);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(Status.Active, result.get().getStatus());
    }

    @Test
    public void testGetIntegrationProfile_WithStatus_PassesCorrectParameters() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .status(Status.Inactive)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Inactive);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("status"));
        assertEquals(Status.Inactive, capturedParams.getFirst("status"));
        assertFalse(capturedParams.containsKey("mftId"));
        assertFalse(capturedParams.containsKey("ediId"));
    }

    @Test
    public void testGetIntegrationProfile_WithAllParameters_ReturnsProfile() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .ediId(EDI_ID)
            .status(Status.Active)
            .build();
        
        IntegrationProfile expectedProfile = createIntegrationProfile(4, "Profile 4", Status.Active);
        IntegrationProfileList profileList = createProfileList(expectedProfile);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        Optional<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(params);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedProfile.getIntegrationProfileId(), result.get().getIntegrationProfileId());
    }

    @Test
    public void testGetIntegrationProfile_WithAllParameters_PassesCorrectParameters() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .ediId(EDI_ID)
            .status(Status.Active)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("mftId"));
        assertTrue(capturedParams.containsKey("ediId"));
        assertTrue(capturedParams.containsKey("status"));
        assertEquals(MTF_ID, capturedParams.getFirst("mftId"));
        assertEquals(EDI_ID, capturedParams.getFirst("ediId"));
        assertEquals(Status.Active, capturedParams.getFirst("status"));
    }

    // ===== getIntegrationProfile Tests - Empty/Null Cases =====

    @Test
    public void testGetIntegrationProfile_EmptyList_ReturnsEmptyOptional() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .build();
        
        IntegrationProfileList emptyList = new IntegrationProfileList();
        emptyList.setIntegrationProfiles(Collections.emptyList());
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(emptyList);

        // Act
        Optional<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(params);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetIntegrationProfile_MultipleProfiles_ReturnsFirstOne() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .build();
        
        IntegrationProfile profile1 = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfile profile2 = createIntegrationProfile(2, "Profile 2", Status.Active);
        IntegrationProfile profile3 = createIntegrationProfile(3, "Profile 3", Status.Active);
        
        IntegrationProfileList profileList = new IntegrationProfileList();
        profileList.setIntegrationProfiles(Arrays.asList(profile1, profile2, profile3));
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        Optional<IntegrationProfile> result = integrationProfileService.getIntegrationProfile(params);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(profile1.getIntegrationProfileId(), result.get().getIntegrationProfileId());
        assertEquals("Profile 1", result.get().getName());
    }

    // ===== getIntegrationProfile Tests - Null and Empty String Parameters =====

    @Test
    public void testGetIntegrationProfile_WithNullMtfId_DoesNotIncludeParameter() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(null)
            .ediId(EDI_ID)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertFalse(capturedParams.containsKey("mftId"));
        assertTrue(capturedParams.containsKey("ediId"));
    }

    @Test
    public void testGetIntegrationProfile_WithEmptyMtfId_DoesNotIncludeParameter() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId("")
            .ediId(EDI_ID)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertFalse(capturedParams.containsKey("mftId"));
        assertTrue(capturedParams.containsKey("ediId"));
    }

    @Test
    public void testGetIntegrationProfile_WithNullEdiId_DoesNotIncludeParameter() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .ediId(null)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("mftId"));
        assertFalse(capturedParams.containsKey("ediId"));
    }

    @Test
    public void testGetIntegrationProfile_WithEmptyEdiId_DoesNotIncludeParameter() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .ediId("")
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("mftId"));
        assertFalse(capturedParams.containsKey("ediId"));
    }

    @Test
    public void testGetIntegrationProfile_WithNullStatus_DoesNotIncludeParameter() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .status(null)
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.containsKey("mftId"));
        assertFalse(capturedParams.containsKey("status"));
    }

    @Test
    public void testGetIntegrationProfile_WithNoParameters_SendsEmptyParamMap() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .build();
        
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfileList profileList = createProfileList(profile);
        ArgumentCaptor<MultivaluedMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedMap.class);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenReturn(profileList);

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI),
            paramsCaptor.capture(),
            eq(IntegrationProfileList.class)
        );
        
        MultivaluedMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.isEmpty());
    }

    // ===== getIntegrationProfileById Tests =====

    @Test
    public void testGetIntegrationProfileById_Success_ReturnsProfile() {
        // Arrange
        IntegrationProfile expectedProfile = createIntegrationProfile(1, "Profile 1", Status.Active);
        expectedProfile.setIntegrationProfileId(Integer.parseInt(PROFILE_ID.replace("profile-", "")));
        
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + PROFILE_ID),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(expectedProfile);

        // Act
        IntegrationProfile result = integrationProfileService.getIntegrationProfileById(PROFILE_ID);

        // Assert
        assertNotNull(result);
        assertEquals(expectedProfile.getIntegrationProfileId(), result.getIntegrationProfileId());
        assertEquals(expectedProfile.getName(), result.getName());
    }

    @Test
    public void testGetIntegrationProfileById_ConstructsCorrectUrl() {
        // Arrange
        IntegrationProfile profile = createIntegrationProfile(1, "Profile 1", Status.Active);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + PROFILE_ID),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(profile);

        // Act
        integrationProfileService.getIntegrationProfileById(PROFILE_ID);

        // Assert
        verify(networkServiceClient).get(
            eq(SERVICE_URI + "/" + PROFILE_ID),
            isNull(),
            eq(IntegrationProfile.class)
        );
    }

    @Test
    public void testGetIntegrationProfileById_NotFound_ReturnsNull() {
        // Arrange
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + PROFILE_ID),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(null);

        // Act
        IntegrationProfile result = integrationProfileService.getIntegrationProfileById(PROFILE_ID);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetIntegrationProfileById_WithDifferentIds() {
        // Arrange
        String id1 = "profile-1";
        String id2 = "profile-2";
        
        IntegrationProfile profile1 = createIntegrationProfile(1, "Profile 1", Status.Active);
        IntegrationProfile profile2 = createIntegrationProfile(2, "Profile 2", Status.Inactive);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + id1),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(profile1);
        
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + id2),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(profile2);

        // Act
        IntegrationProfile result1 = integrationProfileService.getIntegrationProfileById(id1);
        IntegrationProfile result2 = integrationProfileService.getIntegrationProfileById(id2);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(Integer.valueOf(1), result1.getIntegrationProfileId());
        assertEquals(Integer.valueOf(2), result2.getIntegrationProfileId());
    }

    @Test
    public void testGetIntegrationProfileById_WithNullId() {
        // Arrange
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + null),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(null);

        // Act
        IntegrationProfile result = integrationProfileService.getIntegrationProfileById(null);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGetIntegrationProfileById_WithEmptyId() {
        // Arrange
        String emptyId = "";
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + emptyId),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenReturn(null);

        // Act
        IntegrationProfile result = integrationProfileService.getIntegrationProfileById(emptyId);

        // Assert
        assertNull(result);
    }

    // ===== Exception Handling Tests =====

    @Test(expected = RuntimeException.class)
    public void testGetIntegrationProfile_NetworkException_ThrowsRuntimeException() {
        // Arrange
        IntegrationProfileRequestParams params = IntegrationProfileRequestParams.builder()
            .mtfId(MTF_ID)
            .build();
        
        when(networkServiceClient.get(
            eq(SERVICE_URI),
            any(MultivaluedMap.class),
            eq(IntegrationProfileList.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        integrationProfileService.getIntegrationProfile(params);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testGetIntegrationProfileById_NetworkException_ThrowsRuntimeException() {
        // Arrange
        when(networkServiceClient.get(
            eq(SERVICE_URI + "/" + PROFILE_ID),
            isNull(),
            eq(IntegrationProfile.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        integrationProfileService.getIntegrationProfileById(PROFILE_ID);

        // Assert - exception expected
    }

    // ===== Interface Implementation Tests =====

    @Test
    public void testImplementsIntegrationProfileServiceInterface() {
        // Assert
        assertTrue(integrationProfileService instanceof IntegrationProfileService);
    }

    // ===== Helper Methods =====

    private IntegrationProfile createIntegrationProfile(Integer id, String name, Status status) {
        IntegrationProfile profile = new IntegrationProfile();
        profile.setIntegrationProfileId(id);
        profile.setName(name);
        profile.setStatus(status);
        profile.setNetworkParticipantId("participant-" + id);
        profile.setIntegrationProtocolCode("EDI");
        profile.setCreatedBy("admin");
        profile.setCreatedDateUtc("2025-01-01 00:00:00");
        profile.setLastModifiedBy("admin");
        profile.setLastModifiedByDateUtc("2025-01-01 00:00:00");
        profile.setVersion("1.0");
        return profile;
    }

    private IntegrationProfileList createProfileList(IntegrationProfile... profiles) {
        IntegrationProfileList list = new IntegrationProfileList();
        List<IntegrationProfile> profileList = new ArrayList<>();
        for (IntegrationProfile profile : profiles) {
            profileList.add(profile);
        }
        list.setIntegrationProfiles(profileList);
        return list;
    }
}
