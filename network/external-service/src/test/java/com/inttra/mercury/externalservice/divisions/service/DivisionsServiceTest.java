package com.inttra.mercury.externalservice.divisions.service;

import com.inttra.mercury.externalservice.divisions.model.Division;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DivisionsServiceTest {

    @Mock
    private NetworkParticipantReadService networkParticipantReadService;

    @InjectMocks
    private DivisionsService externalDivisionsService;

    @BeforeEach
    void setUp() {
        externalDivisionsService = new DivisionsService(networkParticipantReadService);
    }

    @Test
    void testGetDivisions_nullInttraUserId_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> externalDivisionsService.getDivisions(null, 9999));
    }

    @Test
    void testGetDivisions_nonPositiveInttraUserId_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> externalDivisionsService.getDivisions(0, 9999));
    }

    @Test
    void testGetDivisions_nullGlobalParentCompanyId_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> externalDivisionsService.getDivisions(9001, null));
    }

    @Test
    void testGetDivisions_nonPositiveGlobalParentCompanyId_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> externalDivisionsService.getDivisions(9001, -10));
    }

    @Test
    void testGetDivisions_validUser_returnsPrimaryAndChildNetworkParticipants() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();
        NetworkParticipant childNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child A")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(100)).thenReturn(List.of(childNetworkParticipant));

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 9999);

        assertEquals(2, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
        assertContainsDivision(divisions, 5678, "Child A");
    }

    @Test
    void testGetDivisions_userNotFound_throwsNotFound() {
        when(networkParticipantReadService.getUserPreferredCompanyId(anyInt())).thenReturn(null);

        assertThrows(NotFoundException.class, () -> externalDivisionsService.getDivisions(9001, 9999));
    }

    @Test
    void testGetDivisions_userNetworkParticipantMissing_throwsNotFound() {
        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234))
                .thenThrow(new NotFoundException("Company not found"));

        assertThrows(NotFoundException.class, () -> externalDivisionsService.getDivisions(9001, 9999));
    }

    @Test
    void testGetDivisions_globalParentCompanyNotFound_throwsNotFound() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999))
                .thenThrow(new NotFoundException("Company not found"));

        assertThrows(NotFoundException.class, () -> externalDivisionsService.getDivisions(9001, 9999));
    }

    @Test
    void testGetDivisions_primaryNetworkParticipantNotInGlobalParent_throwsBadRequest() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(201)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);

        assertThrows(BadRequestException.class, () -> externalDivisionsService.getDivisions(9001, 9999));
    }

    @Test
    void testGetDivisions_noChildNetworkParticipants_returnsPrimaryOnly() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(100)).thenReturn(Collections.emptyList());

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 9999);

        assertEquals(1, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
        verify(networkParticipantReadService).getNetworkParticipantChildren(eq(100));
    }

    @Test
    void testGetDivisions_nullChildNetworkParticipants_returnsPrimaryOnly() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(100)).thenReturn(null);

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 9999);

        assertEquals(1, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
    }

    @Test
    void testGetDivisions_nullChildNetworkParticipantEntries_areIgnored() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();
        NetworkParticipant childNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child A")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(100))
                .thenReturn(Arrays.asList(null, childNetworkParticipant));

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 9999);

        assertEquals(2, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
        assertContainsDivision(divisions, 5678, "Child A");
    }

    @Test
    void testGetDivisions_primaryNetworkParticipantIsGlobalParent_returnsPrimaryAndChildNetworkParticipants() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant childNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child A")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(200)).thenReturn(List.of(childNetworkParticipant));

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 1234);

        assertEquals(2, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
        assertContainsDivision(divisions, 5678, "Child A");
    }

    @Test
        void testGetDivisions_primaryInttraCompanyIdEqualsGlobalParentCompanyId_validatesAgainstResolvedGlobalParent() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(1234)
                .globalParentId(null)
                .name("Primary")
                .build();
        NetworkParticipant childNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child A")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(200)).thenReturn(List.of(childNetworkParticipant));

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 1234);

        assertEquals(2, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
        assertContainsDivision(divisions, 5678, "Child A");
                verify(networkParticipantReadService, times(2)).getNetworkParticipantByInttraCompanyIdOrThrow(1234);
    }

    @Test
    void testGetDivisions_duplicateChildCompanyId_keepsPrimaryValueOnly() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();
        NetworkParticipant duplicateChildNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(1234)
                .name("Primary Duplicate")
                .build();
        NetworkParticipant childNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child A")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(100))
                .thenReturn(List.of(duplicateChildNetworkParticipant, childNetworkParticipant));

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 9999);

        assertEquals(2, divisions.size());
        assertContainsDivision(divisions, 1234, "Primary");
        assertContainsDivision(divisions, 5678, "Child A");
        assertFalse(divisions.stream().anyMatch(division ->
                division.getInttraCompanyId().equals(1234) && "Primary Duplicate".equals(division.getName())));
    }

    @Test
    void testGetDivisions_duplicateChildCompanyId_keepsFirstChildValue() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(200)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();
        NetworkParticipant firstChildNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child A")
                .build();
        NetworkParticipant secondChildNetworkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(5678)
                .name("Child B")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantChildren(100))
                .thenReturn(List.of(firstChildNetworkParticipant, secondChildNetworkParticipant));

        List<Division> divisions = externalDivisionsService.getDivisions(9001, 9999);

        assertEquals(2, divisions.size());
        assertContainsDivision(divisions, 5678, "Child A");
        assertFalse(divisions.stream().anyMatch(division ->
                division.getInttraCompanyId().equals(5678) && "Child B".equals(division.getName())));
    }

    @Test
    void testGetDivisions_primaryWithNullGlobalParentId_throwsBadRequest() {
        NetworkParticipant primaryNetworkParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1234)
                .globalParentId(null)
                .name("Primary")
                .build();
        NetworkParticipant globalNetworkParticipant = NetworkParticipant.builder()
                .id(200)
                .inttraCompanyId(9999)
                .name("Global Parent")
                .build();

        when(networkParticipantReadService.getUserPreferredCompanyId(9001)).thenReturn(1234);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(1234)).thenReturn(primaryNetworkParticipant);
        when(networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(9999)).thenReturn(globalNetworkParticipant);

        assertThrows(BadRequestException.class, () -> externalDivisionsService.getDivisions(9001, 9999));
    }

    private void assertContainsDivision(List<Division> divisions, Integer inttraCompanyId, String name) {
        assertTrue(divisions.stream().anyMatch(division ->
                division.getInttraCompanyId().equals(inttraCompanyId) && name.equals(division.getName())));
    }
}
