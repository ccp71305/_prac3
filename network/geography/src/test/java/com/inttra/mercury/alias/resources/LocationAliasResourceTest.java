package com.inttra.mercury.alias.resources;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.resource.LocationAliasResource;
import com.inttra.mercury.alias.service.LocationAliasService;
import com.inttra.mercury.alias.service.LocationAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LocationAliasResourceTest {

    @Mock
    private LocationAliasService aliasService;

    @Mock
    private LocationAliasMercuryService locationAliasMercuryService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private LocationAliasResource resource;

    private static final int TEST_ALIAS_ID = 100;
    private static final int TEST_OWNER_ID = 200;
    private static final int TEST_LOCATION_ID = 300;
    private static final String TEST_ALIAS_STRING = "TEST_ALIAS";
    private static final int INTTRA_COMPANY_ID = 1000;
    private static final int NON_INTTRA_COMPANY_ID = 2000;

    private InttraPrincipal inttraAdminPrincipal;
    private InttraPrincipal participantUserPrincipal;
    private LocationAlias testLocationAlias;

    @BeforeEach
    void setUp() {
            // Setup INTTRA admin principal
            inttraAdminPrincipal = new InttraPrincipal();
            inttraAdminPrincipal.setCompanyId(INTTRA_COMPANY_ID);
            inttraAdminPrincipal.setNetworkParticipantId(INTTRA_COMPANY_ID);

            // Setup participant user principal
            participantUserPrincipal = new InttraPrincipal();
            participantUserPrincipal.setCompanyId(NON_INTTRA_COMPANY_ID);
            participantUserPrincipal.setNetworkParticipantId(TEST_OWNER_ID);

            // Setup test location alias
            testLocationAlias = createTestLocationAlias();
    }

    @Test
    @DisplayName("findAlias - by locationId with existing alias - should return alias")
    void findAlias_byLocationIdWithExistingAlias_shouldReturnAlias() {
            // Given
            when(locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_LOCATION_ID, false))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            LocationAlias result = resource.findAlias(TEST_LOCATION_ID, TEST_OWNER_ID, false);

            // Then
            assertNotNull(result);
            assertEquals(TEST_ALIAS_STRING, result.getAlias());
            verify(locationAliasMercuryService, times(1)).getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_LOCATION_ID, false);
    }

    @Test
    @DisplayName("findAlias - by locationId with primeOnly true - should return prime alias")
    void findAlias_byLocationIdWithPrimeOnlyTrue_shouldReturnPrimeAlias() {
            // Given
            LocationAlias primeAlias = createTestLocationAlias();
            primeAlias.setPrime(true);
            when(locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_LOCATION_ID, true))
                    .thenReturn(Optional.of(primeAlias));

            // When
            LocationAlias result = resource.findAlias(TEST_LOCATION_ID, TEST_OWNER_ID, true);

            // Then
            assertNotNull(result);
            assertEquals(true, result.isPrime());
            verify(locationAliasMercuryService, times(1)).getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_LOCATION_ID, true);
    }

    @Test
    @DisplayName("findAlias - by locationId with non-existing alias - should throw WebApplicationException")
    void findAlias_byLocationIdWithNonExistingAlias_shouldThrowWebApplicationException() {
            // Given
            when(locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_LOCATION_ID, false))
                    .thenReturn(Optional.empty());

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.findAlias(TEST_LOCATION_ID, TEST_OWNER_ID, false)
            );
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("findAlias - by alias string with existing alias - should return alias")
    void findAlias_byAliasStringWithExistingAlias_shouldReturnAlias() {
            // Given
            when(locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_ALIAS_STRING))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            LocationAlias result = resource.findAlias(TEST_ALIAS_STRING, TEST_OWNER_ID);

            // Then
            assertNotNull(result);
            assertEquals(TEST_ALIAS_STRING, result.getAlias());
            verify(locationAliasMercuryService, times(1)).getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_ALIAS_STRING);
    }

    @Test
    @DisplayName("findAlias - by alias string with non-existing alias - should throw WebApplicationException")
    void findAlias_byAliasStringWithNonExistingAlias_shouldThrowWebApplicationException() {
            // Given
            when(locationAliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT, TEST_OWNER_ID, TEST_ALIAS_STRING))
                    .thenReturn(Optional.empty());

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.findAlias(TEST_ALIAS_STRING, TEST_OWNER_ID)
            );
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("findLocationsAlias - with INTTRA admin user - should return alias list")
    void findLocationsAlias_withInttraAdminUser_shouldReturnAliasList() {
            // Given
            List<LocationAlias> expectedAliases = Arrays.asList(testLocationAlias, createTestLocationAlias());
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(locationAliasMercuryService.getAlias(TEST_OWNER_ID)).thenReturn(expectedAliases);

            // When
            List<LocationAlias> result = resource.findLocationsAlias(securityContext, TEST_OWNER_ID);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(locationAliasMercuryService, times(1)).getAlias(TEST_OWNER_ID);
    }

    @Test
    @DisplayName("findLocationsAlias - with matching participant user - should return alias list")
    void findLocationsAlias_withMatchingParticipantUser_shouldReturnAliasList() {
            // Given
            List<LocationAlias> expectedAliases = Collections.singletonList(testLocationAlias);
            when(securityContext.getUserPrincipal()).thenReturn(participantUserPrincipal);
            when(locationAliasMercuryService.getAlias(TEST_OWNER_ID)).thenReturn(expectedAliases);

            // When
            List<LocationAlias> result = resource.findLocationsAlias(securityContext, TEST_OWNER_ID);

            // Then
            assertNotNull(result);
            assertEquals(1, result.size());
            verify(locationAliasMercuryService, times(1)).getAlias(TEST_OWNER_ID);
    }

    @Test
    @DisplayName("findLocationsAlias - with non-matching participant user - should throw WebApplicationException")
    void findLocationsAlias_withNonMatchingParticipantUser_shouldThrowWebApplicationException() {
            // Given
            InttraPrincipal differentUserPrincipal = new InttraPrincipal();
            differentUserPrincipal.setCompanyId(NON_INTTRA_COMPANY_ID);
            differentUserPrincipal.setNetworkParticipantId(999); // Different from TEST_OWNER_ID
            when(securityContext.getUserPrincipal()).thenReturn(differentUserPrincipal);

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.findLocationsAlias(securityContext, TEST_OWNER_ID)
            );
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
            verify(locationAliasMercuryService, never()).getAlias(anyInt());
    }

    @Test
    @DisplayName("addAlias - with valid alias and INTTRA admin - should create alias")
    void addAlias_withValidAliasAndInttraAdmin_shouldCreateAlias() {
            // Given
            LocationAlias newAlias = createTestLocationAlias();
            newAlias.setId(0);
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(aliasService.create(any(LocationAlias.class), any(InttraPrincipal.class)))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            LocationAlias result = resource.addAlias(securityContext, newAlias);

            // Then
            assertNotNull(result);
            assertEquals(TEST_ALIAS_ID, result.getId());
            verify(aliasService, times(1)).create(any(LocationAlias.class), any(InttraPrincipal.class));
    }

    @Test
    @DisplayName("addAlias - with valid alias and matching participant user - should create alias")
    void addAlias_withValidAliasAndMatchingParticipantUser_shouldCreateAlias() {
            // Given
            LocationAlias newAlias = createTestLocationAlias();
            newAlias.setId(0);
            when(securityContext.getUserPrincipal()).thenReturn(participantUserPrincipal);
            when(aliasService.create(any(LocationAlias.class), any(InttraPrincipal.class)))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            LocationAlias result = resource.addAlias(securityContext, newAlias);

            // Then
            assertNotNull(result);
            assertEquals(TEST_ALIAS_ID, result.getId());
            verify(aliasService, times(1)).create(any(LocationAlias.class), any(InttraPrincipal.class));
    }

    @Test
    @DisplayName("addAlias - with empty alias string - should throw WebApplicationException")
    void addAlias_withEmptyAliasString_shouldThrowWebApplicationException() {
            // Given
            LocationAlias newAlias = createTestLocationAlias();
            newAlias.setAlias("");
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.addAlias(securityContext, newAlias)
            );
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
            assertEquals(LocationAliasResource.ALIAS_EMPTY_MSG, exception.getMessage());
            verify(aliasService, never()).create(any(), any());
    }

    @Test
    @DisplayName("addAlias - with whitespace only alias - should throw WebApplicationException")
    void addAlias_withWhitespaceOnlyAlias_shouldThrowWebApplicationException() {
            // Given
            LocationAlias newAlias = createTestLocationAlias();
            newAlias.setAlias("   ");
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.addAlias(securityContext, newAlias)
            );
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
            verify(aliasService, never()).create(any(), any());
    }

    @Test
    @DisplayName("addAlias - with non-matching participant user - should throw WebApplicationException")
    void addAlias_withNonMatchingParticipantUser_shouldThrowWebApplicationException() {
            // Given
            LocationAlias newAlias = createTestLocationAlias();
            newAlias.setOwnerId(999); // Different from participantUserPrincipal's networkParticipantId
            when(securityContext.getUserPrincipal()).thenReturn(participantUserPrincipal);

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.addAlias(securityContext, newAlias)
            );
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
            verify(aliasService, never()).create(any(), any());
    }

    @Test
    @DisplayName("addAlias - when service fails to create - should throw WebApplicationException")
    void addAlias_whenServiceFailsToCreate_shouldThrowWebApplicationException() {
            // Given
            LocationAlias newAlias = createTestLocationAlias();
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(aliasService.create(any(LocationAlias.class), any(InttraPrincipal.class)))
                    .thenReturn(Optional.empty());

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.addAlias(securityContext, newAlias)
            );
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateAlias - with valid alias and INTTRA admin - should update alias")
    void updateAlias_withValidAliasAndInttraAdmin_shouldUpdateAlias() {
            // Given
            LocationAlias changedAlias = createTestLocationAlias();
            changedAlias.setAlias("UPDATED_ALIAS");
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(aliasService.update(eq(TEST_ALIAS_ID), any(LocationAlias.class), any(InttraPrincipal.class)))
                    .thenReturn(Optional.of(changedAlias));

            // When
            LocationAlias result = resource.updateAlias(securityContext, changedAlias, TEST_ALIAS_ID);

            // Then
            assertNotNull(result);
            assertEquals("UPDATED_ALIAS", result.getAlias());
            verify(aliasService, times(1)).update(eq(TEST_ALIAS_ID), any(LocationAlias.class), any(InttraPrincipal.class));
    }

    @Test
    @DisplayName("updateAlias - with empty alias string - should throw WebApplicationException")
    void updateAlias_withEmptyAliasString_shouldThrowWebApplicationException() {
            // Given
            LocationAlias changedAlias = createTestLocationAlias();
            changedAlias.setAlias("");
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.updateAlias(securityContext, changedAlias, TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
            verify(aliasService, never()).update(anyInt(), any(), any());
    }

    @Test
    @DisplayName("updateAlias - with non-matching participant user - should throw WebApplicationException")
    void updateAlias_withNonMatchingParticipantUser_shouldThrowWebApplicationException() {
            // Given
            LocationAlias changedAlias = createTestLocationAlias();
            changedAlias.setOwnerId(999);
            when(securityContext.getUserPrincipal()).thenReturn(participantUserPrincipal);

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.updateAlias(securityContext, changedAlias, TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
            verify(aliasService, never()).update(anyInt(), any(), any());
    }

    @Test
    @DisplayName("updateAlias - when service fails to update - should throw WebApplicationException")
    void updateAlias_whenServiceFailsToUpdate_shouldThrowWebApplicationException() {
            // Given
            LocationAlias changedAlias = createTestLocationAlias();
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(aliasService.update(eq(TEST_ALIAS_ID), any(LocationAlias.class), any(InttraPrincipal.class)))
                    .thenReturn(Optional.empty());

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.updateAlias(securityContext, changedAlias, TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("deleteAlias - with INTTRA admin user - should delete alias")
    void deleteAlias_withInttraAdminUser_shouldDeleteAlias() {
            // Given
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            assertDoesNotThrow(() -> resource.deleteAlias(securityContext, TEST_ALIAS_ID));

            // Then
            verify(aliasService, times(1)).delete(any(LocationAlias.class), any(InttraPrincipal.class));
    }

    @Test
    @DisplayName("deleteAlias - with matching participant user and non-default location - should delete alias")
    void deleteAlias_withMatchingParticipantUserAndNonDefaultLocation_shouldDeleteAlias() {
            // Given
            testLocationAlias.setDefaultLocation(false);
            when(securityContext.getUserPrincipal()).thenReturn(participantUserPrincipal);
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            assertDoesNotThrow(() -> resource.deleteAlias(securityContext, TEST_ALIAS_ID));

            // Then
            verify(aliasService, times(1)).delete(any(LocationAlias.class), any(InttraPrincipal.class));
    }

    @Test
    @DisplayName("deleteAlias - with non-matching participant user - should throw WebApplicationException")
    void deleteAlias_withNonMatchingParticipantUser_shouldThrowWebApplicationException() {
            // Given
            InttraPrincipal differentUserPrincipal = new InttraPrincipal();
            differentUserPrincipal.setCompanyId(NON_INTTRA_COMPANY_ID);
            differentUserPrincipal.setNetworkParticipantId(999);

            testLocationAlias.setDefaultLocation(false);
            when(securityContext.getUserPrincipal()).thenReturn(differentUserPrincipal);
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.of(testLocationAlias));

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.deleteAlias(securityContext, TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), exception.getResponse().getStatus());
            verify(aliasService, never()).delete(any(), any());
    }

    @Test
    @DisplayName("deleteAlias - with default location and non-INTTRA user - should throw WebApplicationException")
    void deleteAlias_withDefaultLocationAndNonInttraUser_shouldThrowWebApplicationException() {
            // Given
            testLocationAlias.setDefaultLocation(true);
            when(securityContext.getUserPrincipal()).thenReturn(participantUserPrincipal);
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.of(testLocationAlias));

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.deleteAlias(securityContext, TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
            assertEquals(LocationAliasResource.SHARED_ALIAS_DELETE_MSG, exception.getMessage());
            verify(aliasService, never()).delete(any(), any());
    }

    @Test
    @DisplayName("deleteAlias - with non-existing alias - should throw WebApplicationException")
    void deleteAlias_withNonExistingAlias_shouldThrowWebApplicationException() {
            // Given
            when(securityContext.getUserPrincipal()).thenReturn(inttraAdminPrincipal);
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.empty());

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.deleteAlias(securityContext, TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
            verify(aliasService, never()).delete(any(), any());
    }

    @Test
    @DisplayName("findAliasById - with existing alias - should return alias")
    void findAliasById_withExistingAlias_shouldReturnAlias() {
            // Given
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.of(testLocationAlias));

            // When
            LocationAlias result = resource.findAliasById(TEST_ALIAS_ID);

            // Then
            assertNotNull(result);
            assertEquals(TEST_ALIAS_ID, result.getId());
            verify(locationAliasMercuryService, times(1)).getAliasById(TEST_ALIAS_ID);
    }

    @Test
    @DisplayName("findAliasById - with non-existing alias - should throw WebApplicationException")
    void findAliasById_withNonExistingAlias_shouldThrowWebApplicationException() {
            // Given
            when(locationAliasMercuryService.getAliasById(TEST_ALIAS_ID))
                    .thenReturn(Optional.empty());

            // When & Then
            WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                    resource.findAliasById(TEST_ALIAS_ID)
            );
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("findAlias - by locationId with various primeOnly values - should not throw")
    void findAlias_byLocationIdWithVariousPrimeOnlyValues_shouldNotThrow(boolean primeOnly) {
            // Given
            when(locationAliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyInt(), anyBoolean()))
                    .thenReturn(Optional.of(testLocationAlias));

            // When & Then
            assertDoesNotThrow(() -> resource.findAlias(TEST_LOCATION_ID, TEST_OWNER_ID, primeOnly));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ALIAS1", "TEST_LOC", "NYC", "LOCATION_ALIAS_123"})
    @DisplayName("findAlias - by various alias strings - should not throw")
    void findAlias_byVariousAliasStrings_shouldNotThrow(String aliasString) {
            // Given
            when(locationAliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyString()))
                    .thenReturn(Optional.of(testLocationAlias));

            // When & Then
            assertDoesNotThrow(() -> resource.findAlias(aliasString, TEST_OWNER_ID));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1000})
    @DisplayName("findAliasById - with various alias ids - should not throw")
    void findAliasById_withVariousAliasIds_shouldNotThrow(int aliasId) {
            // Given
            when(locationAliasMercuryService.getAliasById(anyInt()))
                    .thenReturn(Optional.of(testLocationAlias));

            // When & Then
            assertDoesNotThrow(() -> resource.findAliasById(aliasId));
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
        alias.setLastModifiedBy("TestUser");
        return alias;
    }
}
