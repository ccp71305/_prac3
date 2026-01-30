package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("LocationAliasService - Unit Tests")
class LocationAliasServiceUnitTest {

    @Mock
    private LocationAliasMercuryService aliasMercuryService;

    @Mock
    private LocationAliasInttraService aliasInttraService;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private InttraPrincipal testPrincipal;

    @InjectMocks
    private LocationAliasService locationAliasService;

    private static final int TEST_ALIAS_ID = 100;
    private static final int TEST_OWNER_ID = 200;
    private static final int TEST_LOCATION_ID = 300;
    private static final String TEST_ALIAS_STRING = "TEST_ALIAS";
    private static final String TEST_USER_FULL_NAME = "Test User";
    private static final String TEST_USER_ID = "12345";
    private static final Integer TEST_LEGACY_ID = 98765;

    private LocationAlias testLocationAlias;

    @BeforeEach
    void setUp() {
        // Setup test principal mocking
        when(testPrincipal.getId()).thenReturn(TEST_USER_ID);
        when(testPrincipal.getLegacyId()).thenReturn(TEST_LEGACY_ID);
        when(testPrincipal.calcFullName()).thenReturn(TEST_USER_FULL_NAME);

        // Setup test location alias
        testLocationAlias = createTestLocationAlias();
    }

    @Test
    @DisplayName("create - with valid alias - should create in both Mercury and Inttra services")
    void create_withValidAlias_shouldCreateInBothServices() {
        // Given
        LocationAlias newAlias = createTestLocationAlias();
        newAlias.setId(0);
        LocationAlias createdAlias = createTestLocationAlias();
        
        when(aliasMercuryService.create(any(LocationAlias.class))).thenReturn(Optional.of(createdAlias));

        // When
        Optional<LocationAlias> result = locationAliasService.create(newAlias, testPrincipal);

        // Then
        assertTrue(result.isPresent());
        assertEquals(TEST_ALIAS_ID, result.get().getId());
        assertEquals(TEST_USER_FULL_NAME, newAlias.getLastModifiedBy());
        
        verify(aliasMercuryService, times(1)).create(any(LocationAlias.class));
        verify(aliasInttraService, times(1)).create(eq(newAlias), eq(BigDecimal.valueOf(TEST_LEGACY_ID)));
    }

    @Test
    @DisplayName("create - with principal without legacy ID - should use regular ID")
    void create_withPrincipalWithoutLegacyId_shouldUseRegularId() {
        // Given
        when(testPrincipal.getLegacyId()).thenReturn(null);
        LocationAlias newAlias = createTestLocationAlias();
        newAlias.setId(0);
        
        when(aliasMercuryService.create(any(LocationAlias.class))).thenReturn(Optional.of(testLocationAlias));

        // When
        locationAliasService.create(newAlias, testPrincipal);

        // Then
        ArgumentCaptor<BigDecimal> userIdCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(aliasInttraService).create(any(LocationAlias.class), userIdCaptor.capture());
        assertEquals(new BigDecimal(Integer.parseInt(TEST_USER_ID)), userIdCaptor.getValue());
    }

    @Test
    @DisplayName("create - when Mercury service returns empty - should return empty")
    void create_whenMercuryServiceReturnsEmpty_shouldReturnEmpty() {
        // Given
        LocationAlias newAlias = createTestLocationAlias();
        when(aliasMercuryService.create(any(LocationAlias.class))).thenReturn(Optional.empty());

        // When
        Optional<LocationAlias> result = locationAliasService.create(newAlias, testPrincipal);

        // Then
        assertTrue(result.isEmpty());
        verify(aliasInttraService, times(1)).create(any(LocationAlias.class), any(BigDecimal.class));
    }

    @Test
    @DisplayName("create - should set last modified by from principal full name")
    void create_shouldSetLastModifiedByFromPrincipalFullName() {
        // Given
        LocationAlias newAlias = createTestLocationAlias();
        newAlias.setLastModifiedBy(null);
        
        when(aliasMercuryService.create(any(LocationAlias.class))).thenReturn(Optional.of(testLocationAlias));

        // When
        locationAliasService.create(newAlias, testPrincipal);

        // Then
        assertEquals(TEST_USER_FULL_NAME, newAlias.getLastModifiedBy());
    }

