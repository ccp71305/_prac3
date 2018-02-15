package com.inttra.mercury.booking.client;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;
import com.inttra.mercury.util.CollectionSupport;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NetworkParticipantServiceClientTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantByInttraCompanyId() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> networkParticipant = client.getByInttraCompanyId("800000");

        Assert.assertTrue(networkParticipant.isPresent());
        Assert.assertEquals(networkParticipant.get().getInttraCompanyId(), "800000");
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantByIdNotFound() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> networkParticipant =
            client.getByInttraCompanyId(TestSupport.genRandomString("NOT_FOUND_"));

        Assert.assertFalse(networkParticipant.isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantByScac() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> networkParticipant = client.getByScacCode("MAEU");

        Assert.assertTrue(networkParticipant.isPresent());
        Assert.assertEquals(networkParticipant.get().getInttraCompanyId(), "800000");
    }

    @Test(groups = {"integration"})
    public void testGetAlias() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> aliasOwner = client.getByInttraCompanyId("1000");

        Assert.assertTrue(aliasOwner.isPresent());

        ParticipantsAliasService participantsAliasService = getInstance(ParticipantsAliasService.class);

        Optional<Alias> alias = participantsAliasService.getByAliasName("CA20", aliasOwner.get().getId());

        Assert.assertTrue(alias.isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetAliasNotFound() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> aliasOwner = client.getByInttraCompanyId("1000");

        Assert.assertTrue(aliasOwner.isPresent());

        ParticipantsAliasService participantsAliasService = getInstance(ParticipantsAliasService.class);

        Optional<Alias> alias = participantsAliasService.getByAliasName(TestSupport.genRandomString("NOT_FOUND_"), aliasOwner.get().getId());

        Assert.assertFalse(alias.isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticpant() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        // inttra ID 1000 is always guaranteed to exist
        Optional<NetworkParticipant> networkParticipant0 = client.getByInttraCompanyId("1000");

        client.getByNetworkParticipantId(networkParticipant0.get().getId());

        Optional<NetworkParticipant> networkParticipant1 =
            client.getByNetworkParticipantId(networkParticipant0.get().getId());

        Assert.assertTrue(networkParticipant1.isPresent());
        Assert.assertEquals(networkParticipant1, networkParticipant0);
    }

    @Test(groups = {"integration"})
    public void testVerifyConnections() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> beluga = client.getByInttraCompanyId("888999");
        Assert.assertTrue(beluga.isPresent());

        Optional<NetworkParticipant> cormorant = client.getByInttraCompanyId("999999");
        Assert.assertTrue(cormorant.isPresent());

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        Map<Integer, Boolean> results =
            connectionsService.verify(cormorant.get().getId(), ConnectionType.CARRIER,
                ModuleType.Booking, CollectionSupport.set(beluga.get().getId()));

        Assert.assertNotNull(results);
        Assert.assertTrue(results.get(beluga.get().getId()));
    }

    @Test(groups = {"integration"})
    public void testVerifyConnectionsMultiple() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);

        Optional<NetworkParticipant> beluga = client.getByInttraCompanyId("888999");
        Assert.assertNotNull(beluga);

        Optional<NetworkParticipant> bowhead = client.getByInttraCompanyId("888998");
        Assert.assertNotNull(bowhead);

        Optional<NetworkParticipant> cormorant = client.getByInttraCompanyId("999999");
        Assert.assertNotNull(cormorant);

        ConnectionsService connectionsService = getInstance(ConnectionsService.class);

        Map<Integer, Boolean> results =
            connectionsService.verify(
                cormorant.get().getId(), ConnectionType.CARRIER, ModuleType.Booking,
                CollectionSupport.set(beluga.get().getId(), bowhead.get().getId()));

        Assert.assertNotNull(results);
        Assert.assertTrue(results.get(beluga.get().getId()));
        Assert.assertFalse(results.get(bowhead.get().getId()));
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantsByParentId() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);
        List<NetworkParticipant> children = client.getParticipantsByParentId(190);

        Assert.assertNotNull(children);
        Assert.assertFalse(children.isEmpty());
    }
}
