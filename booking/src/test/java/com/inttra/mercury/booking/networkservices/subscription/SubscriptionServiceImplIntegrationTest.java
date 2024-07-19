package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.condition.Operator;
import com.inttra.mercury.util.JsonSupport;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class SubscriptionServiceImplIntegrationTest extends AbstractIntegrationTest {

	@Test(groups={"integration"}, enabled = false)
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
			List<Subscription> subscriptions = me.getValue().stream().filter(s -> s.getActiveFlag()).collect(Collectors.toList());
			List<Subscription> found = subscriptionService.getSubscriptions(inttraCompanyId);
			Assert.assertNotNull(found);
			Assert.assertEquals(found.size(), subscriptions.size());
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

	@Test
	public void testSubscriptionSerialization() {
		String request = """
				{
					"hashKey": "b541673a-c7c2-4a92-932d-3e0c6830f321",
					"inttraCompanyId": 802441,
					"ediId": "CU2000",
					"moduleType": "Booking",
					"name": "Test Subscription",
					"groupName": "Test",
					"priority": 100,
					"conditions": [
						{
							"targetType": "REQUESTER",
							"operator": "EQ",
							"valueType": "INTTRA_COMPANY_ID",
							"values": [
								"802441"
							]
						}
					],
					"conditionOperator": "AND",
					"actions": [
						{
							"actionType": "EMAIL",
							"refId": "test@test.com"
						}
					],
					"activeFlag": true,
					"watermillAperakActions": [],
					"includeHTMLAttachment": false,
					"errorEmailActions": [],
					"removeAccentCharacters": false,
					"convertContainerCodes": false,
					"ediandSQSActions": [],
					"removeNewLineCharacters": false,
					"webHookActions": [],
					"aperakActions": [],
					"ediactions": [],
					"emailActions": [
						{
							"actionType": "EMAIL",
							"refId": "test@test.com"
						}
					]
				}
				""";

		Subscription testSubscription = Subscription.builder()
				.name("Test Subscription")
				.hashKey(UUID.randomUUID().toString())
				.inttraCompanyId(802441)
				.ediId("CU2000")
				.moduleType("Booking")
				.groupName("Test")
				.priority(100)
				.conditions(Collections.singletonList(Condition.bookingConditionBuilder()
													.targetType(TargetType.REQUESTER)
													.valueType(ValueType.INTTRA_COMPANY_ID)
													.operator(Operator.EQ)
													.values(Collections.singletonList("802441")).build()))
				.conditionOperator(ConditionOperator.AND)
				.actions(Collections.singletonList(Action.builder()
								.actionType(ActionType.EMAIL)
								.refId("test@test.com")
						.build()))
				.activeFlag(true)
				.build();

		//  Test  Serialization
		String serializedSubscription = JsonSupport.toJson(testSubscription);
		Assert.assertNotNull(serializedSubscription);
		Assert.assertTrue(serializedSubscription.length()  >  0);
		// Test Deserialization
		Subscription deSerObj = JsonSupport.fromJson(request, Subscription.class);
		Assert.assertNotNull(deSerObj);
		Assert.assertNotNull(deSerObj.getConditions());
		Assert.assertTrue(deSerObj.getConditions().size()  == 1);
		Assert.assertNotNull(deSerObj.getConditions().get(0));

		Assert.assertEquals(TargetType.REQUESTER, deSerObj.getConditions().get(0).getTargetType());
		Assert.assertEquals(ValueType.INTTRA_COMPANY_ID, deSerObj.getConditions().get(0).getValueType());
		Assert.assertEquals(Operator.EQ, deSerObj.getConditions().get(0).getOperator());
		Assert.assertEquals("802441", deSerObj.getConditions().get(0).getValues().get(0));

	}
}
