package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

public class SubscriptionServiceImplIntegrationTest extends AbstractIntegrationTest {

	@Test(groups={"integration"}, enabled=false)
	public void testGetByHashKey() {
		SubscriptionServiceImpl subscriptionService = getInstance(SubscriptionServiceImpl.class);

		// grab all of the subscriptions, should be at least one
		List<Subscription> subscriptions = subscriptionService.getSubscriptions();
		Assert.assertNotNull(subscriptions);
		Assert.assertTrue(subscriptions.size() > 0);
		
		// pick one and verify that we can find it by its ID
		Subscription found = subscriptions.get(0);
		Subscription byHashKey = subscriptionService.findByHashKey(found.getHashKey());
		
		Assert.assertNotNull(byHashKey);
		Assert.assertEquals(byHashKey, found);
	}
}
