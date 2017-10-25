package com.inttra.mercury.booking.service;

import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Input;

public class CarrierLocatorTest {

	@Test
	public void testGetPartyWithInttraId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(carrierId))).thenReturn(true);

		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		
		CarrierLocator cl = new CarrierLocator(ps);

		Assert.assertEquals(cl.getParty(i), Optional.of(carrierId));
		
		Mockito.verify(i).getCarrierId();
		Mockito.verify(ps).isValidInttraId(Mockito.eq(carrierId));
		Mockito.verifyNoMoreInteractions(ps, i);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidInttraId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(carrierId))).thenReturn(false);
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.of(carrierId));
		
		CarrierLocator cl = new CarrierLocator(ps);
		
		cl.getParty(i);

	}
	
	@Test
	public void testGetPartyWithScac() throws Exception {
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolveScac(Mockito.eq(scac))).thenReturn(Optional.of(carrierId));
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.empty());
		Mockito.when(i.getCarrierScac()).thenReturn(Optional.of(scac));
		
		CarrierLocator cl = new CarrierLocator(ps);

		Assert.assertEquals(cl.getParty(i), Optional.of(carrierId));
		
		Mockito.verify(ps).resolveScac(Mockito.eq(scac));
		Mockito.verify(i).getCarrierId();
		Mockito.verify(i).getCarrierScac();
		Mockito.verifyNoMoreInteractions(ps, i);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidScac() throws Exception {

		String scac = TestSupport.genRandomString("SCAC_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolveScac(Mockito.eq(scac))).thenReturn(Optional.empty());
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.empty());
		Mockito.when(i.getCarrierScac()).thenReturn(Optional.of(scac));
		
		CarrierLocator cl = new CarrierLocator(ps);

		cl.getParty(i);

	}
	
	@Test
	public void testGetPartyWithNoInttraIdOrScac() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.empty());
		Mockito.when(i.getCarrierScac()).thenReturn(Optional.empty());

		CarrierLocator cl = new CarrierLocator(ps);
		
		Optional<String> carrierId = cl.getParty(i);
		
		Assert.assertEquals(carrierId, Optional.empty());
	}

}
