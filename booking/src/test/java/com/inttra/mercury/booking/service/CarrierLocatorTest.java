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

		Input i  = new Input();
		i.setCarrierId(Optional.of(carrierId));
		
		CarrierLocator cl = new CarrierLocator(ps);

		Assert.assertEquals(cl.getParty(i), Optional.of(carrierId));
		
		Mockito.verify(ps).isValidInttraId(Mockito.eq(carrierId));
		Mockito.verifyNoMoreInteractions(ps);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableCarrierId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");		
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(carrierId))).thenReturn(false);
		Mockito.when(ps.resolveScac(Mockito.eq(carrierId))).thenReturn(Optional.empty());
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(Optional.empty());
		
		Input i  = new Input();
		i.setCarrierId(Optional.of(carrierId));
		i.setSubmitterId(Optional.of(aliasOwner));

		CarrierLocator cl = new CarrierLocator(ps);
		
		cl.getParty(i);

	}
	
	@Test
	public void testGetPartyWithScac() throws Exception {
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolveScac(Mockito.eq(scac))).thenReturn(Optional.of(carrierId));
				
		Input i  = new Input();
		i.setCarrierId(Optional.of(scac));
		
		CarrierLocator cl = new CarrierLocator(ps);

		Assert.assertEquals(cl.getParty(i), Optional.of(carrierId));
		
		Mockito.verify(ps).isValidInttraId(Mockito.eq(scac));
		Mockito.verify(ps).resolveScac(Mockito.eq(scac));
		Mockito.verifyNoMoreInteractions(ps);

	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(alias))).thenReturn(false);
		Mockito.when(ps.resolveScac(Mockito.eq(alias))).thenReturn(Optional.empty());
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(Optional.of(carrierId));

		Input i = new Input();
		i.setSubmitterId(Optional.of(aliasOwner));
		i.setCarrierId(Optional.of(alias));
		
		CarrierLocator cl = new CarrierLocator(ps);

		Assert.assertEquals(cl.getParty(i), Optional.of(carrierId));
		
		Mockito.verify(ps).isValidInttraId(Mockito.eq(alias));
		Mockito.verify(ps).resolveScac(Mockito.eq(alias));
		Mockito.verify(ps).resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias));
		Mockito.verifyNoMoreInteractions(ps);
	}
	
	@Test
	public void testGetPartyWithNoCarrierId() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getCarrierId()).thenReturn(Optional.empty());

		CarrierLocator cl = new CarrierLocator(ps);
		
		Optional<String> carrierId = cl.getParty(i);
		
		Assert.assertEquals(carrierId, Optional.empty());
	}

}
