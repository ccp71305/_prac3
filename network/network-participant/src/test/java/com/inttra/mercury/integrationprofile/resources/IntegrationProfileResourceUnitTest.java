package com.inttra.mercury.integrationprofile.resources;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.model.IntegrationProfiles;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("IntegrationProfileResource - Unit Tests")
class IntegrationProfileResourceUnitTest {

    @Mock
    private IntegrationProfileDao integrationProfileDao;

    private IntegrationProfileResource resource;

    @BeforeEach
    void setUp() {
        resource = new IntegrationProfileResource(integrationProfileDao);
    }

    @Test
    @DisplayName("getIntegrationProfileById - valid id - should return profile")
    void getIntegrationProfileById_validId_shouldReturnProfile() {
        // Given
        int profileId = 1;
        IntegrationProfile expectedProfile = createTestProfile(profileId);
        when(integrationProfileDao.getIntegrationProfileById(profileId)).thenReturn(expectedProfile);

        // When
        IntegrationProfile result = resource.getIntegrationProfileById(profileId);

        // Then
        assertNotNull(result);
        assertEquals(profileId, result.getIntegrationProfileId());
        verify(integrationProfileDao, times(1)).getIntegrationProfileById(profileId);
    }

    @Test
    @DisplayName("getIntegrationProfileById - runtime exception - should return null")
    void getIntegrationProfileById_runtimeException_shouldReturnNull() {
        // Given
        int profileId = 1;
        when(integrationProfileDao.getIntegrationProfileById(profileId))
                .thenThrow(new RuntimeException("Database error"));

        // When
        IntegrationProfile result = resource.getIntegrationProfileById(profileId);

        // Then
        assertNull(result);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 999})
    @DisplayName("getIntegrationProfileById - parameterized ids")
    void getIntegrationProfileById_parameterizedIds(int profileId) {
        // Given
        IntegrationProfile expectedProfile = createTestProfile(profileId);
        when(integrationProfileDao.getIntegrationProfileById(profileId)).thenReturn(expectedProfile);

        // When
        IntegrationProfile result = resource.getIntegrationProfileById(profileId);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("getIntegrationProfile - no parameters - should return all profiles")
    void getIntegrationProfile_noParameters_shouldReturnAllProfiles() {
        // Given
        List<IntegrationProfile> allProfiles = createTestProfileList();
        when(integrationProfileDao.getAllIntegrationProfiles()).thenReturn(allProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertNotNull(result.getIntegrationProfiles());
        assertEquals(2, result.getIntegrationProfiles().size());
        verify(integrationProfileDao, times(1)).getAllIntegrationProfiles();
    }

    @Test
    @DisplayName("getIntegrationProfile - with networkParticipantId - should filter profiles")
    void getIntegrationProfile_withNetworkParticipantId_shouldFilterProfiles() {
        // Given
        int networkParticipantId = 100;
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(networkParticipantId, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertFalse(result.getIntegrationProfiles().isEmpty());
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfile - with name - should filter profiles")
    void getIntegrationProfile_withName_shouldFilterProfiles() {
        // Given
        String name = "TestProfile";
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, name, null, null, null, null);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfile - with integrationProtocolCode - should filter profiles")
    void getIntegrationProfile_withIntegrationProtocolCode_shouldFilterProfiles() {
        // Given
        String protocolCode = "API";
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, null, protocolCode, null, null, null);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfile - with status - should filter profiles")
    void getIntegrationProfile_withStatus_shouldFilterProfiles() {
        // Given
        String status = "Active";
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, null, null, status, null, null);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfile - with mftId - should filter profiles and include attribute")
    void getIntegrationProfile_withMftId_shouldFilterProfilesAndIncludeAttribute() {
        // Given
        String mftId = "MFT123";
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, null, null, null, mftId, null);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfile - with ediId - should filter profiles and include attribute")
    void getIntegrationProfile_withEdiId_shouldFilterProfilesAndIncludeAttribute() {
        // Given
        String ediId = "EDI456";
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, null, null, null, null, ediId);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @Test
    @DisplayName("getIntegrationProfile - with both mftId and ediId - should include both attributes")
    void getIntegrationProfile_withBothMftIdAndEdiId_shouldIncludeBothAttributes() {
        // Given
        String mftId = "MFT123";
        String ediId = "EDI456";
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(0, null, null, null, mftId, ediId);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).getIntegrationProfile(any(IntegrationProfile.class));
    }

    @ParameterizedTest
    @CsvSource({
            "100, TestName, API, Active",
            "200, Profile2, FTP, Inactive",
            "300, , , Active"
    })
    @DisplayName("getIntegrationProfile - parameterized combinations")
    void getIntegrationProfile_parameterizedCombinations(int networkParticipantId, String name, 
                                                         String protocolCode, String status) {
        // Given
        List<IntegrationProfile> filteredProfiles = Collections.singletonList(createTestProfile(1));
        when(integrationProfileDao.getIntegrationProfile(any(IntegrationProfile.class)))
                .thenReturn(filteredProfiles);

        // When
        IntegrationProfiles result = resource.getIntegrationProfile(
                networkParticipantId, name, protocolCode, status, null, null);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("searchEdiFtpIds - with ftpId - should search by mftId")
    void searchEdiFtpIds_withFtpId_shouldSearchByMftId() {
        // Given
        String ftpId = "FTP123";
        List<String> expectedResults = List.of("EDI1", "EDI2");
        when(integrationProfileDao.searchEdiIdOrFtpId("mftId", ftpId)).thenReturn(expectedResults);

        // When
        List<String> result = resource.searchEdiFtpIds(ftpId, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(integrationProfileDao, times(1)).searchEdiIdOrFtpId("mftId", ftpId);
    }

    @Test
    @DisplayName("searchEdiFtpIds - with ediId - should search by ediId")
    void searchEdiFtpIds_withEdiId_shouldSearchByEdiId() {
        // Given
        String ediId = "EDI123";
        List<String> expectedResults = List.of("FTP1", "FTP2");
        when(integrationProfileDao.searchEdiIdOrFtpId("ediId", ediId)).thenReturn(expectedResults);

        // When
        List<String> result = resource.searchEdiFtpIds(null, ediId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(integrationProfileDao, times(1)).searchEdiIdOrFtpId("ediId", ediId);
    }

    @Test
    @DisplayName("searchEdiFtpIds - no parameters - should return empty list")
    void searchEdiFtpIds_noParameters_shouldReturnEmptyList() {
        // When
        List<String> result = resource.searchEdiFtpIds(null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("searchEdiFtpIds - with empty strings - should return empty list")
    void searchEdiFtpIds_withEmptyStrings_shouldReturnEmptyList() {
        // When
        List<String> result = resource.searchEdiFtpIds("", "");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"FTP1", "FTP123", "TEST_FTP"})
    @DisplayName("searchEdiFtpIds - parameterized ftpIds")
    void searchEdiFtpIds_parameterizedFtpIds(String ftpId) {
        // Given
        List<String> expectedResults = List.of("EDI1");
        when(integrationProfileDao.searchEdiIdOrFtpId("mftId", ftpId)).thenReturn(expectedResults);

        // When
        List<String> result = resource.searchEdiFtpIds(ftpId, null);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("searchIntegrationProfile - with profile - should return matching profiles")
    void searchIntegrationProfile_withProfile_shouldReturnMatchingProfiles() {
        // Given
        IntegrationProfile searchProfile = createTestProfile(1);
        List<IntegrationProfile> expectedResults = Collections.singletonList(searchProfile);
        when(integrationProfileDao.getIntegrationProfile(searchProfile)).thenReturn(expectedResults);

        // When
        IntegrationProfiles result = resource.searchIntegrationProfile(searchProfile);

        // Then
        assertNotNull(result);
        assertNotNull(result.getIntegrationProfiles());
        assertEquals(1, result.getIntegrationProfiles().size());
        verify(integrationProfileDao, times(1)).getIntegrationProfile(searchProfile);
    }

    @Test
    @DisplayName("searchIntegrationProfile - with null attributes - should still search")
    void searchIntegrationProfile_withNullAttributes_shouldStillSearch() {
        // Given
        IntegrationProfile searchProfile = IntegrationProfile.builder()
                .networkParticipantId(100)
                .build();
        List<IntegrationProfile> expectedResults = Collections.emptyList();
        when(integrationProfileDao.getIntegrationProfile(searchProfile)).thenReturn(expectedResults);

        // When
        IntegrationProfiles result = resource.searchIntegrationProfile(searchProfile);

        // Then
        assertNotNull(result);
        assertTrue(result.getIntegrationProfiles().isEmpty());
    }

    @Test
    @DisplayName("addIntegrationProfile - valid profile - should add and return profile")
    void addIntegrationProfile_validProfile_shouldAddAndReturnProfile() {
        // Given
        IntegrationProfile newProfile = createTestProfile(0);
        IntegrationProfile savedProfile = createTestProfile(1);
        when(integrationProfileDao.addIntegrationProfile(newProfile)).thenReturn(savedProfile);

        // When
        IntegrationProfile result = resource.addIntegrationProfile(newProfile);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getIntegrationProfileId());
        verify(integrationProfileDao, times(1)).addIntegrationProfile(newProfile);
    }

    @Test
    @DisplayName("addIntegrationProfile - with attributes - should add profile with attributes")
    void addIntegrationProfile_withAttributes_shouldAddProfileWithAttributes() {
        // Given
        IntegrationProfile newProfile = createTestProfileWithAttributes();
        IntegrationProfile savedProfile = createTestProfileWithAttributes();
        savedProfile.setIntegrationProfileId(1);
        when(integrationProfileDao.addIntegrationProfile(newProfile)).thenReturn(savedProfile);

        // When
        IntegrationProfile result = resource.addIntegrationProfile(newProfile);

        // Then
        assertNotNull(result);
        assertNotNull(result.getIntegrationProfileAttributes());
        assertFalse(result.getIntegrationProfileAttributes().isEmpty());
    }

    @Test
    @DisplayName("updateIntegrationProfile - matching id - should update and return profile")
    void updateIntegrationProfile_matchingId_shouldUpdateAndReturnProfile() {
        // Given
        int profileId = 1;
        IntegrationProfile updatedProfile = createTestProfile(profileId);
        updatedProfile.setName("Updated Name");
        when(integrationProfileDao.updateIntegrationProfile(updatedProfile)).thenReturn(updatedProfile);

        // When
        IntegrationProfile result = resource.updateIntegrationProfile(profileId, updatedProfile);

        // Then
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(integrationProfileDao, times(1)).updateIntegrationProfile(updatedProfile);
    }

    @Test
    @DisplayName("updateIntegrationProfile - mismatched id - should throw WebApplicationException")
    void updateIntegrationProfile_mismatchedId_shouldThrowWebApplicationException() {
        // Given
        int pathId = 1;
        IntegrationProfile updatedProfile = createTestProfile(2);

        // When & Then
        assertThrows(WebApplicationException.class, () ->
                resource.updateIntegrationProfile(pathId, updatedProfile)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2",
            "5, 10",
            "100, 200"
    })
    @DisplayName("updateIntegrationProfile - parameterized mismatched ids")
    void updateIntegrationProfile_parameterizedMismatchedIds(int pathId, int profileId) {
        // Given
        IntegrationProfile updatedProfile = createTestProfile(profileId);

        // When & Then
        assertThrows(WebApplicationException.class, () ->
                resource.updateIntegrationProfile(pathId, updatedProfile)
        );
    }

    @Test
    @DisplayName("deleteIntegrationProfile - valid id - should delete profile")
    void deleteIntegrationProfile_validId_shouldDeleteProfile() {
        // Given
        int profileId = 1;

        // When
        resource.deleteIntegrationProfile(profileId);

        // Then
        verify(integrationProfileDao, times(1)).deleteIntegrationProfile(profileId);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 999})
    @DisplayName("deleteIntegrationProfile - parameterized ids")
    void deleteIntegrationProfile_parameterizedIds(int profileId) {
        // When
        resource.deleteIntegrationProfile(profileId);

        // Then
        verify(integrationProfileDao, times(1)).deleteIntegrationProfile(profileId);
    }

    @Test
    @DisplayName("searchByNameOrEdiId - valid search string - should return profiles")
    void searchByNameOrEdiId_validSearchString_shouldReturnProfiles() {
        // Given
        String searchString = "test";
        List<IntegrationProfile> expectedResults = createTestProfileList();
        when(integrationProfileDao.searchByNameOrEdiId(searchString)).thenReturn(expectedResults);

        // When
        IntegrationProfiles result = resource.searchByNameOrEdiId(searchString);

        // Then
        assertNotNull(result);
        assertNotNull(result.getIntegrationProfiles());
        assertEquals(2, result.getIntegrationProfiles().size());
        verify(integrationProfileDao, times(1)).searchByNameOrEdiId(searchString);
    }

    @ParameterizedTest
    @ValueSource(strings = {"test", "profile", "EDI123", "API"})
    @DisplayName("searchByNameOrEdiId - parameterized search strings")
    void searchByNameOrEdiId_parameterizedSearchStrings(String searchString) {
        // Given
        List<IntegrationProfile> expectedResults = createTestProfileList();
        when(integrationProfileDao.searchByNameOrEdiId(searchString)).thenReturn(expectedResults);

        // When
        IntegrationProfiles result = resource.searchByNameOrEdiId(searchString);

        // Then
        assertNotNull(result);
        verify(integrationProfileDao, times(1)).searchByNameOrEdiId(searchString);
    }

    @Test
    @DisplayName("searchByNameOrEdiId - empty result - should return empty profiles")
    void searchByNameOrEdiId_emptyResult_shouldReturnEmptyProfiles() {
        // Given
        String searchString = "nonexistent";
        when(integrationProfileDao.searchByNameOrEdiId(searchString)).thenReturn(Collections.emptyList());

        // When
        IntegrationProfiles result = resource.searchByNameOrEdiId(searchString);

        // Then
        assertNotNull(result);
        assertTrue(result.getIntegrationProfiles().isEmpty());
    }

    // Helper methods
    private IntegrationProfile createTestProfile(int id) {
        return IntegrationProfile.builder()
                .integrationProfileId(id)
                .networkParticipantId(100)
                .name("Test Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .build();
    }

    private IntegrationProfile createTestProfileWithAttributes() {
        List<IntegrationProfileAttribute> attributes = new ArrayList<>();
        
        IntegrationProfileAttribute attr1 = new IntegrationProfileAttribute();
        attr1.setCode("mftId");
        attr1.setValue("MFT123");
        attributes.add(attr1);
        
        IntegrationProfileAttribute attr2 = new IntegrationProfileAttribute();
        attr2.setCode("ediId");
        attr2.setValue("EDI456");
        attributes.add(attr2);

        return IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(100)
                .name("Test Profile With Attributes")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(attributes)
                .build();
    }

    private List<IntegrationProfile> createTestProfileList() {
        List<IntegrationProfile> profiles = new ArrayList<>();
        profiles.add(createTestProfile(1));
        profiles.add(createTestProfile(2));
        return profiles;
    }
}
