package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.template.model.Template;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

public class TemplateDaoTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testFindByCompanyIdAndName() {
		
		TemplateDao templateDao = getInstance(TemplateDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);
		
		OffsetDateTime now = OffsetDateTime.now();

		Template template0 = new Template(user0, now, TestSupport.genRandomString("TEMPLATE_"), 
				TestSupport.genRandomString("DATA_"), TestSupport.genRandomString("FORMAT_VERSION_"));
		templateDao.save(template0);

		Optional<Template> found = templateDao.findByCompanyIdAndName(user0.getCompanyId(), template0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), template0);
		
		Optional<Template> notFound = templateDao.findByCompanyIdAndName(user0.getCompanyId(), TestSupport.genRandomString("TEMPLATE_"));
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		

	}
	
	@Test(groups = {"integration"})
	public void testDelete() throws Exception {
		
		TemplateDao templateDao = getInstance(TemplateDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		OffsetDateTime now = OffsetDateTime.now();

		Template template0 = new Template(user0, now, TestSupport.genRandomString("TEMPLATE_"), 
				TestSupport.genRandomString("DATA_"), TestSupport.genRandomString("FORMAT_VERSION_"));
		templateDao.save(template0);

		Optional<Template> found = templateDao.findByCompanyIdAndName(user0.getCompanyId(), template0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), template0);
		
		templateDao.delete(user0.getCompanyId(), template0.getName());

		Optional<Template> notFound = templateDao.findByCompanyIdAndName(user0.getCompanyId(), template0.getName());
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		
	}

}
