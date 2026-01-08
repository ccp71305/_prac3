package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.quality.Strictness.LENIENT;

import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = LENIENT)
public class ParticipantAliasServiceUnitTest {

    @Mock
    private ParticipantAliasMercuryService aliasMercuryService;

    @Mock
    private ParticipantAliasInttraService aliasInttraService;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private ParticipantAliasService uut;

    @BeforeEach
    void setUp() {
        uut = new ParticipantAliasService(aliasMercuryService, aliasInttraService, auditTrailService);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void create_withValidAlias_returnsOptional() {
        Alias newAlias = new Alias();
        newAlias.setAlias("testAlias");

        Alias createdAlias = new Alias();

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.create(any(Alias.class))).thenReturn(Optional.of(createdAlias));
        when(aliasInttraService.create(any(Alias.class), any(BigDecimal.class))).thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(newAlias, inttraPrincipal);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void create_withNullLegacyId_usesId() {
        Alias newAlias = new Alias();
        newAlias.setAlias("testAlias");

        Alias createdAlias = new Alias();

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(null);
        when(inttraPrincipal.getId()).thenReturn("456");
        when(aliasMercuryService.create(any(Alias.class))).thenReturn(Optional.of(createdAlias));
        when(aliasInttraService.create(any(Alias.class), any(BigDecimal.class))).thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(newAlias, inttraPrincipal);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void create_emptyOptional_returnsEmpty() {
        Alias newAlias = new Alias();
        newAlias.setAlias("testAlias");

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.create(any(Alias.class))).thenReturn(Optional.empty());
        when(aliasInttraService.create(any(Alias.class), any(BigDecimal.class))).thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(newAlias, inttraPrincipal);
            assertFalse(result.isPresent());
        });
    }

    @Test
    void update_withValidAlias_returnsOptional() {
        Alias oldAlias = new Alias();
        oldAlias.setId(1);
        oldAlias.setAlias("oldAlias");

        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");

        Alias updatedAlias = new Alias();
        updatedAlias.setId(1);

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(oldAlias);
        when(aliasMercuryService.update(any(Alias.class))).thenReturn(Optional.of(updatedAlias));
        when(aliasInttraService.update(any(Alias.class), any(Alias.class), any(BigDecimal.class)))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(1, changedAlias, inttraPrincipal);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void update_withNullOldAlias_returnsOptional() {
        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");

        Alias updatedAlias = new Alias();
        updatedAlias.setId(1);

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(null);
        when(aliasMercuryService.update(any(Alias.class))).thenReturn(Optional.of(updatedAlias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(1, changedAlias, inttraPrincipal);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void update_emptyOptional_returnsEmpty() {
        Alias oldAlias = new Alias();
        oldAlias.setId(1);
        oldAlias.setAlias("oldAlias");

        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(oldAlias);
        when(aliasMercuryService.update(any(Alias.class))).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(1, changedAlias, inttraPrincipal);
            assertFalse(result.isPresent());
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void update_intBranch(int aliasId) {
        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");

        Alias updatedAlias = new Alias();

        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(null);
        when(aliasMercuryService.update(any(Alias.class))).thenReturn(Optional.of(updatedAlias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(aliasId, changedAlias, inttraPrincipal);
        });
    }

    @Test
    void delete_withValidAlias_deletesSuccessfully() {
        Alias alias = new Alias();
        alias.setId(1);
        alias.setAlias("testAlias");

        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(alias);
        doNothing().when(aliasMercuryService).delete(anyInt());
        doNothing().when(aliasInttraService).delete(any(Alias.class), any(BigDecimal.class));
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        assertDoesNotThrow(() -> {
            uut.delete(alias, inttraPrincipal);
        });
    }

    @Test
    void delete_withNullBeforeDelete_throwsNullPointer() {
        Alias alias = new Alias();
        alias.setId(1);
        alias.setAlias("testAlias");

        when(inttraPrincipal.getLegacyId()).thenReturn(123);
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(null);
        doNothing().when(aliasMercuryService).delete(anyInt());
        doNothing().when(aliasInttraService).delete(any(Alias.class), any(BigDecimal.class));

        assertThrows(NullPointerException.class, () -> {
            uut.delete(alias, inttraPrincipal);
        });
    }

    @Test
    void getParticipantAlias_withPrimeOnly_filtersPrime() {
        Alias alias = new Alias();
        alias.setPrime(true);

        when(aliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getParticipantAlias(1, 2, true);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void getParticipantAlias_withPrimeOnlyFalse_returnsAlias() {
        Alias alias = new Alias();
        alias.setPrime(false);

        when(aliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getParticipantAlias(1, 2, false);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void getParticipantAlias_withPrimeOnlyButNonPrime_returnsEmpty() {
        Alias alias = new Alias();
        alias.setPrime(false);

        when(aliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getParticipantAlias(1, 2, true);
            assertFalse(result.isPresent());
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void getParticipantAlias_primeOnlyBranch(boolean primeOnly) {
        Alias alias = new Alias();
        alias.setPrime(primeOnly);

        when(aliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getParticipantAlias(1, 2, primeOnly);
        });
    }

    @Test
    void getParticipantAlias_withAlias_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getParticipantAlias(1, "test");
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "alias123"})
    void getParticipantAlias_stringBranch(String alias) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasMercuryService.getAlias(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getParticipantAlias(1, alias);
            assertNotNull(result);
        });
    }

    @Test
    void searchAliasByOwner_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasMercuryService.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(1, "test", false);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void searchAliasByOwner_sharedBranch(boolean shared) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasMercuryService.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(1, "test", shared);
            assertNotNull(result);
        });
    }

    @Test
    void getParticipantAliasByOwner_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasMercuryService.getAlias(anyInt())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getParticipantAliasByOwner(1);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void getParticipantAliasByOwner_intBranch(int ownerId) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasMercuryService.getAlias(anyInt())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getParticipantAliasByOwner(ownerId);
            assertNotNull(result);
        });
    }

    @Test
    void getAliasById_returnsAlias() {
        Alias alias = new Alias();
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(alias);

        assertDoesNotThrow(() -> {
            Alias result = uut.getAliasById(1);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void getAliasById_intBranch(int aliasId) {
        Alias alias = new Alias();
        when(aliasMercuryService.getAliasById(anyInt())).thenReturn(alias);

        assertDoesNotThrow(() -> {
            Alias result = uut.getAliasById(aliasId);
        });
    }
}
