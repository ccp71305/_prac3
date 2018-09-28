package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.template.model.TemplateSummary;

import java.util.List;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

public class TemplateSummaryDaoTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testFindByCompanyId() {
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);
		User user1 = TestSupport.genRandomUser(999998);
		
		TemplateSummary summary0 = new TemplateSummary(user0, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary0);
		
		TemplateSummary summary1 = new TemplateSummary(user1, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary1);
		
		List<TemplateSummary> found = templateSummaryDao.findByCompanyId(user0.getCompanyId());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.size() > 0);
		Assert.assertTrue(found.contains(summary0));
	}
	
	@Test(groups={"integration"})
	public void testFindByCompanyIdAndUserId() {
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);
		User user1 = TestSupport.genRandomUser(999998);
		User user2 = TestSupport.genRandomUser(999999);
		
		TemplateSummary summary0 = new TemplateSummary(user0, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary0);

		TemplateSummary summary1 = new TemplateSummary(user1, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary1);

		TemplateSummary summary2 = new TemplateSummary(user2, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary2);

		List<TemplateSummary> found = templateSummaryDao.findByCompanyIdAndUserId(user0.getCompanyId(), user0.getUserId());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.size() > 0);
		Assert.assertTrue(found.stream().allMatch(x -> new Integer(x.getAudit().getCreatedById()).equals(user0.getUserId())));

	}
	
	@Test(groups={"integration"})
	public void testFindByCompanyIdUserIdAndName() {
		
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		TemplateSummary summary0 = new TemplateSummary(user0, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary0);

		Optional<TemplateSummary> found = templateSummaryDao.findByCompanyIdUserIdAndName(summary0.getCompanyId(), new Integer(summary0.getAudit().getCreatedById()), summary0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), summary0);
		
		Optional<TemplateSummary> notFound = templateSummaryDao.findByCompanyIdUserIdAndName(summary0.getCompanyId(), new Integer(summary0.getAudit().getCreatedById()), TestSupport.genRandomString("TEMPLATE_"));
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		

	}
	
	@Test(groups = {"integration"})
	public void testDelete() throws Exception {
		
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		TemplateSummary summary0 = new TemplateSummary(user0, TestSupport.genRandomString("TEMPLATE_"));
		templateSummaryDao.save(summary0);

		Optional<TemplateSummary> found = templateSummaryDao.findByCompanyIdUserIdAndName(user0.getCompanyId(), user0.getUserId(), summary0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), summary0);
		
		templateSummaryDao.delete(user0.getCompanyId(), user0.getUserId(), summary0.getName());

		Optional<TemplateSummary> notFound = templateSummaryDao.findByCompanyIdUserIdAndName(user0.getCompanyId(), user0.getUserId(), summary0.getName());
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		
	}


}
