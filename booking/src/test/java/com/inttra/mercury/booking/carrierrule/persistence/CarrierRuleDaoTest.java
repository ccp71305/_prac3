package com.inttra.mercury.booking.carrierrule.persistence;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.persistence.CarrierRuleDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.util.CollectionSupport;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public class CarrierRuleDaoTest extends AbstractIntegrationTest {

	private CarrierRule newConfiguredValidationRule(String carrierId) {

		Condition condition0 = new Condition();
		condition0.setTarget(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID);
		condition0.setValues(CollectionSupport.set("304030"));

		Condition condition1 = new Condition();
		condition1.setTarget(ConditionTarget.BOOKER_COMPANY_ID);
		condition1.setValues(CollectionSupport.set("202", "219", "230"));

		CarrierRule rule = new CarrierRule(carrierId, "contractOrTariffNumberRequired", CollectionSupport.list(condition0, condition1));

		OffsetDateTime now = OffsetDateTime.now();

		Audit a = new Audit();
		a.setCreatedBy("stooge@test.com");
		a.setLastModifiedBy(a.getCreatedBy());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedDateUtc(now.toLocalDate());
		rule.setAudit(a);

		return rule;

	}

	@Test(groups = {"integration"})
	public void testFindByCarrierIdAndRuleId() {

		CarrierRuleDao dao = getInstance(CarrierRuleDao.class);

		CarrierRule rule = newConfiguredValidationRule(TestSupport.genRandomString("CARRIER_"));

		dao.save(rule);

		Assert.assertNotNull(rule.getVersion());
		Assert.assertNotNull(rule.getRuleId());

		DynamoHashAndSortKey<String, String> id = CarrierRule.builder()
			.carrierId(rule.getCarrierId())
			.ruleId(rule.getRuleId())
			.build();
		Optional<CarrierRule> saved = dao.findOne(id);

		Assert.assertTrue(saved.isPresent());
		Assert.assertEquals(rule, saved.get());
	}

	@Test(groups = {"integration"})
	public void testFindByCarrierId() {

		CarrierRuleDao dao = getInstance(CarrierRuleDao.class);

		String carrierId1 = TestSupport.genRandomString("CARRIER_");
		CarrierRule rule1 = newConfiguredValidationRule(carrierId1);
		CarrierRule rule2 = newConfiguredValidationRule(carrierId1);

		dao.save(rule1);
		dao.save(rule2);

		String carrierId2 = TestSupport.genRandomString("CARRIER_");
		CarrierRule rule3 = newConfiguredValidationRule(carrierId2);

		dao.save(rule3);

		List<CarrierRule> carrier1 = dao.findByCarrierId(carrierId1);
		Assert.assertNotNull(carrier1);
		Assert.assertEquals(carrier1.size(), 2);
		Assert.assertTrue(carrier1.contains(rule1));
		Assert.assertTrue(carrier1.contains(rule2));

		List<CarrierRule> carrier2 = dao.findByCarrierId(carrierId2);
		Assert.assertNotNull(carrier2);
		Assert.assertEquals(carrier2.size(), 1);
		Assert.assertTrue(carrier2.contains(rule3));


	}

	@Test(groups = {"integration"})
	public void testDelete() {

		CarrierRuleDao dao = getInstance(CarrierRuleDao.class);

		CarrierRule rule = newConfiguredValidationRule(TestSupport.genRandomString("CARRIER_"));

		dao.save(rule);

		Assert.assertNotNull(rule.getVersion());
		Assert.assertNotNull(rule.getRuleId());

		DynamoHashAndSortKey<String, String> id = CarrierRule.builder()
			.carrierId(rule.getCarrierId())
			.ruleId(rule.getRuleId())
			.build();
		Optional<CarrierRule> saved = dao.findOne(id);

		Assert.assertTrue(saved.isPresent());
		Assert.assertEquals(rule, saved.get());

		dao.delete(saved.get());

		Assert.assertFalse(dao.findOne(id).isPresent());

	}

}
