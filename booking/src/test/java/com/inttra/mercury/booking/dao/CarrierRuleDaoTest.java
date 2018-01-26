package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.CarrierRule;

public class CarrierRuleDaoTest extends AbstractIntegrationTest {

	private CarrierRule newConfiguredValidationRule(String carrierId) {
		
		CarrierRule rule = new CarrierRule(carrierId, "contractOrTariffNumberRequired");

		OffsetDateTime now = OffsetDateTime.now();

        Audit a = new Audit();
        a.setCreatedBy("stooge@test.com");
        a.setLastModifiedBy(a.getCreatedBy());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedDateUtc(now.toLocalDate());
        rule.setAudit(a);

        return rule;
        
	}
	
	@Test(groups={"integration"})
	public void testFindByCarrierIdAndRuleId() {
		
		CarrierRuleDao dao = getInstance(CarrierRuleDao.class);

		CarrierRule rule = newConfiguredValidationRule(TestSupport.genRandomString("CARRIER_"));

		dao.save(rule);
		
		Assert.assertNotNull(rule.getVersion());
		Assert.assertNotNull(rule.getRuleId());
		
		CarrierRule saved = dao.findByCarrierIdAndRuleId(rule.getCarrierId(), rule.getRuleId());
		
		Assert.assertNotNull(saved);
		Assert.assertEquals(rule, saved);
	}
	
	@Test(groups={"integration"})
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
	
	@Test(groups={"integration"})
	public void testDelete() {
		
		CarrierRuleDao dao = getInstance(CarrierRuleDao.class);

		CarrierRule rule = newConfiguredValidationRule(TestSupport.genRandomString("CARRIER_"));

		dao.save(rule);
		
		Assert.assertNotNull(rule.getVersion());
		Assert.assertNotNull(rule.getRuleId());
		
		CarrierRule saved = dao.findByCarrierIdAndRuleId(rule.getCarrierId(), rule.getRuleId());
		
		Assert.assertNotNull(saved);
		Assert.assertEquals(rule, saved);

		dao.delete(saved);
		
		Assert.assertNull(dao.findByCarrierIdAndRuleId(saved.getCarrierId(), saved.getRuleId()));
		
	}

}
