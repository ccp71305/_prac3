package com.inttra.mercury.common.networkservices.participant;

import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NetworkParticipantServiceCacheImplTest {

    @Mock
    private NetworkParticipantServiceImpl mockNetworkParticipantService;

    @Mock
    private ServiceCache<String, NetworkParticipant> mockCompanyIdToParticipantCache;

    @Mock
    private NetworkParticipant mockParticipant;

    @Mock
    private NetworkParticipantQuery mockQuery;

    private NetworkParticipantServiceCacheImpl serviceCacheImpl;

    @BeforeEach
    void setUp() {
        serviceCacheImpl = new NetworkParticipantServiceCacheImpl(
                mockNetworkParticipantService,
                mockCompanyIdToParticipantCache);
    }

    @Test
    void constructor_ShouldInitializeWithDependencies() {
        // Assert
        assertNotNull(serviceCacheImpl);
    }

    @Test
    void getNetworkParticipants_ShouldDelegateToNetworkParticipantService() {
        // Arrange
        List<NetworkParticipant> expectedParticipants = Arrays.asList(mockParticipant);
        when(mockNetworkParticipantService.getNetworkParticipants(mockQuery))
                .thenReturn(expectedParticipants);

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getNetworkParticipants(mockQuery);

        // Assert
        assertNotNull(result);
        assertEquals(expectedParticipants, result);
        verify(mockNetworkParticipantService).getNetworkParticipants(mockQuery);
    }

    @Test
    void getNetworkParticipants_WithEmptyResult_ShouldReturnEmptyList() {
        // Arrange
        when(mockNetworkParticipantService.getNetworkParticipants(mockQuery))
                .thenReturn(Collections.emptyList());

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getNetworkParticipants(mockQuery);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockNetworkParticipantService).getNetworkParticipants(mockQuery);
    }

    @Test
    void getByNetworkParticipantId_ShouldDelegateToNetworkParticipantService() {
        // Arrange
        int participantId = 12345;
        when(mockNetworkParticipantService.getByNetworkParticipantId(participantId))
                .thenReturn(Optional.of(mockParticipant));

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByNetworkParticipantId(participantId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockParticipant, result.get());
        verify(mockNetworkParticipantService).getByNetworkParticipantId(participantId);
    }

    @Test
    void getByNetworkParticipantId_WithNonExistentId_ShouldReturnEmpty() {
        // Arrange
        int participantId = 99999;
        when(mockNetworkParticipantService.getByNetworkParticipantId(participantId))
                .thenReturn(Optional.empty());

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByNetworkParticipantId(participantId);

        // Assert
        assertFalse(result.isPresent());
        verify(mockNetworkParticipantService).getByNetworkParticipantId(participantId);
    }

    @Test
    void getByScacCode_ShouldDelegateToNetworkParticipantService() {
        // Arrange
        String scacCode = "ABCD";
        when(mockNetworkParticipantService.getByScacCode(scacCode))
                .thenReturn(Optional.of(mockParticipant));

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByScacCode(scacCode);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockParticipant, result.get());
        verify(mockNetworkParticipantService).getByScacCode(scacCode);
    }

    @Test
    void getByScacCode_WithNonExistentCode_ShouldReturnEmpty() {
        // Arrange
        String scacCode = "ZZZZ";
        when(mockNetworkParticipantService.getByScacCode(scacCode))
                .thenReturn(Optional.empty());

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByScacCode(scacCode);

        // Assert
        assertFalse(result.isPresent());
        verify(mockNetworkParticipantService).getByScacCode(scacCode);
    }

    @Test
    void getByInttraCompanyId_WithValidNumericId_ShouldUseCacheAndReturnParticipant() {
        // Arrange
        String companyId = "12345";
        when(mockCompanyIdToParticipantCache.getValue(companyId))
                .thenReturn(Optional.of(mockParticipant));

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(companyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockParticipant, result.get());
        verify(mockCompanyIdToParticipantCache).getValue(companyId);
        verify(mockNetworkParticipantService, never()).getByInttraCompanyId(anyString());
    }

    @Test
    void getByInttraCompanyId_WithNullCompanyId_ShouldReturnEmpty() {
        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(null);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
        verify(mockNetworkParticipantService, never()).getByInttraCompanyId(anyString());
    }

    @Test
    void getByInttraCompanyId_WithEmptyString_ShouldReturnEmpty() {
        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId("");

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
        verify(mockNetworkParticipantService, never()).getByInttraCompanyId(anyString());
    }

    @Test
    void getByInttraCompanyId_WithNonNumericId_ShouldReturnEmpty() {
        // Arrange
        String nonNumericId = "ABC123";

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(nonNumericId);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
        verify(mockNetworkParticipantService, never()).getByInttraCompanyId(anyString());
    }

    @Test
    void getByInttraCompanyId_WithAlphabeticString_ShouldReturnEmpty() {
        // Arrange
        String alphabeticId = "ABCDEF";

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(alphabeticId);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
    }

    @Test
    void getByInttraCompanyId_WithMixedAlphanumericId_ShouldReturnEmpty() {
        // Arrange
        String mixedId = "12ABC34";

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(mixedId);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
    }

    @Test
    void getByInttraCompanyId_WithSpecialCharacters_ShouldReturnEmpty() {
        // Arrange
        String specialCharsId = "123-456";

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(specialCharsId);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
    }

    @Test
    void getByInttraCompanyId_WithSpaces_ShouldReturnEmpty() {
        // Arrange
        String idWithSpaces = "123 456";

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(idWithSpaces);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache, never()).getValue(anyString());
    }

    @Test
    void getByInttraCompanyId_WithValidIdNotInCache_ShouldReturnEmpty() {
        // Arrange
        String companyId = "54321";
        when(mockCompanyIdToParticipantCache.getValue(companyId))
                .thenReturn(Optional.empty());

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(companyId);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCompanyIdToParticipantCache).getValue(companyId);
    }

    @Test
    void getByInttraCompanyId_WithZero_ShouldUseCacheAndReturnResult() {
        // Arrange
        String companyId = "0";
        when(mockCompanyIdToParticipantCache.getValue(companyId))
                .thenReturn(Optional.of(mockParticipant));

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(companyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockParticipant, result.get());
        verify(mockCompanyIdToParticipantCache).getValue(companyId);
    }

    @Test
    void getByInttraCompanyId_WithLeadingZeros_ShouldUseCacheAndReturnResult() {
        // Arrange
        String companyId = "00123";
        when(mockCompanyIdToParticipantCache.getValue(companyId))
                .thenReturn(Optional.of(mockParticipant));

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(companyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockParticipant, result.get());
        verify(mockCompanyIdToParticipantCache).getValue(companyId);
    }

    @Test
    void getParticipantsByParentId_ShouldDelegateToNetworkParticipantService() {
        // Arrange
        Integer parentId = 999;
        List<NetworkParticipant> expectedParticipants = Arrays.asList(mockParticipant);
        when(mockNetworkParticipantService.getParticipantsByParentId(parentId))
                .thenReturn(expectedParticipants);

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getParticipantsByParentId(parentId);

        // Assert
        assertNotNull(result);
        assertEquals(expectedParticipants, result);
        verify(mockNetworkParticipantService).getParticipantsByParentId(parentId);
    }

    @Test
    void getParticipantsByParentId_WithNullParentId_ShouldDelegateToService() {
        // Arrange
        when(mockNetworkParticipantService.getParticipantsByParentId(null))
                .thenReturn(Collections.emptyList());

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getParticipantsByParentId(null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockNetworkParticipantService).getParticipantsByParentId(null);
    }

    @Test
    void getParticipantsByParentId_WithNoChildren_ShouldReturnEmptyList() {
        // Arrange
        Integer parentId = 888;
        when(mockNetworkParticipantService.getParticipantsByParentId(parentId))
                .thenReturn(Collections.emptyList());

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getParticipantsByParentId(parentId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockNetworkParticipantService).getParticipantsByParentId(parentId);
    }

    @Test
    void getOrganizations_ShouldDelegateToNetworkParticipantService() {
        // Arrange
        String inttraId = "inttra-123";
        List<NetworkParticipant> expectedOrganizations = Arrays.asList(mockParticipant);
        when(mockNetworkParticipantService.getOrganizations(inttraId))
                .thenReturn(expectedOrganizations);

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getOrganizations(inttraId);

        // Assert
        assertNotNull(result);
        assertEquals(expectedOrganizations, result);
        verify(mockNetworkParticipantService).getOrganizations(inttraId);
    }

    @Test
    void getOrganizations_WithNullInttraId_ShouldDelegateToService() {
        // Arrange
        when(mockNetworkParticipantService.getOrganizations(null))
                .thenReturn(Collections.emptyList());

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getOrganizations(null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockNetworkParticipantService).getOrganizations(null);
    }

    @Test
    void getOrganizations_WithNoOrganizations_ShouldReturnEmptyList() {
        // Arrange
        String inttraId = "inttra-456";
        when(mockNetworkParticipantService.getOrganizations(inttraId))
                .thenReturn(Collections.emptyList());

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getOrganizations(inttraId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockNetworkParticipantService).getOrganizations(inttraId);
    }

    @Test
    void getOrganizations_WithMultipleOrganizations_ShouldReturnAllOrganizations() {
        // Arrange
        String inttraId = "inttra-789";
        NetworkParticipant participant1 = mock(NetworkParticipant.class);
        NetworkParticipant participant2 = mock(NetworkParticipant.class);
        NetworkParticipant participant3 = mock(NetworkParticipant.class);
        List<NetworkParticipant> expectedOrganizations = Arrays.asList(participant1, participant2, participant3);
        when(mockNetworkParticipantService.getOrganizations(inttraId))
                .thenReturn(expectedOrganizations);

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getOrganizations(inttraId);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedOrganizations, result);
        verify(mockNetworkParticipantService).getOrganizations(inttraId);
    }

    @Test
    void getByInttraCompanyId_WithLargeNumericId_ShouldUseCacheAndReturnResult() {
        // Arrange
        String largeCompanyId = "999999999999";
        when(mockCompanyIdToParticipantCache.getValue(largeCompanyId))
                .thenReturn(Optional.of(mockParticipant));

        // Act
        Optional<NetworkParticipant> result = serviceCacheImpl.getByInttraCompanyId(largeCompanyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockParticipant, result.get());
        verify(mockCompanyIdToParticipantCache).getValue(largeCompanyId);
    }

    @Test
    void getNetworkParticipants_WithMultipleParticipants_ShouldReturnAllParticipants() {
        // Arrange
        NetworkParticipant participant1 = mock(NetworkParticipant.class);
        NetworkParticipant participant2 = mock(NetworkParticipant.class);
        List<NetworkParticipant> expectedParticipants = Arrays.asList(participant1, participant2);
        when(mockNetworkParticipantService.getNetworkParticipants(mockQuery))
                .thenReturn(expectedParticipants);

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getNetworkParticipants(mockQuery);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedParticipants, result);
        verify(mockNetworkParticipantService).getNetworkParticipants(mockQuery);
    }

    @Test
    void getParticipantsByParentId_WithMultipleChildren_ShouldReturnAllChildren() {
        // Arrange
        Integer parentId = 777;
        NetworkParticipant child1 = mock(NetworkParticipant.class);
        NetworkParticipant child2 = mock(NetworkParticipant.class);
        NetworkParticipant child3 = mock(NetworkParticipant.class);
        List<NetworkParticipant> expectedChildren = Arrays.asList(child1, child2, child3);
        when(mockNetworkParticipantService.getParticipantsByParentId(parentId))
                .thenReturn(expectedChildren);

        // Act
        List<NetworkParticipant> result = serviceCacheImpl.getParticipantsByParentId(parentId);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedChildren, result);
        verify(mockNetworkParticipantService).getParticipantsByParentId(parentId);
    }
}
