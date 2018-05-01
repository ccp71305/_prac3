package com.inttra.mercury.booking.validation;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionOperator;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.util.CollectionSupport;

public class ValidationContextTest {
	
	private ValidationContext newValidationContextWithMocks() {
		Booking booking = Mockito.mock(Booking.class);
		return newValidationContextWithMocks(booking, Collections.emptySet(), Collections.emptySet());
	}
	
	private ValidationContext newValidationContextWithMocks(Set<TransactionParty> resolvedParties) {
		Booking booking = Mockito.mock(Booking.class);
		return newValidationContextWithMocks(booking, resolvedParties, Collections.emptySet());
	}
	
	private ValidationContext newValidationContextWithMocks(Set<TransactionParty> resolvedParties, Set<LocationAdditionalInfo> resolvedLocations) {
		Booking booking = Mockito.mock(Booking.class);
		return newValidationContextWithMocks(booking, resolvedParties, resolvedLocations);
	}

	private ValidationContext newValidationContextWithMocks(Booking booking, Set<TransactionParty> resolvedParties, Set<LocationAdditionalInfo> resolvedLocations) {
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		return new ValidationContext(actor, booking, resolvedParties, resolvedLocations, Channel.WEB);
	}
	
	@Test
	public void testTestIn() {

		boolean oneIn = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(1, 2, 3), CollectionSupport.set(3, 4, 5));
		Assert.assertTrue(oneIn);
		
