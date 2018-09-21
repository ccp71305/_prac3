package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

public class SubscriptionServiceImplIntegrationTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testGetByHashKey() {
		SubscriptionServiceImpl subscriptionService = getInstance(SubscriptionServiceImpl.class);
		List<Subscription> subscriptions = subscriptionService.getSubscriptions();
		Assert.assertNotNull(subscriptions);
		Assert.assertTrue(subscriptions.size() > 0);
		Subscription found = subscriptions.get(0);
		Subscription byHashKey = subscriptionService.findByHashKey(found.getHashKey());
		Assert.assertNotNull(byHashKey);
		Assert.assertEquals(byHashKey, found);
	}
}
