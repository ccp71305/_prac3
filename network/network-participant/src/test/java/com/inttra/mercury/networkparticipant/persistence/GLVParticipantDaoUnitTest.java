package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("GLVParticipantDao - Unit Tests")
class GLVParticipantDaoUnitTest {

    @Mock
    private GLVParticipantMapper mapper;

    @InjectMocks
    private GLVParticipantDao glvParticipantDao;

    private GLVParticipantModule testGLVParticipant;
    private List<GLVParticipantModule> glvParticipantList;

    @BeforeEach
    void setUp() {
        testGLVParticipant = GLVParticipantModule.builder()
                .id(1)
                .inttraCompanyId("12345")
                .name("Test Participant")
                .active(true)
                .lastModifiedDate(new Date())
                .lastModifiedBy("testUser")
                .build();

        glvParticipantList = Arrays.asList(
                testGLVParticipant,
                GLVParticipantModule.builder()
                        .id(2)
                        .inttraCompanyId("67890")
                        .name("Another Participant")
                        .active(true)
                        .lastModifiedDate(new Date())
                        .lastModifiedBy("testUser2")
                        .build()
        );
    }

    @Test
    @DisplayName("addGLVParticipant - with valid participant - should call mapper")
    void addGLVParticipant_withValidParticipant_shouldCallMapper() {
        assertDoesNotThrow(() -> glvParticipantDao.addGLVParticipant(testGLVParticipant));

        verify(mapper, times(1)).addGLVParticipant(eq(testGLVParticipant));
    }

    @Test
    @DisplayName("addGLVParticipant - with null participant - should not throw")
    void addGLVParticipant_withNullParticipant_shouldNotThrow() {
        assertDoesNotThrow(() -> glvParticipantDao.addGLVParticipant(null));

        verify(mapper, times(1)).addGLVParticipant(null);
    }

    @Test
    @DisplayName("addGLVParticipant - with inactive participant - should call mapper")
    void addGLVParticipant_withInactiveParticipant_shouldCallMapper() {
        GLVParticipantModule inactiveParticipant = GLVParticipantModule.builder()
                .id(3)
                .inttraCompanyId("99999")
                .name("Inactive Participant")
                .active(false)
                .lastModifiedDate(new Date())
                .lastModifiedBy("testUser")
                .build();

        assertDoesNotThrow(() -> glvParticipantDao.addGLVParticipant(inactiveParticipant));

        verify(mapper, times(1)).addGLVParticipant(eq(inactiveParticipant));
    }

