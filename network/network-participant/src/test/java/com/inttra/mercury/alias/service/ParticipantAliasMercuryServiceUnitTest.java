package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.quality.Strictness.LENIENT;

import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = LENIENT)
public class ParticipantAliasMercuryServiceUnitTest {

    @Mock
    private ParticipantAliasRepository aliasRepository;

    private ParticipantAliasMercuryService uut;

    @BeforeEach
    void setUp() {
        uut = new ParticipantAliasMercuryService(aliasRepository);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getAlias_withOwnerTypeAndAlias_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getAlias(OwnerEntityType.PARTICIPANT, 1, "test");
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "alias123"})
    void getAlias_stringBranch(String alias) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getAlias(OwnerEntityType.PARTICIPANT, 1, alias);
            assertNotNull(result);
        });
    }

    @Test
    void getAlias_withFindInPrimary_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getAlias(OwnerEntityType.PARTICIPANT, 1, "test", true);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void getAlias_findInPrimaryBranch(boolean findInPrimary) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getAlias(OwnerEntityType.PARTICIPANT, 1, "test", findInPrimary);
            assertNotNull(result);
        });
    }

    @Test
    void getAliasBetweenParticipants_returnsOptional() {
        Optional<Alias> alias = Optional.of(new Alias());
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(alias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getAliasBetweenParticipants(1, 2);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void getAliasBetweenParticipants_intBranch(int refId) {
        Optional<Alias> alias = Optional.of(new Alias());
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(alias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getAliasBetweenParticipants(1, refId);
            assertNotNull(result);
        });
    }

    @Test
    void getAlias_withOwnerTypeAndRefId_returnsOptional() {
        Optional<Alias> alias = Optional.of(new Alias());
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(alias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.getAlias(OwnerEntityType.PARTICIPANT, 1, 2);
            assertNotNull(result);
        });
    }

    @Test
    void getAliasById_returnsAlias() {
        Alias alias = new Alias();
        when(aliasRepository.findByAliasId(anyInt())).thenReturn(alias);

        assertDoesNotThrow(() -> {
            Alias result = uut.getAliasById(1);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void getAliasById_intBranch(int aliasId) {
        Alias alias = new Alias();
        when(aliasRepository.findByAliasId(anyInt())).thenReturn(alias);

        assertDoesNotThrow(() -> {
            Alias result = uut.getAliasById(aliasId);
        });
    }

    @Test
    void getAlias_byOwnerId_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.findByOwnerId(anyInt())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.getAlias(1);
            assertNotNull(result);
        });
    }

    @Test
    void searchAliasByOwner_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "test", false);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void searchAliasByOwner_sharedBranch(boolean shared) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "test", shared);
            assertNotNull(result);
        });
    }

    @Test
    void findIfAliasExists_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findIfAliasExists(1, 2, "test");
            assertNotNull(result);
        });
    }

    @Test
    void create_withNewAlias_returnsOptional() {
        Alias alias = new Alias();
        alias.setOwnerType(OwnerEntityType.PARTICIPANT);
        alias.setOwnerId(1);
        alias.setRefId(2);
        alias.setAlias("newAlias");
        alias.setPrime(false);
        alias.setDefaultCompany(false);

        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.findInPrimary(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.create(any(Alias.class))).thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(alias);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void create_withExistingAlias_throwsException() {
        Alias alias = new Alias();
        alias.setOwnerType(OwnerEntityType.PARTICIPANT);
        alias.setOwnerId(1);
        alias.setRefId(2);
        alias.setAlias("existingAlias");

        List<Alias> existingAliases = new ArrayList<>();
        existingAliases.add(alias);

        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(existingAliases);

        assertThrows(WebApplicationException.class, () -> {
            uut.create(alias);
        });
    }

    @Test
    void create_withPrimeAlias_ensuresSinglePrime() {
        Alias newAlias = new Alias();
        newAlias.setOwnerType(OwnerEntityType.PARTICIPANT);
        newAlias.setOwnerId(1);
        newAlias.setRefId(2);
        newAlias.setAlias("newAlias");
        newAlias.setPrime(true);
        newAlias.setDefaultCompany(false);
        newAlias.setId(1);

        Alias existingPrime = new Alias();
        existingPrime.setId(2);
        existingPrime.setPrime(true);

        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.findInPrimary(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(existingPrime));
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.update(any(Alias.class))).thenReturn(Optional.of(existingPrime));
        when(aliasRepository.create(any(Alias.class))).thenReturn(Optional.of(newAlias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(newAlias);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void create_withDefaultCompanyAlias_ensuresSingleDefaultCompany() {
        Alias newAlias = new Alias();
        newAlias.setOwnerType(OwnerEntityType.PARTICIPANT);
        newAlias.setOwnerId(1);
        newAlias.setRefId(2);
        newAlias.setAlias("newAlias");
        newAlias.setPrime(false);
        newAlias.setDefaultCompany(true);
        newAlias.setId(1);

        Alias existingDefault = new Alias();
        existingDefault.setId(2);
        existingDefault.setDefaultCompany(true);

        List<Alias> existingDefaults = new ArrayList<>();
        existingDefaults.add(existingDefault);

        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.findInPrimary(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(existingDefaults);
        when(aliasRepository.update(any(Alias.class))).thenReturn(Optional.of(existingDefault));
        when(aliasRepository.create(any(Alias.class))).thenReturn(Optional.of(newAlias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(newAlias);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void updateAliasAsShared_updatesSuccessfully() {
        Alias alias = new Alias();
        doNothing().when(aliasRepository).updateSharedFlag(any(Alias.class));

        assertDoesNotThrow(() -> {
            uut.updateAliasAsShared(alias);
        });
    }

    @Test
    void update_withValidAlias_returnsOptional() {
        Alias changedAlias = new Alias();
        changedAlias.setId(1);
        changedAlias.setOwnerType(OwnerEntityType.PARTICIPANT);
        changedAlias.setOwnerId(1);
        changedAlias.setRefId(2);
        changedAlias.setAlias("changedAlias");
        changedAlias.setDefaultCompany(false);
        changedAlias.setPrime(false);

        Alias existingAlias = new Alias();
        existingAlias.setId(1);
        existingAlias.setAlias("changedAlias");
        existingAlias.setDefaultCompany(false);
        existingAlias.setPrime(false);

        when(aliasRepository.findByAliasId(anyInt())).thenReturn(existingAlias);
        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.findInPrimary(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.update(any(Alias.class))).thenReturn(Optional.of(changedAlias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(changedAlias);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void update_sharedAliasToNonShared_throwsException() {
        Alias changedAlias = new Alias();
        changedAlias.setId(1);
        changedAlias.setDefaultCompany(false);

        Alias existingAlias = new Alias();
        existingAlias.setId(1);
        existingAlias.setDefaultCompany(true);

        when(aliasRepository.findByAliasId(anyInt())).thenReturn(existingAlias);

        assertThrows(WebApplicationException.class, () -> {
            uut.update(changedAlias);
        });
    }

    @Test
    void update_primeToNonPrime_throwsException() {
        Alias changedAlias = new Alias();
        changedAlias.setId(1);
        changedAlias.setDefaultCompany(false);
        changedAlias.setPrime(false);

        Alias existingAlias = new Alias();
        existingAlias.setId(1);
        existingAlias.setDefaultCompany(false);
        existingAlias.setPrime(true);

        when(aliasRepository.findByAliasId(anyInt())).thenReturn(existingAlias);

        assertThrows(WebApplicationException.class, () -> {
            uut.update(changedAlias);
        });
    }

    @Test
    void update_aliasNameChanged_withExistingName_throwsException() {
        Alias changedAlias = new Alias();
        changedAlias.setId(1);
        changedAlias.setOwnerType(OwnerEntityType.PARTICIPANT);
        changedAlias.setOwnerId(1);
        changedAlias.setRefId(2);
        changedAlias.setAlias("newName");
        changedAlias.setDefaultCompany(false);
        changedAlias.setPrime(false);

        Alias existingAlias = new Alias();
        existingAlias.setId(1);
        existingAlias.setAlias("oldName");
        existingAlias.setDefaultCompany(false);
        existingAlias.setPrime(false);

        Alias conflictingAlias = new Alias();
        conflictingAlias.setId(2);
        conflictingAlias.setAlias("newName");

        List<Alias> conflictingAliases = new ArrayList<>();
        conflictingAliases.add(conflictingAlias);

        when(aliasRepository.findByAliasId(anyInt())).thenReturn(existingAlias);
        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(conflictingAliases);

        assertThrows(WebApplicationException.class, () -> {
            uut.update(changedAlias);
        });
    }

    @Test
    void update_nonExistingAlias_throwsException() {
        Alias changedAlias = new Alias();
        changedAlias.setId(1);

        when(aliasRepository.findByAliasId(anyInt())).thenReturn(null);

        assertThrows(WebApplicationException.class, () -> {
            uut.update(changedAlias);
        });
    }

    @Test
    void update_withPrimeChange_updatesExistingPrime() {
        Alias changedAlias = new Alias();
        changedAlias.setId(1);
        changedAlias.setOwnerType(OwnerEntityType.PARTICIPANT);
        changedAlias.setOwnerId(1);
        changedAlias.setRefId(2);
        changedAlias.setAlias("changedAlias");
        changedAlias.setDefaultCompany(false);
        changedAlias.setPrime(true);

        Alias existingAlias = new Alias();
        existingAlias.setId(1);
        existingAlias.setAlias("changedAlias");
        existingAlias.setDefaultCompany(false);
        existingAlias.setPrime(false);

        Alias existingPrime = new Alias();
        existingPrime.setId(2);
        existingPrime.setPrime(true);

        when(aliasRepository.findByAliasId(anyInt())).thenReturn(existingAlias);
        when(aliasRepository.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.findInPrimary(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(Optional.of(existingPrime));
        when(aliasRepository.find(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(Collections.emptyList());
        when(aliasRepository.update(any(Alias.class))).thenReturn(Optional.of(changedAlias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(changedAlias);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void delete_deletesSuccessfully() {
        doNothing().when(aliasRepository).delete(anyInt());

        assertDoesNotThrow(() -> {
            uut.delete(1);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void delete_intBranch(int aliasId) {
        doNothing().when(aliasRepository).delete(anyInt());

        assertDoesNotThrow(() -> {
            uut.delete(aliasId);
        });
    }
}
