package com.inttra.mercury.integrationprofile.persistence;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("IntegrationProfileDao - Comprehensive Unit Tests")
class IntegrationProfileDaoUnitTests {

    @Mock
    private IntegrationProfileMapper mapper;

    @InjectMocks
    private IntegrationProfileDao dao;

    private IntegrationProfile testProfile;
    private IntegrationProfileAttribute testAttribute;

    @BeforeEach
    void setUp() {
        testAttribute = IntegrationProfileAttribute.builder()
                .integrationProfileAttributeId(100)
                .integrationProfileId(1)
                .code("ediId")
                .value("TEST123")
                .createdBy("user1")
                .createdDateUtc(new Date())
                .lastModifiedBy("user1")
                .lastModifiedByDateUtc(new Date())
                .build();

        testProfile = IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(1000)
                .name("Test Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(testAttribute)))
                .createdBy("user1")
                .createdDateUtc(new Date())
                .lastModifiedBy("user1")
                .lastModifiedByDateUtc(new Date())
                .build();
    }

    // =========================
    // getIntegrationProfileById tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfileById - with valid ID - should return profile")
    void getIntegrationProfileById_withValidId_shouldReturnProfile() {
        when(mapper.selectById(1)).thenReturn(testProfile);

        IntegrationProfile result = dao.getIntegrationProfileById(1);

        assertNotNull(result);
        assertEquals(1, result.getIntegrationProfileId());
        assertEquals("Test Profile", result.getName());
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("getIntegrationProfileById - with non-existing ID - should return null")
    void getIntegrationProfileById_withNonExistingId_shouldReturnNull() {
        when(mapper.selectById(999)).thenReturn(null);

        IntegrationProfile result = dao.getIntegrationProfileById(999);

        assertEquals(null, result);
        verify(mapper).selectById(999);
    }

    // =========================
    // getAllIntegrationProfiles tests
    // =========================

    @Test
    @DisplayName("getAllIntegrationProfiles - should return all profiles")
    void getAllIntegrationProfiles_shouldReturnAllProfiles() {
        List<IntegrationProfile> profiles = Arrays.asList(testProfile, testProfile);
        when(mapper.selectAll()).thenReturn(profiles);

        List<IntegrationProfile> result = dao.getAllIntegrationProfiles();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).selectAll();
    }

    @Test
    @DisplayName("getAllIntegrationProfiles - with no profiles - should return empty list")
    void getAllIntegrationProfiles_withNoProfiles_shouldReturnEmptyList() {
        when(mapper.selectAll()).thenReturn(Collections.emptyList());

        List<IntegrationProfile> result = dao.getAllIntegrationProfiles();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper).selectAll();
    }

