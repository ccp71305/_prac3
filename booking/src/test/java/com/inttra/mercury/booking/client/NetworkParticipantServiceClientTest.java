package com.inttra.mercury.booking.client;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;

public class NetworkParticipantServiceClientTest extends AbstractIntegrationTest {

	@Test(groups = {"integration"})
	public void testGetNetworkParticipantByInttraCompanyId() throws Exception {
		
		NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);
		
		NetworkParticipant networkParticipant = client.getNetworkParticipantByInttraCompanyId("800000");
		
		Assert.assertNotNull(networkParticipant);
		Assert.assertEquals(networkParticipant.getInttraCompanyId(), "800000");

	}
	
	@Test(groups = { "integration" })
	public  void testGetNetworkParticipantByIdNotFound() throws Exception {
		
		NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);
		
		NetworkParticipant networkParticipant = client.getNetworkParticipantByInttraCompanyId(TestSupport.genRandomString("NOT_FOUND_"));
		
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
		
		Alias alias = client.getAlias(String.valueOf(aliasOwner.getId()), TestSupport.genRandomString("NOT_FOUND_"));
		
		Assert.assertNull(alias);
	}
	
	@Test(groups = { "integration"})
	public void testGetNetworkParticpant() throws Exception {
		
		NetworkParticipantServiceClient client = getInstance(NetworkParticipantServiceClient.class);

		// inttra ID 1000 is always guaranteed to exist
		NetworkParticipant networkParticipant0 = client.getNetworkParticipantByInttraCompanyId("1000");
		
		client.getNetworkParticipant(String.valueOf(networkParticipant0.getId()));
		
		NetworkParticipant networkParticipant1 = client.getNetworkParticipant(String.valueOf(networkParticipant0.getId()));
		
		Assert.assertNotNull(networkParticipant1);
		Assert.assertEquals(networkParticipant1, networkParticipant0);
		

	}
	
}
