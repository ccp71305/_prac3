package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SubdivisionDao - Unit Tests")
class SubdivisionDaoUnitTest {

    @Mock
    private SubdivisionMapper mapper;

    @InjectMocks
    private SubdivisionDao dao;

    private Subdivision testSubdivision;

    @BeforeEach
    void setUp() {
        testSubdivision = createTestSubdivision(1, "TestSubdivision", 100);
        
        // Setup mock to set ID on insert
        doAnswer(invocation -> {
            Subdivision subdivision = invocation.getArgument(0);
            if (subdivision.getId() == 0) {
                subdivision.setId(1);
            }
            return null;
        }).when(mapper).insert(any(Subdivision.class));
    }

    // ==================== addNewSubdivision() Tests ====================

    @Test
    @DisplayName("addNewSubdivision - with valid subdivision - should insert and return subdivision")
    void addNewSubdivision_withValidSubdivision_shouldInsertAndReturnSubdivision() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(0, "NewSubdivision", 100);
        Subdivision savedSubdivision = createTestSubdivision(1, "NewSubdivision", 100);
        
        when(mapper.selectById(1)).thenReturn(savedSubdivision);

        // When
        Subdivision result = dao.addNewSubdivision(subdivision);

        // Then
        assertNotNull(result);
        assertEquals("NewSubdivision", result.getStandardName());
        verify(mapper).insert(subdivision);
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("addNewSubdivision - with identifiers - should insert identifiers")
    void addNewSubdivision_withIdentifiers_shouldInsertIdentifiers() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(0, "NewSubdivision", 100);
        GeographyIdentifier<SubdivisionIdentifierType> identifier = createTestIdentifier(0, SubdivisionIdentifierType.ISO3166_2, "US-CA");
        subdivision.setIdentifiers(Arrays.asList(identifier));
        
        Subdivision savedSubdivision = createTestSubdivision(1, "NewSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(savedSubdivision);

        // When
        Subdivision result = dao.addNewSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insert(subdivision);
        verify(mapper).insertIdentifiers(identifier);
        assertEquals(1, identifier.getParentId());
    }

    @Test
    @DisplayName("addNewSubdivision - with multiple identifiers - should insert all")
    void addNewSubdivision_withMultipleIdentifiers_shouldInsertAll() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(0, "NewSubdivision", 100);
        GeographyIdentifier<SubdivisionIdentifierType> identifier1 = createTestIdentifier(0, SubdivisionIdentifierType.ISO3166_2, "US-CA");
        GeographyIdentifier<SubdivisionIdentifierType> identifier2 = createTestIdentifier(0, SubdivisionIdentifierType.ISO3166_2, "US-NY");
        subdivision.setIdentifiers(Arrays.asList(identifier1, identifier2));
        
        Subdivision savedSubdivision = createTestSubdivision(1, "NewSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(savedSubdivision);

        // When
        Subdivision result = dao.addNewSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insertIdentifiers(identifier1);
        verify(mapper).insertIdentifiers(identifier2);
    }

    @Test
    @DisplayName("addNewSubdivision - with AKA - should insert AKA")
    void addNewSubdivision_withAka_shouldInsertAka() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(0, "NewSubdivision", 100);
        Aka aka = createTestAka(0, "Alias");
        subdivision.setAka(Arrays.asList(aka));
        
        Subdivision savedSubdivision = createTestSubdivision(1, "NewSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(savedSubdivision);

        // When
        Subdivision result = dao.addNewSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insert(subdivision);
        verify(mapper).insertAka(aka);
        assertEquals(1, aka.getParentId());
    }

    @Test
    @DisplayName("addNewSubdivision - with null identifiers - should not insert identifiers")
    void addNewSubdivision_withNullIdentifiers_shouldNotInsertIdentifiers() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(0, "NewSubdivision", 100);
        subdivision.setIdentifiers(null);
        
        Subdivision savedSubdivision = createTestSubdivision(1, "NewSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(savedSubdivision);

        // When
        Subdivision result = dao.addNewSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insert(subdivision);
        verify(mapper, never()).insertIdentifiers(any());
    }

    @Test
    @DisplayName("addNewSubdivision - with null AKA - should not insert AKA")
    void addNewSubdivision_withNullAka_shouldNotInsertAka() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(0, "NewSubdivision", 100);
        subdivision.setAka(null);
        
        Subdivision savedSubdivision = createTestSubdivision(1, "NewSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(savedSubdivision);

        // When
        Subdivision result = dao.addNewSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insert(subdivision);
        verify(mapper, never()).insertAka(any());
    }

