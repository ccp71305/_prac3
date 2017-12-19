package com.inttra.mercury.booking.service;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.NetworkParticipant;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;

public class CarrierLocatorTest {

	@Test
	public void testGetPartyWithInttraId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveInttraId(Mockito.eq(carrierId))).thenReturn(new NetworkParticipant(0, carrierId, carrierId, null));

		Input input = new Input();
		input.addParty(new Party(PartyRole.CARRIER, carrierId));
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);
		
		Mockito.verify(platformService).resolveInttraId(Mockito.eq(carrierId));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableCarrierId() throws Exception {
		
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");		
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveInttraId(Mockito.eq(carrierId))).thenReturn(null);
		Mockito.when(platformService.resolveScac(Mockito.eq(carrierId))).thenReturn(null);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(null);
		
		Input input = new Input();
		input.addParty(new Party(PartyRole.CARRIER, alias));
		input.addParty(new Party(PartyRole.SUBMITTER, aliasOwner));

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		carrierLocator.getParty(input);

	}
	
	@Test
	public void testGetPartyWithScac() throws Exception {
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveScac(Mockito.eq(scac))).thenReturn(new NetworkParticipant(0, carrierId, carrierId, null));
				
		Input input = new Input();
		input.addParty(new Party(PartyRole.CARRIER, scac));
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);
		
		Mockito.verify(platformService).resolveInttraId(Mockito.eq(scac));
		Mockito.verify(platformService).resolveScac(Mockito.eq(scac));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String alias = TestSupport.genRandomString("ALIAS_");
		String aliasOwner = TestSupport.genRandomString("ALIAS_OWNER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveInttraId(Mockito.eq(alias))).thenReturn(null);
		Mockito.when(platformService.resolveScac(Mockito.eq(alias))).thenReturn(null);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias))).thenReturn(new NetworkParticipant(0, carrierId, carrierId, null));

		Input input = new Input();
		input.addParty(new Party(PartyRole.SUBMITTER, aliasOwner));
		input.addParty(new Party(PartyRole.CARRIER, alias));
		
		CarrierLocator carrierLocator = new CarrierLocator(platformService);

		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNotNull(carrier);
		Assert.assertNotNull(carrier.getPartyId());
		Assert.assertEquals(carrier.getPartyId(), carrierId);
		
		Mockito.verify(platformService).resolveInttraId(Mockito.eq(alias));
		Mockito.verify(platformService).resolveScac(Mockito.eq(alias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(aliasOwner), Mockito.eq(alias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test
	public void testGetPartyWithNoCarrierId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
				
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getCarrierId()).thenReturn(null);

		CarrierLocator carrierLocator = new CarrierLocator(platformService);
		
		Party carrier = carrierLocator.getParty(input);
		
		Assert.assertNull(carrier);
	}

}
