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
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(carrierId))).thenReturn(true);

		Input input = new Input();
		input.setCarrierId(Optional.of(carrierId));
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Assert.assertEquals(carrierLocator.getParty(input), Optional.of(carrierId));
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(carrierId));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableCarrierId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");		
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(carrierId))).thenReturn(false);
		Mockito.when(platformService.resolveScac(Mockito.eq(carrierId))).thenReturn(Optional.empty());
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(Optional.empty());
		
		Input input = new Input();
		input.setCarrierId(Optional.of(carrierId));
		input.setSubmitterId(Optional.of(aliasOwner));

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		carrierLocator.getParty(input);

	}
	
	@Test
	public void testGetPartyWithScac() throws Exception {
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveScac(Mockito.eq(scac))).thenReturn(Optional.of(carrierId));
				
		Input input = new Input();
		input.setCarrierId(Optional.of(scac));
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Assert.assertEquals(carrierLocator.getParty(input), Optional.of(carrierId));
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(scac));
		Mockito.verify(platformService).resolveScac(Mockito.eq(scac));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(alias))).thenReturn(false);
		Mockito.when(platformService.resolveScac(Mockito.eq(alias))).thenReturn(Optional.empty());
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(Optional.of(carrierId));

		Input input = new Input();
		input.setSubmitterId(Optional.of(aliasOwner));
		input.setCarrierId(Optional.of(alias));
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Assert.assertEquals(carrierLocator.getParty(input), Optional.of(carrierId));
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(alias));
		Mockito.verify(platformService).resolveScac(Mockito.eq(alias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test
	public void testGetPartyWithNoCarrierId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
				
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getCarrierId()).thenReturn(Optional.empty());

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		Optional<String> carrierId = carrierLocator.getParty(input);
		
		Assert.assertEquals(carrierId, Optional.empty());
	}

}
