package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.template.model.TemplateSummary;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

public class TemplateSummaryDaoIntegrationTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testFindByCompanyId() {
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);
		User user1 = TestSupport.genRandomUser(999998);
		
		OffsetDateTime now = OffsetDateTime.now();
		
		TemplateSummary summary0 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		templateSummaryDao.save(summary0);
		
		TemplateSummary summary1 = new TemplateSummary(user1, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		templateSummaryDao.save(summary1);
		
		List<TemplateSummary> found = templateSummaryDao.findByCompanyId(user0.getCompanyId());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.size() > 0);
		Assert.assertTrue(found.contains(summary0));
		Assert.assertTrue(found.stream().allMatch(x -> x.getSortKey().startsWith("s_")));
	}
	
	@Test(groups={"integration"})
	public void testFindByCompanyIdAndCarrierId() throws Exception {
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		Integer carrierId = 888999;
		
		OffsetDateTime now = OffsetDateTime.now();

		TemplateSummary summary0 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		summary0.setCarrierId(carrierId);
		templateSummaryDao.save(summary0);

		TemplateSummary summary1 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		summary1.setCarrierId(carrierId);
		templateSummaryDao.save(summary1);

		TemplateSummary summary2 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		summary2.setCarrierId(888997);
		templateSummaryDao.save(summary2);

		Thread.sleep(1000);
		
		List<TemplateSummary> found = templateSummaryDao.findByCompanyIdAndCarrierId(user0.getCompanyId(), carrierId);
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.size() > 0);
		Assert.assertTrue(found.stream().allMatch(x -> x.getCarrierId().equals(carrierId)));
		Assert.assertTrue(found.stream().allMatch(x -> x.getSortKey().startsWith("s_")));
		Assert.assertTrue(found.contains(summary0));
		Assert.assertTrue(found.contains(summary1));

	}
	
	@Test(groups = { "integration" })
	public void testFindByCompanyIdAndPortOfDischargeLocationCode() {
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		String portOfDischargeLocationCode = "USSAV";

		OffsetDateTime now = OffsetDateTime.now();

		TemplateSummary summary0 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		summary0.setPortOfDischargeLocationCode("USNYC");
		templateSummaryDao.save(summary0);

		TemplateSummary summary1 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		summary1.setPortOfDischargeLocationCode(portOfDischargeLocationCode);
		templateSummaryDao.save(summary1);

		TemplateSummary summary2 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		summary2.setPortOfDischargeLocationCode(portOfDischargeLocationCode);
		templateSummaryDao.save(summary2);

		List<TemplateSummary> found = templateSummaryDao.findByCompanyIdAndPortOfDischargeLocationCode(user0.getCompanyId(), portOfDischargeLocationCode);
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.size() > 0);
		Assert.assertTrue(found.stream().allMatch(x -> x.getPortOfDischargeLocationCode().equals(portOfDischargeLocationCode)));
		Assert.assertTrue(found.contains(summary1));
		Assert.assertTrue(found.contains(summary2));
	}
	
	@Test(groups={"integration"})
	public void testFindByCompanyIdUserIdAndName() {
		
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);
		
		OffsetDateTime now = OffsetDateTime.now();

		TemplateSummary summary0 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		templateSummaryDao.save(summary0);

		Optional<TemplateSummary> found = templateSummaryDao.findByCompanyIdAndName(user0.getCompanyId(), summary0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), summary0);
		
		Optional<TemplateSummary> notFound = templateSummaryDao.findByCompanyIdAndName(user0.getCompanyId(), TestSupport.genRandomString("TEMPLATE_"));
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());

	}
	
	@Test(groups = {"integration"})
	public void testDelete() throws Exception {
		
		TemplateSummaryDao templateSummaryDao = getInstance(TemplateSummaryDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);
		
		OffsetDateTime now = OffsetDateTime.now();

		TemplateSummary summary0 = new TemplateSummary(user0, now, TestSupport.genRandomString("TEMPLATE_"),
				TestSupport.genRandomString("FORMAT_VERSION_"));
		templateSummaryDao.save(summary0);

		Optional<TemplateSummary> found = templateSummaryDao.findByCompanyIdAndName(user0.getCompanyId(), summary0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), summary0);
		
		templateSummaryDao.delete(user0.getCompanyId(), summary0.getName());

		Optional<TemplateSummary> notFound = templateSummaryDao.findByCompanyIdAndName(user0.getCompanyId(), summary0.getName());
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		
	}


}
