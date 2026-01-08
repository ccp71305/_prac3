package com.inttra.mercury.alias.resource;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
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
public class ParticipantAliasResourceUnitTest {

    @Mock
    private ParticipantAliasService aliasService;

    @Mock
    private ParticipantAliasMercuryService participantAliasMercuryService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private ParticipantAliasResource uut;

    @BeforeEach
    void setUp() {
        uut = new ParticipantAliasResource(aliasService, participantAliasMercuryService);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void findAlias_withRefParticipantId_returnsAlias() {
        Alias alias = new Alias();
        when(aliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.findAlias(1, 2, false);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void findAlias_withPrimeOnlyBranch(boolean primeOnly) {
        Alias alias = new Alias();
        when(aliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(alias));

        assertDoesNotThrow(() -> {
            Optional<Alias> result = uut.findAlias(1, 2, primeOnly);
            assertNotNull(result);
        });
    }

    @Test
    void findAlias_withAliasString_returnsList() {
        List<Alias> aliasList = new ArrayList<>();
        aliasList.add(new Alias());
        when(aliasService.getParticipantAlias(anyInt(), anyString()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            Optional<List<Alias>> result = uut.findAlias("test", 1);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void findAlias_withAliasString_emptyList_returnsEmpty() {
        when(aliasService.getParticipantAlias(anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> {
            Optional<List<Alias>> result = uut.findAlias("test", 1);
            assertFalse(result.isPresent());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "alias123"})
    void findAlias_stringBranch(String alias) {
        when(aliasService.getParticipantAlias(anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> {
            Optional<List<Alias>> result = uut.findAlias(alias, 1);
        });
    }

    @Test
    void searchAlias_returnsAliasList() {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasService.searchAliasByOwner(anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAlias(1, "test", false);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void searchAlias_sharedBranch(boolean shared) {
        List<Alias> aliasList = new ArrayList<>();
        when(aliasService.searchAliasByOwner(anyInt(), anyString(), anyBoolean()))
                .thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.searchAlias(1, "test", shared);
            assertNotNull(result);
        });
    }

    @Test
    void findParticipantsAlias_validUser_returnsAliasList() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.getParticipantAliasByOwner(anyInt()))
                .thenReturn(new ArrayList<>());

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findParticipantsAlias(securityContext, 1);
            assertNotNull(result);
        });
    }

    @Test
    void findParticipantsAlias_inttraAdmin_success() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(999);
        when(aliasService.getParticipantAliasByOwner(anyInt()))
                .thenReturn(new ArrayList<>());

        assertDoesNotThrow(() -> {
            List<Alias> result = uut.findParticipantsAlias(securityContext, 1);
            assertNotNull(result);
        });
    }

    @Test
    void findParticipantsAlias_unauthorizedUser_throwsForbidden() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(2000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(999);

        assertThrows(WebApplicationException.class, () -> {
            uut.findParticipantsAlias(securityContext, 1);
        });
    }

    @Test
    void addAlias_validAlias_returnsCreatedAlias() {
        Alias newAlias = new Alias();
        newAlias.setAlias("testAlias");
        newAlias.setOwnerId(1);

        Alias createdAlias = new Alias();
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.create(any(Alias.class), any(InttraPrincipal.class)))
                .thenReturn(Optional.of(createdAlias));

        assertDoesNotThrow(() -> {
            Alias result = uut.addAlias(securityContext, newAlias);
            assertNotNull(result);
        });
    }

    @Test
    void addAlias_emptyAliasValue_throwsBadRequest() {
        Alias newAlias = new Alias();
        newAlias.setAlias("   ");
        newAlias.setOwnerId(1);

        assertThrows(WebApplicationException.class, () -> {
            uut.addAlias(securityContext, newAlias);
        });
    }

    @Test
    void addAlias_nullAliasValue_throwsNullPointer() {
        Alias newAlias = new Alias();
        newAlias.setAlias(null);
        newAlias.setOwnerId(1);

        assertThrows(NullPointerException.class, () -> {
            uut.addAlias(securityContext, newAlias);
        });
    }

    @Test
    void addAlias_createFails_throwsInternalServerError() {
        Alias newAlias = new Alias();
        newAlias.setAlias("testAlias");
        newAlias.setOwnerId(1);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.create(any(Alias.class), any(InttraPrincipal.class)))
                .thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> {
            uut.addAlias(securityContext, newAlias);
        });
    }

    @Test
    void updateAlias_validAlias_returnsUpdatedAlias() {
        Alias changedAlias = new Alias();
        changedAlias.setAlias("updatedAlias");
        changedAlias.setOwnerId(1);

        Alias updatedAlias = new Alias();
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.update(anyInt(), any(Alias.class), any(InttraPrincipal.class)))
                .thenReturn(Optional.of(updatedAlias));

        assertDoesNotThrow(() -> {
            Alias result = uut.updateAlias(securityContext, changedAlias, 1);
            assertNotNull(result);
        });
    }