    @Test
    @DisplayName("update - with valid alias - should update in both Mercury and Inttra services")
    void update_withValidAlias_shouldUpdateInBothServices() {
        // Given
        LocationAlias changedAlias = createTestLocationAlias();
        changedAlias.setAlias("UPDATED_ALIAS");
        LocationAlias updatedAlias = createTestLocationAlias();
        updatedAlias.setAlias("UPDATED_ALIAS");
        
        when(aliasMercuryService.getAliasById(TEST_ALIAS_ID)).thenReturn(Optional.of(testLocationAlias));
        when(aliasMercuryService.update(any(LocationAlias.class))).thenReturn(Optional.of(updatedAlias));

        // When
        Optional<LocationAlias> result = locationAliasService.update(TEST_ALIAS_ID, changedAlias, testPrincipal);

        // Then
        assertTrue(result.isPresent());
        assertEquals("UPDATED_ALIAS", result.get().getAlias());
        assertEquals(TEST_ALIAS_ID, changedAlias.getId());
        assertEquals(TEST_USER_FULL_NAME, changedAlias.getLastModifiedBy());
        
        verify(aliasMercuryService, times(1)).getAliasById(TEST_ALIAS_ID);
        verify(aliasMercuryService, times(1)).update(changedAlias);
        verify(aliasInttraService, times(1)).update(eq(testLocationAlias), eq(updatedAlias), eq(BigDecimal.valueOf(TEST_LEGACY_ID)));
    }

    @Test
    @DisplayName("update - when old alias not found - should not update Inttra service")
    void update_whenOldAliasNotFound_shouldNotUpdateInttraService() {
        // Given
        LocationAlias changedAlias = createTestLocationAlias();
        LocationAlias updatedAlias = createTestLocationAlias();
        
        when(aliasMercuryService.getAliasById(TEST_ALIAS_ID)).thenReturn(Optional.empty());
        when(aliasMercuryService.update(any(LocationAlias.class))).thenReturn(Optional.of(updatedAlias));

        // When
        Optional<LocationAlias> result = locationAliasService.update(TEST_ALIAS_ID, changedAlias, testPrincipal);

        // Then
        assertTrue(result.isPresent());
        verify(aliasInttraService, never()).update(any(), any(), any());
    }

    @Test
    @DisplayName("update - when Mercury update returns empty - should not update Inttra service")
    void update_whenMercuryUpdateReturnsEmpty_shouldNotUpdateInttraService() {
        // Given
        LocationAlias changedAlias = createTestLocationAlias();
        
        when(aliasMercuryService.getAliasById(TEST_ALIAS_ID)).thenReturn(Optional.of(testLocationAlias));
        when(aliasMercuryService.update(any(LocationAlias.class))).thenReturn(Optional.empty());

        // When
        Optional<LocationAlias> result = locationAliasService.update(TEST_ALIAS_ID, changedAlias, testPrincipal);

        // Then
        assertTrue(result.isEmpty());
        verify(aliasInttraService, never()).update(any(), any(), any());
    }

    @Test
    @DisplayName("update - should set alias ID before updating")
    void update_shouldSetAliasIdBeforeUpdating() {
        // Given
        LocationAlias changedAlias = createTestLocationAlias();
        changedAlias.setId(999); // Different ID
        
        when(aliasMercuryService.getAliasById(TEST_ALIAS_ID)).thenReturn(Optional.of(testLocationAlias));
        when(aliasMercuryService.update(any(LocationAlias.class))).thenReturn(Optional.of(testLocationAlias));

        // When
        locationAliasService.update(TEST_ALIAS_ID, changedAlias, testPrincipal);

        // Then
        assertEquals(TEST_ALIAS_ID, changedAlias.getId());
    }

    @Test
    @DisplayName("update - with principal without legacy ID - should use regular ID")
    void update_withPrincipalWithoutLegacyId_shouldUseRegularId() {
        // Given
        when(testPrincipal.getLegacyId()).thenReturn(null);
        LocationAlias changedAlias = createTestLocationAlias();
        
        when(aliasMercuryService.getAliasById(TEST_ALIAS_ID)).thenReturn(Optional.of(testLocationAlias));
        when(aliasMercuryService.update(any(LocationAlias.class))).thenReturn(Optional.of(testLocationAlias));

        // When
        locationAliasService.update(TEST_ALIAS_ID, changedAlias, testPrincipal);

        // Then
        ArgumentCaptor<BigDecimal> userIdCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(aliasInttraService).update(any(), any(), userIdCaptor.capture());
        assertEquals(new BigDecimal(Integer.parseInt(TEST_USER_ID)), userIdCaptor.getValue());
    }

    @Test
    @DisplayName("delete - with valid alias - should delete from both services and add audit trail")
    void delete_withValidAlias_shouldDeleteFromBothServicesAndAddAuditTrail() {
        // Given
        LocationAlias aliasToDelete = createTestLocationAlias();
        LocationAlias aliasBeforeDelete = createTestLocationAlias();
        
        when(aliasMercuryService.getAliasByIdForAudit(TEST_ALIAS_ID)).thenReturn(aliasBeforeDelete);

        // When
        locationAliasService.delete(aliasToDelete, testPrincipal);

        // Then
        verify(aliasMercuryService, times(1)).getAliasByIdForAudit(TEST_ALIAS_ID);
        verify(aliasMercuryService, times(1)).delete(TEST_ALIAS_ID);
        verify(aliasInttraService, times(1)).delete(eq(aliasToDelete), eq(BigDecimal.valueOf(TEST_LEGACY_ID)));
        verify(auditTrailService, times(1)).addAuditTrails(any());
    }

