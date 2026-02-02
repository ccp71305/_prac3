package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("LocationAliasRepository - Unit Tests")
class LocationAliasRepositoryUnitTest {

    @Mock
    private LocationAliasMapper mapper;

    @Mock
    private LocationAliasReadOnlyMapper readOnlyMapper;

    @InjectMocks
    private LocationAliasRepository repository;

    private static final int TEST_ALIAS_ID = 100;
    private static final int TEST_OWNER_ID = 200;
    private static final int TEST_REF_ID = 300;
    private static final String TEST_ALIAS_STRING = "TEST_ALIAS";
    private static final OwnerEntityType TEST_OWNER_TYPE = OwnerEntityType.PARTICIPANT;

    @BeforeEach
    void setUp() {
        // Common setup can be added here if needed
    }

    @Test
    @DisplayName("find - by id with existing alias - should return Optional with alias")
    void find_byIdWithExistingAlias_shouldReturnOptionalWithAlias() {
        // Given
        LocationAlias expectedAlias = createTestAlias();
        when(readOnlyMapper.getAliasById(TEST_ALIAS_ID)).thenReturn(expectedAlias);

        // When
        Optional<LocationAlias> result = repository.find(TEST_ALIAS_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        assertEquals(TEST_ALIAS_STRING, result.get().getAlias());
        verify(readOnlyMapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("find - by id with non-existing alias - should return empty Optional")
    void find_byIdWithNonExistingAlias_shouldReturnEmptyOptional() {
        // Given
        when(readOnlyMapper.getAliasById(TEST_ALIAS_ID)).thenReturn(null);

        // When
        Optional<LocationAlias> result = repository.find(TEST_ALIAS_ID);

        // Then
        assertFalse(result.isPresent());
        verify(readOnlyMapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("find - by alias name with single result - should return Optional with alias")
    void find_byAliasNameWithSingleResult_shouldReturnOptionalWithAlias() {
        // Given
        LocationAlias expectedAlias = createTestAlias();
        List<LocationAlias> singleResult = Collections.singletonList(expectedAlias);
        when(readOnlyMapper.findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(singleResult);

        // When
        Optional<LocationAlias> result = repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_STRING, result.get().getAlias());
        verify(readOnlyMapper, times(1)).findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("find - by alias name with multiple results and default location - should return default location")
    void find_byAliasNameWithMultipleResultsAndDefaultLocation_shouldReturnDefaultLocation() {
        // Given
        LocationAlias defaultAlias = createTestAlias();
        defaultAlias.setDefaultLocation(true);
        
        LocationAlias nonDefaultAlias = createTestAlias();
        nonDefaultAlias.setId(TEST_ALIAS_ID + 1);
        nonDefaultAlias.setDefaultLocation(false);

        List<LocationAlias> multipleResults = new ArrayList<>();
        multipleResults.add(defaultAlias);
        multipleResults.add(nonDefaultAlias);

        when(readOnlyMapper.findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(multipleResults);

        // When
        Optional<LocationAlias> result = repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);

        // Then
        assertTrue(result.isPresent());
        assertTrue(result.get().isDefaultLocation());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        verify(readOnlyMapper, times(1)).findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("find - by alias name with multiple results without default location - should return empty")
    void find_byAliasNameWithMultipleResultsWithoutDefaultLocation_shouldReturnEmpty() {
        // Given
        LocationAlias alias1 = createTestAlias();
        alias1.setDefaultLocation(false);
        
        LocationAlias alias2 = createTestAlias();
        alias2.setId(TEST_ALIAS_ID + 1);
        alias2.setDefaultLocation(false);

        List<LocationAlias> multipleResults = new ArrayList<>();
        multipleResults.add(alias1);
        multipleResults.add(alias2);

        when(readOnlyMapper.findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(multipleResults);

        // When
        Optional<LocationAlias> result = repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);

        // Then
        assertFalse(result.isPresent());
        verify(readOnlyMapper, times(1)).findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("find - by alias name with null result - should return empty Optional")
    void find_byAliasNameWithNullResult_shouldReturnEmptyOptional() {
        // Given
        when(readOnlyMapper.findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(null);

        // When
        Optional<LocationAlias> result = repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);

        // Then
        assertFalse(result.isPresent());
        verify(readOnlyMapper, times(1)).findByAliasName(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("find - by referenced id with existing alias - should return Optional with alias")
    void find_byReferencedIdWithExistingAlias_shouldReturnOptionalWithAlias() {
        // Given
        LocationAlias expectedAlias = createTestAlias();
        when(readOnlyMapper.findByReferencedId(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(expectedAlias);

        // When
        Optional<LocationAlias> result = repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_REF_ID, result.get().getRefId());
        verify(readOnlyMapper, times(1)).findByReferencedId(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);
    }

    @Test
    @DisplayName("find - by referenced id with non-existing alias - should return empty Optional")
    void find_byReferencedIdWithNonExistingAlias_shouldReturnEmptyOptional() {
        // Given
        when(readOnlyMapper.findByReferencedId(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(null);

        // When
        Optional<LocationAlias> result = repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);

        // Then
        assertFalse(result.isPresent());
        verify(readOnlyMapper, times(1)).findByReferencedId(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);
    }

    @Test
    @DisplayName("findIfAliasExists - with existing aliases - should return list")
    void findIfAliasExists_withExistingAliases_shouldReturnList() {
        // Given
        List<LocationAlias> expectedList = Collections.singletonList(createTestAlias());
        when(readOnlyMapper.findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, TEST_ALIAS_STRING))
                .thenReturn(expectedList);

        // When
        List<LocationAlias> result = repository.findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, TEST_ALIAS_STRING);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_ALIAS_STRING, result.get(0).getAlias());
        verify(readOnlyMapper, times(1)).findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("findIfAliasExists - with null result - should return empty list")
    void findIfAliasExists_withNullResult_shouldReturnEmptyList() {
        // Given
        when(readOnlyMapper.findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, TEST_ALIAS_STRING))
                .thenReturn(null);

        // When
        List<LocationAlias> result = repository.findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, TEST_ALIAS_STRING);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("findByOwnerId - with existing aliases - should return list")
    void findByOwnerId_withExistingAliases_shouldReturnList() {
        // Given
        List<LocationAlias> expectedList = Collections.singletonList(createTestAlias());
        when(readOnlyMapper.findByOwnerId(TEST_OWNER_ID)).thenReturn(expectedList);

        // When
        List<LocationAlias> result = repository.findByOwnerId(TEST_OWNER_ID);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_OWNER_ID, result.get(0).getOwnerId());
        verify(readOnlyMapper, times(1)).findByOwnerId(TEST_OWNER_ID);
    }

    @Test
    @DisplayName("findByOwnerId - with null result - should return empty list")
    void findByOwnerId_withNullResult_shouldReturnEmptyList() {
        // Given
        when(readOnlyMapper.findByOwnerId(TEST_OWNER_ID)).thenReturn(null);

        // When
        List<LocationAlias> result = repository.findByOwnerId(TEST_OWNER_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).findByOwnerId(TEST_OWNER_ID);
    }

    @Test
    @DisplayName("findByAliasId - with existing alias - should return Optional with alias")
    void findByAliasId_withExistingAlias_shouldReturnOptionalWithAlias() {
        // Given
        LocationAlias expectedAlias = createTestAlias();
        when(readOnlyMapper.findByAliasId(TEST_ALIAS_ID)).thenReturn(expectedAlias);

        // When
        Optional<LocationAlias> result = repository.findByAliasId(TEST_ALIAS_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        verify(readOnlyMapper, times(1)).findByAliasId(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("findByAliasId - with non-existing alias - should return empty Optional")
    void findByAliasId_withNonExistingAlias_shouldReturnEmptyOptional() {
        // Given
        when(readOnlyMapper.findByAliasId(TEST_ALIAS_ID)).thenReturn(null);

        // When
        Optional<LocationAlias> result = repository.findByAliasId(TEST_ALIAS_ID);

        // Then
        assertFalse(result.isPresent());
        verify(readOnlyMapper, times(1)).findByAliasId(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("findByAliasIdForAudit - with existing alias - should return alias")
    void findByAliasIdForAudit_withExistingAlias_shouldReturnAlias() {
        // Given
        LocationAlias expectedAlias = createTestAlias();
        when(readOnlyMapper.findByAliasId(TEST_ALIAS_ID)).thenReturn(expectedAlias);

        // When
        LocationAlias result = repository.findByAliasIdForAudit(TEST_ALIAS_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ID, result.getId());
        verify(readOnlyMapper, times(1)).findByAliasId(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("findByAliasIdForAudit - with non-existing alias - should return null")
    void findByAliasIdForAudit_withNonExistingAlias_shouldReturnNull() {
        // Given
        when(readOnlyMapper.findByAliasId(TEST_ALIAS_ID)).thenReturn(null);

        // When
        LocationAlias result = repository.findByAliasIdForAudit(TEST_ALIAS_ID);

        // Then
        assertNull(result);
        verify(readOnlyMapper, times(1)).findByAliasId(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("create - with valid alias - should create and return Optional with alias")
    void create_withValidAlias_shouldCreateAndReturnOptionalWithAlias() {
        // Given
        LocationAlias inputAlias = createTestAlias();
        LocationAlias createdAlias = createTestAlias();
        
        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(createdAlias);

        // When
        Optional<LocationAlias> result = repository.create(inputAlias);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        verify(mapper, times(1)).create(inputAlias);
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("create - with alias that fails to persist - should return empty Optional")
    void create_withAliasThatFailsToPersist_shouldReturnEmptyOptional() {
        // Given
        LocationAlias inputAlias = createTestAlias();
        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(null);

        // When
        Optional<LocationAlias> result = repository.create(inputAlias);

        // Then
        assertFalse(result.isPresent());
        verify(mapper, times(1)).create(inputAlias);
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("update - with valid alias - should update and return Optional with alias")
    void update_withValidAlias_shouldUpdateAndReturnOptionalWithAlias() {
        // Given
        LocationAlias inputAlias = createTestAlias();
        LocationAlias updatedAlias = createTestAlias();
        updatedAlias.setAlias("UPDATED_ALIAS");
        
        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(updatedAlias);

        // When
        Optional<LocationAlias> result = repository.update(inputAlias);

        // Then
        assertTrue(result.isPresent());
        assertEquals("UPDATED_ALIAS", result.get().getAlias());
        verify(mapper, times(1)).update(inputAlias);
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("update - with alias that fails to persist - should return empty Optional")
    void update_withAliasThatFailsToPersist_shouldReturnEmptyOptional() {
        // Given
        LocationAlias inputAlias = createTestAlias();
        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(null);

        // When
        Optional<LocationAlias> result = repository.update(inputAlias);

        // Then
        assertFalse(result.isPresent());
        verify(mapper, times(1)).update(inputAlias);
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("delete - with valid id - should call mapper delete")
    void delete_withValidId_shouldCallMapperDelete() {
        // When
        assertDoesNotThrow(() -> repository.delete(TEST_ALIAS_ID));

        // Then
        verify(mapper, times(1)).delete(TEST_ALIAS_ID);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 999})
    @DisplayName("find - by id with various ids - should not throw")
    void find_byIdWithVariousIds_shouldNotThrow(int id) {
        // Given
        when(readOnlyMapper.getAliasById(anyInt())).thenReturn(createTestAlias());

        // When & Then
        assertDoesNotThrow(() -> repository.find(id));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ALIAS1", "TEST_LOCATION", "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456789"})
    @DisplayName("find - by alias name with various alias strings - should not throw")
    void find_byAliasNameWithVariousAliasStrings_shouldNotThrow(String alias) {
        // Given
        when(readOnlyMapper.findByAliasName(any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(createTestAlias()));

        // When & Then
        assertDoesNotThrow(() -> repository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, alias));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 10, 100})
    @DisplayName("findByOwnerId - with various owner ids - should not throw")
    void findByOwnerId_withVariousOwnerIds_shouldNotThrow(int ownerId) {
        // Given
        when(readOnlyMapper.findByOwnerId(anyInt()))
                .thenReturn(Collections.singletonList(createTestAlias()));

        // When & Then
        assertDoesNotThrow(() -> repository.findByOwnerId(ownerId));
    }

    // Helper methods
    private LocationAlias createTestAlias() {
        LocationAlias alias = new LocationAlias(
                TEST_OWNER_TYPE,
                TEST_OWNER_ID,
                TEST_REF_ID,
                TEST_ALIAS_STRING,
                true,
                true,
                false,
                "Test Location"
        );
        alias.setId(TEST_ALIAS_ID);
        alias.setLastModifiedDateUtc(new Date());
        alias.setLastModifiedBy("TestUser");
        return alias;
    }
}