		boolean moreThanOneIn = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(1, 2, 3), CollectionSupport.set(2, 3, 4));
		Assert.assertTrue(moreThanOneIn);
		
		boolean noneIn1 = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(1, 2, 3), CollectionSupport.set(4, 5, 6));
		Assert.assertFalse(noneIn1);

		boolean noneIn2 = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(1, null), CollectionSupport.set(4, null));
		Assert.assertFalse(noneIn2);

		boolean emptyActual1 = ValidationContext.test(ConditionOperator.IN, Collections.emptySet(), CollectionSupport.set(4, 5, 6));
		Assert.assertFalse(emptyActual1);

		boolean emptyActual2 = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(null), CollectionSupport.set(4, 5, 6));
		Assert.assertFalse(emptyActual2);

		boolean emptyConfigured1 = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(4, 5, 6), Collections.emptySet());
		Assert.assertFalse(emptyConfigured1);

		boolean emptyConfigured2 = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(4, 5, 6), CollectionSupport.set(null));
		Assert.assertFalse(emptyConfigured2);

		boolean bothEmpty1 = ValidationContext.test(ConditionOperator.IN, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(bothEmpty1);

		boolean bothEmpty2 = ValidationContext.test(ConditionOperator.IN, CollectionSupport.set(null), CollectionSupport.set(null));
		Assert.assertFalse(bothEmpty2);

	}
	
	@Test
	public void testTestNotIn() {
		
		boolean oneIn = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(1, 2, 3), CollectionSupport.set(3, 4, 5));
		Assert.assertFalse(oneIn);
		
		boolean moreThanOneIn = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(1, 2, 3), CollectionSupport.set(2, 3, 4));
		Assert.assertFalse(moreThanOneIn);
		
		boolean noneIn1 = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(1, 2, 3), CollectionSupport.set(4, 5, 6));
		Assert.assertTrue(noneIn1);

		boolean noneIn2 = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(1, null), CollectionSupport.set(4, null));
		Assert.assertTrue(noneIn2);
		
		boolean emptyActual1 = ValidationContext.test(ConditionOperator.NOT_IN, Collections.emptySet(), CollectionSupport.set(4, 5, 6));
		Assert.assertFalse(emptyActual1);

		boolean emptyActual2 = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(null), CollectionSupport.set(4, 5, 6));
		Assert.assertFalse(emptyActual2);

		boolean emptyConfigured1 = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(4, 5, 6), Collections.emptySet());
		Assert.assertFalse(emptyConfigured1);

		boolean emptyConfigured2 = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(4, 5, 6), CollectionSupport.set(null));
		Assert.assertFalse(emptyConfigured2);

		boolean bothEmpty1 = ValidationContext.test(ConditionOperator.NOT_IN, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(bothEmpty1);

		boolean bothEmpty2 = ValidationContext.test(ConditionOperator.NOT_IN, CollectionSupport.set(null), CollectionSupport.set(null));
		Assert.assertFalse(bothEmpty2);
		
	}
	
	@Test
	public void testIsActivatedBookerCompanyIdIn() {

		Condition condition = new Condition(ConditionTarget.BOOKER_COMPANY_ID, ConditionOperator.IN, CollectionSupport.set("999994"));
		
		ValidationContext context1 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999994")
				.partyName(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertTrue(context1.isActivated(condition));
		
		ValidationContext context2 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999999")
				.partyName(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertFalse(context2.isActivated(condition));

		ValidationContext context3 = newValidationContextWithMocks();
		Assert.assertFalse(context3.isActivated(condition));

	}
	
	@Test
	public void testIsActivatedBookerCompanyIdNotIn() {

		Condition condition = new Condition(ConditionTarget.BOOKER_COMPANY_ID, ConditionOperator.NOT_IN, CollectionSupport.set("999994"));
		
		ValidationContext context1 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999994")
				.partyName(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertFalse(context1.isActivated(condition));
		
		ValidationContext context2 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999999")
				.partyName(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertTrue(context2.isActivated(condition));

		ValidationContext context3 = newValidationContextWithMocks();
		Assert.assertFalse(context3.isActivated(condition));

	}
	
	@Test
	public void testIsActivatedLocationIdIn() {
		
		Condition condition = new Condition(ConditionTarget.PLACE_OF_RECEIPT_LOCATION_ID, ConditionOperator.IN, CollectionSupport.set("12345"));
		
		ValidationContext context1 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12345, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12345",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context1.isActivated(condition));

		ValidationContext context2 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12349, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context2.isActivated(condition));

		ValidationContext context3 = newValidationContextWithMocks();
		Assert.assertFalse(context3.isActivated(condition));

	}
	
	@Test
	public void testIsActivatedLocationIdNotIn() {
		
		Condition condition = new Condition(ConditionTarget.PLACE_OF_RECEIPT_LOCATION_ID, ConditionOperator.NOT_IN, CollectionSupport.set("12345"));

		ValidationContext context1 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12345, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12345",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context1.isActivated(condition));

		ValidationContext context2 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12349, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context2.isActivated(condition));
		
		ValidationContext context3 = newValidationContextWithMocks();
		Assert.assertFalse(context3.isActivated(condition));

	}
	
	@Test
	public void testIsActivatedCountryIdIn() {

		Condition condition = new Condition(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID, ConditionOperator.IN, CollectionSupport.set("45678"));
		
		ValidationContext context1 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12345, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12345",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context1.isActivated(condition));

		ValidationContext context2 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12349, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context2.isActivated(condition));

		ValidationContext context3 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12340, TestSupport.genRandomString("GEO_"), null, 45677, null, null), 
						new Country(45677, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12340",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context3.isActivated(condition));

		ValidationContext context4 = newValidationContextWithMocks();
		Assert.assertFalse(context4.isActivated(condition));
		
	}
	
	@Test
	public void testIsActivatedChannelIn() {
		
		Condition condition = new Condition(ConditionTarget.CHANNEL, ConditionOperator.IN, CollectionSupport.set(String.valueOf(Channel.WEB), String.valueOf(Channel.DESKTOP)));
		
		Booking booking1 = Mockito.mock(Booking.class);
		Mockito.when(booking1.getChannel()).thenReturn(Channel.WEB);
		ValidationContext context1 = newValidationContextWithMocks(booking1, Collections.emptySet(), Collections.emptySet());
		Assert.assertTrue(context1.isActivated(condition));
		
		Booking booking2 = Mockito.mock(Booking.class);
		Mockito.when(booking2.getChannel()).thenReturn(Channel.DESKTOP);
		ValidationContext context2 = newValidationContextWithMocks(booking2, Collections.emptySet(), Collections.emptySet());
		Assert.assertTrue(context2.isActivated(condition));

		Booking booking3 = Mockito.mock(Booking.class);
		Mockito.when(booking3.getChannel()).thenReturn(Channel.EDI);
		ValidationContext context3 = newValidationContextWithMocks(booking3, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(context3.isActivated(condition));

	}

	@Test
	public void testIsActivatedChannelNotIn() {
		
		Condition condition = new Condition(ConditionTarget.CHANNEL, ConditionOperator.NOT_IN, CollectionSupport.set(String.valueOf(Channel.WEB), String.valueOf(Channel.DESKTOP)));
		
		Booking booking1 = Mockito.mock(Booking.class);
		Mockito.when(booking1.getChannel()).thenReturn(Channel.WEB);
		ValidationContext context1 = newValidationContextWithMocks(booking1, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(context1.isActivated(condition));
		
		Booking booking2 = Mockito.mock(Booking.class);
		Mockito.when(booking2.getChannel()).thenReturn(Channel.DESKTOP);
		ValidationContext context2 = newValidationContextWithMocks(booking2, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(context2.isActivated(condition));

		Booking booking3 = Mockito.mock(Booking.class);
		Mockito.when(booking3.getChannel()).thenReturn(Channel.EDI);
		ValidationContext context3 = newValidationContextWithMocks(booking3, Collections.emptySet(), Collections.emptySet());
		Assert.assertTrue(context3.isActivated(condition));

	}

	@Test
	public void testIsActivatedCountryIdNotIn() {

		Condition condition = new Condition(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID, ConditionOperator.NOT_IN, CollectionSupport.set("45678"));
		
		ValidationContext context1 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12345, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12345",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context1.isActivated(condition));

		ValidationContext context2 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12349, TestSupport.genRandomString("GEO_"), null, 45678, null, null), 
						new Country(45678, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context2.isActivated(condition));

		ValidationContext context3 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(12340, TestSupport.genRandomString("GEO_"), null, 45677, null, null), 
						new Country(45677, TestSupport.genRandomString("COUNTRY_"), null, null),
						"12340",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context3.isActivated(condition));

		ValidationContext context4 = newValidationContextWithMocks();
		Assert.assertFalse(context4.isActivated(condition));
		
	}
	
	@Test
	public void testIsActivatedBookerAndCountry() {

		List<Condition> conditions = CollectionSupport.list(
				new Condition(ConditionTarget.BOOKER_COMPANY_ID, ConditionOperator.IN, CollectionSupport.set("999999")),
				new Condition(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID, ConditionOperator.IN, CollectionSupport.set("2075")));

		ValidationContext context1 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(304030, TestSupport.genRandomString("GEO_"), null, 2075, null, null), 
						new Country(2075, TestSupport.genRandomString("COUNTRY_"), null, null),
						"304030",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context1.isActivated(conditions));

		ValidationContext context2 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, null), 
						new Country(1890, TestSupport.genRandomString("COUNTRY_"), null, null),
						"222349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context2.isActivated(conditions));

		ValidationContext context3 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999994")
						.partyName(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(304030, TestSupport.genRandomString("GEO_"), null, 2075, null, null), 
						new Country(2075, TestSupport.genRandomString("COUNTRY_"), null, null),
						"304030",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context3.isActivated(conditions));

		ValidationContext context4 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999994")
						.partyName(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, null), 
						new Country(1890, TestSupport.genRandomString("COUNTRY_"), null, null),
						"222349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context4.isActivated(conditions));

	}
	
	@Test
	public void testIsActivatedCountryButNotLocation() {

		List<Condition> conditions = CollectionSupport.list(
				new Condition(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID, ConditionOperator.IN, CollectionSupport.set("1890")),
				new Condition(ConditionTarget.PLACE_OF_RECEIPT_LOCATION_ID, ConditionOperator.NOT_IN, CollectionSupport.set("222349")));

		ValidationContext context1 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222347, TestSupport.genRandomString("GEO_"), null, 1890, null, null), 
						new Country(1890, TestSupport.genRandomString("COUNTRY_"), null, null),
						"222347",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context1.isActivated(conditions));

		ValidationContext context2 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, null), 
						new Country(1890, TestSupport.genRandomString("COUNTRY_"), null, null),
						"222349",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context2.isActivated(conditions));

		ValidationContext context3 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(304030, TestSupport.genRandomString("GEO_"), null, 2075, null, null), 
						new Country(2075, TestSupport.genRandomString("COUNTRY_"), null, null),
						"304030",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context3.isActivated(conditions));
	}

}
