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
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(submitterId))).thenReturn(true);
		
		Input i = new Input();
		i.setSubmitterId(Optional.of(submitterId));
		
		SubmitterLocator sl = new SubmitterLocator(ps);

		Assert.assertEquals(sl.getParty(i), Optional.of(submitterId));
		
		Mockito.verify(ps).isValidInttraId(Mockito.eq(submitterId));
		Mockito.verifyNoMoreInteractions(ps);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithUnresolvableSubmitterId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(submitterId))).thenReturn(false);
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterId))).thenReturn(Optional.empty());

		Input i = new Input();
		i.setSubmitterId(Optional.of(submitterId));
		
		SubmitterLocator sl = new SubmitterLocator(ps);
		
		sl.getParty(i);
	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {
		
		String submitterAlias = TestSupport.genRandomString("ALIAS_");
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias))).thenReturn(Optional.of(submitterId));

		Input i = new Input();
		i.setSubmitterId(Optional.of(submitterAlias));
		
		SubmitterLocator sl = new SubmitterLocator(ps);

		Assert.assertEquals(sl.getParty(i), Optional.of(submitterId));
		
		Mockito.verify(ps).isValidInttraId(Mockito.eq(submitterAlias));
		Mockito.verify(ps).resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias));
		Mockito.verifyNoMoreInteractions(ps);
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidAlias() throws Exception {

		String alias = TestSupport.genRandomString("ALIAS_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(alias))).thenReturn(Optional.empty());
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.of(alias));
		
		SubmitterLocator sl = new SubmitterLocator(ps);

		sl.getParty(i);

	}
	
	@Test
	public void testGetPartyWithNoSubmitterId() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.empty());

		SubmitterLocator sl = new SubmitterLocator(ps);
		
		Optional<String> submitterId = sl.getParty(i);
		
		Assert.assertEquals(submitterId, Optional.empty());

	}
	

}
