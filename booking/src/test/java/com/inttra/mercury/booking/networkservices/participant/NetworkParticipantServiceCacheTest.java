package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class NetworkParticipantServiceCacheTest {

    @Mock
    private NetworkParticipantServiceImpl networkParticipantService;

    @Mock
    private ServiceCache<String, NetworkParticipant> companyIdToParticipantCache;

    @Mock
    private ServiceCache<String, List<ParticipantHierarchy>> companyIdToChildrenCache;

    private NetworkParticipantServiceCacheImpl networkParticipantServiceCacheImpl;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        networkParticipantServiceCacheImpl = new NetworkParticipantServiceCacheImpl(
                networkParticipantService,
                companyIdToParticipantCache,
                companyIdToChildrenCache
        );
    }

    @Test
    public void getByInttraCompanyIdReturnsParticipantWhenIdIsValid() {
        String validCompanyId = "12345";
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(companyIdToParticipantCache.getValue(validCompanyId)).thenReturn(Optional.of(participant));

        Optional<NetworkParticipant> result = networkParticipantServiceCacheImpl.getByInttraCompanyId(validCompanyId);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(participant, result.get());
    }

    @Test
    public void getByInttraCompanyIdReturnsEmptyWhenIdIsNull() {
        Optional<NetworkParticipant> result = networkParticipantServiceCacheImpl.getByInttraCompanyId(null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getByInttraCompanyIdReturnsEmptyWhenIdIsEmpty() {
        Optional<NetworkParticipant> result = networkParticipantServiceCacheImpl.getByInttraCompanyId("");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getByInttraCompanyIdReturnsEmptyWhenIdIsNotNumeric() {
        Optional<NetworkParticipant> result = networkParticipantServiceCacheImpl.getByInttraCompanyId("abc123");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getAllChildrenReturnsChildrenWhenIdIsValid() {
        String validCompanyId = "67890";
        List<ParticipantHierarchy> children = List.of(mock(ParticipantHierarchy.class));
        when(companyIdToChildrenCache.getValue(validCompanyId)).thenReturn(Optional.of(children));

        Optional<List<ParticipantHierarchy>> result = networkParticipantServiceCacheImpl.getAllChildren(validCompanyId);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(children, result.get());
    }

    @Test
    public void getAllChildrenReturnsEmptyWhenIdIsNull() {
        Optional<List<ParticipantHierarchy>> result = networkParticipantServiceCacheImpl.getAllChildren(null);

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getAllChildrenReturnsEmptyWhenIdIsEmpty() {
        Optional<List<ParticipantHierarchy>> result = networkParticipantServiceCacheImpl.getAllChildren("");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getAllChildrenReturnsEmptyWhenIdIsNotNumeric() {
        Optional<List<ParticipantHierarchy>> result = networkParticipantServiceCacheImpl.getAllChildren("xyz789");

        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void getNetworkParticipantsDelegatesToService() {
        NetworkParticipantQuery query = mock(NetworkParticipantQuery.class);
        List<NetworkParticipant> participants = List.of(mock(NetworkParticipant.class));
        when(networkParticipantService.getNetworkParticipants(query)).thenReturn(participants);

        List<NetworkParticipant> result = networkParticipantServiceCacheImpl.getNetworkParticipants(query);

        Assertions.assertEquals(participants, result);
    }

    @Test
    public void getByNetworkParticipantIdDelegatesToService() {
        int networkParticipantId = 123;
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(networkParticipantService.getByNetworkParticipantId(networkParticipantId)).thenReturn(Optional.of(participant));

        Optional<NetworkParticipant> result = networkParticipantServiceCacheImpl.getByNetworkParticipantId(networkParticipantId);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(participant, result.get());
    }

    @Test
    public void getByScacCodeDelegatesToService() {
        String scacCode = "SCAC123";
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(networkParticipantService.getByScacCode(scacCode)).thenReturn(Optional.of(participant));

        Optional<NetworkParticipant> result = networkParticipantServiceCacheImpl.getByScacCode(scacCode);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(participant, result.get());
    }

    @Test
    public void getParticipantsByParentIdDelegatesToService() {
        int parentId = 456;
        List<NetworkParticipant> participants = List.of(mock(NetworkParticipant.class));
        when(networkParticipantService.getParticipantsByParentId(parentId)).thenReturn(participants);

        List<NetworkParticipant> result = networkParticipantServiceCacheImpl.getParticipantsByParentId(parentId);

        Assertions.assertEquals(participants, result);
    }

    @Test
    public void getOrganizationsDelegatesToService() {
        String inttraId = "789";
        List<NetworkParticipant> organizations = List.of(mock(NetworkParticipant.class));
        when(networkParticipantService.getOrganizations(inttraId)).thenReturn(organizations);

        List<NetworkParticipant> result = networkParticipantServiceCacheImpl.getOrganizations(inttraId);

        Assertions.assertEquals(organizations, result);
    }
}