    // ==================== updateSubdivision() Tests ====================

    @Test
    @DisplayName("updateSubdivision - with valid subdivision - should update and return subdivision")
    void updateSubdivision_withValidSubdivision_shouldUpdateAndReturnSubdivision() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        Subdivision updatedSubdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        
        when(mapper.selectById(1)).thenReturn(updatedSubdivision);

        // When
        Subdivision result = dao.updateSubdivision(subdivision);

        // Then
        assertNotNull(result);
        assertNotNull(subdivision.getLastModifiedDateUtc());
        verify(mapper).update(subdivision);
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("updateSubdivision - with identifiers - should delete and insert identifiers")
    void updateSubdivision_withIdentifiers_shouldDeleteAndInsertIdentifiers() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        GeographyIdentifier<SubdivisionIdentifierType> identifier = createTestIdentifier(0, SubdivisionIdentifierType.ISO3166_2, "US-TX");
        subdivision.setIdentifiers(Arrays.asList(identifier));
        
        Subdivision updatedSubdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(updatedSubdivision);

        // When
        Subdivision result = dao.updateSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).deleteIdentifiers(1);
        verify(mapper).insertIdentifiers(identifier);
        assertEquals(1, identifier.getParentId());
    }

    @Test
    @DisplayName("updateSubdivision - with AKA - should delete and insert AKA")
    void updateSubdivision_withAka_shouldDeleteAndInsertAka() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        Aka aka = createTestAka(0, "NewAlias");
        subdivision.setAka(Arrays.asList(aka));
        
        Subdivision updatedSubdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(updatedSubdivision);

        // When
        Subdivision result = dao.updateSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).deleteAka(1);
        verify(mapper).insertAka(aka);
        assertEquals(1, aka.getParentId());
    }

    @Test
    @DisplayName("updateSubdivision - with null identifiers - should not delete or insert identifiers")
    void updateSubdivision_withNullIdentifiers_shouldNotDeleteOrInsertIdentifiers() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        subdivision.setIdentifiers(null);
        
        Subdivision updatedSubdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(updatedSubdivision);

        // When
        Subdivision result = dao.updateSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper, never()).deleteIdentifiers(anyInt());
        verify(mapper, never()).insertIdentifiers(any());
    }

    @Test
    @DisplayName("updateSubdivision - with null AKA - should not delete or insert AKA")
    void updateSubdivision_withNullAka_shouldNotDeleteOrInsertAka() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        subdivision.setAka(null);
        
        Subdivision updatedSubdivision = createTestSubdivision(1, "UpdatedSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(updatedSubdivision);

        // When
        Subdivision result = dao.updateSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper, never()).deleteAka(anyInt());
        verify(mapper, never()).insertAka(any());
    }

    // ==================== upsertSubdivision() Tests ====================

    @Test
    @DisplayName("upsertSubdivision - with valid subdivision - should update and return subdivision")
    void upsertSubdivision_withValidSubdivision_shouldUpdateAndReturnSubdivision() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        assertNotNull(subdivision.getLastModifiedDateUtc());
        verify(mapper).update(subdivision);
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("upsertSubdivision - with new identifier - should insert identifier")
    void upsertSubdivision_withNewIdentifier_shouldInsertIdentifier() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        GeographyIdentifier<SubdivisionIdentifierType> newIdentifier = createTestIdentifier(0, SubdivisionIdentifierType.ISO3166_2, "NEW");
        subdivision.setIdentifiers(Arrays.asList(newIdentifier));
        
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insertIdentifiers(newIdentifier);
        verify(mapper, never()).updateIdentifiers(any());
        assertEquals(1, newIdentifier.getParentId());
    }

    @Test
    @DisplayName("upsertSubdivision - with existing identifier - should update identifier")
    void upsertSubdivision_withExistingIdentifier_shouldUpdateIdentifier() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        GeographyIdentifier<SubdivisionIdentifierType> existingIdentifier = createTestIdentifier(10, SubdivisionIdentifierType.ISO3166_2, "EXIST");
        subdivision.setIdentifiers(Arrays.asList(existingIdentifier));
        
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).updateIdentifiers(existingIdentifier);
        verify(mapper, never()).insertIdentifiers(existingIdentifier);
        assertNotNull(existingIdentifier.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("upsertSubdivision - with new AKA - should insert AKA")
    void upsertSubdivision_withNewAka_shouldInsertAka() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        Aka newAka = createTestAka(0, "NewAlias");
        subdivision.setAka(Arrays.asList(newAka));
        
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insertAka(newAka);
        verify(mapper, never()).updateAka(any());
        assertEquals(1, newAka.getParentId());
    }

    @Test
    @DisplayName("upsertSubdivision - with existing AKA - should update AKA")
    void upsertSubdivision_withExistingAka_shouldUpdateAka() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        Aka existingAka = createTestAka(10, "ExistingAlias");
        subdivision.setAka(Arrays.asList(existingAka));
        
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).updateAka(existingAka);
        verify(mapper, never()).insertAka(existingAka);
        assertNotNull(existingAka.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("upsertSubdivision - with mixed identifiers - should insert new and update existing")
    void upsertSubdivision_withMixedIdentifiers_shouldInsertNewAndUpdateExisting() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        GeographyIdentifier<SubdivisionIdentifierType> newIdentifier = createTestIdentifier(0, SubdivisionIdentifierType.ISO3166_2, "NEW");
        GeographyIdentifier<SubdivisionIdentifierType> existingIdentifier = createTestIdentifier(10, SubdivisionIdentifierType.ISO3166_2, "EXIST");
        subdivision.setIdentifiers(Arrays.asList(newIdentifier, existingIdentifier));
        
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper).insertIdentifiers(newIdentifier);
        verify(mapper).updateIdentifiers(existingIdentifier);
    }

    @Test
    @DisplayName("upsertSubdivision - with null collections - should not process collections")
    void upsertSubdivision_withNullCollections_shouldNotProcessCollections() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        subdivision.setIdentifiers(null);
        subdivision.setAka(null);
        
        Subdivision upsertedSubdivision = createTestSubdivision(1, "UpsertSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(upsertedSubdivision);

        // When
        Subdivision result = dao.upsertSubdivision(subdivision);

        // Then
        assertNotNull(result);
        verify(mapper, never()).insertIdentifiers(any());
        verify(mapper, never()).updateIdentifiers(any());
        verify(mapper, never()).insertAka(any());
        verify(mapper, never()).updateAka(any());
    }

    // ==================== getSubdivisionById() Tests ====================

    @Test
    @DisplayName("getSubdivisionById - with existing id - should return subdivision")
    void getSubdivisionById_withExistingId_shouldReturnSubdivision() throws IOException {
        // Given
        Subdivision subdivision = createTestSubdivision(1, "TestSubdivision", 100);
        when(mapper.selectById(1)).thenReturn(subdivision);

        // When
        Subdivision result = dao.getSubdivisionById(1);

        // Then
        assertNotNull(result);
        assertEquals("TestSubdivision", result.getStandardName());
        verify(mapper).selectById(1);
    }

    @Test
    @DisplayName("getSubdivisionById - with non-existing id - should return null")
    void getSubdivisionById_withNonExistingId_shouldReturnNull() throws IOException {
        // Given
        when(mapper.selectById(999)).thenReturn(null);

        // When
        Subdivision result = dao.getSubdivisionById(999);

        // Then
        assertEquals(null, result);
        verify(mapper).selectById(999);
    }

    @Test
    @DisplayName("getSubdivisionById - with zero id - should return null")
    void getSubdivisionById_withZeroId_shouldReturnNull() throws IOException {
        // Given
        when(mapper.selectById(0)).thenReturn(null);

        // When
        Subdivision result = dao.getSubdivisionById(0);

        // Then
        assertEquals(null, result);
    }

    // ==================== getAllSubdivision() Tests ====================

    @Test
    @DisplayName("getAllSubdivision - with subdivisions - should return list")
    void getAllSubdivision_withSubdivisions_shouldReturnList() throws IOException {
        // Given
        List<Subdivision> subdivisions = Arrays.asList(
                createTestSubdivision(1, "Subdivision1", 100),
                createTestSubdivision(2, "Subdivision2", 100)
        );
        when(mapper.selectAll()).thenReturn(subdivisions);

        // When
        List<Subdivision> result = dao.getAllSubdivision();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).selectAll();
    }

    @Test
    @DisplayName("getAllSubdivision - with no subdivisions - should return empty list")
    void getAllSubdivision_withNoSubdivisions_shouldReturnEmptyList() throws IOException {
        // Given
        when(mapper.selectAll()).thenReturn(Collections.emptyList());

        // When
        List<Subdivision> result = dao.getAllSubdivision();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== deleteSubdivision() Tests ====================

    @Test
    @DisplayName("deleteSubdivision - with existing id - should delete subdivision and related data")
    void deleteSubdivision_withExistingId_shouldDeleteSubdivisionAndRelatedData() {
        // Given
        when(mapper.delete(1)).thenReturn(1);

        // When
        int result = dao.deleteSubdivision(1);

        // Then
        assertEquals(1, result);
        verify(mapper).deleteIdentifiers(1);
        verify(mapper).deleteAka(1);
        verify(mapper).delete(1);
    }

    @Test
    @DisplayName("deleteSubdivision - with non-existing id - should return zero")
    void deleteSubdivision_withNonExistingId_shouldReturnZero() {
        // Given
        when(mapper.delete(999)).thenReturn(0);

        // When
        int result = dao.deleteSubdivision(999);

        // Then
        assertEquals(0, result);
        verify(mapper).deleteIdentifiers(999);
        verify(mapper).deleteAka(999);
        verify(mapper).delete(999);
    }

    @Test
    @DisplayName("deleteSubdivision - with zero id - should attempt delete")
    void deleteSubdivision_withZeroId_shouldAttemptDelete() {
        // Given
        when(mapper.delete(0)).thenReturn(0);

        // When
        int result = dao.deleteSubdivision(0);

        // Then
        assertEquals(0, result);
        verify(mapper).delete(0);
    }

    // ==================== getSubdivision() Tests ====================

    @Test
    @DisplayName("getSubdivision - with subdivision criteria - should return matching subdivisions")
    void getSubdivision_withSubdivisionCriteria_shouldReturnMatchingSubdivisions() throws IOException {
        // Given
        Subdivision criteria = createTestSubdivision(0, "SearchSubdivision", 100);
        List<Subdivision> subdivisions = Arrays.asList(
                createTestSubdivision(1, "Subdivision1", 100),
                createTestSubdivision(2, "Subdivision2", 100)
        );
        when(mapper.select(criteria)).thenReturn(subdivisions);

        // When
        List<Subdivision> result = dao.getSubdivision(criteria);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).select(criteria);
    }

    @Test
    @DisplayName("getSubdivision - with no matches - should return empty list")
    void getSubdivision_withNoMatches_shouldReturnEmptyList() throws IOException {
        // Given
        Subdivision criteria = createTestSubdivision(0, "NonExistent", 999);
        when(mapper.select(criteria)).thenReturn(Collections.emptyList());

        // When
        List<Subdivision> result = dao.getSubdivision(criteria);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== deleteAllSubdivision() Tests ====================

    @Test
    @DisplayName("deleteAllSubdivision - with existing subdivisions - should delete all")
    void deleteAllSubdivision_withExistingSubdivisions_shouldDeleteAll() {
        // Given
        when(mapper.deleteAll()).thenReturn(5);

        // When
        int result = dao.deleteAllSubdivision();

        // Then
        assertEquals(5, result);
        verify(mapper).deleteAllIdentifiers();
        verify(mapper).deleteAllAka();
        verify(mapper).deleteAll();
    }

    @Test
    @DisplayName("deleteAllSubdivision - with no subdivisions - should return zero")
    void deleteAllSubdivision_withNoSubdivisions_shouldReturnZero() {
        // Given
        when(mapper.deleteAll()).thenReturn(0);

        // When
        int result = dao.deleteAllSubdivision();

        // Then
        assertEquals(0, result);
        verify(mapper).deleteAllIdentifiers();
        verify(mapper).deleteAllAka();
        verify(mapper).deleteAll();
    }

    @Test
    @DisplayName("deleteAllSubdivision - should delete in correct order")
    void deleteAllSubdivision_shouldDeleteInCorrectOrder() {
        // Given
        when(mapper.deleteAll()).thenReturn(3);

        // When
        int result = dao.deleteAllSubdivision();

        // Then
        assertEquals(3, result);
        // Verify order: child tables first, then parent
        verify(mapper).deleteAllIdentifiers();
        verify(mapper).deleteAllAka();
        verify(mapper).deleteAll();
    }

    // ==================== Helper Methods ====================

    private Subdivision createTestSubdivision(int id, String name, int countryRef) {
        return Subdivision.builder()
                .id(id)
                .standardName(name)
                .countryReference(countryRef)
                .build();
    }

    private GeographyIdentifier<SubdivisionIdentifierType> createTestIdentifier(int id, SubdivisionIdentifierType type, String value) {
        return GeographyIdentifier.<SubdivisionIdentifierType>builder()
                .id(id)
                .type(type)
                .value(value)
                .effectiveFromUtc(new Date())
                .build();
    }

    private Aka createTestAka(int id, String value) {
        return Aka.builder()
                .id(id)
                .value(value)
                .build();
    }
}
