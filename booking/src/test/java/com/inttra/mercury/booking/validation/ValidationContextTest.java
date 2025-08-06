package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
		NetworkParticipantService networkParticipantService = Mockito.mock(NetworkParticipantService.class);
		return new ValidationContext(actor, booking, resolvedParties, Collections.emptySet(), resolvedLocations, booking.getChannel(), Collections.emptySet(), Collections.emptySet(), networkParticipantService);
	}
	
	@Test
	public void testTestIn() {

		boolean oneIn = ValidationContext.test(Operator.IN, CollectionSupport.set(1, 2, 3), CollectionSupport.list(3, 4, 5));
		Assert.assertTrue(oneIn);
		
		boolean moreThanOneIn = ValidationContext.test(Operator.IN, CollectionSupport.set(1, 2, 3), CollectionSupport.list(2, 3, 4));
		Assert.assertTrue(moreThanOneIn);
		
		boolean noneIn1 = ValidationContext.test(Operator.IN, CollectionSupport.set(1, 2, 3), CollectionSupport.list(4, 5, 6));
		Assert.assertFalse(noneIn1);

		boolean noneIn2 = ValidationContext.test(Operator.IN, CollectionSupport.set(1, null), CollectionSupport.list(4, null));
		Assert.assertFalse(noneIn2);

		boolean emptyActual1 = ValidationContext.test(Operator.IN, Collections.emptySet(), CollectionSupport.list(4, 5, 6));
		Assert.assertFalse(emptyActual1);

		boolean emptyActual2 = ValidationContext.test(Operator.IN, CollectionSupport.set(null), CollectionSupport.list(4, 5, 6));
		Assert.assertFalse(emptyActual2);

		boolean emptyConfigured1 = ValidationContext.test(Operator.IN, CollectionSupport.set(4, 5, 6), Collections.emptyList());
		Assert.assertFalse(emptyConfigured1);

		boolean emptyConfigured2 = ValidationContext.test(Operator.IN, CollectionSupport.set(4, 5, 6), CollectionSupport.list(null));
		Assert.assertFalse(emptyConfigured2);

		boolean bothEmpty1 = ValidationContext.test(Operator.IN, Collections.emptySet(), Collections.emptyList());
		Assert.assertFalse(bothEmpty1);

		boolean bothEmpty2 = ValidationContext.test(Operator.IN, CollectionSupport.set(null), CollectionSupport.list(null));
		Assert.assertFalse(bothEmpty2);

	}
	
	@Test
	public void testTestNotIn() {
		
		boolean oneIn = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(1, 2, 3), CollectionSupport.list(3, 4, 5));
		Assert.assertFalse(oneIn);
		
		boolean moreThanOneIn = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(1, 2, 3), CollectionSupport.list(2, 3, 4));
		Assert.assertFalse(moreThanOneIn);
		
		boolean noneIn1 = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(1, 2, 3), CollectionSupport.list(4, 5, 6));
		Assert.assertTrue(noneIn1);

		boolean noneIn2 = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(1, null), CollectionSupport.list(4, null));
		Assert.assertTrue(noneIn2);
		
		boolean emptyActual1 = ValidationContext.test(Operator.NOT_IN, Collections.emptySet(), CollectionSupport.list(4, 5, 6));
		Assert.assertFalse(emptyActual1);

		boolean emptyActual2 = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(null), CollectionSupport.list(4, 5, 6));
		Assert.assertFalse(emptyActual2);

		boolean emptyConfigured1 = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(4, 5, 6), Collections.emptyList());
		Assert.assertFalse(emptyConfigured1);

		boolean emptyConfigured2 = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(4, 5, 6), CollectionSupport.list(null));
		Assert.assertFalse(emptyConfigured2);

		boolean bothEmpty1 = ValidationContext.test(Operator.NOT_IN, Collections.emptySet(), Collections.emptyList());
		Assert.assertFalse(bothEmpty1);

		boolean bothEmpty2 = ValidationContext.test(Operator.NOT_IN, CollectionSupport.set(null), CollectionSupport.list(null));
		Assert.assertFalse(bothEmpty2);
		
	}
	
	@Test
	public void testIsActivatedBookerCompanyIdIn() {

		Condition condition = new Condition(TargetType.BOOKER, Operator.IN, ValueType.INTTRA_COMPANY_ID, CollectionSupport.list("999994"));
		
		ValidationContext context1 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999994")
				.partyName1(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertTrue(context1.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));
		
		ValidationContext context2 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999999")
				.partyName1(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertFalse(context2.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

		ValidationContext context3 = newValidationContextWithMocks();
		Assert.assertFalse(context3.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

	}
	
	@Test
	public void testIsActivatedBookerCompanyIdNotIn() {

		Condition condition = new Condition(TargetType.BOOKER, Operator.NOT_IN, ValueType.INTTRA_COMPANY_ID, CollectionSupport.list("999994"));
		
		ValidationContext context1 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999994")
				.partyName1(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertFalse(context1.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));
		
		ValidationContext context2 = newValidationContextWithMocks(CollectionSupport.set(
				SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId("999999")
				.partyName1(TestSupport.genRandomString("BOOKER_"))
				.build()));
		Assert.assertTrue(context2.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

		ValidationContext context3 = newValidationContextWithMocks();
		Assert.assertFalse(context3.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

	}
	
	@Test
	public void testIsActivatedLocationIdIn() {
		
		Condition placeOfReceiptCondition = new Condition(TargetType.PLACE_OF_RECEIPT, Operator.IN, ValueType.UNLOC, CollectionSupport.list("ADENC"));
		
		List<ValidationContext> contexts = genLocationCountryValidationContexts();
		
		// 206153/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(0).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none matches
		Assert.assertTrue(contexts.get(1).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 223017/1892 -> doesn't match
		Assert.assertFalse(contexts.get(2).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 doesn't match 
		Assert.assertFalse(contexts.get(4).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 206153/1844 doesn't match
		Assert.assertFalse(contexts.get(5).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 doesn't match
		Assert.assertFalse(contexts.get(6).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(7).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 223017/1892 -> 222222/1890 doesn't match
		Assert.assertFalse(contexts.get(8).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));
		
		Condition placeOfDeliveryCondition = new Condition(TargetType.PLACE_OF_DELIVERY, Operator.IN, ValueType.UNLOC, CollectionSupport.list("USVKJ"));

		// 206153/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(0).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none doesn't match
		Assert.assertFalse(contexts.get(1).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 223017/1892 -> doesn't match
		Assert.assertFalse(contexts.get(2).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 doesn't match 
		Assert.assertFalse(contexts.get(4).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 206153/1844 doesn't match
		Assert.assertFalse(contexts.get(5).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 matches
		Assert.assertTrue(contexts.get(6).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 matches
		Assert.assertTrue(contexts.get(7).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 223017/1892 -> 222222/1890 doesn't match
		Assert.assertFalse(contexts.get(8).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

	}
	
	@Test
	public void testIsActivatedLocationIdNotIn() {
		
		Condition placeOfReceiptCondition = new Condition(TargetType.PLACE_OF_RECEIPT, Operator.NOT_IN, ValueType.UNLOC, CollectionSupport.list("ADENC"));

		List<ValidationContext> contexts = genLocationCountryValidationContexts();

		// 206153/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(0).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none doesn't match
		Assert.assertFalse(contexts.get(1).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 223017/1892 -> matches
		Assert.assertTrue(contexts.get(2).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 matches
		Assert.assertTrue(contexts.get(4).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 206153/1844 doesn't match
		Assert.assertFalse(contexts.get(5).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 doesn't match
		Assert.assertFalse(contexts.get(6).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(7).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// delivery location NOT 294418/2075
		Condition placeOfDeliveryCondition = new Condition(TargetType.PLACE_OF_DELIVERY, Operator.NOT_IN, ValueType.UNLOC, CollectionSupport.list("USVKJ"));

		// 206153/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(0).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none doesn't match
		Assert.assertFalse(contexts.get(1).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 223017/1892 -> none doesn't match
		Assert.assertFalse(contexts.get(2).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 matches
		Assert.assertTrue(contexts.get(4).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 206153/1844 matches
		Assert.assertTrue(contexts.get(5).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 doesn't match
		Assert.assertFalse(contexts.get(6).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(7).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));
		
		// 223017/1892 -> 222222/1890 matches
		Assert.assertTrue(contexts.get(8).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

	}
	
	private List<ValidationContext> genLocationCountryValidationContexts() {
		
		List<ValidationContext> contexts = new ArrayList<ValidationContext>();

		// 206153/1844 -> 294418/2075
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(
								LocationType.PlaceOfReceipt, 
									new Geography(206153, TestSupport.genRandomString("GEO_"), null, 1844, null, "ADENC", "AD"),
								new Country(1844, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("AD").build()),
										null),
								"ADENC",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_")),
						new LocationAdditionalInfo(LocationType.PlaceOfDelivery, 
								new Geography(294418, TestSupport.genRandomString("GEO_"), null, 2075, null, "USVKJ", "US"),
								new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
								"USVKJ",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));
		
		// 206153/1844 -> none
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(
								LocationType.PlaceOfReceipt, 
								new Geography(206153, TestSupport.genRandomString("GEO_"), null, 1844, null, "ADENC","AD"),
								new Country(1844, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("AD").build()),
										null),
								"ADESC",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));

		// 223017/1892 -> none
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
								new Geography(223017, TestSupport.genRandomString("GEO_"), null, 1892, null, "CRABG", "CR"),
								new Country(1892, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CR").build()),
										null),
								"CRABG",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));
		
		// none -> none
		contexts.add(newValidationContextWithMocks());

		// 294418/2075 -> 206153/1844
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(
								LocationType.PlaceOfDelivery, 
								new Geography(206153, TestSupport.genRandomString("GEO_"), null, 1844, null, "ADENC", "AD"),
								new Country(1844, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("AD").build()),
										null),
								"ADENC",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_")),
						new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
								new Geography(294418, TestSupport.genRandomString("GEO_"), null, 2075, null, "USVKJ", "US"),
								new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
								"USVKJ",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));


		// none -> 206153/1844
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(
								LocationType.PlaceOfDelivery, 
								new Geography(206153, TestSupport.genRandomString("GEO_"), null, 1844, null, "ADENC", "AD"),
								new Country(1844, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("AD").build()),
										null),
								"ADENC",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));

		// none -> 294418/2075
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(LocationType.PlaceOfDelivery, 
								new Geography(294418, TestSupport.genRandomString("GEO_"), null, 2075, null, "USVKJ", "US"),
								new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
								"USVKJ",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));

		// 206155/1844 -> 294418/2075
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(
								LocationType.PlaceOfReceipt, 
								new Geography(206155, TestSupport.genRandomString("GEO_"), null, 1844, null, "ADEAC", "AD"),
								new Country(1844, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("AD").build()),
										null),
								"ADEAC",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_")),
						new LocationAdditionalInfo(LocationType.PlaceOfDelivery, 
								new Geography(294418, TestSupport.genRandomString("GEO_"), null, 2075, null, "USVKJ", "US"),
								new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
								"USVKJ",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));
		
		// 223017/1892 -> 222222/1890
		
		contexts.add(newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(
						new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
								new Geography(223017, TestSupport.genRandomString("GEO_"), null, 1892, null, "CRABG", "CR"),
								new Country(1892, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CR").build()),
										null),
								"CRABG",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_")),
						new LocationAdditionalInfo(LocationType.PlaceOfDelivery, 
								new Geography(222222, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNSUQ", "CN"),
								new Country(1890, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
										null),
								"CNSUQ",
								TestSupport.genRandomString("COUNTRYIDENTIFIER_"))
						)));

		return contexts;
	}
	
	@Test
	public void testIsActivatedCountryIdIn() {

		Condition placeOfReceiptCondition = new Condition(TargetType.PLACE_OF_RECEIPT, Operator.IN, ValueType.COUNTRY_CODE, CollectionSupport.list("AD"));

		List<ValidationContext> contexts = genLocationCountryValidationContexts();
		
		// 206153/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(0).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none matches
		Assert.assertTrue(contexts.get(1).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 223017/1892 -> none doesn't match
		Assert.assertFalse(contexts.get(2).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 doesn't match
		Assert.assertFalse(contexts.get(4).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 206153/1844
		Assert.assertFalse(contexts.get(5).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 294418/2075
		Assert.assertFalse(contexts.get(6).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(7).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		Condition placeOfDeliveryCondition = new Condition(TargetType.PLACE_OF_DELIVERY, Operator.IN, ValueType.COUNTRY_CODE, CollectionSupport.list("US"));

		// 206153/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(0).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206153/1844 -> doesn't match
		Assert.assertFalse(contexts.get(1).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 223017/1892 -> none doesn't match
		Assert.assertFalse(contexts.get(2).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 doesn't match
		Assert.assertFalse(contexts.get(4).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 206153/1844
		Assert.assertFalse(contexts.get(5).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 matches
		Assert.assertTrue(contexts.get(6).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 matches 
		Assert.assertTrue(contexts.get(7).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));
		
		// 223017/1892 -> 222222/1890 doesn't match
		Assert.assertFalse(contexts.get(8).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

	}
	
	@Test
	public void testIsActivatedChannelIn() {
		
		Condition condition = new Condition(TargetType.CHANNEL, Operator.IN, ValueType.CHANNEL, CollectionSupport.list(String.valueOf(Channel.WEB), String.valueOf(Channel.DESKTOP)));
		
		Booking booking1 = Mockito.mock(Booking.class);
		Mockito.when(booking1.getChannel()).thenReturn(Channel.WEB);
		ValidationContext context1 = newValidationContextWithMocks(booking1, Collections.emptySet(), Collections.emptySet());
		Assert.assertTrue(context1.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));
		
		Booking booking2 = Mockito.mock(Booking.class);
		Mockito.when(booking2.getChannel()).thenReturn(Channel.DESKTOP);
		ValidationContext context2 = newValidationContextWithMocks(booking2, Collections.emptySet(), Collections.emptySet());
		Assert.assertTrue(context2.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

		Booking booking3 = Mockito.mock(Booking.class);
		Mockito.when(booking3.getChannel()).thenReturn(Channel.EDI);
		ValidationContext context3 = newValidationContextWithMocks(booking3, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(context3.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

	}

	@Test
	public void testIsActivatedChannelNotIn() {
		
		Condition condition = new Condition(TargetType.CHANNEL, Operator.NOT_IN, ValueType.CHANNEL, CollectionSupport.list(String.valueOf(Channel.WEB), String.valueOf(Channel.DESKTOP)));
		
		Booking booking1 = Mockito.mock(Booking.class);
		Mockito.when(booking1.getChannel()).thenReturn(Channel.WEB);
		ValidationContext context1 = newValidationContextWithMocks(booking1, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(context1.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));
		
		Booking booking2 = Mockito.mock(Booking.class);
		Mockito.when(booking2.getChannel()).thenReturn(Channel.DESKTOP);
		ValidationContext context2 = newValidationContextWithMocks(booking2, Collections.emptySet(), Collections.emptySet());
		Assert.assertFalse(context2.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

		Booking booking3 = Mockito.mock(Booking.class);
		Mockito.when(booking3.getChannel()).thenReturn(Channel.EDI);
		ValidationContext context3 = newValidationContextWithMocks(booking3, Collections.emptySet(), Collections.emptySet());
		Assert.assertTrue(context3.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null));

	}

	@Test
	public void testIsActivatedCountryIdNotIn() {

		Condition placeOfReceiptCondition = new Condition(TargetType.PLACE_OF_RECEIPT, Operator.NOT_IN,
				ValueType.COUNTRY_CODE, CollectionSupport.list("AD"));
		
		List<ValidationContext> contexts = genLocationCountryValidationContexts();
		
		// 206153/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(0).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none doesn't match
		Assert.assertFalse(contexts.get(1).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 223017/1892 -> matches
		Assert.assertTrue(contexts.get(2).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 matches
		Assert.assertTrue(contexts.get(4).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 206153/1844 doesn't match
		Assert.assertFalse(contexts.get(5).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 doesn't match
		Assert.assertFalse(contexts.get(6).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(7).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));
		
		// 223017/1892 -> 222222/1890 matches
		Assert.assertTrue(contexts.get(8).isActivated(Collections.singletonList(placeOfReceiptCondition), ConditionOperator.AND,null));

		Condition placeOfDeliveryCondition = new Condition(TargetType.PLACE_OF_DELIVERY, Operator.NOT_IN,
				ValueType.COUNTRY_CODE, CollectionSupport.list("US"));

		// 206153/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(0).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206153/1844 -> none doesn't match
		Assert.assertFalse(contexts.get(1).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 223017/1892 -> none doesn't match
		Assert.assertFalse(contexts.get(2).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> none doesn't match
		Assert.assertFalse(contexts.get(3).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 294418/2075 -> 206153/1844 matches
		Assert.assertTrue(contexts.get(4).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 206153/1844 matches
		Assert.assertTrue(contexts.get(5).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// none -> 294418/2075 doesn't match
		Assert.assertFalse(contexts.get(6).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

		// 206155/1844 -> 294418/2075 doesn't match 
		Assert.assertFalse(contexts.get(7).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));
		
		// 223017/1892 -> 222222/1890 matches
		Assert.assertTrue(contexts.get(8).isActivated(Collections.singletonList(placeOfDeliveryCondition), ConditionOperator.AND,null));

	}
	
	@Test
	public void testIsActivatedBookerAndCountry() {

		List<Condition> conditions = CollectionSupport.list(
				new Condition(TargetType.BOOKER, Operator.IN, ValueType.INTTRA_COMPANY_ID, CollectionSupport.list("999999")),
				new Condition(TargetType.PLACE_OF_RECEIPT, Operator.IN, ValueType.COUNTRY_CODE, CollectionSupport.list("US")));

		ValidationContext context1 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(304030, TestSupport.genRandomString("GEO_"), null, 2075, null, "USNYC", "US"),
						new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
						"USNYC",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context1.isActivated(conditions, ConditionOperator.AND,null));

		ValidationContext context2 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", null),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
										null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context2.isActivated(conditions, ConditionOperator.AND,null));

		ValidationContext context3 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999994")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(304030, TestSupport.genRandomString("GEO_"), null, 2075, null, "USNYC", "US"),
						new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
						"USNYC",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context3.isActivated(conditions, ConditionOperator.AND,null));

		ValidationContext context4 = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999994")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
										null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context4.isActivated(conditions, ConditionOperator.AND,null));

	}
	
	@Test
	public void testIsActivatedCountryButNotLocation() {

		List<Condition> conditions = CollectionSupport.list(
				new Condition(TargetType.PLACE_OF_RECEIPT, Operator.IN, ValueType.COUNTRY_CODE, CollectionSupport.list("CN")),
				new Condition(TargetType.PLACE_OF_RECEIPT, Operator.NOT_IN, ValueType.UNLOC, CollectionSupport.list("CNWLD")));

		ValidationContext context1 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222347, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWUK", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
										null),
						"CNWUK",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertTrue(context1.isActivated(conditions, ConditionOperator.AND,null));

		ValidationContext context2 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
										null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context2.isActivated(conditions, ConditionOperator.AND,null));

		ValidationContext context3 = newValidationContextWithMocks(
				Collections.emptySet(),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(304030, TestSupport.genRandomString("GEO_"), null, 2075, null, "USNYC", "US"),
						new Country(2075, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build()),
										null),
						"USNYC",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));
		Assert.assertFalse(context3.isActivated(conditions, ConditionOperator.AND,null));
	}
	
	@Test
	public void testGetResolvedPartyOrFallback() {
		
		Set<TransactionParty> resolvedParties = CollectionSupport.set(
				TransactionParty.builder().partyRole(String.valueOf(PartyRole.Forwarder)).partyINTTRACompanyId("999998").partyName1("ResolvedForwarder").build());
		
		ValidationContext context = newValidationContextWithMocks(resolvedParties);
		
		Contract contract0 = Mockito.mock(Contract.class);
		Mockito.when(contract0.getParty(Mockito.eq(PartyRole.Forwarder))).thenReturn(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Forwarder)).partyINTTRACompanyId("999998").partyName1("UnresolvedForwarder").build());
		Mockito.when(contract0.getParty(Mockito.eq(PartyRole.ContractParty))).thenReturn(TransactionParty.builder().partyRole(String.valueOf(PartyRole.ContractParty)).partyName1("UnresolvedContractParty").build());
		Mockito.when(contract0.getParty(Mockito.eq(PartyRole.Shipper))).thenReturn(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Shipper)).partyINTTRACompanyId("XXXYYY").partyName1("UnresolvedShipper").build());
				
		Party forwarder = context.getResolvedPartyOrFallback(PartyRole.Forwarder, contract0);
		Assert.assertNotNull(forwarder);
		Assert.assertEquals(forwarder.calcPartyRole(), PartyRole.Forwarder);
		Assert.assertEquals(forwarder.getPartyName(), "ResolvedForwarder");
		Assert.assertNotNull(forwarder.getPartyId());
		Assert.assertEquals(forwarder.getPartyId(), "999998");
		
		Party contractParty = context.getResolvedPartyOrFallback(PartyRole.ContractParty, contract0);
		Assert.assertNotNull(contractParty);
		Assert.assertEquals(contractParty.calcPartyRole(), PartyRole.ContractParty);
		Assert.assertEquals(contractParty.getPartyName(), "UnresolvedContractParty");
		Assert.assertNull(contractParty.getPartyId());
		
		Party shipper = context.getResolvedPartyOrFallback(PartyRole.Shipper, contract0);
		Assert.assertNotNull(shipper);
		Assert.assertEquals(shipper.calcPartyRole(), PartyRole.Shipper);
		Assert.assertEquals(shipper.getPartyName(), "UnresolvedShipper");
		Assert.assertNotNull(shipper.getPartyId());
		
		Party consignee = context.getResolvedPartyOrFallback(PartyRole.Consignee, contract0);
		Assert.assertNull(consignee);
		
	}
	
	@Test
	public void testGetLocaleUserLanguageOnly() {
		User actor = Mockito.mock(User.class);
		Mockito.when(actor.getPreferredLanguage()).thenReturn("en");
		ValidationContext context = new ValidationContext(actor, null, null, null, null, null, null ,null, null);
		Locale locale = context.getLocale();
		Assert.assertNotNull(locale);
		Assert.assertEquals(locale, new Locale("en"));
	}

	@Test
	public void testGetLocaleUserLanguageAndCountry() {
		User actor = Mockito.mock(User.class);
		Mockito.when(actor.getPreferredLanguage()).thenReturn("es_ES");
		ValidationContext context = new ValidationContext(actor, null, null, null, null, null, null, null, null);
		Locale locale = context.getLocale();
		Assert.assertNotNull(locale);
		Assert.assertEquals(locale, new Locale("es", "ES"));
	}
	
	@Test
	public void testGetLocaleUserNoPreferredLanguage() {
		InttraPrincipal actor = Mockito.mock(User.class);
		ValidationContext context = new ValidationContext(actor, null, null, null, null, null, null, null, null);
		Locale locale = context.getLocale();
		Assert.assertNotNull(locale);
		Assert.assertEquals(locale, Locale.getDefault());
	}
	
	@Test
	public void testGetLocaleClient() {
		InttraPrincipal actor = Mockito.mock(Client.class);
		ValidationContext context = new ValidationContext(actor, null, null, null, null, null, null, null, null);
		Locale locale = context.getLocale();
		Assert.assertNotNull(locale);
		Assert.assertEquals(locale, Locale.getDefault());
	}

	@Test
	public void testIsActivatedAlways() {

		// a rule with no conditions should always activate
		
		List<Condition> conditions1 = CollectionSupport.list();

		ValidationContext context = newValidationContextWithMocks(
				CollectionSupport.set(SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build()),
				CollectionSupport.set(new LocationAdditionalInfo(LocationType.PlaceOfReceipt, 
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
										Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
										null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_"))));

		Assert.assertTrue(context.isActivated(conditions1, ConditionOperator.AND,null));
		
	}

	@Test
	void testIsActivated_GlobalParentId_Valid() {

		NetworkParticipant networkParticipant = NetworkParticipant.builder()
				.inttraCompanyId("999999")
				.globalParentId(123)
				.build();


		Set<TransactionParty> resolvedParties = CollectionSupport.set(
				SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build());
		Set<LocationAdditionalInfo> resolvedLocations = CollectionSupport.set(
				new LocationAdditionalInfo(LocationType.PlaceOfReceipt,
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
								Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
								null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_")));

		Condition condition = Condition.builder().targetType(TargetType.BOOKER)
				.valueType(ValueType.GLOBAL_PARENT_ID)
				.operator(Operator.IN)
				.values(List.of("123"))
				.build();

		Booking booking = Mockito.mock(Booking.class);
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		NetworkParticipantService networkParticipantService = Mockito.mock(NetworkParticipantService.class);
		when(networkParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.of(networkParticipant));
		ValidationContext validationContext = new ValidationContext(actor, booking, resolvedParties, Collections.emptySet(), resolvedLocations, booking.getChannel(), Collections.emptySet(), Collections.emptySet(), networkParticipantService);

		boolean result = validationContext.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null);
		assertTrue(result);
	}

	@Test
	void testIsActivated_GlobalParentId_NotPresent() {
		Set<TransactionParty> resolvedParties = CollectionSupport.set(
				SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build());
		Set<LocationAdditionalInfo> resolvedLocations = CollectionSupport.set(
				new LocationAdditionalInfo(LocationType.PlaceOfReceipt,
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
								Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
								null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_")));
		
		Condition condition = Condition.builder().targetType(TargetType.BOOKER)
				.valueType(ValueType.GLOBAL_PARENT_ID)
				.operator(Operator.IN)
				.values(List.of("123"))
				.build();

		Booking booking = Mockito.mock(Booking.class);
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		NetworkParticipantService networkParticipantService = Mockito.mock(NetworkParticipantService.class);
		when(networkParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.empty());
		ValidationContext validationContext = new ValidationContext(actor, booking, resolvedParties, Collections.emptySet(), resolvedLocations, booking.getChannel(), Collections.emptySet(), Collections.emptySet(), networkParticipantService);

		boolean result = validationContext.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null);
		assertFalse(result);
	} 

	@Test
	void testIsActivated_GlobalParentId_NullGlobalParentId() {

		Set<TransactionParty> resolvedParties = CollectionSupport.set(
				SimpleParty.builder()
						.partyRole(PartyRole.Booker)
						.partyId("999999")
						.partyName1(TestSupport.genRandomString("BOOKER_"))
						.build());
		Set<LocationAdditionalInfo> resolvedLocations = CollectionSupport.set(
				new LocationAdditionalInfo(LocationType.PlaceOfReceipt,
						new Geography(222349, TestSupport.genRandomString("GEO_"), null, 1890, null, "CNWLD", "CN"),
						new Country(1890, TestSupport.genRandomString("COUNTRY_"),
								Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("CN").build()),
								null),
						"CNWLD",
						TestSupport.genRandomString("COUNTRYIDENTIFIER_")));
		Booking booking = Mockito.mock(Booking.class);
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		NetworkParticipantService networkParticipantService = Mockito.mock(NetworkParticipantService.class);
		ValidationContext validationContext = new ValidationContext(actor, booking, resolvedParties, Collections.emptySet(), resolvedLocations, booking.getChannel(), Collections.emptySet(), Collections.emptySet(), networkParticipantService);
		
		
		Condition condition = Condition.builder().targetType(TargetType.BOOKER)
				.valueType(ValueType.GLOBAL_PARENT_ID)
				.operator(Operator.IN)
				.values(List.of("123"))
				.build();

		NetworkParticipantService mockNetworkParticipantService = mock(NetworkParticipantService.class);
		NetworkParticipant mockParticipant = mock(NetworkParticipant.class);
		when(mockParticipant.getGlobalParentId()).thenReturn(null);
		when(mockNetworkParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.of(mockParticipant));

		boolean result = validationContext.isActivated(Collections.singletonList(condition), ConditionOperator.AND,null);
		assertFalse(result);
	}
}
