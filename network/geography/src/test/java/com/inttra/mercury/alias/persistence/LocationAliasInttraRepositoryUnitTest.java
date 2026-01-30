package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.InttraLocationAlias;
import com.inttra.mercury.alias.model.InttraLocationAliasEntity;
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

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
@DisplayName("LocationAliasInttraRepository - Unit Tests")
class LocationAliasInttraRepositoryUnitTest {

    @Mock
    private LocationAliasInttraMapper mapper;

    @Mock
    private LocationAliasReadOnlyMapper readOnlyMapper;

    @InjectMocks
    private LocationAliasInttraRepository repository;

    private static final BigDecimal TEST_ALIAS_ID = BigDecimal.valueOf(100);
    private static final BigDecimal TEST_ALIAS_ENTITY_ID = BigDecimal.valueOf(200);
    private static final BigDecimal TEST_OWNER_ENTITY_ID = BigDecimal.valueOf(300);
    private static final BigDecimal TEST_OWNER_ENTITY_TYPE_ID = BigDecimal.valueOf(1);
    private static final BigDecimal TEST_ENTITY_ID = BigDecimal.valueOf(400);
    private static final String TEST_ALIAS_STRING = "TEST_ALIAS";
    private static final String TEST_CITY_UN_CODE = "USNYC";
    private static final Integer TEST_ENTITY_ID_INT = 400;
    private static final Long TEST_INTTRA_COMPANY_ID = 500L;
    private static final int TEST_ALIAS_TYPE_ID = 1;
    private static final long TEST_SEQUENCE_NUMBER = 999L;

    @BeforeEach
    void setUp() {
        // Setup common mock behaviors
        when(mapper.getNextAliasSequenceNumber()).thenReturn(TEST_SEQUENCE_NUMBER);
        when(mapper.getNextAliasEntitySequenceNumber()).thenReturn(TEST_SEQUENCE_NUMBER);
    }

    @Test
    @DisplayName("isAliasExists - with existing alias - should return true")
    void isAliasExists_withExistingAlias_shouldReturnTrue() {
        // Given
        when(mapper.findIfAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, TEST_ALIAS_STRING))
                .thenReturn(1);

