package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InvitationValidationServiceUnitTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ParticipantAliasMercuryService aliasService;

    private InvitationValidationService service;

    @BeforeEach
    void setUp() {
        service = new InvitationValidationService(networkParticipantService, aliasService);
    }

    @Test
    void testValidate_success_noViolations() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(true, 0, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidate_participantNotFound() {
        ParticipantInvitation invitation = createInvitation(true, 0, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.empty());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertEquals(1, violations.size());
        assertTrue(violations.contains("Logged-in user cannot be identified as participant"));
    }

    @Test
    void testValidate_aliasAlreadyExists() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(true, 0, 0, "ExistingAlias");
        Alias existingAlias = new Alias(OwnerEntityType.PARTICIPANT, 100, 200, "ExistingAlias", true, true, false);

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(existingAlias));

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertEquals(1, violations.size());
        assertTrue(violations.contains("Alias is already in use"));
    }

    @Test
    void testValidate_managingBranchNotFound() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(false, 999, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.empty());
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertEquals(1, violations.size());
        assertTrue(violations.contains("Cannot find controlling branch participant"));
    }

    @Test
    void testValidate_managingBranchInDifferentTree() {
        NetworkParticipant participant = createNetworkParticipant(100, false, 200);
        NetworkParticipant managingBranch = createNetworkParticipant(999, false, 300);
        ParticipantInvitation invitation = createInvitation(false, 999, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.of(managingBranch));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertEquals(1, violations.size());
        assertTrue(violations.contains("Controlling branch is not in same organization tree as logged-in participant"));
    }

    @Test
    void testValidate_managingBranchInSameTree() {
        NetworkParticipant participant = createNetworkParticipant(100, false, 200);
        NetworkParticipant managingBranch = createNetworkParticipant(999, false, 200);
        ParticipantInvitation invitation = createInvitation(false, 999, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.of(managingBranch));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidate_globalParentNotHeadquarter() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        NetworkParticipant globalParent = createNetworkParticipant(500, false, 500);
        ParticipantInvitation invitation = createInvitation(false, 0, 500, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(500))
                .thenReturn(Optional.of(globalParent));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertEquals(1, violations.size());
        assertTrue(violations.contains("Chosen Global Parent is not a headquarter"));
    }

    @Test
    void testValidate_globalParentIsHeadquarter() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        NetworkParticipant globalParent = createNetworkParticipant(500, true, 500);
        ParticipantInvitation invitation = createInvitation(false, 0, 500, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(500))
                .thenReturn(Optional.of(globalParent));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidate_multipleViolations() {
        NetworkParticipant participant = createNetworkParticipant(100, false, 200);
        NetworkParticipant managingBranch = createNetworkParticipant(999, false, 300);
        Alias existingAlias = new Alias(OwnerEntityType.PARTICIPANT, 100, 200, "ExistingAlias", true, true, false);
        ParticipantInvitation invitation = createInvitation(false, 999, 0, "ExistingAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(999))
                .thenReturn(Optional.of(managingBranch));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(existingAlias));

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertEquals(2, violations.size());
        assertTrue(violations.contains("Alias is already in use"));
        assertTrue(violations.contains("Controlling branch is not in same organization tree as logged-in participant"));
    }

    @Test
    void testValidate_withNullAlias() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(true, 0, 0, null);

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidate_withZeroManagingParticipantId() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(true, 0, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidate_globalParentAsZero_noValidation() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(false, 0, 0, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidate_globalParentIdNotFoundSkipped() {
        NetworkParticipant participant = createNetworkParticipant(100, true, 100);
        ParticipantInvitation invitation = createInvitation(false, 0, 500, "TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt()))
                .thenReturn(Optional.of(participant));
        when(networkParticipantService.getNetworkParticipantById(500))
                .thenReturn(Optional.empty());
        when(aliasService.getAlias(any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        Set<String> violations = assertDoesNotThrow(() ->
                service.validate(100, invitation)
        );

        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }

    private NetworkParticipant createNetworkParticipant(int id, boolean isHeadquarter, Integer globalParentId) {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(id);
        np.setHeadquarter(isHeadquarter);
        np.setGlobalParentId(globalParentId);
        return np;
    }

    private ParticipantInvitation createInvitation(boolean isGlobalParent, int managingParticipantId, int globalParticipantId, String alias) {
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setGlobalParent(isGlobalParent);
        invitation.setManagingParticipantId(managingParticipantId);
        invitation.setGlobalParticipantId(globalParticipantId);
        invitation.setAlias(alias);
        return invitation;
    }
}
