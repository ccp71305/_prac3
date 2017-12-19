package com.inttra.mercury.booking.service;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.NetworkParticipant;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;

public class SubmitterLocatorTest {

	@Test
	public void testGetPartyWithInttraId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveInttraId(Mockito.eq(submitterId))).thenReturn(new NetworkParticipant(0, submitterId, submitterId, null));
		
		Input input = new Input();
		input.addParty(new Party(PartyRole.SUBMITTER, submitterId));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);

		Party submitter = submitterLocator.getParty(input);
		
		Assert.assertNotNull(submitterId);
		Assert.assertNotNull(submitter.getPartyId());
		Assert.assertEquals(submitter.getPartyId(), submitterId);
		
		Mockito.verify(platformService).resolveInttraId(Mockito.eq(submitterId));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableSubmitterId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolveInttraId(Mockito.eq(submitterId))).thenReturn(null);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterId))).thenReturn(null);

		Input input = new Input();
		input.addParty(new Party(PartyRole.SUBMITTER, submitterId));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);
		
		submitterLocator.getParty(input);
	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {
		
		String submitterAlias = TestSupport.genRandomString("ALIAS_");
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias))).thenReturn(new NetworkParticipant(0, submitterId, submitterId, null));

		Input input = new Input();
		input.addParty(new Party(PartyRole.SUBMITTER, submitterAlias));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);

		Party submitter = submitterLocator.getParty(input);
		Assert.assertNotNull(submitter);
		Assert.assertNotNull(submitter.getPartyId());
		Assert.assertEquals(submitter.getPartyId(), submitterId);
		
		Mockito.verify(platformService).resolveInttraId(Mockito.eq(submitterAlias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidAlias() throws Exception {

		String alias = TestSupport.genRandomString("ALIAS_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(alias))).thenReturn(null);
				
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getSubmitterId()).thenReturn(alias);
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);

		submitterLocator.getParty(input);

	}
	
	@Test
	public void testGetPartyWithNoSubmitterId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
				
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getSubmitterId()).thenReturn(null);

		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);
		
		Party submitter = submitterLocator.getParty(input);
		
		Assert.assertNull(submitter);

	}
	

}
