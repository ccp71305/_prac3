package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.LocationAliasRepository;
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

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("LocationAliasMercuryService - Unit Tests")
class LocationAliasMercuryServiceUnitTest {

    @Mock
    private LocationAliasRepository aliasRepository;

    @InjectMocks
    private LocationAliasMercuryService service;

    private static final int TEST_ALIAS_ID = 100;
    private static final int TEST_OWNER_ID = 200;
    private static final int TEST_REF_ID = 300;
    private static final String TEST_ALIAS_STRING = "TEST_ALIAS";
    private static final OwnerEntityType TEST_OWNER_TYPE = OwnerEntityType.PARTICIPANT;

    private LocationAlias testAlias;

    @BeforeEach
    void setUp() {
        testAlias = createTestLocationAlias();
    }

    // ========== update() method tests ==========

    @Test
    @DisplayName("update - with valid alias - should update successfully")
    void update_withValidAlias_shouldUpdateSuccessfully() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setAlias("UPDATED_ALIAS");

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));
        when(aliasRepository.update(updatedAlias)).thenReturn(Optional.of(updatedAlias));

        // When
        Optional<LocationAlias> result = service.update(updatedAlias);

        // Then
        assertTrue(result.isPresent());
        assertEquals("UPDATED_ALIAS", result.get().getAlias());
        verify(aliasRepository, times(1)).findByAliasId(TEST_ALIAS_ID);
        verify(aliasRepository, times(1)).update(updatedAlias);
    }

    @Test
    @DisplayName("update - with non-existing alias - should throw WebApplicationException")
    void update_withNonExistingAlias_shouldThrowWebApplicationException() {
        // Given
        LocationAlias updatedAlias = createTestLocationAlias();
        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                service.update(updatedAlias)
        );
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(LocationAliasMercuryService.ALIAS_NOT_FOUND, exception.getMessage());
        verify(aliasRepository, never()).update(any());
    }

    @Test
    @DisplayName("update - removing default flag from default location - should throw WebApplicationException")
    void update_removingDefaultFlagFromDefaultLocation_shouldThrowWebApplicationException() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        existingAlias.setDefaultLocation(true);

        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setDefaultLocation(false);

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                service.update(updatedAlias)
        );
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(LocationAliasMercuryService.SHARED_ALIAS_UPDATE_MSG, exception.getMessage());
        verify(aliasRepository, never()).update(any());
    }

    @Test
    @DisplayName("update - removing prime flag from prime alias - should throw WebApplicationException")
    void update_removingPrimeFlagFromPrimeAlias_shouldThrowWebApplicationException() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        existingAlias.setPrime(true);

        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setPrime(false);

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                service.update(updatedAlias)
        );
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(LocationAliasMercuryService.ALIAS_PRIME_UPDATE_MSG, exception.getMessage());
        verify(aliasRepository, never()).update(any());
    }

    @Test
    @DisplayName("update - changing alias name to existing alias - should throw WebApplicationException")
    void update_changingAliasNameToExistingAlias_shouldThrowWebApplicationException() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        existingAlias.setAlias("OLD_ALIAS");

        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setAlias("NEW_ALIAS");

        LocationAlias conflictingAlias = createTestLocationAlias();
        conflictingAlias.setId(999); // Different ID
        conflictingAlias.setAlias("NEW_ALIAS");

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));
        when(aliasRepository.findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, "NEW_ALIAS"))
                .thenReturn(Collections.singletonList(conflictingAlias));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                service.update(updatedAlias)
        );
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(LocationAliasMercuryService.UPDATE_ALIAS_EXISTS_MSG, exception.getMessage());
        verify(aliasRepository, never()).update(any());
    }

    @Test
    @DisplayName("update - changing alias name with no conflicts - should update successfully")
    void update_changingAliasNameWithNoConflicts_shouldUpdateSuccessfully() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        existingAlias.setAlias("OLD_ALIAS");

        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setAlias("NEW_ALIAS");

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));
        when(aliasRepository.findIfAliasExists(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, "NEW_ALIAS"))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.update(updatedAlias)).thenReturn(Optional.of(updatedAlias));

        // When
        Optional<LocationAlias> result = service.update(updatedAlias);

        // Then
        assertTrue(result.isPresent());
        assertEquals("NEW_ALIAS", result.get().getAlias());
        verify(aliasRepository, times(1)).update(updatedAlias);
    }

    @Test
    @DisplayName("update - changing to prime flag - should remove prime from existing")
    void update_changingToPrimeFlag_shouldRemovePrimeFromExisting() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        existingAlias.setPrime(false);

        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setPrime(true);

        LocationAlias currentPrimeAlias = createTestLocationAlias();
        currentPrimeAlias.setId(999);
        currentPrimeAlias.setPrime(true);

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(Optional.of(currentPrimeAlias));
        when(aliasRepository.update(any(LocationAlias.class))).thenReturn(Optional.of(updatedAlias));

        // When
        Optional<LocationAlias> result = service.update(updatedAlias);

        // Then
        assertTrue(result.isPresent());
        verify(aliasRepository, times(2)).update(any(LocationAlias.class)); // Once for removing old prime, once for updating
    }

    @Test
    @DisplayName("update - changing to default flag - should remove default from existing")
    void update_changingToDefaultFlag_shouldRemoveDefaultFromExisting() {
        // Given
        LocationAlias existingAlias = createTestLocationAlias();
        existingAlias.setDefaultLocation(false);

        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setDefaultLocation(true);

        LocationAlias currentDefaultAlias = createTestLocationAlias();
        currentDefaultAlias.setId(999);
        currentDefaultAlias.setDefaultLocation(true);

        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(existingAlias));
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(Optional.of(currentDefaultAlias));
        when(aliasRepository.update(any(LocationAlias.class))).thenReturn(Optional.of(updatedAlias));

        // When
        Optional<LocationAlias> result = service.update(updatedAlias);

        // Then
        assertTrue(result.isPresent());
        verify(aliasRepository, times(2)).update(any(LocationAlias.class)); // Once for removing old default, once for updating
    }

    // ========== getAlias(OwnerEntityType, int, String) method tests ==========

    @Test
    @DisplayName("getAlias - by owner and alias string with existing alias - should return alias")
    void getAlias_byOwnerAndAliasStringWithExistingAlias_shouldReturnAlias() {
        // Given
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(Optional.of(testAlias));

        // When
        Optional<LocationAlias> result = service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_STRING, result.get().getAlias());
        verify(aliasRepository, times(1)).find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("getAlias - by owner and alias string with non-existing alias - should return empty")
    void getAlias_byOwnerAndAliasStringWithNonExistingAlias_shouldReturnEmpty() {
        // Given
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING))
                .thenReturn(Optional.empty());

        // When
        Optional<LocationAlias> result = service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);

        // Then
        assertFalse(result.isPresent());
        verify(aliasRepository, times(1)).find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    // ========== getAlias(OwnerEntityType, int, int, boolean) method tests ==========

    @Test
    @DisplayName("getAlias - by refId with primeOnly false - should return alias")
    void getAlias_byRefIdWithPrimeOnlyFalse_shouldReturnAlias() {
        // Given
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(Optional.of(testAlias));

        // When
        Optional<LocationAlias> result = service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, false);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        verify(aliasRepository, times(1)).find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);
    }

    @Test
    @DisplayName("getAlias - by refId with primeOnly true and prime alias - should return alias")
    void getAlias_byRefIdWithPrimeOnlyTrueAndPrimeAlias_shouldReturnAlias() {
        // Given
        testAlias.setPrime(true);
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(Optional.of(testAlias));

        // When
        Optional<LocationAlias> result = service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, true);

        // Then
        assertTrue(result.isPresent());
        assertTrue(result.get().isPrime());
        verify(aliasRepository, times(1)).find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);
    }

    @Test
    @DisplayName("getAlias - by refId with primeOnly true and non-prime alias - should return empty")
    void getAlias_byRefIdWithPrimeOnlyTrueAndNonPrimeAlias_shouldReturnEmpty() {
        // Given
        testAlias.setPrime(false);
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(Optional.of(testAlias));

        // When
        Optional<LocationAlias> result = service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, true);

        // Then
        assertFalse(result.isPresent());
        verify(aliasRepository, times(1)).find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);
    }

    @Test
    @DisplayName("getAlias - by refId with non-existing alias - should return empty")
    void getAlias_byRefIdWithNonExistingAlias_shouldReturnEmpty() {
        // Given
        when(aliasRepository.find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID))
                .thenReturn(Optional.empty());

        // When
        Optional<LocationAlias> result = service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, false);

        // Then
        assertFalse(result.isPresent());
        verify(aliasRepository, times(1)).find(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID);
    }

    // ========== getAlias(int) method tests ==========

    @Test
    @DisplayName("getAlias - by ownerId with existing aliases - should return list")
    void getAlias_byOwnerIdWithExistingAliases_shouldReturnList() {
        // Given
        List<LocationAlias> expectedAliases = Arrays.asList(testAlias, createTestLocationAlias());
        when(aliasRepository.findByOwnerId(TEST_OWNER_ID)).thenReturn(expectedAliases);

        // When
        List<LocationAlias> result = service.getAlias(TEST_OWNER_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(aliasRepository, times(1)).findByOwnerId(TEST_OWNER_ID);
    }

    @Test
    @DisplayName("getAlias - by ownerId with no aliases - should return empty list")
    void getAlias_byOwnerIdWithNoAliases_shouldReturnEmptyList() {
        // Given
        when(aliasRepository.findByOwnerId(TEST_OWNER_ID)).thenReturn(Collections.emptyList());

        // When
        List<LocationAlias> result = service.getAlias(TEST_OWNER_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(aliasRepository, times(1)).findByOwnerId(TEST_OWNER_ID);
    }

    // ========== getAliasById(int) method tests ==========

    @Test
    @DisplayName("getAliasById - with existing alias - should return Optional with alias")
    void getAliasById_withExistingAlias_shouldReturnOptionalWithAlias() {
        // Given
        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.of(testAlias));

        // When
        Optional<LocationAlias> result = service.getAliasById(TEST_ALIAS_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        verify(aliasRepository, times(1)).findByAliasId(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("getAliasById - with non-existing alias - should return empty Optional")
    void getAliasById_withNonExistingAlias_shouldReturnEmptyOptional() {
        // Given
        when(aliasRepository.findByAliasId(TEST_ALIAS_ID)).thenReturn(Optional.empty());

        // When
        Optional<LocationAlias> result = service.getAliasById(TEST_ALIAS_ID);

        // Then
        assertFalse(result.isPresent());
        verify(aliasRepository, times(1)).findByAliasId(TEST_ALIAS_ID);
    }

    // ========== getAliasByIdForAudit(int) method tests ==========

    @Test
    @DisplayName("getAliasByIdForAudit - with existing alias - should return alias")
    void getAliasByIdForAudit_withExistingAlias_shouldReturnAlias() {
        // Given
        when(aliasRepository.findByAliasIdForAudit(TEST_ALIAS_ID)).thenReturn(testAlias);

        // When
        LocationAlias result = service.getAliasByIdForAudit(TEST_ALIAS_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_ALIAS_ID, result.getId());
        verify(aliasRepository, times(1)).findByAliasIdForAudit(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("getAliasByIdForAudit - with non-existing alias - should return null")
    void getAliasByIdForAudit_withNonExistingAlias_shouldReturnNull() {
        // Given
        when(aliasRepository.findByAliasIdForAudit(TEST_ALIAS_ID)).thenReturn(null);

        // When
        LocationAlias result = service.getAliasByIdForAudit(TEST_ALIAS_ID);

        // Then
        assertNull(result);
        verify(aliasRepository, times(1)).findByAliasIdForAudit(TEST_ALIAS_ID);
    }

    // ========== Parameterized tests ==========

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("getAlias - by refId with various primeOnly values - should not throw")
    void getAlias_byRefIdWithVariousPrimeOnlyValues_shouldNotThrow(boolean primeOnly) {
        // Given
        testAlias.setPrime(true);
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(testAlias));

        // When & Then
        assertDoesNotThrow(() -> service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, TEST_REF_ID, primeOnly));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ALIAS1", "TEST_LOC", "NYC", "LOCATION_ALIAS_123"})
    @DisplayName("getAlias - with various alias strings - should not throw")
    void getAlias_withVariousAliasStrings_shouldNotThrow(String aliasString) {
        // Given
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(Optional.of(testAlias));

        // When & Then
        assertDoesNotThrow(() -> service.getAlias(TEST_OWNER_TYPE, TEST_OWNER_ID, aliasString));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1000})
    @DisplayName("getAlias - by ownerId with various ids - should not throw")
    void getAlias_byOwnerIdWithVariousIds_shouldNotThrow(int ownerId) {
        // Given
        when(aliasRepository.findByOwnerId(anyInt()))
                .thenReturn(Collections.singletonList(testAlias));

        // When & Then
        assertDoesNotThrow(() -> service.getAlias(ownerId));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1000})
    @DisplayName("getAliasById - with various alias ids - should not throw")
    void getAliasById_withVariousAliasIds_shouldNotThrow(int aliasId) {
        // Given
        when(aliasRepository.findByAliasId(anyInt()))
                .thenReturn(Optional.of(testAlias));

        // When & Then
        assertDoesNotThrow(() -> service.getAliasById(aliasId));
    }

    // Helper methods
    private LocationAlias createTestLocationAlias() {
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
