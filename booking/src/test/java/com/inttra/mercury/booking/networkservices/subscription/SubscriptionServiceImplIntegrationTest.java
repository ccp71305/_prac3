package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.testng.Assert;
import org.testng.annotations.Test;

public class SubscriptionServiceImplIntegrationTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testGetSubscription() {
		SubscriptionServiceImpl subscriptionService = getInstance(SubscriptionServiceImpl.class);

		// grab all of the subscriptions, should be at least one
		List<Subscription> all = subscriptionService.getSubscriptions();
		Assert.assertNotNull(all);
		Assert.assertTrue(all.size() > 0);

		// group by company ID and verify that SubscriptionService::getSubscriptions returns the same data
		Map<Integer, List<Subscription>> byCompanyId = all.stream().collect(Collectors.groupingBy(x -> x.getInttraCompanyId()));
		for (Map.Entry<Integer, List<Subscription>> me : byCompanyId.entrySet()) {
			Integer inttraCompanyId = me.getKey();
			List<Subscription> subscriptions = me.getValue();
			List<Subscription> found = subscriptionService.getSubscriptions(inttraCompanyId);
			Assert.assertNotNull(found);
			Assert.assertTrue(subscriptions.size() > 0);
			Assert.assertEquals(found.size(), subscriptions.size());
			Assert.assertTrue(found.containsAll(subscriptions));
		}
	}
	
	@Test(groups={"integration"}, enabled=false)
	public void testGetByHashKey() {
		SubscriptionServiceImpl subscriptionService = getInstance(SubscriptionServiceImpl.class);

		// grab all of the subscriptions, should be at least one
		List<Subscription> all = subscriptionService.getSubscriptions();
		Assert.assertNotNull(all);
		Assert.assertTrue(all.size() > 0);
		
		// pick one and verify that we can find it by its ID
		Subscription found = all.get(0);
		Subscription byHashKey = subscriptionService.findByHashKey(found.getHashKey());
		
		Assert.assertNotNull(byHashKey);
		Assert.assertEquals(byHashKey, found);
	}
}