    // =========================
    // getIntegrationProfile tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfile - with criteria - should return matching profiles")
    void getIntegrationProfile_withCriteria_shouldReturnMatchingProfiles() {
        IntegrationProfile criteria = IntegrationProfile.builder()
                .networkParticipantId(1000)
                .build();
        
        List<IntegrationProfile> profiles = Arrays.asList(testProfile);
        when(mapper.select(criteria)).thenReturn(profiles);

        List<IntegrationProfile> result = dao.getIntegrationProfile(criteria);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).select(criteria);
    }

    @Test
    @DisplayName("getIntegrationProfile - with no matches - should return empty list")
    void getIntegrationProfile_withNoMatches_shouldReturnEmptyList() {
        IntegrationProfile criteria = IntegrationProfile.builder()
                .networkParticipantId(9999)
                .build();
        
        when(mapper.select(criteria)).thenReturn(Collections.emptyList());

        List<IntegrationProfile> result = dao.getIntegrationProfile(criteria);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper).select(criteria);
    }

    // =========================
    // searchByNameOrEdiId tests
    // =========================

    @Test
    @DisplayName("searchByNameOrEdiId - with valid search term - should return results")
    void searchByNameOrEdiId_withValidSearchTerm_shouldReturnResults() {
        String searchTerm = "test";
        List<IntegrationProfile> profiles = Arrays.asList(testProfile);
        when(mapper.search("%test%")).thenReturn(profiles);

        List<IntegrationProfile> result = dao.searchByNameOrEdiId(searchTerm);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).search("%test%");
    }

    @Test
    @DisplayName("searchByNameOrEdiId - with search term having spaces - should trim and search")
    void searchByNameOrEdiId_withSpaces_shouldTrimAndSearch() {
        String searchTerm = "  test  ";
        List<IntegrationProfile> profiles = Arrays.asList(testProfile);
        when(mapper.search("%test%")).thenReturn(profiles);

        List<IntegrationProfile> result = dao.searchByNameOrEdiId(searchTerm);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).search("%test%");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"", "  ", "ab"})
    @DisplayName("searchByNameOrEdiId - with short or empty term - should return empty list")
    void searchByNameOrEdiId_withShortOrEmptyTerm_shouldReturnEmptyList(String searchTerm) {
        List<IntegrationProfile> result = dao.searchByNameOrEdiId(searchTerm);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, never()).search(anyString());
    }

    @Test
    @DisplayName("searchByNameOrEdiId - with null - should return empty list")
    void searchByNameOrEdiId_withNull_shouldReturnEmptyList() {
        List<IntegrationProfile> result = dao.searchByNameOrEdiId(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, never()).search(anyString());
    }

    @Test
    @DisplayName("searchByNameOrEdiId - with exactly 3 characters - should search")
    void searchByNameOrEdiId_with3Characters_shouldSearch() {
        String searchTerm = "abc";
        List<IntegrationProfile> profiles = Arrays.asList(testProfile);
        when(mapper.search("%abc%")).thenReturn(profiles);

        List<IntegrationProfile> result = dao.searchByNameOrEdiId(searchTerm);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).search("%abc%");
    }

    // =========================
    // getIntegrationProfilesByModule tests
    // =========================

    @Test
    @DisplayName("getIntegrationProfilesByModule - with Booking module - should return profiles")
    void getIntegrationProfilesByModule_withBookingModule_shouldReturnProfiles() {
        List<IntegrationProfile> profiles = Arrays.asList(testProfile);
        when(mapper.getIntegrationProfilesByModule("Booking")).thenReturn(profiles);

        List<IntegrationProfile> result = dao.getIntegrationProfilesByModule(ModuleType.Booking);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).getIntegrationProfilesByModule("Booking");
    }

    @Test
    @DisplayName("getIntegrationProfilesByModule - with ShippingInstruction module - should return profiles")
    void getIntegrationProfilesByModule_withShippingInstructionModule_shouldReturnProfiles() {
        List<IntegrationProfile> profiles = Arrays.asList(testProfile);
        when(mapper.getIntegrationProfilesByModule("ShippingInstruction")).thenReturn(profiles);

        List<IntegrationProfile> result = dao.getIntegrationProfilesByModule(ModuleType.ShippingInstruction);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).getIntegrationProfilesByModule("ShippingInstruction");
    }

    @Test
    @DisplayName("getIntegrationProfilesByModule - with no matching profiles - should return empty list")
    void getIntegrationProfilesByModule_withNoMatches_shouldReturnEmptyList() {
        when(mapper.getIntegrationProfilesByModule("Booking")).thenReturn(Collections.emptyList());

        List<IntegrationProfile> result = dao.getIntegrationProfilesByModule(ModuleType.Booking);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper).getIntegrationProfilesByModule("Booking");
    }

    // =========================
    // addIntegrationProfile tests
    // =========================

    @Test
    @DisplayName("addIntegrationProfile - with attributes - should insert profile and attributes")
    void addIntegrationProfile_withAttributes_shouldInsertProfileAndAttributes() {
        IntegrationProfile newProfile = IntegrationProfile.builder()
                .networkParticipantId(1000)
                .name("New Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder()
                                .code("ediId")
                                .value("NEW123")
                                .build()
                )))
                .build();

        when(mapper.insert(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(anyInt())).thenReturn(testProfile);

        IntegrationProfile result = dao.addIntegrationProfile(newProfile);

        assertNotNull(result);
        verify(mapper).insert(newProfile);
        verify(mapper).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(anyInt());
    }

    @Test
    @DisplayName("addIntegrationProfile - with null attributes - should insert profile only")
    void addIntegrationProfile_withNullAttributes_shouldInsertProfileOnly() {
        IntegrationProfile newProfile = IntegrationProfile.builder()
                .networkParticipantId(1000)
                .name("New Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(null)
                .build();

        when(mapper.insert(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.selectById(anyInt())).thenReturn(testProfile);

        IntegrationProfile result = dao.addIntegrationProfile(newProfile);

        assertNotNull(result);
        verify(mapper).insert(newProfile);
        verify(mapper, never()).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(anyInt());
    }

    @Test
    @DisplayName("addIntegrationProfile - with empty attributes - should insert profile only")
    void addIntegrationProfile_withEmptyAttributes_shouldInsertProfileOnly() {
        IntegrationProfile newProfile = IntegrationProfile.builder()
                .networkParticipantId(1000)
                .name("New Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(Collections.emptyList())
                .build();

        when(mapper.insert(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.selectById(anyInt())).thenReturn(testProfile);

        IntegrationProfile result = dao.addIntegrationProfile(newProfile);

        assertNotNull(result);
        verify(mapper).insert(newProfile);
        verify(mapper, never()).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(anyInt());
    }

    @Test
    @DisplayName("addIntegrationProfile - with multiple attributes - should insert all")
    void addIntegrationProfile_withMultipleAttributes_shouldInsertAll() {
        IntegrationProfile newProfile = IntegrationProfile.builder()
                .integrationProfileId(5)
                .networkParticipantId(1000)
                .name("New Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder().code("ediId").value("NEW123").build(),
                        IntegrationProfileAttribute.builder().code("ftpId").value("FTP456").build(),
                        IntegrationProfileAttribute.builder().code("mftId").value("MFT789").build()
                )))
                .build();

        when(mapper.insert(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(5)).thenReturn(testProfile);

        IntegrationProfile result = dao.addIntegrationProfile(newProfile);

        assertNotNull(result);
        verify(mapper).insert(newProfile);
        verify(mapper, times(3)).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(5);
    }

    // =========================
    // updateIntegrationProfile tests
    // =========================

    @Test
    @DisplayName("updateIntegrationProfile - with new attributes - should insert new attributes")
    void updateIntegrationProfile_withNewAttributes_shouldInsertNewAttributes() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(1000)
                .name("Updated Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder()
                                .integrationProfileAttributeId(0)  // New attribute
                                .code("newCode")
                                .value("newValue")
                                .build()
                )))
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(1)).thenReturn(testProfile);

        IntegrationProfile result = dao.updateIntegrationProfile(updateProfile);

        assertNotNull(result);
        verify(mapper).update(any(IntegrationProfile.class));
        verify(mapper).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper, never()).updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("updateIntegrationProfile - with existing attributes - should update attributes")
    void updateIntegrationProfile_withExistingAttributes_shouldUpdateAttributes() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(1000)
                .name("Updated Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder()
                                .integrationProfileAttributeId(100)  // Existing attribute
                                .code("ediId")
                                .value("UPDATED123")
                                .build()
                )))
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(1)).thenReturn(testProfile);

        IntegrationProfile result = dao.updateIntegrationProfile(updateProfile);

        assertNotNull(result);
        verify(mapper).update(any(IntegrationProfile.class));
        verify(mapper).updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper, never()).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("updateIntegrationProfile - with mixed attributes - should insert new and update existing")
    void updateIntegrationProfile_withMixedAttributes_shouldInsertAndUpdate() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(1000)
                .name("Updated Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder()
                                .integrationProfileAttributeId(100)  // Existing
                                .code("ediId")
                                .value("UPDATED123")
                                .build(),
                        IntegrationProfileAttribute.builder()
                                .integrationProfileAttributeId(0)  // New
                                .code("newCode")
                                .value("newValue")
                                .build()
                )))
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(1)).thenReturn(testProfile);

        IntegrationProfile result = dao.updateIntegrationProfile(updateProfile);

        assertNotNull(result);
        verify(mapper).update(any(IntegrationProfile.class));
        verify(mapper).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("updateIntegrationProfile - with null attributes - should update profile only")
    void updateIntegrationProfile_withNullAttributes_shouldUpdateProfileOnly() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(1000)
                .name("Updated Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(null)
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.selectById(1)).thenReturn(testProfile);

        IntegrationProfile result = dao.updateIntegrationProfile(updateProfile);

        assertNotNull(result);
        verify(mapper).update(any(IntegrationProfile.class));
        verify(mapper, never()).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper, never()).updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("updateIntegrationProfile - with empty attributes - should update profile only")
    void updateIntegrationProfile_withEmptyAttributes_shouldUpdateProfileOnly() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(1)
                .networkParticipantId(1000)
                .name("Updated Profile")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(Collections.emptyList())
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.selectById(1)).thenReturn(testProfile);

        IntegrationProfile result = dao.updateIntegrationProfile(updateProfile);

        assertNotNull(result);
        verify(mapper).update(any(IntegrationProfile.class));
        verify(mapper, never()).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper, never()).updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
        verify(mapper).selectById(1);
    }

    // =========================
    // deleteIntegrationProfile tests
    // =========================

    @Test
    @DisplayName("deleteIntegrationProfile - should delete attributes first then profile")
    void deleteIntegrationProfile_shouldDeleteAttributesFirstThenProfile() {
        when(mapper.deleteIntegrationProfileAttribute(1)).thenReturn(1);
        when(mapper.delete(1)).thenReturn(1);

        dao.deleteIntegrationProfile(1);

        verify(mapper).deleteIntegrationProfileAttribute(1);
        verify(mapper).delete(1);
    }

    @Test
    @DisplayName("deleteIntegrationProfile - with different ID - should delete correct profile")
    void deleteIntegrationProfile_withDifferentId_shouldDeleteCorrectProfile() {
        when(mapper.deleteIntegrationProfileAttribute(999)).thenReturn(1);
        when(mapper.delete(999)).thenReturn(1);

        dao.deleteIntegrationProfile(999);

        verify(mapper).deleteIntegrationProfileAttribute(999);
        verify(mapper).delete(999);
    }

    // =========================
    // searchEdiIdOrFtpId tests
    // =========================

    @Test
    @DisplayName("searchEdiIdOrFtpId - with valid parameters - should return results")
    void searchEdiIdOrFtpId_withValidParameters_shouldReturnResults() {
        List<String> results = Arrays.asList("EDI123", "EDI456");
        when(mapper.searchEdiIdFtpId("mftId", "EDI%")).thenReturn(results);

        List<String> result = dao.searchEdiIdOrFtpId("mftId", "EDI");

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).searchEdiIdFtpId("mftId", "EDI%");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("searchEdiIdOrFtpId - with null or empty ftpIdOrEdiId - should return empty list")
    void searchEdiIdOrFtpId_withEmptyFtpIdOrEdiId_shouldReturnEmptyList(String ftpIdOrEdiId) {
        List<String> result = dao.searchEdiIdOrFtpId("mftId", ftpIdOrEdiId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, never()).searchEdiIdFtpId(anyString(), anyString());
    }

    @Test
    @DisplayName("searchEdiIdOrFtpId - with valid search term - should append wildcard")
    void searchEdiIdOrFtpId_withValidSearchTerm_shouldAppendWildcard() {
        List<String> results = Arrays.asList("FTP123");
        when(mapper.searchEdiIdFtpId("ediId", "FTP%")).thenReturn(results);

        List<String> result = dao.searchEdiIdOrFtpId("ediId", "FTP");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).searchEdiIdFtpId("ediId", "FTP%");
    }

    @Test
    @DisplayName("searchEdiIdOrFtpId - with no results - should return empty list")
    void searchEdiIdOrFtpId_withNoResults_shouldReturnEmptyList() {
        when(mapper.searchEdiIdFtpId("mftId", "NOTFOUND%")).thenReturn(Collections.emptyList());

        List<String> result = dao.searchEdiIdOrFtpId("mftId", "NOTFOUND");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper).searchEdiIdFtpId("mftId", "NOTFOUND%");
    }

    // =========================
    // upsertIntegrationAttributes (private method) tests via updateIntegrationProfile
    // =========================

    @Test
    @DisplayName("upsertIntegrationAttributes - sets integrationProfileId on new attributes")
    void upsertIntegrationAttributes_setsIntegrationProfileId() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(123)
                .networkParticipantId(1000)
                .name("Test")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder()
                                .integrationProfileAttributeId(0)
                                .code("test")
                                .value("value")
                                .build()
                )))
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(123)).thenReturn(testProfile);

        dao.updateIntegrationProfile(updateProfile);

        // Verify the attribute gets the profile ID set
        assertEquals(123, updateProfile.getIntegrationProfileAttributes().get(0).getIntegrationProfileId());
        verify(mapper).insertIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
    }

    @Test
    @DisplayName("upsertIntegrationAttributes - sets lastModifiedByDateUtc on existing attributes")
    void upsertIntegrationAttributes_setsLastModifiedByDateUtc() {
        IntegrationProfile updateProfile = IntegrationProfile.builder()
                .integrationProfileId(123)
                .networkParticipantId(1000)
                .name("Test")
                .integrationProtocolCode("API")
                .status("Active")
                .integrationProfileAttributes(new ArrayList<>(Arrays.asList(
                        IntegrationProfileAttribute.builder()
                                .integrationProfileAttributeId(999)  // Existing
                                .code("test")
                                .value("value")
                                .build()
                )))
                .build();

        when(mapper.update(any(IntegrationProfile.class))).thenReturn(1);
        when(mapper.updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class))).thenReturn(1);
        when(mapper.selectById(123)).thenReturn(testProfile);

        dao.updateIntegrationProfile(updateProfile);

        // Verify lastModifiedByDateUtc is set
        assertNotNull(updateProfile.getIntegrationProfileAttributes().get(0).getLastModifiedByDateUtc());
        verify(mapper).updateIntegrationProfileAttribute(any(IntegrationProfileAttribute.class));
    }
}