    @Test
    @DisplayName("getAllGLVParticipants - should return all participants")
    void getAllGLVParticipants_shouldReturnAllParticipants() {
        when(mapper.getAllGlvParticipants()).thenReturn(glvParticipantList);

        List<GLVParticipantModule> result = glvParticipantDao.getAllGLVParticipants();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testGLVParticipant, result.get(0));
        verify(mapper, times(1)).getAllGlvParticipants();
    }

    @Test
    @DisplayName("getAllGLVParticipants - with empty database - should return empty list")
    void getAllGLVParticipants_withEmptyDatabase_shouldReturnEmptyList() {
        when(mapper.getAllGlvParticipants()).thenReturn(Collections.emptyList());

        List<GLVParticipantModule> result = glvParticipantDao.getAllGLVParticipants();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getAllGlvParticipants();
    }

    @Test
    @DisplayName("getAllGLVParticipants - with single participant - should return list")
    void getAllGLVParticipants_withSingleParticipant_shouldReturnList() {
        when(mapper.getAllGlvParticipants()).thenReturn(Arrays.asList(testGLVParticipant));

        List<GLVParticipantModule> result = glvParticipantDao.getAllGLVParticipants();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("12345", result.get(0).getInttraCompanyId());
        verify(mapper, times(1)).getAllGlvParticipants();
    }

    @Test
    @DisplayName("getAllActiveGLVParticipants - should return active participants")
    void getAllActiveGLVParticipants_shouldReturnActiveParticipants() {
        when(mapper.getAllActiveGlvParticipants()).thenReturn(glvParticipantList);

        List<GLVParticipantModule> result = glvParticipantDao.getAllActiveGLVParticipants();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(0).isActive());
        assertTrue(result.get(1).isActive());
        verify(mapper, times(1)).getAllActiveGlvParticipants();
    }

    @Test
    @DisplayName("getAllActiveGLVParticipants - with no active participants - should return empty list")
    void getAllActiveGLVParticipants_withNoActiveParticipants_shouldReturnEmptyList() {
        when(mapper.getAllActiveGlvParticipants()).thenReturn(Collections.emptyList());

        List<GLVParticipantModule> result = glvParticipantDao.getAllActiveGLVParticipants();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getAllActiveGlvParticipants();
    }

    @Test
    @DisplayName("getAllActiveGLVParticipants - with mixed active status - should return only active")
    void getAllActiveGLVParticipants_withMixedActiveStatus_shouldReturnOnlyActive() {
        List<GLVParticipantModule> activeOnly = Arrays.asList(
                GLVParticipantModule.builder()
                        .id(1)
                        .inttraCompanyId("11111")
                        .name("Active 1")
                        .active(true)
                        .build(),
                GLVParticipantModule.builder()
                        .id(2)
                        .inttraCompanyId("22222")
                        .name("Active 2")
                        .active(true)
                        .build()
        );
        when(mapper.getAllActiveGlvParticipants()).thenReturn(activeOnly);

        List<GLVParticipantModule> result = glvParticipantDao.getAllActiveGLVParticipants();

        assertNotNull(result);
        assertEquals(2, result.size());
        result.forEach(participant -> assertTrue(participant.isActive()));
        verify(mapper, times(1)).getAllActiveGlvParticipants();
    }

    @Test
    @DisplayName("deleteGLVParticipants - with valid inttraCompanyId - should call mapper")
    void deleteGLVParticipants_withValidInttraCompanyId_shouldCallMapper() {
        String companyId = "12345";

        assertDoesNotThrow(() -> glvParticipantDao.deleteGLVParticipants(companyId));

        verify(mapper, times(1)).deleteGLVParticipant(eq(companyId));
    }

    @Test
    @DisplayName("deleteGLVParticipants - with null inttraCompanyId - should not throw")
    void deleteGLVParticipants_withNullInttraCompanyId_shouldNotThrow() {
        assertDoesNotThrow(() -> glvParticipantDao.deleteGLVParticipants(null));

        verify(mapper, times(1)).deleteGLVParticipant(null);
    }

    @Test
    @DisplayName("deleteGLVParticipants - with empty inttraCompanyId - should call mapper")
    void deleteGLVParticipants_withEmptyInttraCompanyId_shouldCallMapper() {
        assertDoesNotThrow(() -> glvParticipantDao.deleteGLVParticipants(""));

        verify(mapper, times(1)).deleteGLVParticipant(eq(""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "67890", "00000", "99999", "ABC123"})
    @DisplayName("deleteGLVParticipants - parameterized company IDs")
    void deleteGLVParticipants_parameterizedCompanyIds(String companyId) {
        assertDoesNotThrow(() -> glvParticipantDao.deleteGLVParticipants(companyId));

        verify(mapper, times(1)).deleteGLVParticipant(eq(companyId));
    }

    @Test
    @DisplayName("getGLVParticipant - with existing inttraCompanyId - should return Optional with value")
    void getGLVParticipant_withExistingInttraCompanyId_shouldReturnOptionalWithValue() {
        when(mapper.getGLVParticipant(anyString())).thenReturn(testGLVParticipant);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant("12345");

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(testGLVParticipant, result.get());
        assertEquals("12345", result.get().getInttraCompanyId());
        verify(mapper, times(1)).getGLVParticipant(eq("12345"));
    }

    @Test
    @DisplayName("getGLVParticipant - with non-existing inttraCompanyId - should return empty Optional")
    void getGLVParticipant_withNonExistingInttraCompanyId_shouldReturnEmptyOptional() {
        when(mapper.getGLVParticipant(anyString())).thenReturn(null);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant("99999");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getGLVParticipant(eq("99999"));
    }

    @Test
    @DisplayName("getGLVParticipant - with null inttraCompanyId - should return empty Optional")
    void getGLVParticipant_withNullInttraCompanyId_shouldReturnEmptyOptional() {
        when(mapper.getGLVParticipant(null)).thenReturn(null);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant(null);

        assertNotNull(result);
        assertFalse(result.isPresent());
        verify(mapper, times(1)).getGLVParticipant(null);
    }

    @Test
    @DisplayName("getGLVParticipant - with empty inttraCompanyId - should return empty Optional")
    void getGLVParticipant_withEmptyInttraCompanyId_shouldReturnEmptyOptional() {
        when(mapper.getGLVParticipant(anyString())).thenReturn(null);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant("");

        assertNotNull(result);
        assertFalse(result.isPresent());
        verify(mapper, times(1)).getGLVParticipant(eq(""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "67890", "11111", "22222", "ABC123", "XYZ789"})
    @DisplayName("getGLVParticipant - parameterized company IDs with existing data")
    void getGLVParticipant_parameterizedCompanyIdsWithExistingData(String companyId) {
        GLVParticipantModule participant = GLVParticipantModule.builder()
                .id(1)
                .inttraCompanyId(companyId)
                .name("Test")
                .active(true)
                .build();
        when(mapper.getGLVParticipant(anyString())).thenReturn(participant);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant(companyId);

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(companyId, result.get().getInttraCompanyId());
        verify(mapper, times(1)).getGLVParticipant(eq(companyId));
    }

    @Test
    @DisplayName("getGLVParticipant - with inactive participant - should return Optional with inactive value")
    void getGLVParticipant_withInactiveParticipant_shouldReturnOptionalWithInactiveValue() {
        GLVParticipantModule inactiveParticipant = GLVParticipantModule.builder()
                .id(5)
                .inttraCompanyId("55555")
                .name("Inactive")
                .active(false)
                .lastModifiedDate(new Date())
                .lastModifiedBy("admin")
                .build();
        when(mapper.getGLVParticipant(anyString())).thenReturn(inactiveParticipant);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant("55555");

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertFalse(result.get().isActive());
        verify(mapper, times(1)).getGLVParticipant(eq("55555"));
    }

    @Test
    @DisplayName("updateGLVParticipant - with valid participant - should call mapper")
    void updateGLVParticipant_withValidParticipant_shouldCallMapper() {
        assertDoesNotThrow(() -> glvParticipantDao.updateGLVParticipant(testGLVParticipant));

        verify(mapper, times(1)).updateGLVParticipant(eq(testGLVParticipant));
    }

    @Test
    @DisplayName("updateGLVParticipant - with null participant - should not throw")
    void updateGLVParticipant_withNullParticipant_shouldNotThrow() {
        assertDoesNotThrow(() -> glvParticipantDao.updateGLVParticipant(null));

        verify(mapper, times(1)).updateGLVParticipant(null);
    }

    @Test
    @DisplayName("updateGLVParticipant - with modified name - should call mapper")
    void updateGLVParticipant_withModifiedName_shouldCallMapper() {
        GLVParticipantModule modifiedParticipant = GLVParticipantModule.builder()
                .id(1)
                .inttraCompanyId("12345")
                .name("Modified Name")
                .active(true)
                .lastModifiedDate(new Date())
                .lastModifiedBy("admin")
                .build();

        assertDoesNotThrow(() -> glvParticipantDao.updateGLVParticipant(modifiedParticipant));

        verify(mapper, times(1)).updateGLVParticipant(eq(modifiedParticipant));
    }

    @Test
    @DisplayName("updateGLVParticipant - changing active status - should call mapper")
    void updateGLVParticipant_changingActiveStatus_shouldCallMapper() {
        GLVParticipantModule participantToDeactivate = GLVParticipantModule.builder()
                .id(1)
                .inttraCompanyId("12345")
                .name("Test Participant")
                .active(false)
                .lastModifiedDate(new Date())
                .lastModifiedBy("admin")
                .build();

        assertDoesNotThrow(() -> glvParticipantDao.updateGLVParticipant(participantToDeactivate));

        verify(mapper, times(1)).updateGLVParticipant(eq(participantToDeactivate));
    }

    @Test
    @DisplayName("updateGLVParticipant - with all fields modified - should call mapper")
    void updateGLVParticipant_withAllFieldsModified_shouldCallMapper() {
        GLVParticipantModule fullyModified = GLVParticipantModule.builder()
                .id(99)
                .inttraCompanyId("99999")
                .name("Completely New Name")
                .active(false)
                .lastModifiedDate(new Date())
                .lastModifiedBy("superAdmin")
                .build();

        assertDoesNotThrow(() -> glvParticipantDao.updateGLVParticipant(fullyModified));

        verify(mapper, times(1)).updateGLVParticipant(eq(fullyModified));
    }

    @Test
    @DisplayName("constructor - should initialize dao")
    void constructor_shouldInitializeDao() {
        GLVParticipantDao dao = new GLVParticipantDao();

        assertNotNull(dao);
    }

    @Test
    @DisplayName("getAllGLVParticipants - with multiple participants - should return full list")
    void getAllGLVParticipants_withMultipleParticipants_shouldReturnFullList() {
        List<GLVParticipantModule> multipleParticipants = Arrays.asList(
                GLVParticipantModule.builder().id(1).inttraCompanyId("11111").name("P1").active(true).build(),
                GLVParticipantModule.builder().id(2).inttraCompanyId("22222").name("P2").active(true).build(),
                GLVParticipantModule.builder().id(3).inttraCompanyId("33333").name("P3").active(false).build(),
                GLVParticipantModule.builder().id(4).inttraCompanyId("44444").name("P4").active(true).build()
        );
        when(mapper.getAllGlvParticipants()).thenReturn(multipleParticipants);

        List<GLVParticipantModule> result = glvParticipantDao.getAllGLVParticipants();

        assertNotNull(result);
        assertEquals(4, result.size());
        verify(mapper, times(1)).getAllGlvParticipants();
    }

    @Test
    @DisplayName("addGLVParticipant - with all fields populated - should call mapper")
    void addGLVParticipant_withAllFieldsPopulated_shouldCallMapper() {
        GLVParticipantModule fullParticipant = GLVParticipantModule.builder()
                .id(100)
                .inttraCompanyId("100100")
                .name("Full Participant Details")
                .active(true)
                .lastModifiedDate(new Date())
                .lastModifiedBy("system")
                .build();

        assertDoesNotThrow(() -> glvParticipantDao.addGLVParticipant(fullParticipant));

        verify(mapper, times(1)).addGLVParticipant(eq(fullParticipant));
    }

    @Test
    @DisplayName("getGLVParticipant - verify Optional wrapping of mapper result")
    void getGLVParticipant_verifyOptionalWrappingOfMapperResult() {
        when(mapper.getGLVParticipant("TEST")).thenReturn(testGLVParticipant);

        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant("TEST");

        assertTrue(result.isPresent());
        assertEquals(testGLVParticipant, result.get());
        verify(mapper, times(1)).getGLVParticipant("TEST");
    }

    @Test
    @DisplayName("deleteGLVParticipants - with special characters in companyId - should call mapper")
    void deleteGLVParticipants_withSpecialCharactersInCompanyId_shouldCallMapper() {
        String specialId = "ABC-123_XYZ";

        assertDoesNotThrow(() -> glvParticipantDao.deleteGLVParticipants(specialId));

        verify(mapper, times(1)).deleteGLVParticipant(eq(specialId));
    }
}
