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
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.of(submitterId));
		
		SubmitterLocator sl = new SubmitterLocator(ps);

		Assert.assertEquals(sl.getParty(i), Optional.of(submitterId));
		
		Mockito.verify(i).getSubmitterId();
		Mockito.verify(ps).isValidInttraId(Mockito.eq(submitterId));
		Mockito.verifyNoMoreInteractions(ps, i);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidInttraId() throws Exception {
		
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.isValidInttraId(Mockito.eq(submitterId))).thenReturn(false);
		
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.of(submitterId));
		
		SubmitterLocator sl = new SubmitterLocator(ps);
		
		sl.getParty(i);
	}
	
	@Test
	public void testGetPartyWithAlias() throws Exception {
		
		String submitterAlias = TestSupport.genRandomString("ALIAS_");
		String submitterId = TestSupport.genRandomString("SHIPPER_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias))).thenReturn(Optional.of(submitterId));
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.empty());
		Mockito.when(i.getSubmitterAlias()).thenReturn(Optional.of(submitterAlias));
		
		SubmitterLocator sl = new SubmitterLocator(ps);

		Assert.assertEquals(sl.getParty(i), Optional.of(submitterId));
		
		Mockito.verify(ps).resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(submitterAlias));
		Mockito.verify(i).getSubmitterId();
		Mockito.verify(i).getSubmitterAlias();
		Mockito.verifyNoMoreInteractions(ps, i);
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetPartyWithInvalidAlias() throws Exception {

		String alias = TestSupport.genRandomString("ALIAS_");
		
		PlatformService ps = Mockito.mock(PlatformService.class);
		Mockito.when(ps.resolvePartyAlias(Mockito.eq(SubmitterLocator.INTTRA_ALIAS_OWNER), Mockito.eq(alias))).thenReturn(Optional.empty());
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.empty());
		Mockito.when(i.getSubmitterAlias()).thenReturn(Optional.of(alias));
		
		SubmitterLocator sl = new SubmitterLocator(ps);

		sl.getParty(i);

	}
	
	@Test
	public void testGetPartyWithNoInttraIdOrAlias() throws Exception {
		
		PlatformService ps = Mockito.mock(PlatformService.class);
				
		Input i = Mockito.mock(Input.class);
		Mockito.when(i.getSubmitterId()).thenReturn(Optional.empty());
		Mockito.when(i.getSubmitterAlias()).thenReturn(Optional.empty());

		SubmitterLocator sl = new SubmitterLocator(ps);
		
		Optional<String> submitterId = sl.getParty(i);
		
		Assert.assertEquals(submitterId, Optional.empty());

	}
	

}