    @Test
    @DisplayName("delete - should retrieve alias before deletion for audit trail")
    void delete_shouldRetrieveAliasBeforeDeletionForAuditTrail() {
        // Given
        LocationAlias aliasToDelete = createTestLocationAlias();
        LocationAlias aliasBeforeDelete = createTestLocationAlias();
        aliasBeforeDelete.setAlias("ORIGINAL_ALIAS");
        
        when(aliasMercuryService.getAliasByIdForAudit(TEST_ALIAS_ID)).thenReturn(aliasBeforeDelete);

        // When
        locationAliasService.delete(aliasToDelete, testPrincipal);

        // Then
        verify(aliasMercuryService, times(1)).getAliasByIdForAudit(TEST_ALIAS_ID);
        verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    @DisplayName("delete - with principal without legacy ID - should use regular ID")
    void delete_withPrincipalWithoutLegacyId_shouldUseRegularId() {
        // Given
        when(testPrincipal.getLegacyId()).thenReturn(null);
        LocationAlias aliasToDelete = createTestLocationAlias();
        LocationAlias aliasBeforeDelete = createTestLocationAlias();
        
        when(aliasMercuryService.getAliasByIdForAudit(TEST_ALIAS_ID)).thenReturn(aliasBeforeDelete);

        // When
        locationAliasService.delete(aliasToDelete, testPrincipal);

        // Then
        ArgumentCaptor<BigDecimal> userIdCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(aliasInttraService).delete(any(), userIdCaptor.capture());
        assertEquals(new BigDecimal(Integer.parseInt(TEST_USER_ID)), userIdCaptor.getValue());
    }

    @Test
    @DisplayName("delete - should call services in correct order")
    void delete_shouldCallServicesInCorrectOrder() {
        // Given
        LocationAlias aliasToDelete = createTestLocationAlias();
        LocationAlias aliasBeforeDelete = createTestLocationAlias();
        
        when(aliasMercuryService.getAliasByIdForAudit(TEST_ALIAS_ID)).thenReturn(aliasBeforeDelete);

        // When
        locationAliasService.delete(aliasToDelete, testPrincipal);

        // Then
        var inOrder = org.mockito.Mockito.inOrder(aliasMercuryService, aliasInttraService, auditTrailService);
        inOrder.verify(aliasMercuryService).getAliasByIdForAudit(TEST_ALIAS_ID);
        inOrder.verify(aliasMercuryService).delete(TEST_ALIAS_ID);
        inOrder.verify(aliasInttraService).delete(any(LocationAlias.class), any(BigDecimal.class));
        inOrder.verify(auditTrailService).addAuditTrails(any());
    }

    @Test
    @DisplayName("create - with null last modified by - should set from principal")
    void create_withNullLastModifiedBy_shouldSetFromPrincipal() {
        // Given
        LocationAlias newAlias = createTestLocationAlias();
        newAlias.setLastModifiedBy(null);
        
        when(aliasMercuryService.create(any(LocationAlias.class))).thenReturn(Optional.of(testLocationAlias));

        // When
        locationAliasService.create(newAlias, testPrincipal);

        // Then
        assertNotNull(newAlias.getLastModifiedBy());
        assertEquals(TEST_USER_FULL_NAME, newAlias.getLastModifiedBy());
    }

    @Test
    @DisplayName("update - with null last modified by - should set from principal")
    void update_withNullLastModifiedBy_shouldSetFromPrincipal() {
        // Given
        LocationAlias changedAlias = createTestLocationAlias();
        changedAlias.setLastModifiedBy(null);
        
        when(aliasMercuryService.getAliasById(TEST_ALIAS_ID)).thenReturn(Optional.of(testLocationAlias));
        when(aliasMercuryService.update(any(LocationAlias.class))).thenReturn(Optional.of(testLocationAlias));

        // When
        locationAliasService.update(TEST_ALIAS_ID, changedAlias, testPrincipal);

        // Then
        assertNotNull(changedAlias.getLastModifiedBy());
        assertEquals(TEST_USER_FULL_NAME, changedAlias.getLastModifiedBy());
    }

    // Helper methods
    private LocationAlias createTestLocationAlias() {
        LocationAlias alias = new LocationAlias(
                OwnerEntityType.PARTICIPANT,
                TEST_OWNER_ID,
                TEST_LOCATION_ID,
                TEST_ALIAS_STRING,
                true,
                true,
                false,
                "Test Location"
        );
        alias.setId(TEST_ALIAS_ID);
        alias.setLastModifiedDateUtc(new Date());
        alias.setLastModifiedBy(TEST_USER_FULL_NAME);
        return alias;
    }
}