        // When
        boolean result = repository.isAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, TEST_ALIAS_STRING);

        // Then
        assertTrue(result);
        verify(mapper, times(1)).findIfAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("isAliasExists - with non-existing alias - should return false")
    void isAliasExists_withNonExistingAlias_shouldReturnFalse() {
        // Given
        when(mapper.findIfAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, TEST_ALIAS_STRING))
                .thenReturn(0);

        // When
        boolean result = repository.isAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, TEST_ALIAS_STRING);

        // Then
        assertFalse(result);
        verify(mapper, times(1)).findIfAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("createAlias - with null aliasId - should generate sequence and create alias")
    void createAlias_withNullAliasId_shouldGenerateSequenceAndCreateAlias() {
        // Given
        InttraLocationAlias inputAlias = createTestAlias();
        inputAlias.setAliasId(null);

        InttraLocationAlias createdAlias = createTestAlias();
        createdAlias.setAliasId(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER));

        when(mapper.getAliasById(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER))).thenReturn(createdAlias);

        // When
        InttraLocationAlias result = repository.createAlias(inputAlias);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER), result.getAliasId());
        assertEquals(TEST_ALIAS_STRING, result.getAlias());
        verify(mapper, times(1)).getNextAliasSequenceNumber();
        verify(mapper, times(1)).createAlias(inputAlias);
        verify(mapper, times(1)).getAliasById(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER));
    }

    @Test
    @DisplayName("createAlias - with existing aliasId - should use existing id and create alias")
    void createAlias_withExistingAliasId_shouldUseExistingIdAndCreateAlias() {
        // Given
        InttraLocationAlias inputAlias = createTestAlias();
        inputAlias.setAliasId(TEST_ALIAS_ID);

        InttraLocationAlias createdAlias = createTestAlias();
        createdAlias.setAliasId(TEST_ALIAS_ID);

        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(createdAlias);

        // When
        InttraLocationAlias result = repository.createAlias(inputAlias);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ID, result.getAliasId());
        verify(mapper, times(1)).createAlias(inputAlias);
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("updateAlias - with valid alias - should update and return alias")
    void updateAlias_withValidAlias_shouldUpdateAndReturnAlias() {
        // Given
        InttraLocationAlias inputAlias = createTestAlias();
        InttraLocationAlias updatedAlias = createTestAlias();
        updatedAlias.setAlias("UPDATED_ALIAS");

        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(updatedAlias);

        // When
        InttraLocationAlias result = repository.updateAlias(inputAlias);

        // Then
        assertNotNull(result);
        assertEquals("UPDATED_ALIAS", result.getAlias());
        verify(mapper, times(1)).updateAlias(inputAlias);
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("getAliasById - with valid id - should return alias")
    void getAliasById_withValidId_shouldReturnAlias() {
        // Given
        InttraLocationAlias expectedAlias = createTestAlias();
        when(mapper.getAliasById(TEST_ALIAS_ID)).thenReturn(expectedAlias);

        // When
        InttraLocationAlias result = repository.getAliasById(TEST_ALIAS_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ID, result.getAliasId());
        assertEquals(TEST_ALIAS_STRING, result.getAlias());
        verify(mapper, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("createAliasEntity - with null aliasEntityId - should generate sequence and create entity")
    void createAliasEntity_withNullAliasEntityId_shouldGenerateSequenceAndCreateEntity() {
        // Given
        InttraLocationAliasEntity inputEntity = createTestAliasEntity();
        inputEntity.setAliasEntityId(null);

        InttraLocationAliasEntity createdEntity = createTestAliasEntity();
        createdEntity.setAliasEntityId(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER));

        when(mapper.getAliasEntityById(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER))).thenReturn(createdEntity);

        // When
        InttraLocationAliasEntity result = repository.createAliasEntity(inputEntity);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER), result.getAliasEntityId());
        assertEquals(BigDecimal.ZERO, inputEntity.getDeleted());
        verify(mapper, times(1)).getNextAliasEntitySequenceNumber();
        verify(mapper, times(1)).createAliasEntity(inputEntity);
        verify(mapper, times(1)).getAliasEntityById(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER));
    }

    @Test
    @DisplayName("createAliasEntity - with existing aliasEntityId - should use existing id and create entity")
    void createAliasEntity_withExistingAliasEntityId_shouldUseExistingIdAndCreateEntity() {
        // Given
        InttraLocationAliasEntity inputEntity = createTestAliasEntity();
        inputEntity.setAliasEntityId(TEST_ALIAS_ENTITY_ID);

        InttraLocationAliasEntity createdEntity = createTestAliasEntity();
        createdEntity.setAliasEntityId(TEST_ALIAS_ENTITY_ID);

        when(mapper.getAliasEntityById(TEST_ALIAS_ENTITY_ID)).thenReturn(createdEntity);

        // When
        InttraLocationAliasEntity result = repository.createAliasEntity(inputEntity);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ENTITY_ID, result.getAliasEntityId());
        assertEquals(BigDecimal.ZERO, inputEntity.getDeleted());
        verify(mapper, times(1)).createAliasEntity(inputEntity);
        verify(mapper, times(1)).getAliasEntityById(TEST_ALIAS_ENTITY_ID);
    }

    @Test
    @DisplayName("updateAliasEntity - with valid entity - should update and return entity")
    void updateAliasEntity_withValidEntity_shouldUpdateAndReturnEntity() {
        // Given
        InttraLocationAliasEntity inputEntity = createTestAliasEntity();
        InttraLocationAliasEntity updatedEntity = createTestAliasEntity();
        updatedEntity.setOwnerEntityId(BigDecimal.valueOf(999));

        when(mapper.getAliasEntityById(TEST_ALIAS_ENTITY_ID)).thenReturn(updatedEntity);

        // When
        InttraLocationAliasEntity result = repository.updateAliasEntity(inputEntity);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(999), result.getOwnerEntityId());
        verify(mapper, times(1)).updateAliasEntity(inputEntity);
        verify(mapper, times(1)).getAliasEntityById(TEST_ALIAS_ENTITY_ID);
    }

    @Test
    @DisplayName("getAliasEntityById - with valid id - should return entity")
    void getAliasEntityById_withValidId_shouldReturnEntity() {
        // Given
        InttraLocationAliasEntity expectedEntity = createTestAliasEntity();
        when(mapper.getAliasEntityById(TEST_ALIAS_ENTITY_ID)).thenReturn(expectedEntity);

        // When
        InttraLocationAliasEntity result = repository.getAliasEntityById(TEST_ALIAS_ENTITY_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ENTITY_ID, result.getAliasEntityId());
        verify(mapper, times(1)).getAliasEntityById(TEST_ALIAS_ENTITY_ID);
    }

    @Test
    @DisplayName("getAliasEntitySequenceValue - should return sequence value")
    void getAliasEntitySequenceValue_shouldReturnSequenceValue() {
        // When
        BigDecimal result = repository.getAliasEntitySequenceValue();

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER), result);
        verify(mapper, times(1)).getNextAliasEntitySequenceNumber();
    }

    @Test
    @DisplayName("getAliasSequenceValue - should return sequence value")
    void getAliasSequenceValue_shouldReturnSequenceValue() {
        // When
        BigDecimal result = repository.getAliasSequenceValue();

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(TEST_SEQUENCE_NUMBER), result);
        verify(mapper, times(1)).getNextAliasSequenceNumber();
    }

    @Test
    @DisplayName("getAliasEntity - with valid parameters - should return entity")
    void getAliasEntity_withValidParameters_shouldReturnEntity() {
        // Given
        InttraLocationAliasEntity expectedEntity = createTestAliasEntity();
        when(mapper.getAliasEntityByEntityInfo(TEST_ALIAS_TYPE_ID, TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID))
                .thenReturn(expectedEntity);

        // When
        InttraLocationAliasEntity result = repository.getAliasEntity(
                TEST_ALIAS_TYPE_ID, TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ENTITY_ID, result.getAliasEntityId());
        verify(mapper, times(1)).getAliasEntityByEntityInfo(
                TEST_ALIAS_TYPE_ID, TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID);
    }

    @Test
    @DisplayName("getAlias - with valid parameters - should return alias")
    void getAlias_withValidParameters_shouldReturnAlias() {
        // Given
        InttraLocationAlias expectedAlias = createTestAlias();
        when(mapper.getAlias(TEST_ALIAS_STRING, TEST_OWNER_ENTITY_ID, TEST_ENTITY_ID))
                .thenReturn(expectedAlias);

        // When
        InttraLocationAlias result = repository.getAlias(TEST_ALIAS_STRING, TEST_OWNER_ENTITY_ID, TEST_ENTITY_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ID, result.getAliasId());
        assertEquals(TEST_ALIAS_STRING, result.getAlias());
        verify(mapper, times(1)).getAlias(TEST_ALIAS_STRING, TEST_OWNER_ENTITY_ID, TEST_ENTITY_ID);
    }

    @Test
    @DisplayName("getEntityId - with valid city UN code - should return entity id")
    void getEntityId_withValidCityUNCode_shouldReturnEntityId() {
        // Given
        when(mapper.getEntityId(TEST_CITY_UN_CODE)).thenReturn(TEST_ENTITY_ID_INT);

        // When
        Integer result = repository.getEntityId(TEST_CITY_UN_CODE);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ENTITY_ID_INT, result);
        verify(mapper, times(1)).getEntityId(TEST_CITY_UN_CODE);
    }

    @Test
    @DisplayName("getInttraCompanyId - with valid id - should return company id")
    void getInttraCompanyId_withValidId_shouldReturnCompanyId() {
        // Given
        when(readOnlyMapper.getInttraCompanyId(TEST_ENTITY_ID_INT)).thenReturn(TEST_INTTRA_COMPANY_ID);

        // When
        Long result = repository.getInttraCompanyId(TEST_ENTITY_ID_INT);

        // Then
        assertNotNull(result);
        assertEquals(TEST_INTTRA_COMPANY_ID, result);
        verify(readOnlyMapper, times(1)).getInttraCompanyId(TEST_ENTITY_ID_INT);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "TEST", " ", "ALIAS_123"})
    @DisplayName("isAliasExists - with various alias strings - should not throw")
    void isAliasExists_withVariousAliasStrings_shouldNotThrow(String aliasString) {
        // Given
        when(mapper.findIfAliasExists(any(), any(), any(), anyString())).thenReturn(0);

        // When & Then
        assertDoesNotThrow(() -> 
            repository.isAliasExists(TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID, aliasString)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 10})
    @DisplayName("getAliasEntity - with various alias type ids - should not throw")
    void getAliasEntity_withVariousAliasTypeIds_shouldNotThrow(int aliasTypeId) {
        // Given
        when(mapper.getAliasEntityByEntityInfo(anyInt(), any(), any(), any())).thenReturn(createTestAliasEntity());

        // When & Then
        assertDoesNotThrow(() -> 
            repository.getAliasEntity(aliasTypeId, TEST_OWNER_ENTITY_ID, TEST_OWNER_ENTITY_TYPE_ID, TEST_ENTITY_ID)
        );
    }

    // Helper methods
    private InttraLocationAlias createTestAlias() {
        return InttraLocationAlias.builder()
                .aliasId(TEST_ALIAS_ID)
                .aliasEntityId(TEST_ALIAS_ENTITY_ID)
                .alias(TEST_ALIAS_STRING)
                .deleted(BigDecimal.ZERO)
                .createdDate(new Date())
                .modifiedDate(new Date())
                .modifiedByUserId(BigDecimal.valueOf(1))
                .build();
    }

    private InttraLocationAliasEntity createTestAliasEntity() {
        return InttraLocationAliasEntity.builder()
                .aliasEntityId(TEST_ALIAS_ENTITY_ID)
                .aliasTypeId(BigDecimal.valueOf(TEST_ALIAS_TYPE_ID))
                .ownerEntityId(TEST_OWNER_ENTITY_ID)
                .ownerEntityTypeId(TEST_OWNER_ENTITY_TYPE_ID)
                .entityId(TEST_ENTITY_ID)
                .preferredAliasId(TEST_ALIAS_ID)
                .deleted(BigDecimal.ZERO)
                .createdDate(new Date())
                .createdByUserId(BigDecimal.valueOf(1))
                .modifiedDate(new Date())
                .modifiedByUserId(BigDecimal.valueOf(1))
                .build();
    }
}
