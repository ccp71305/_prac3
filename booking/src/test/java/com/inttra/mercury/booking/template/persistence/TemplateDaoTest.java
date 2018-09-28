package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.template.model.Template;

import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

public class TemplateDaoTest extends AbstractIntegrationTest {

	@Test(groups={"integration"})
	public void testFindByCompanyIdUserIdAndName() {
		
		TemplateDao templateDao = getInstance(TemplateDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		Template template0 = new Template(user0, TestSupport.genRandomString("TEMPLATE_"), TestSupport.genRandomString("DATA_"));
		templateDao.save(template0);

		Optional<Template> found = templateDao.findByCompanyIdUserIdAndName(user0.getCompanyId(), user0.getUserId(), template0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), template0);
		
		Optional<Template> notFound = templateDao.findByCompanyIdUserIdAndName(user0.getCompanyId(), user0.getUserId(), TestSupport.genRandomString("TEMPLATE_"));
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		

	}
	
	@Test(groups = {"integration"})
	public void testDelete() throws Exception {
		
		TemplateDao templateDao = getInstance(TemplateDao.class);
		
		User user0 = TestSupport.genRandomUser(999999);

		Template template0 = new Template(user0, TestSupport.genRandomString("TEMPLATE_"), TestSupport.genRandomString("DATA_"));
		templateDao.save(template0);

		Optional<Template> found = templateDao.findByCompanyIdUserIdAndName(user0.getCompanyId(), user0.getUserId(), template0.getName());
		
		Assert.assertNotNull(found);
		Assert.assertTrue(found.isPresent());
		Assert.assertEquals(found.get(), template0);
		
		templateDao.delete(user0.getCompanyId(), user0.getUserId(), template0.getName());

		Optional<Template> notFound = templateDao.findByCompanyIdUserIdAndName(user0.getCompanyId(), user0.getUserId(), template0.getName());
		
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
		
	}

}
