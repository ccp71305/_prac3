package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NetworkParticipantServiceTest extends AbstractIntegrationTest {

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

        boolean results =
            connectionsService.verify(String.valueOf(cormorant.get().getId()),
                ConnectionType.CARRIER, String.valueOf(beluga.get().getId()));

        Assert.assertTrue(results);
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantsByParentId() throws Exception {

        NetworkParticipantServiceImpl client = getInstance(NetworkParticipantServiceImpl.class);
        List<NetworkParticipant> children = client.getParticipantsByParentId(190);

        Assert.assertNotNull(children);
        Assert.assertFalse(children.isEmpty());
    }

    @Test(groups = {"integration"})
    public void testGetOrganizations() {

        NetworkParticipantServiceImpl serviceImpl = getInstance(NetworkParticipantServiceImpl.class);

        List<NetworkParticipant> children = serviceImpl.getOrganizations("999997");

        Assert.assertNotNull(children);
        Assert.assertEquals(children.size(), 4);
        Assert.assertEquals(children.get(0).getInttraCompanyId(), "999997");
        Assert.assertTrue(
                children
                        .stream()
                        .filter(x -> x.getInttraCompanyId().equals("999996"))
                        .findFirst()
                        .isPresent());
        Assert.assertTrue(
                children
                        .stream()
                        .filter(x -> x.getInttraCompanyId().equals("999995"))
                        .findFirst()
                        .isPresent());
        Assert.assertTrue(
                children
                        .stream()
                        .filter(x -> x.getInttraCompanyId().equals("999994"))
                        .findFirst()
                        .isPresent());
    }

    @Test(groups = {"integration"})
    public void testGetOrganizationsNotFound() {
        NetworkParticipantServiceImpl serviceImpl = getInstance(NetworkParticipantServiceImpl.class);

        List<NetworkParticipant> children = serviceImpl.getOrganizations("-1239123193");

        Assert.assertNotNull(children);
        Assert.assertTrue(children.isEmpty());
    }

    @Test(groups = {"integration"})
    public void testGetOrganizationsNoChildren() {
        NetworkParticipantServiceImpl serviceImpl = getInstance(NetworkParticipantServiceImpl.class);

        List<NetworkParticipant> children = serviceImpl.getOrganizations("999999");

        Assert.assertNotNull(children);
        Assert.assertTrue(children.size() == 1);
        Assert.assertEquals(children.get(0).getInttraCompanyId(), "999999");
    }
}
