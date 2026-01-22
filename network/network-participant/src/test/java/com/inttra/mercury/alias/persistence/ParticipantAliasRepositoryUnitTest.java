package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.quality.Strictness.LENIENT;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = LENIENT)
public class ParticipantAliasRepositoryUnitTest {

    @Mock
    private ParticipantAliasMapper mapper;

    @Mock
    private ParticipantAliasReadOnlyMapper readOnlyMapper;

    private ParticipantAliasRepository uut;

    @BeforeEach
    void setUp() {
        uut = new ParticipantAliasRepository(mapper, readOnlyMapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void find_withAliasName_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(readOnlyMapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, "test");
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void find_withAliasName_nullResult_returnsEmptyList() {
        when(readOnlyMapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(null);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, "test");
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "alias123"})
    void find_withAliasName_stringBranch(String alias) {
        List<Alias> aliasList = new ArrayList<>();
        when(readOnlyMapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, alias);
            assertNotNull(result);
        });
    }

    @Test
    void find_withAliasNameAndPrimaryFlag_findInPrimary_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(mapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, "test", true);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void find_withAliasNameAndPrimaryFlag_findInReadOnly_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(readOnlyMapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, "test", false);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void find_withAliasNameAndPrimaryFlag_booleanBranch(boolean findInPrimary) {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);
        when(readOnlyMapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, "test", findInPrimary);
            assertNotNull(result);
        });
    }

    @Test
    void find_withAliasNameInPrimary_nullResult_returnsEmptyList() {
        when(mapper.findByAliasName(any(OwnerEntityType.class), anyInt(), anyString()))
                .thenReturn(null);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, "test", true);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void find_withRefId_returnsOptional() {
        Alias alias = new Alias();
        when(readOnlyMapper.findByReferencedId(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(alias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, 2);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void find_withRefId_nullResult_returnsEmptyOptional() {
        when(readOnlyMapper.findByReferencedId(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.find(OwnerEntityType.PARTICIPANT, 1, 2);
            assertFalse(result.isPresent());
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void find_withRefId_intBranch(int refId) {
        Alias alias = new Alias();
        when(readOnlyMapper.findByReferencedId(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(alias);

        assertDoesNotThrow(() -> {
            uut.find(OwnerEntityType.PARTICIPANT, 1, refId);
        });
    }

    @Test
    void findInPrimary_withRefId_returnsOptional() {
        Alias alias = new Alias();
        when(mapper.findByReferencedId(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(alias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.findInPrimary(OwnerEntityType.PARTICIPANT, 1, 2);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void findInPrimary_withRefId_nullResult_returnsEmptyOptional() {
        when(mapper.findByReferencedId(any(OwnerEntityType.class), anyInt(), anyInt()))
                .thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.findInPrimary(OwnerEntityType.PARTICIPANT, 1, 2);
            assertFalse(result.isPresent());
        });
    }

    @Test
    void findIfAliasExists_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(mapper.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findIfAliasExists(OwnerEntityType.PARTICIPANT, 1, 2, "test");
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void findIfAliasExists_nullResult_returnsEmptyList() {
        when(mapper.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(null);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findIfAliasExists(OwnerEntityType.PARTICIPANT, 1, 2, "test");
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "existingAlias"})
    void findIfAliasExists_stringBranch(String alias) {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.findIfAliasExists(any(OwnerEntityType.class), anyInt(), anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findIfAliasExists(OwnerEntityType.PARTICIPANT, 1, 2, alias);
            assertNotNull(result);
        });
    }

    @Test
    void updateSharedFlag_updatesSuccessfully() {
        Alias alias = new Alias();

        assertDoesNotThrow(() -> {
            uut.updateSharedFlag(alias);
        });
        
        verify(mapper, times(1)).updateSharedFlag(alias);
    }

    @Test
    void findByOwnerId_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(readOnlyMapper.findByOwnerId(anyInt())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findByOwnerId(1);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void findByOwnerId_nullResult_returnsEmptyList() {
        when(readOnlyMapper.findByOwnerId(anyInt())).thenReturn(null);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findByOwnerId(1);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void findByOwnerId_intBranch(int ownerId) {
        List<Alias> aliasList = new ArrayList<>();
        when(readOnlyMapper.findByOwnerId(anyInt())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findByOwnerId(ownerId);
            assertNotNull(result);
        });
    }

    @Test
    void findByAliasId_returnsAlias() {
        Alias alias = new Alias();
        when(readOnlyMapper.findByAliasId(anyInt())).thenReturn(alias);

        assertDoesNotThrow(() -> {
            Alias result = uut.findByAliasId(1);
            assertNotNull(result);
        });
    }

    @Test
    void findByAliasId_nullResult_returnsNull() {
        when(readOnlyMapper.findByAliasId(anyInt())).thenReturn(null);

        assertDoesNotThrow(() -> {
            Alias result = uut.findByAliasId(1);
            assertNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void findByAliasId_intBranch(int aliasId) {
        Alias alias = new Alias();
        when(readOnlyMapper.findByAliasId(anyInt())).thenReturn(alias);

        assertDoesNotThrow(() -> {
            uut.findByAliasId(aliasId);
        });
    }

    @Test
    void create_returnsOptional() {
        Alias alias = new Alias();
        alias.setId(1);

        Alias createdAlias = new Alias();
        createdAlias.setId(1);

        when(mapper.getAliasById(anyInt())).thenReturn(createdAlias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(alias);
            assertTrue(result.isPresent());
        });
        
        verify(mapper, times(1)).create(alias);
    }

    @Test
    void create_nullResult_returnsEmptyOptional() {
        Alias alias = new Alias();
        alias.setId(1);

        when(mapper.getAliasById(anyInt())).thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.create(alias);
            assertFalse(result.isPresent());
        });
    }

    @Test
    void update_returnsOptional() {
        Alias alias = new Alias();
        alias.setId(1);

        Alias updatedAlias = new Alias();
        updatedAlias.setId(1);

        when(mapper.getAliasById(anyInt())).thenReturn(updatedAlias);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(alias);
            assertTrue(result.isPresent());
        });
        
        verify(mapper, times(1)).update(alias);
    }

    @Test
    void update_nullResult_returnsEmptyOptional() {
        Alias alias = new Alias();
        alias.setId(1);

        when(mapper.getAliasById(anyInt())).thenReturn(null);

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.update(alias);
            assertFalse(result.isPresent());
        });
    }

    @Test
    void delete_deletesSuccessfully() {
        assertDoesNotThrow(() -> {
            uut.delete(1);
        });
        
        verify(mapper, times(1)).delete(1);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void delete_intBranch(int aliasId) {
        assertDoesNotThrow(() -> {
            uut.delete(aliasId);
        });
    }

    @Test
    void searchAliasByOwner_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(mapper.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "test", false);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
        
        verify(mapper, times(1)).searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "%test%", false);
    }

    @Test
    void searchAliasByOwner_withEmptyString_doesNotPadWildcard() {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "", false);
            assertNotNull(result);
        });
        
        verify(mapper, times(1)).searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "", false);
    }

    @Test
    void searchAliasByOwner_withNullString_doesNotPadWildcard() {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, null, false);
            assertNotNull(result);
        });
        
        verify(mapper, times(1)).searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, null, false);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void searchAliasByOwner_sharedBranch(boolean shared) {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "test", shared);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "searchTerm"})
    void searchAliasByOwner_stringBranch(String alias) {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, alias, false);
            assertNotNull(result);
        });
    }

    @Test
    void searchAliasByOwner_withNonEmptyString_padsWithWildcards() {
        List<Alias> aliasList = new ArrayList<>();
        when(mapper.searchAliasByOwner(any(OwnerEntityType.class), anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            uut.searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "search", false);
        });
        
        verify(mapper, times(1)).searchAliasByOwner(OwnerEntityType.PARTICIPANT, 1, "%search%", false);
    }
}
