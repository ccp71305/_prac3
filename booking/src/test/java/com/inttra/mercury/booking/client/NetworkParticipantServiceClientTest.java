package com.inttra.mercury.booking.client;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.util.CollectionSupport;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NetworkParticipantServiceClientTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantByInttraCompanyId() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant networkParticipant = client.getNetworkParticipantByInttraCompanyId("800000");

        Assert.assertNotNull(networkParticipant);
        Assert.assertEquals(networkParticipant.getInttraCompanyId(), "800000");
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantByIdNotFound() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant networkParticipant =
            client.getNetworkParticipantByInttraCompanyId(TestSupport.genRandomString("NOT_FOUND_"));

        Assert.assertNull(networkParticipant);
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantByScac() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant networkParticipant = client.getNetworkParticipantByScac("MAEU");

        Assert.assertNotNull(networkParticipant);
        Assert.assertEquals(networkParticipant.getInttraCompanyId(), "800000");
    }

    @Test(groups = {"integration"})
    public void testGetAlias() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant aliasOwner = client.getNetworkParticipantByInttraCompanyId("1000");

        Assert.assertNotNull(aliasOwner);

        Alias alias = client.getAlias(String.valueOf(aliasOwner.getId()), "CA20");

        Assert.assertNotNull(alias);
    }

    @Test(groups = {"integration"})
    public void testGetAliasNotFound() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant aliasOwner = client.getNetworkParticipantByInttraCompanyId("1000");

        Assert.assertNotNull(aliasOwner);

        Alias alias =
            client.getAlias(
                String.valueOf(aliasOwner.getId()), TestSupport.genRandomString("NOT_FOUND_"));

        Assert.assertNull(alias);
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticpant() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        // inttra ID 1000 is always guaranteed to exist
        NetworkParticipant networkParticipant0 = client.getNetworkParticipantByInttraCompanyId("1000");

        client.getNetworkParticipant(networkParticipant0.getId());

        NetworkParticipant networkParticipant1 =
            client.getNetworkParticipant(networkParticipant0.getId());

        Assert.assertNotNull(networkParticipant1);
        Assert.assertEquals(networkParticipant1, networkParticipant0);
    }

    @Test(groups = {"integration"})
    public void testVerifyConnections() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant beluga = client.getNetworkParticipantByInttraCompanyId("888999");
        Assert.assertNotNull(beluga);

        NetworkParticipant cormorant = client.getNetworkParticipantByInttraCompanyId("999999");
        Assert.assertNotNull(cormorant);

        Map<Integer, Boolean> results =
            client.verifyConnection(cormorant.getId(), CollectionSupport.set(beluga.getId()));

        Assert.assertNotNull(results);
        Assert.assertTrue(results.get(beluga.getId()));
    }

    @Test(groups = {"integration"})
    public void testVerifyConnectionsMultiple() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        NetworkParticipant beluga = client.getNetworkParticipantByInttraCompanyId("888999");
        Assert.assertNotNull(beluga);

        NetworkParticipant bowhead = client.getNetworkParticipantByInttraCompanyId("888998");
        Assert.assertNotNull(bowhead);

        NetworkParticipant cormorant = client.getNetworkParticipantByInttraCompanyId("999999");
        Assert.assertNotNull(cormorant);

        Map<Integer, Boolean> results =
            client.verifyConnection(
                cormorant.getId(), CollectionSupport.set(beluga.getId(), bowhead.getId()));

        Assert.assertNotNull(results);
        Assert.assertTrue(results.get(beluga.getId()));
        Assert.assertFalse(results.get(bowhead.getId()));
    }

    @Test(groups = {"integration"})
    public void testGetNetworkParticipantsByParentId() throws Exception {

        NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

        List<NetworkParticipant> children = client.getNetworkParticipantsByParentId(190);

        Assert.assertNotNull(children);
        Assert.assertEquals(children.size(), 3);
        Assert.assertTrue(children.stream().filter(x -> x.getId() == 191).findFirst().isPresent());
        Assert.assertTrue(children.stream().filter(x -> x.getId() == 192).findFirst().isPresent());
        Assert.assertTrue(children.stream().filter(x -> x.getId() == 193).findFirst().isPresent());
    }
}
