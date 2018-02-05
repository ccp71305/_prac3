package com.inttra.mercury.booking.networkservices.geography;

import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.geography.model.Country;

public class GeographyServiceTest extends AbstractIntegrationTest {

	@Test(groups = { "integration"})
	public void testGetCountryById() throws Exception {
		GeographyService service = getInstance(GeographyService.class);
		Optional<Country> china = service.getCountryById(1890);
		Assert.assertNotNull(china);
		Assert.assertTrue(china.isPresent());
		Assert.assertEquals(china.get().getStandardName(), "CHINA");
	}
	
	@Test(groups = { "integration" })
	public void testGetCountryByIdNotFound() throws Exception {
		GeographyService service = getInstance(GeographyService.class);
		Optional<Country> notFound = service.getCountryById(-999999);
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
	}

}
