package com.inttra.mercury.booking.util;

import java.util.Locale;
import java.util.MissingResourceException;

import javax.el.ELContext;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRoleType;

public class MessageSupportTest {

	@Test
	public void testGetStringDefaultLocale() throws Exception {

		MessageSupport messages = new MessageSupport("MessageSupportTest");
		
		String messageTemplate = messages.getString("testGetString");
		
		Assert.assertNotNull(messageTemplate);
		Assert.assertEquals(messageTemplate, "This is a test");
	}
	
	@Test
	public void testGetStringLocaleNotFoundUsesDefault() throws Exception {
		
		MessageSupport messages = new MessageSupport("MessageSupportTest");
		
		String messageTemplate = messages.getString("testGetString", Locale.forLanguageTag("fr_CA"));
		
		Assert.assertNotNull(messageTemplate);
		Assert.assertEquals(messageTemplate, "This is a test");

	}
	
	@Test(expectedExceptions = MissingResourceException.class)
	public void testGetStringNoBundle() throws Exception {
		
		MessageSupport messages = new MessageSupport(TestSupport.genRandomString("BUNDLE_"));
		
		messages.getString("testGetString", Locale.forLanguageTag("fr_CA"));
		
	}
	
	@Test
	public void testGetStringNotFound() throws Exception {
		
		MessageSupport messages = new MessageSupport("MessageSupportTest");
		
		String key = TestSupport.genRandomString("NOT_FOUND_");
		
		String messageTemplate = messages.getString(key);
		
		Assert.assertNotNull(messageTemplate);
		Assert.assertEquals(messageTemplate, String.format("Undefined key %s in locale %s", key, Locale.getDefault()));
		
	}

	@Test
	public void testGetStringOtherLocale() throws Exception {
		MessageSupport messages = new MessageSupport("MessageSupportTest");
		
		String messageTemplate = messages.getString("testGetString", Locale.forLanguageTag("es"));
		
		Assert.assertNotNull(messageTemplate);
		Assert.assertEquals(messageTemplate, "Esto es una prueba");

	}
	
	@Test
	public void testResolveMessage() throws Exception {
		
		MessageSupport messages = new MessageSupport("MessageSupportTest");
		
		Input input = new Input();
		input.addParty(new Party(PartyRoleType.CARRIER, "800000"));
		input.setBookingId("12345");
		input.setAction(BookingAction.REQUEST);
		
		ELContext context = MessageSupport.newELContext("input", input);
		
		String messageTemplate = messages.getString("testResolveMessage");
		Assert.assertNotNull(messageTemplate);
		
		String value = messages.resolveMessage("testResolveMessage", context);
		Assert.assertNotNull(value);
		Assert.assertEquals(value, "The input with carrierId 800000, bookingId 12345 and action REQUEST is being tested");
	}
}