    @Test
    void updateAlias_emptyAliasValue_throwsBadRequest() {
        Alias changedAlias = new Alias();
        changedAlias.setAlias("   ");
        changedAlias.setOwnerId(1);

        assertThrows(WebApplicationException.class, () -> {
            uut.updateAlias(securityContext, changedAlias, 1);
        });
    }

    @Test
    void updateAlias_nullAliasValue_throwsNullPointer() {
        Alias changedAlias = new Alias();
        changedAlias.setAlias(null);
        changedAlias.setOwnerId(1);

        assertThrows(NullPointerException.class, () -> {
            uut.updateAlias(securityContext, changedAlias, 1);
        });
    }

    @Test
    void updateAlias_updateFails_throwsInternalServerError() {
        Alias changedAlias = new Alias();
        changedAlias.setAlias("updatedAlias");
        changedAlias.setOwnerId(1);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.update(anyInt(), any(Alias.class), any(InttraPrincipal.class)))
                .thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> {
            uut.updateAlias(securityContext, changedAlias, 1);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void updateAlias_intBranch(int aliasId) {
        Alias changedAlias = new Alias();
        changedAlias.setAlias("updatedAlias");
        changedAlias.setOwnerId(1);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.update(anyInt(), any(Alias.class), any(InttraPrincipal.class)))
                .thenReturn(Optional.of(new Alias()));

        assertDoesNotThrow(() -> {
            uut.updateAlias(securityContext, changedAlias, aliasId);
        });
    }

    @Test
    void deleteAlias_validAlias_inttraAdmin_success() {
        Alias alias = new Alias();
        alias.setId(1);
        alias.setOwnerId(1);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(aliasService.getAliasById(anyInt())).thenReturn(alias);
        doNothing().when(aliasService).delete(any(Alias.class), any(InttraPrincipal.class));

        assertDoesNotThrow(() -> {
            uut.deleteAlias(securityContext, 1);
        });
    }

    @Test
    void deleteAlias_validAlias_ownerUser_success() {
        Alias alias = new Alias();
        alias.setId(1);
        alias.setOwnerId(1);
        alias.setDefaultCompany(false);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(2000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);
        when(aliasService.getAliasById(anyInt())).thenReturn(alias);
        doNothing().when(aliasService).delete(any(Alias.class), any(InttraPrincipal.class));

        assertDoesNotThrow(() -> {
            uut.deleteAlias(securityContext, 1);
        });
    }

    @Test
    void deleteAlias_sharedAlias_nonInttraUser_throwsBadRequest() {
        Alias alias = new Alias();
        alias.setId(1);
        alias.setOwnerId(1);
        alias.setDefaultCompany(true);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(2000);
        when(aliasService.getAliasById(anyInt())).thenReturn(alias);

        assertThrows(WebApplicationException.class, () -> {
            uut.deleteAlias(securityContext, 1);
        });
    }

    @Test
    void deleteAlias_aliasNotFound_throwsNotFound() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(aliasService.getAliasById(anyInt())).thenReturn(null);

        assertThrows(WebApplicationException.class, () -> {
            uut.deleteAlias(securityContext, 1);
        });
    }

    @Test
    void deleteAlias_unauthorizedUser_throwsForbidden() {
        Alias alias = new Alias();
        alias.setId(1);
        alias.setOwnerId(1);
        alias.setDefaultCompany(false);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(2000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(999);
        when(aliasService.getAliasById(anyInt())).thenReturn(alias);

        assertThrows(WebApplicationException.class, () -> {
            uut.deleteAlias(securityContext, 1);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 999})
    void deleteAlias_intBranch(int aliasId) {
        Alias alias = new Alias();
        alias.setId(aliasId);
        alias.setOwnerId(1);

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(aliasService.getAliasById(anyInt())).thenReturn(alias);
        doNothing().when(aliasService).delete(any(Alias.class), any(InttraPrincipal.class));

        assertDoesNotThrow(() -> {
            uut.deleteAlias(securityContext, aliasId);
        });
    }

    @Test
    void verifyUserCompany_validInttraUser_success() {
        when(inttraPrincipal.getCompanyId()).thenReturn(1000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(999);

        assertDoesNotThrow(() -> {
            // Access through public method that uses verifyUserCompany
            when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
            when(aliasService.getParticipantAliasByOwner(anyInt())).thenReturn(new ArrayList<>());
            uut.findParticipantsAlias(securityContext, 1);
        });
    }

    @Test
    void verifyUserCompany_validOwnerUser_success() {
        when(inttraPrincipal.getCompanyId()).thenReturn(2000);
        when(inttraPrincipal.getNetworkParticipantId()).thenReturn(1);

        assertDoesNotThrow(() -> {
            // Access through public method that uses verifyUserCompany
            when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
            when(aliasService.getParticipantAliasByOwner(anyInt())).thenReturn(new ArrayList<>());
            uut.findParticipantsAlias(securityContext, 1);
        });
    }
}
