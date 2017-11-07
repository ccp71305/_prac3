package com.inttra.mercury.booking.service;

import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Input;

public class SubmitterLocatorTest {

	@Test
	public void testGetPartyWithInttraId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(submitterId))).thenReturn(true);
		
		Input input = new Input();
		input.setSubmitterId(Optional.of(submitterId));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);

		Assert.assertEquals(submitterLocator.getParty(input), Optional.of(submitterId));
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(submitterId));
		Mockito.verifyNoMoreInteractions(platformService);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableSubmitterId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.isValidInttraId(Mockito.eq(submitterId))).thenReturn(false);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterId))).thenReturn(Optional.empty());

		Input input = new Input();
		input.setSubmitterId(Optional.of(submitterId));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);
		
		submitterLocator.getParty(input);
	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {
		
		String submitterAlias = TestSupport.genRandomString("ALIAS_");
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias))).thenReturn(Optional.of(submitterId));

		Input input = new Input();
		input.setSubmitterId(Optional.of(submitterAlias));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);

		Assert.assertEquals(submitterLocator.getParty(input), Optional.of(submitterId));
		
		Mockito.verify(platformService).isValidInttraId(Mockito.eq(submitterAlias));
		Mockito.verify(platformService).resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias));
		Mockito.verifyNoMoreInteractions(platformService);
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidAlias() throws Exception {

		String alias = TestSupport.genRandomString("ALIAS_");
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(alias))).thenReturn(Optional.empty());
				
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getSubmitterId()).thenReturn(Optional.of(alias));
		
		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);

		submitterLocator.getParty(input);

	}
	
	@Test
	public void testGetPartyWithNoSubmitterId() throws Exception {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
				
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getSubmitterId()).thenReturn(Optional.empty());

		SubmitterLocator submitterLocator = new SubmitterLocator(platformService);
		
		Optional<String> submitterId = submitterLocator.getParty(input);
		
		Assert.assertEquals(submitterId, Optional.empty());

	}
	

}
