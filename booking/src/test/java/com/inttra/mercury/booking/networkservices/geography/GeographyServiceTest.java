package com.inttra.mercury.booking.networkservices.geography;

import java.util.Optional;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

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
	
	@Test(groups = { "integration" })
	public void testGetGeographyById() throws Exception {
		GeographyService service = getInstance(GeographyService.class);
		Optional<Geography> newYork = service.getGeographyById(304030);
		Assert.assertNotNull(newYork);
		Assert.assertTrue(newYork.isPresent());
		Assert.assertEquals(newYork.get().getLocationName(), "New York");
	}

	@Test(groups = { "integration" })
	public void testGetGeographyByIdNotFound() throws Exception {
		GeographyService service = getInstance(GeographyService.class);
		Optional<Geography> notFound = service.getGeographyById(-999999);
		Assert.assertNotNull(notFound);
		Assert.assertFalse(notFound.isPresent());
	}

}
