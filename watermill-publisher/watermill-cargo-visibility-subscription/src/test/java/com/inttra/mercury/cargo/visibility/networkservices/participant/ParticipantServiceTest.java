package com.inttra.mercury.cargo.visibility.networkservices.participant;

import com.inttra.mercury.cargo.visibility.networkservices.participant.model.ModuleType;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.SubModuleEntitlement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ParticipantServiceTest {
    @Mock
    private NetworkParticipantService networkParticipantService;

    private ParticipantService participantService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        participantService = new ParticipantService(networkParticipantService);
    }

    @Test
    void hasCargoVisibility_returnsFalse_whenCompanyIdIsNull() {
        assertFalse(participantService.hasCargoVisibility(null));
    }

    @Test
    void hasCargoVisibility_returnsFalse_whenCompanyIdIsZeroOrNegative() {
        assertFalse(participantService.hasCargoVisibility(String.valueOf(0)));
        assertFalse(participantService.hasCargoVisibility(String.valueOf(-1)));
    }

    @Test
    void hasCargoVisibility_returnsFalse_whenEntitlementsIsNull() {
        when(networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, String.valueOf(1), true)).thenReturn(null);
        assertFalse(participantService.hasCargoVisibility(String.valueOf(1)));
    }

    @Test
    void hasCargoVisibility_returnsFalse_whenEntitlementsIsEmpty() {
        when(networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, String.valueOf(2), true)).thenReturn(Collections.emptyList());
        assertFalse(participantService.hasCargoVisibility(String.valueOf(2)));
    }

    @Test
    void hasCargoVisibility_returnsFalse_whenNoCargoVisibilityEntitlement() {
        SubModuleEntitlement entitlement = mock(SubModuleEntitlement.class);
        when(entitlement.getSubModule()).thenReturn("OtherModule");
        when(networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, String.valueOf(3), true)).thenReturn(List.of(entitlement));
        assertFalse(participantService.hasCargoVisibility(String.valueOf(3)));
    }

    @Test
    void hasCargoVisibility_returnsTrue_whenCargoVisibilityEntitlementExists() {
        SubModuleEntitlement entitlement = mock(SubModuleEntitlement.class);
        when(entitlement.getSubModule()).thenReturn(ParticipantService.CARGO_VISIBILITY);
        when(networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, String.valueOf(4), true)).thenReturn(List.of(entitlement));
        assertTrue(participantService.hasCargoVisibility(String.valueOf(4)));
    }
}

