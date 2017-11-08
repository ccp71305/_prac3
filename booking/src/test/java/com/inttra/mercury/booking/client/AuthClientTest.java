package com.inttra.mercury.booking.client;


import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.booking.AbstractIntegrationTest;

public class AuthClientTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testGetToken() throws Exception {
		
		AuthClient authClient = getInstance(AuthClient.class);
		
		Token token = authClient.getToken();
		
		Assert.assertNotNull(token);
		Assert.assertEquals(token.getClientId(), "booking_app");
		
	}
	
}
