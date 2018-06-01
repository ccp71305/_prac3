package com.inttra.mercury.booking.elasticsearch;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.resources.FilterMode;
import com.inttra.mercury.booking.resources.SearchFilters;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestResult;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import lombok.AllArgsConstructor;
import lombok.Data;

public class SearcherTest extends AbstractIntegrationTest {
	
	@Test(groups = { "integration"})
	public void testBuildCompanyIdQueryAdmin() {
		
		Searcher searcher = getInstance(Searcher.class);
		
		User actor = Mockito.mock(User.class);
		Mockito.when(actor.getRoles()).thenReturn(CollectionSupport.set("BOOKING_ADMIN"));
		
		Optional<CompositeQuery> companyIds = searcher.buildCompanyIdQuery(actor);
		
		Assert.assertNotNull(companyIds);
		Assert.assertFalse(companyIds.isPresent());
		
	}
	
	@Test(groups = { "integration" })
	public void testBuildCompanyIdQueryNoChildren() {
		
		Searcher searcher = getInstance(Searcher.class);
		
		User actor = Mockito.mock(User.class);
		Mockito.when(actor.getRoles()).thenReturn(CollectionSupport.set("BOOKING_USER"));
		Mockito.when(actor.getCompanyId()).thenReturn(999999);
		
		Optional<CompositeQuery> companyIds = searcher.buildCompanyIdQuery(actor);
		
		Assert.assertNotNull(companyIds);
		Assert.assertTrue(companyIds.isPresent());

		List<QueryComponent<?>> should = companyIds.get().getBool().getShould();
		
		Assert.assertNotNull(should);
		Assert.assertEquals(should.size(), 1);
		Assert.assertEquals(should.get(0), new Term<String>("companyIds", "999999"));
		

	}

	@Test(groups = { "integration" })
	public void testBuildCompanyIdQueryParent() {
		
		Searcher searcher = getInstance(Searcher.class);
		
		InttraPrincipal actor = TestSupport.genRandomUser(999997, "BOOKING_USER");
		
		Optional<CompositeQuery> companyIds = searcher.buildCompanyIdQuery(actor);
		
		Assert.assertNotNull(companyIds);
		Assert.assertTrue(companyIds.isPresent());

		List<QueryComponent<?>> should = companyIds.get().getBool().getShould();
		
		Assert.assertNotNull(should);
		Assert.assertEquals(should.size(), 4);
		Assert.assertTrue(should.contains(new Term<String>("companyIds", "999997")));
		Assert.assertTrue(should.contains(new Term<String>("companyIds", "999996")));
		Assert.assertTrue(should.contains(new Term<String>("companyIds", "999995")));
		Assert.assertTrue(should.contains(new Term<String>("companyIds", "999994")));
		

	}

	@Test(groups = { "integration" })
	public void testBuildCompanyIdQueryChild() {
		
		Searcher searcher = getInstance(Searcher.class);
		
		InttraPrincipal actor = TestSupport.genRandomUser(999994, "BOOKING_USER");
		
		Optional<CompositeQuery> companyIds = searcher.buildCompanyIdQuery(actor);
		
		Assert.assertNotNull(companyIds);
		Assert.assertTrue(companyIds.isPresent());

		List<QueryComponent<?>> should = companyIds.get().getBool().getShould();
		
		Assert.assertNotNull(should);
		Assert.assertEquals(should.size(), 1);
		Assert.assertEquals(should.get(0), new Term<String>("companyIds", "999994"));
		

	}
	
	private Set<SimpleParty> genRandomParties(PartyRole... roles) {
		
		Set<SimpleParty> parties = new HashSet<>();
		
		for (PartyRole role : roles) {
			SimpleParty party = SimpleParty.builder()
					.partyRole(role) 
					.partyId(String.format("%06d", TestSupport.genRandomInt(700000, 799999))) 
					.partyName(TestSupport.genRandomString(String.format("PARTY-%s-", role), 5, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED))
					.build();
			parties.add(party);
		}
		
		return parties;
	}
	
	private Location genRandomLocation(LocationType locationType, String prefix) {
		Location location = new Location();
		location.setLocationType(locationType);
		location.setCity(TestSupport.genRandomString(prefix, 15, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED));
		location.setSubdivision(TestSupport.genRandomString(prefix, 22, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED));
		location.setIdentifierType(LocationIdentifierType.UNLOC);
		location.setIdentifierValue(TestSupport.genRandomString("", 5));
		Country country = new Country();
		country.setCountryCodeType(CountryCodeType.ISO.toString());
		country.setCountryCodeValue(TestSupport.genRandomString("", 2));
		country.setCountryName(TestSupport.genRandomString(prefix, 25, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED));
		location.setCountry(country);
		return location;
	}
	
	private BookingAndValidationContext genRandomBookingAndValidationContext(String bookingId, String inttraReferenceNumber) {
		
		String carrierName = TestSupport.genRandomString("CARRIER-", 5, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED);
		String carrierId = "888999";
		String carrierScac = TestSupport.genRandomString("SCAC_");

		SimpleParty carrierParty = SimpleParty.builder()
				.partyRole(PartyRole.Carrier)
				.partyId(carrierId)
				.partyName(carrierName)
				.partyScac(carrierScac)
				.build();
		
		String bookerName = TestSupport.genRandomString("BOOKER-", 5, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED);
		String bookerId = "999999";

		SimpleParty bookerParty = SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId(bookerId)
				.partyName(bookerName)
				.build();
		
		Set<SimpleParty> parties = genRandomParties(PartyRole.Shipper, PartyRole.Forwarder, PartyRole.Consignee, PartyRole.ContractParty);
		parties.add(bookerParty);
		parties.add(carrierParty);
		
		return genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber, parties);
		
	}
	
	private BookingAndValidationContext genRandomBookingAndValidationContext(String bookingId, String inttraReferenceNumber, Set<SimpleParty> parties) {

		InttraPrincipal carrierUser = TestSupport.genRandomUser(888999, "BOOKING_USER");
		
		Booking booking = genRandomBooking(bookingId, inttraReferenceNumber, carrierUser, parties);
		Mockito.when(booking.calcEnrichedParty(Mockito.any(PartyRole.class))).thenAnswer(new Answer<TransactionParty>() {

			@Override
			public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
				PartyRole partyRole = invocation.getArgument(0);
				return parties.stream()
						.filter(x -> String.valueOf(partyRole).equals(x.getPartyRole()))
						.findFirst()
						.orElse(null);
			}
			
		});
		
		ValidationContext validationContext = Mockito.mock(ValidationContext.class);
		Mockito.when(validationContext.getResolvedParties()).thenReturn(parties.stream().collect(Collectors.toMap(Party::calcPartyRole, Function.identity())));
		
		return new BookingAndValidationContext(booking, validationContext);

	}

	private Booking genRandomBooking(String bookingId, String inttraReferenceNumber, InttraPrincipal actor, Set<SimpleParty> parties) {
		return genRandomBooking(bookingId, inttraReferenceNumber, actor, parties, TestSupport.genRandomString("BOOKING_"), CollectionSupport.list(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_")));
	}
	
	private Booking genRandomBooking(String bookingId, String inttraReferenceNumber, InttraPrincipal actor, Set<SimpleParty> parties, String parentBookingId, List<String> childBookingIds) {

		OffsetDateTime now = OffsetDateTime.now();


		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getExpiresOn()).thenReturn(java.util.Date.from(now.plusDays(400).toInstant()));
		Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
		Mockito.when(booking.calcAllParties()).thenReturn(Collections.unmodifiableSet(parties));

		Mockito.when(booking.calcCreatedDateUtc()).thenReturn(now.plusDays(TestSupport.genRandomInt(-5, 5)));
		Mockito.when(booking.calcLastModifiedDateUtc()).thenReturn(now.plusDays(TestSupport.genRandomInt(7, 15)));
		Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);

		Mockito.when(booking.getBookerName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Booker).findFirst().map(Party::getPartyName).orElse(null));
		Mockito.when(booking.getShipperName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Shipper).findFirst().map(Party::getPartyName).orElse(null));
		Mockito.when(booking.getForwarderName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Forwarder).findFirst().map(Party::getPartyName).orElse(null));
		Mockito.when(booking.getConsigneeName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Consignee).findFirst().map(Party::getPartyName).orElse(null));
		Mockito.when(booking.getContractPartyName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.ContractParty).findFirst().map(Party::getPartyName).orElse(null));
		Mockito.when(booking.getCarrierName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Carrier).findFirst().map(Party::getPartyName).orElse(null));
		
		Mockito.when(booking.getBookingId()).thenReturn(bookingId);
		Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_"));
		Mockito.when(booking.calcContractNumber()).thenReturn(TestSupport.genRandomString("CONTRACT_NUMBER_"));
		Mockito.when(booking.calcShipperReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("SHIPPER_REFERENCE_NUMBER_", TestSupport.genRandomInt(1,3)));
		Mockito.when(booking.calcForwarderReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("FORWARDER_REFERENCE_NUMBER_", TestSupport.genRandomInt(1,3)));
		Mockito.when(booking.calcPurchaseOrderNumbers()).thenReturn(TestSupport.genRandomStrings("PURCHASE_ORDER_", TestSupport.genRandomInt(1,3)));
		Mockito.when(booking.calcBillOfLadingNumbers()).thenReturn(TestSupport.genRandomStrings("BILL_OF_LADING_", TestSupport.genRandomInt(1,3)));
		Mockito.when(booking.calcTariffNumber()).thenReturn(TestSupport.genRandomString("TARIFF_NUMBER_"));
		Mockito.when(booking.calcContractPartyReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("CONTRACT_PARTY_REFERENCE_NUMBERS_", TestSupport.genRandomInt(1,3)));
		Mockito.when(booking.calcConsigneeReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("CONSIGNEE_REFERENCE_NUMBERS_", TestSupport.genRandomInt(1,3)));

		Mockito.when(booking.calcPlaceOfReceipt()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLACE_OF_RECEIPT-"));
		Mockito.when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		
		Mockito.when(booking.calcFirstLegCutoffDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));

		Mockito.when(booking.calcPortOfLoad()).thenReturn(genRandomLocation(LocationType.PlaceOfLoad, "PORT_OF_LOAD-"));
		Mockito.when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		
		Mockito.when(booking.calcMainCarriageCutoffDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcMainCarriageVesselName()).thenReturn(TestSupport.genRandomString("MAIN_CARRIAGE_VESSEL_NAME_"));
		Mockito.when(booking.calcMainCarriageConveyanceNumber()).thenReturn(TestSupport.genRandomString("MAIN_CARRIAGE_CONVEYANCE_NUMBER_"));
		Mockito.when(booking.calcFirstLegVesselName()).thenReturn(TestSupport.genRandomString("FIRST_LEG_VESSEL_NAME_"));
		Mockito.when(booking.calcFirstLegConveyanceNumber()).thenReturn(TestSupport.genRandomString("FIRST_LEG_CONVEYANCE_NUMBER_"));

		Mockito.when(booking.calcPlaceOfDelivery()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLACE_OF_DELIVERY-"));
		Mockito.when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));

		Mockito.when(booking.getShipmentId()).thenReturn(TestSupport.genRandomString("SHIPMENT_ID_"));

		Mockito.when(booking.calcParentInttraReferenceNumber()).thenReturn(TestSupport.genRandomString(parentBookingId));
		Mockito.when(booking.calcChildInttraReferenceNumbers()).thenReturn(childBookingIds);

		Mockito.when(booking.calcLastModifiedBy()).thenReturn(TestSupport.genRandomString("LAST_MODIFIED_BY_"));

		Mockito.when(booking.calcVgmCutoffDate()).thenReturn(new Date("20180123", DateFormat.CCYYMMDD));
		Mockito.when(booking.calcDocumentationCutoffDate()).thenReturn(new Date(now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcFullContainerDropoffLocation()).thenReturn(TestSupport.genRandomString("FULL_CONTAINER_DROPOFF_LOCATION_"));
		Mockito.when(booking.calcNumContainers()).thenReturn(TestSupport.genRandomInt(1, 5));
		Mockito.when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(new Date(now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcContainerTypes()).thenReturn(CollectionSupport.list(TestSupport.genRandomString("22G0_")));
		Mockito.when(booking.getCarrierId()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Carrier).findFirst().map(Party::getPartyId).orElse(null));
		Channel channels[] = new Channel[] { Channel.WEB, Channel.EDI, Channel.DESKTOP, Channel.API };
		Mockito.when(booking.getChannel()).thenReturn(channels[TestSupport.genRandomInt(0, channels.length - 1)]);
		
		Mockito.when(booking.calcCreatedBy()).thenReturn(actor.getName());
		Mockito.when(booking.calcCreatedByFullName()).thenReturn(actor instanceof User ? ((User)actor).calcFullName() : actor.getName());
		
		Mockito.when(booking.calcPortOfDischarge()).thenReturn(genRandomLocation(LocationType.PlaceOfDischarge, "PORT_OF_Discharge-"));
		Mockito.when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		Mockito.when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));

		return booking;
	}

	@Test(groups = { "integration" })
	public void testGet() throws Exception {

		String bookingId = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber);
		
		Indexer indexer = getInstance(Indexer.class);
		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		Searcher searcher = getInstance(Searcher.class);
		JestResult result = searcher.get(indexedBooking0.getId());
		
		Assert.assertNotNull(result);
		Assert.assertTrue(result.isSucceeded());

		IndexedBooking indexedBooking1 = JsonSupport.fromJson(result.getSourceAsString(), IndexedBooking.class);
		
		Assert.assertNotNull(indexedBooking1);
		
		Assert.assertNotNull(indexedBooking1.getExpiresOn());
		Assert.assertNotNull(indexedBooking1.getCompanyIds());
		
		Assert.assertNotNull(indexedBooking1.getCreatedDateUtc());
		Assert.assertNotNull(indexedBooking1.getLastModifiedDateUtc());
		Assert.assertNotNull(indexedBooking1.getState());
		
		Assert.assertNotNull(indexedBooking1.getBookerName());
		Assert.assertNotNull(indexedBooking1.getShipperName());
		Assert.assertNotNull(indexedBooking1.getForwarderName());
		Assert.assertNotNull(indexedBooking1.getConsigneeName());
		Assert.assertNotNull(indexedBooking1.getContractPartyName());
		Assert.assertNotNull(indexedBooking1.getCarrierName());
		
		Assert.assertNotNull(indexedBooking1.getInttraReferenceNumber());
		Assert.assertNotNull(indexedBooking1.getContractNumber());
		Assert.assertNotNull(indexedBooking1.getCarrierReferenceNumber());
		Assert.assertNotNull(indexedBooking1.getShipperReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getShipperReferenceNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getForwarderReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getForwarderReferenceNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getPurchaseOrderNumbers());
		Assert.assertFalse(indexedBooking1.getPurchaseOrderNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getBillOfLadingNumbers());
		Assert.assertFalse(indexedBooking1.getBillOfLadingNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getTariffNumber());
		Assert.assertNotNull(indexedBooking1.getContractPartyReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getContractPartyReferenceNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getConsigneeReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getConsigneeReferenceNumbers().isEmpty());
		
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceipt());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEarliestDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEarliestDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEarliestDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierReceiptEarliestDepartureDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEstimatedDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getFirstLegCutoffDate());
		Assert.assertNotNull(indexedBooking1.getFirstLegCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getFirstLegCutoffDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isFirstLegCutoffDateAsSubmittedHasTimeComponent());

		Assert.assertNotNull(indexedBooking1.getPortOfLoad());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEstimatedDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEstimatedDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEstimatedDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfLoadEstimatedDepartureDateAsSubmittedHasTimeComponent());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEarliestDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEarliestDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEarliestDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfLoadEarliestDepartureDateAsSubmittedHasTimeComponent());

		Assert.assertNotNull(indexedBooking1.getMainCarriageCutoffDate());
		Assert.assertNotNull(indexedBooking1.getMainCarriageCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getMainCarriageCutoffDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isMainCarriageCutoffDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getMainCarriageVesselName());
		Assert.assertNotNull(indexedBooking1.getMainCarriageConveyanceNumber());
		Assert.assertNotNull(indexedBooking1.getFirstLegVesselName());
		Assert.assertNotNull(indexedBooking1.getFirstLegConveyanceNumber());

		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDelivery());

		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryEstimatedArrivalDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryLatestDeliveryDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmittedHasTimeComponent());

		Assert.assertNotNull(indexedBooking1.getShipmentId());

		Assert.assertNotNull(indexedBooking1.getParentInttraReferenceNumber());
		Assert.assertNotNull(indexedBooking1.getChildInttraReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getChildInttraReferenceNumbers().isEmpty());

		Assert.assertNotNull(indexedBooking1.getLastModifiedBy());

		Assert.assertNotNull(indexedBooking1.getVgmCutoffDate());
		Assert.assertNotNull(indexedBooking1.getVgmCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getVgmCutoffDateAsSubmittedFormat());
		Assert.assertFalse(indexedBooking1.isVgmCutoffDateAsSubmittedHasTimeComponent()); // specified as CCYYMMDD above
		
		Assert.assertNotNull(indexedBooking1.getDocumentationCutoffDate());
		Assert.assertNotNull(indexedBooking1.getDocumentationCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getDocumentationCutoffDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isDocumentationCutoffDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocation());
		Assert.assertNotNull(indexedBooking1.getNumContainers());
		
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocationCutoffDate());
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocationCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocationCutoffDateAsSubmittedFormat());
		Assert.assertNotNull(indexedBooking1.isFullContainerDropoffLocationCutoffDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getContainerTypes());
		
		Assert.assertNotNull(indexedBooking1.getCarrierScac());

		Assert.assertNotNull(indexedBooking1.getCarrierIdAndName());
		Assert.assertNotNull(indexedBooking1.getCarrierId());
		Assert.assertNotNull(indexedBooking1.getChannel());
		
		Assert.assertNotNull(indexedBooking1.getCreatedBy());
		Assert.assertNotNull(indexedBooking1.getCreatedByAndFullName());
		
		Assert.assertNotNull(indexedBooking1.getPortOfDischarge());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeEstimatedArrivalDate());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeEstimatedArrivalDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeEstimatedArrivalDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfDischargeEstimatedArrivalDateAsSubmittedHasTimeComponent());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeLatestDeliveryDate());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeLatestDeliveryDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeLatestDeliveryDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfDischargeLatestDeliveryDateAsSubmittedHasTimeComponent());

		
		Assert.assertEquals(indexedBooking1, indexedBooking0);
		
	}
	
	@Test(groups = { "integration" })
	public void testSimpleSearch() throws Exception {
		
		String bookingId = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber);
		Indexer indexer = getInstance(Indexer.class);
		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		InttraPrincipal actor = TestSupport.genRandomUser(999999, "BOOKING_USER");
		
		assertSimpleSearchFinds(actor, indexedBooking0.getCompanyIds(), indexedBooking0);
		assertSimpleSearchFinds(actor, String.valueOf(indexedBooking0.getState()), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getBookerName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getShipperName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getForwarderName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getConsigneeName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getContractPartyName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getCarrierName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getInttraReferenceNumber(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getCarrierReferenceNumber(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getContractNumber(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getShipperReferenceNumbers(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getForwarderReferenceNumbers(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getPurchaseOrderNumbers(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getBillOfLadingNumbers(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getTariffNumber(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getContractPartyReferenceNumbers(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getConsigneeReferenceNumbers(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getPlaceOfCarrierReceipt(), indexedBooking0);

		assertSimpleSearchFinds(actor, indexedBooking0.getPortOfLoad(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getMainCarriageVesselName(), indexedBooking0);
		assertSimpleSearchFinds(actor, indexedBooking0.getMainCarriageConveyanceNumber(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getPlaceOfCarrierDelivery(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getShipmentId(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getLastModifiedBy(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getFullContainerDropoffLocation(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getCarrierScac(), indexedBooking0);
		
		assertSimpleSearchFinds(actor, indexedBooking0.getPortOfDischarge(), indexedBooking0);

	}
	
	private void assertSimpleSearchFinds(InttraPrincipal actor, IndexedLocation location, IndexedBooking indexedBooking0) throws Exception {
		assertSimpleSearchFinds(actor, location.getCity(), indexedBooking0);
		assertSimpleSearchFinds(actor, location.getSubdivision(), indexedBooking0);
		assertSimpleSearchFinds(actor, location.getIdentifierValue(), indexedBooking0);
		assertSimpleSearchFinds(actor, location.getCountryName(), indexedBooking0);
		assertSimpleSearchFinds(actor, location.getCountryCodeValue(), indexedBooking0);
	}
	
	private void assertSimpleSearchFinds(InttraPrincipal actor, List<String> queries, IndexedBooking indexedBooking0) throws Exception {
		for (String query : queries) {
			assertSimpleSearchFinds(actor, query, indexedBooking0);
		}
	}
	
	private void assertSimpleSearchFinds(InttraPrincipal actor, String query, IndexedBooking indexedBooking0) throws Exception {

		Searcher searcher = getInstance(Searcher.class);

		// search for the term as given
		
		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				query, 
				new ArrayList<>());

		Assert.assertNotNull(searchResult0);
		Assert.assertTrue(searchResult0.isSucceeded(), searchResult0.getErrorMessage());
		Assert.assertTrue(searchResult0.getTotal() > 0);

		Optional<IndexedBooking> indexedBooking1 = extractBooking(searchResult0, indexedBooking0);
		
		Assert.assertTrue(indexedBooking1.isPresent(),
				String.format("Searched for booking %s using '%s', no results found",
						indexedBooking0.getInttraReferenceNumber(),
						query));
		
		// and with accented characters converted to their unaccented equivalents
		
		String x = query;
		for (Map.Entry<String, String> me : TestSupport.LATIN_1_ACCENTED.entrySet()) {
			x = query.replaceAll(me.getKey(), me.getValue());
		}
		
		SearchResult searchResult1 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				x,
				new ArrayList<>());
		
		Assert.assertNotNull(searchResult1);
		Assert.assertTrue(searchResult1.isSucceeded(), searchResult0.getErrorMessage());
		Assert.assertTrue(searchResult1.getTotal() > 0);

		Optional<IndexedBooking> indexedBooking2 = extractBooking(searchResult1, indexedBooking0);
		
		Assert.assertTrue(indexedBooking2.isPresent(), 
				String.format("Searched for booking %s using '%s' (should match '%s'), no results found",
						indexedBooking0.getInttraReferenceNumber(),
						x,
						query));

	}
	
	private Optional<IndexedBooking> extractBooking(SearchResult searchResult, IndexedBooking indexedBooking0) {

		return searchResult.getSourceAsStringList()
				.stream()
				.map(x -> { try { return JsonSupport.fromJson(x, IndexedBooking.class); } catch (Exception e) { throw new RuntimeException(e); }})
				.filter(x -> x.equals(indexedBooking0))
				.findFirst();

	}
	
	private List<IndexedBooking> genFilterRecords(Indexer indexer, FilterRecordsSpec spec) throws Exception {
		
		List<IndexedBooking> records = new ArrayList<IndexedBooking>();
		
		// for each carrier and state create 3 bookings -- one modified in the last 15 days
		// one modified in 16-30 and one modified over 31-60 days ago
		
		for (BookingState state : BookingState.values()) {
			List<String> carrierIds = spec.getCarrierIds();
			List<String> carrierNames = spec.getCarrierNames();
			String shipperId = spec.getShipperId();
			String shipperName = spec.getShipperName();
			for (int i = 0, len = carrierIds.size(); i < len; i++) {
				OffsetDateTime now = spec.getNow();
				OffsetDateTime mod30 = now.minusDays(TestSupport.genRandomInt(1,15));
				OffsetDateTime mod3060 = now.minusDays(TestSupport.genRandomInt(16,30));
				OffsetDateTime mod60Plus = now.minusDays(TestSupport.genRandomInt(31,60));
				for (OffsetDateTime lastModifiedDateUtc : CollectionSupport.list(mod30, mod3060, mod60Plus)) {
					String bookingId = TestSupport.genRandomString("BOOKING_");
					String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
					String carrierId = carrierIds.get(i);
					String carrierName = carrierNames.get(i);
					Booking booking = Mockito.mock(Booking.class);
					Mockito.when(booking.calcAllParties()).thenReturn(
							CollectionSupport.set(
									SimpleParty.builder().partyRole(PartyRole.Carrier).partyId(carrierId).partyName(carrierId).build(),
									SimpleParty.builder().partyRole(PartyRole.Shipper).partyId(shipperId).partyName(shipperName).build()));
					Mockito.when(booking.getBookingId()).thenReturn(bookingId);
					Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
					Mockito.when(booking.getCarrierId()).thenReturn(carrierId);
					Mockito.when(booking.getCarrierName()).thenReturn(carrierName);
					Mockito.when(booking.calcState()).thenReturn(state);
					Mockito.when(booking.calcLastModifiedDateUtc()).thenReturn(lastModifiedDateUtc);
					Mockito.when(booking.getShipperName()).thenReturn(shipperName);
					Mockito.when(booking.calcCreatedBy()).thenReturn(spec.getCreatedBy().getName());
					Mockito.when(booking.calcCreatedByFullName()).thenReturn(spec.getCreatedBy().calcFullName());
					Mockito.when(booking.calcPlaceOfReceipt()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLOR-"));
					Mockito.when(booking.calcPlaceOfDelivery()).thenReturn(genRandomLocation(LocationType.PlaceOfDelivery, "PLOD-"));
					Mockito.when(booking.calcPortOfLoad()).thenReturn(genRandomLocation(LocationType.PlaceOfLoad, "POL-"));
					Mockito.when(booking.calcPortOfDischarge()).thenReturn(genRandomLocation(LocationType.PlaceOfDischarge, "POD-"));
					Mockito.when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcFirstLegCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcMainCarriageCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcVgmCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcDocumentationCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					Mockito.when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					
					records.add(indexer.index(booking));
				}
			}
		}

		Thread.sleep(3000);

		return records;
	}
	
	@Test(groups = { "integration" })
	public void testDefaultAggregations() throws Exception {
		
		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();

		List<IndexedBooking> records = genFilterRecords(indexer, spec);

		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);

		SearchResult searchResult = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				spec.getShipperName(),
				new ArrayList<>());

		Assert.assertNotNull(searchResult);
		Assert.assertTrue(searchResult.isSucceeded(), searchResult.getErrorMessage());
		Assert.assertTrue(searchResult.getTotal() > 0);

		MetricAggregation aggregationResult = searchResult.getAggregations();
		
		Assert.assertNotNull(aggregationResult);
		
		// expect 9 records for each state (3 carriers * 3 lastModifiedDates)

		io.searchbox.core.search.aggregation.TermsAggregation stateAggregation = aggregationResult.getTermsAggregation(Searcher.STATE_AGGREGATION_NAME);
		Assert.assertNotNull(stateAggregation);
		//System.out.println(JsonSupport.toJson(stateAggregation));

		List<Entry> stateBuckets = stateAggregation.getBuckets();
		Assert.assertNotNull(stateBuckets);
		Assert.assertEquals(stateBuckets.size(), BookingState.values().length);
		for (Entry entry : stateBuckets) {
			Assert.assertEquals(entry.getCount(), new Long(spec.getCarrierIds().size() * 3));
		}
		
		// expect 21 records for each carrier (7 states * 3 lastModifiedDates)

		io.searchbox.core.search.aggregation.TermsAggregation carrierIdAggregation = aggregationResult.getTermsAggregation(Searcher.CARRIER_ID_AGGREGATION_NAME);
		Assert.assertNotNull(carrierIdAggregation);
		//System.out.println(JsonSupport.toJson(carrierIdAggregation));

		List<Entry> carrierIdBuckets = carrierIdAggregation.getBuckets();
		Assert.assertNotNull(carrierIdBuckets);
		Assert.assertEquals(carrierIdBuckets.size(), spec.getCarrierIds().size());
		for (Entry entry : carrierIdBuckets) {
			Assert.assertEquals(entry.getCount(), new Long(BookingState.values().length * 3));
		}
		
		io.searchbox.core.search.aggregation.TermsAggregation lastModifiedDateAggregation = aggregationResult.getTermsAggregation(Searcher.LAST_MODIFIED_DATE_AGGREGATION_NAME);
		Assert.assertNotNull(lastModifiedDateAggregation);
		//System.out.println(JsonSupport.toJson(lastModifiedDateAggregation));

		List<Entry> lastModifiedDateBuckets = lastModifiedDateAggregation.getBuckets();
		Assert.assertNotNull(lastModifiedDateBuckets);
		Assert.assertEquals(lastModifiedDateBuckets.size(), 3);
		for (Entry entry : lastModifiedDateBuckets) {
			switch (entry.getKey()) {
			case Searcher.LAST_15_DAYS_BUCKET_NAME:
				// expect 21 records for each lastModifiedDate (7 states * 3 carriers)
				Assert.assertEquals(entry.getCount(), new Long(BookingState.values().length * spec.getCarrierIds().size()));
				break;
			case Searcher.LAST_30_DAYS_BUCKET_NAME:
				// expect twice as many for last 30 as it includes last 15
				Assert.assertEquals(entry.getCount(), new Long(2 * BookingState.values().length * spec.getCarrierIds().size()));
				break;
			case Searcher.LAST_60_DAYS_BUCKET_NAME:
				// expect 3x as many again as last 60 includes last 30 and last 15
				Assert.assertEquals(entry.getCount(), new Long(3 * BookingState.values().length * spec.getCarrierIds().size()));
				break;
			default:
				throw new IllegalArgumentException(entry.getName());
			}
		}

		io.searchbox.core.search.aggregation.TermsAggregation createdByAggregation = aggregationResult.getTermsAggregation(Searcher.CREATED_BY_AGGREGATION_NAME);
		Assert.assertNotNull(createdByAggregation);

		List<Entry> createdByBuckets = createdByAggregation.getBuckets();
		Assert.assertNotNull(createdByBuckets);
		Assert.assertEquals(createdByBuckets.size(), 1);
		Assert.assertEquals(createdByBuckets.get(0).getCount(), new Long(records.size()));

	}
	
	@Test(groups = { "integration"} )
	public void testFindByInttraReferenceNumber() throws Exception {
		
		String bookingId = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
		
		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber);
		
		Indexer indexer = getInstance(Indexer.class);

		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		Searcher searcher = getInstance(Searcher.class);
	
		InttraPrincipal actor = TestSupport.genRandomUser(888999, "BOOKING_USER");
		
		SearchResult result1 = searcher.findByInttraReferenceNumber(actor, inttraReferenceNumber);
		Optional<IndexedBooking> indexedBooking1 = extractBooking(result1, indexedBooking0);
		Assert.assertTrue(indexedBooking1.isPresent());
		
		InttraPrincipal adminActor = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
	
		SearchResult result2 = searcher.findByInttraReferenceNumber(adminActor, inttraReferenceNumber);
		Optional<IndexedBooking> indexedBooking2 = extractBooking(result2, indexedBooking0);
		Assert.assertTrue(indexedBooking2.isPresent());

		InttraPrincipal unrelatedActor = TestSupport.genRandomUser(999996, "BOOKING_USER");
	
		SearchResult result3 = searcher.findByInttraReferenceNumber(unrelatedActor, inttraReferenceNumber);
		Optional<IndexedBooking> indexedBooking3 = extractBooking(result3, indexedBooking0);
		Assert.assertFalse(indexedBooking3.isPresent());

	}
	
	private void assertSimpleSearchWithFiltersFinds(Searcher searcher, InttraPrincipal actor, String query, SearchFilters searchFilters, Long expectedCount) throws Exception {
		
		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				query,
				Searcher.calcQueryComponents(searchFilters));

		Assert.assertNotNull(searchResult0);
		Assert.assertTrue(searchResult0.isSucceeded(), searchResult0.getErrorMessage());
		Assert.assertEquals(searchResult0.getTotal(), expectedCount);

	}
	
	private FilterRecordsSpec genDefaultFilterRecordsSpec() {

		OffsetDateTime now = OffsetDateTime.now();

		List<String> carrierIds = CollectionSupport.list("888999", "888998", "888997");
		
		List<String> carrierNames = carrierIds
				.stream()
				.map(x -> x + TestSupport.genRandomString("_", 7, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED))
				.collect(Collectors.toList());
		
		String shipperId = "999999";
		
		String shipperName = TestSupport.genRandomString("SHIPPER_", 7, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED);
		
		User createdBy = TestSupport.genRandomUser(999999, "BOOKING_USER");
		
		return new FilterRecordsSpec(now, carrierIds, carrierNames, shipperId, shipperName, createdBy);
	}
	
	@Test(groups = { "integration" })
	public void testSimpleSearchWithStateFilter() throws Exception {

		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();
		
		genFilterRecords(indexer, spec);
		
		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);

		// expect 18 records for 2 states (2 * 3 carriers * 3 lastModifiedDate)

		SearchFilters searchFilters0 = SearchFilters.builder()
				.state(CollectionSupport.list(BookingState.REQUEST.getDisplayCode(), BookingState.CANCEL.getDisplayCode()))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters0, new Long(18));
		
		// expect 0 records for this state (0 valid * 3 carriers * 3 lastModifiedDate)

		SearchFilters searchFilters1 = SearchFilters.builder()
				.state(CollectionSupport.list(TestSupport.genRandomString("STATE_")))
				.build();

		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(0));
		
		// expect 9 records for these 2 states (1 valid * 3 carriers * 3 lastModifiedDate)

		SearchFilters searchFilters2 = SearchFilters.builder()
				.state(CollectionSupport.list(TestSupport.genRandomString("STATE_"), BookingState.CONFIRM.getDisplayCode()))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters2, new Long(9));
		
		// expect 54 records for this state (3 carriers * 5 states * 3 lastModifiedDate)
		
		SearchFilters searchFilters3 = SearchFilters.builder()
				.state(CollectionSupport.list(BookingState.CONFIRM.getDisplayCode(), BookingState.AMEND.getDisplayCode()))
				.stateMode(FilterMode.NOT_IN)
				.build();

		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters3, new Long(45));

		// expect 0 records 
		
		SearchFilters searchFilters4 = SearchFilters.builder()
				.state(Arrays.stream(BookingState.values()).map(x -> x.getDisplayCode()).collect(Collectors.toList()))
				.stateMode(FilterMode.NOT_IN)
				.build();

		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters4, new Long(0));

	}
	
	@Test(groups = { "integration" })
	public void testSimpleSearchWithCreatedByFilter() throws Exception {
		
		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();
		
		List<IndexedBooking> records = genFilterRecords(indexer, spec);
		
		User actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);

		SearchFilters searchFilters0 = SearchFilters.builder()
				.createdBy(CollectionSupport.list(spec.getCreatedBy().getName()))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters0, new Long(records.size()));

		SearchFilters searchFilters1 = SearchFilters.builder()
				.createdBy(CollectionSupport.list(spec.getCreatedBy().getName()))
				.createdByMode(FilterMode.NOT_IN)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(0));

	}
	
	@Test(groups = { "integration" })
	public void testSimpleSearchWithCarrierIdFilter() throws Exception {
		
		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();
		
		genFilterRecords(indexer, spec);
		
		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);
		
		// expect 42 records for 2 carriers (2 * 7 states * 3 lastModifiedDate)

		SearchFilters searchFilters0 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(1), spec.getCarrierIds().get(2)))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters0, new Long(42));

		// expect 0 records for this carrier (0 * 7 states * 3 lastModifiedDate)
		
		SearchFilters searchFilters1 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(TestSupport.genRandomString("CARRIER_")))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(0));
		
		// expect 21 records for this carrier (1 valid * 7 states * 3 lastModifiedDate)
		
		SearchFilters searchFilters2 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(0), TestSupport.genRandomString("CARRIER_")))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters2, new Long(21));

		// expect 42 records for this carrier (2 valid * 7 states * 3 last modifiedDate)
		
		SearchFilters searchFilters3 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(0)))
				.carrierIdMode(FilterMode.NOT_IN)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters3, new Long(42));
		
		// expect 0 records
		
		SearchFilters searchFilters4 = SearchFilters.builder()
				.carrierId(spec.getCarrierIds())
				.carrierIdMode(FilterMode.NOT_IN)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters4, new Long(0));
		

	}
	
	@Test(groups = { "integration"})
	public void testSimpleSearchWithLastModifiedDateFilter() throws Exception {

		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();
		
		genFilterRecords(indexer, spec);
		
		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);

		// expect 21 with this value (1 record * 7 states * 3 carriers)
		
		SearchFilters searchFilters0 = SearchFilters.builder()
				.lastModifiedDateUtc(Searcher.LAST_15_DAYS_EXPRESSION)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters0, new Long(21));

		// expect 42 with this value (2 records * 7 states * 3 carriers)
		
		SearchFilters searchFilters1 = SearchFilters.builder()
				.lastModifiedDateUtc(Searcher.LAST_30_DAYS_EXPRESSION)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(42));

		// expect 63 with this value (3 records * 7 states * 3 carriers)
		
		SearchFilters searchFilters2 = SearchFilters.builder()
				.lastModifiedDateUtc(Searcher.LAST_60_DAYS_EXPRESSION)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters2, new Long(63));
		
	}
	
	@Test(groups =  { "integration" })
	public void testSimpleSearchWithFilterCombinations() throws Exception {

		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();
		
		genFilterRecords(indexer, spec);
		
		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);

		// expect 12 with this value (3 record * 2 states * 2 carriers)
		
		SearchFilters searchFilters0 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(1), spec.getCarrierIds().get(2)))
				.state(CollectionSupport.list(BookingState.REQUEST.getDisplayCode(), BookingState.AMEND.getDisplayCode()))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters0, new Long(12));

		// expect 4 with this value (1 record * 2 states * 2 carriers)
		
		SearchFilters searchFilters1 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(1), spec.getCarrierIds().get(2)))
				.state(CollectionSupport.list(BookingState.REQUEST.getDisplayCode(), BookingState.AMEND.getDisplayCode()))
				.lastModifiedDateUtc(Searcher.LAST_15_DAYS_EXPRESSION)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(4));
		
		// expect 14 with this value (2 records * 7 states * 1 carrier)
		
		SearchFilters searchFilters2 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(1)))
				.lastModifiedDateUtc(Searcher.LAST_30_DAYS_EXPRESSION)
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters2, new Long(14));
		
	}
	
	@Test(groups={"integration"})
	public void testSimpleSearchWithDefaultSort() throws Exception {
	
		Indexer indexer = getInstance(Indexer.class);
		
		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();
		
		genFilterRecords(indexer, spec);
		
		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getShipperId()), "BOOKING_USER");

		Searcher searcher = getInstance(Searcher.class);

		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				spec.getShipperId(),
				new ArrayList<>());

		Assert.assertNotNull(searchResult0);
		Assert.assertTrue(searchResult0.isSucceeded(), searchResult0.getErrorMessage());

		OffsetDateTime previousLastModifiedDateUtc = null;
		for (String json : searchResult0.getSourceAsStringList()) {
			IndexedBooking indexedBooking = JsonSupport.fromJson(json, IndexedBooking.class);
			OffsetDateTime lastModifiedDateUtc = indexedBooking.getLastModifiedDateUtc();
			if (previousLastModifiedDateUtc != null) {
				Assert.assertTrue(lastModifiedDateUtc.isEqual(previousLastModifiedDateUtc) || lastModifiedDateUtc.isBefore(previousLastModifiedDateUtc));
			}
			previousLastModifiedDateUtc = lastModifiedDateUtc;
		}
	}
	
	@Test(groups = {"integration"})
	public void testTextFieldSearch() throws Exception {
		
		String bookingId = TestSupport.genRandomString("BOOKING_");
		
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
		
		Set<SimpleParty> parties = genRandomParties(PartyRole.Carrier, PartyRole.Booker);

		String shipperName = String.format("%s %s %s", TestSupport.genRandomString("yankee_"),
				TestSupport.genRandomString("hotel_"),
				TestSupport.genRandomString("foxtrot_"));

		SimpleParty shipper = SimpleParty.builder().partyName(shipperName).partyId("888999").partyRole(PartyRole.Shipper).build();
		parties.add(shipper);

		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(shipper.getPartyId()), "BOOKING_USER");

		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber, parties);
		
		Indexer indexer = getInstance(Indexer.class);

		IndexedBooking indexedBooking = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		String[] terms = shipperName.split("\\s+");
		for (String term : terms) {
			assertSimpleSearchFinds(actor, term, indexedBooking);
			String fragment = term.substring(0, term.length() / 2) + "*";
			assertSimpleSearchFinds(actor, fragment, indexedBooking);
		}
		
	}
	
	@Test(groups = {"integration"})
	public void testTextFieldSearchWithHyphenatedTerm() throws Exception {
		String bookingId = TestSupport.genRandomString("BOOKING_");
		
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
		
		Set<SimpleParty> parties = genRandomParties(PartyRole.Carrier, PartyRole.Booker);

		String shipperName = String.format(TestSupport.genRandomString("QATest-Booking-Booker1-"));

		SimpleParty shipper = SimpleParty.builder().partyName(shipperName).partyId("888999").partyRole(PartyRole.Shipper).build();
		parties.add(shipper);

		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(shipper.getPartyId()), "BOOKING_USER");

		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber, parties);
		
		Indexer indexer = getInstance(Indexer.class);

		IndexedBooking indexedBooking = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		String[] terms = shipperName.split("\\-");
		for (String term : terms) {
			assertSimpleSearchFinds(actor, term, indexedBooking);
			String fragment = term.substring(0, term.length() / 2) + "*";
			assertSimpleSearchFinds(actor, fragment, indexedBooking);
		}

	}
	
	@Test(groups = {"integration"})
	public void testSimpleSearchWithDiacritics() throws Exception {

		String bookingId = TestSupport.genRandomString("BOOKING_");
		
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_");
		
		Set<SimpleParty> parties = genRandomParties(PartyRole.Carrier, PartyRole.Booker);

		String shipperName = String.format(TestSupport.genRandomString("H\u00e5mb\u00fcrger S\u00fcds "));

		SimpleParty shipper = SimpleParty.builder().partyName(shipperName).partyId("888999").partyRole(PartyRole.Shipper).build();
		parties.add(shipper);

		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(shipper.getPartyId()), "BOOKING_USER");

		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber, parties);
		
		Indexer indexer = getInstance(Indexer.class);

		IndexedBooking indexedBooking = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		List<String> terms = CollectionSupport.list(
				"Hamburger", // all diacritics removed
				"H\u00e5mburger", // u with umlaut replaced with u
				"Hamb\u00fcrger",  // a with ring replace with a
				"H\u00e5mb\u00fcrger", // no replacement
				"H\u00e3mburger"); // a with ring replaced with a with tilde
		for (String term : terms) {
			assertSimpleSearchFinds(actor, term, indexedBooking);
			String fragment = term.substring(0, term.length() / 2) + "*";
			assertSimpleSearchFinds(actor, fragment, indexedBooking);
		}

		
	}
	
	@Test
	public void testDateFieldsAndFormats() {

		for (DateFormat dateFormat : DateFormat.values()) {

			LocationDate locDate = TestSupport.genRandomLocationDate(null, dateFormat);
			
			Booking booking = Mockito.mock(Booking.class);
			Mockito.when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(locDate);
			Mockito.when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(locDate);
			Mockito.when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(locDate);
			Mockito.when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(locDate);
			Mockito.when(booking.calcFirstLegCutoffDate()).thenReturn(locDate);
			Mockito.when(booking.calcMainCarriageCutoffDate()).thenReturn(locDate);
			Mockito.when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(locDate);
			Mockito.when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(locDate);
			Mockito.when(booking.calcVgmCutoffDate()).thenReturn(locDate);
			Mockito.when(booking.calcDocumentationCutoffDate()).thenReturn(locDate);
			Mockito.when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(locDate);
			Mockito.when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(locDate);
			Mockito.when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(locDate);

			IndexedBooking indexedBooking = new IndexedBooking(booking);

			assertDateFields(booking.calcPlaceOfReceiptEstimatedDepartureDate(), 
					indexedBooking.getPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmitted(), 
					indexedBooking.getPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmittedFormat(), 
					indexedBooking.isPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmittedHasTimeComponent());
			
			assertDateFields(booking.calcPlaceOfReceiptEarliestDepartureDate(), 
					indexedBooking.getPlaceOfCarrierReceiptEarliestDepartureDateAsSubmitted(), 
					indexedBooking.getPlaceOfCarrierReceiptEarliestDepartureDateAsSubmittedFormat(), 
					indexedBooking.isPlaceOfCarrierReceiptEarliestDepartureDateAsSubmittedHasTimeComponent());

			assertDateFields(booking.calcPortOfLoadEstimatedDepartureDate(), 
					indexedBooking.getPortOfLoadEstimatedDepartureDateAsSubmitted(), 
					indexedBooking.getPortOfLoadEstimatedDepartureDateAsSubmittedFormat(), 
					indexedBooking.isPortOfLoadEstimatedDepartureDateAsSubmittedHasTimeComponent());
			
			assertDateFields(booking.calcPortOfLoadEarliestDepartureDate(), 
					indexedBooking.getPortOfLoadEarliestDepartureDateAsSubmitted(), 
					indexedBooking.getPortOfLoadEarliestDepartureDateAsSubmittedFormat(), 
					indexedBooking.isPortOfLoadEarliestDepartureDateAsSubmittedHasTimeComponent());

			assertDateFields(booking.calcFirstLegCutoffDate(), 
					indexedBooking.getFirstLegCutoffDateAsSubmitted(), 
					indexedBooking.getFirstLegCutoffDateAsSubmittedFormat(), 
					indexedBooking.isFirstLegCutoffDateAsSubmittedHasTimeComponent());
			
			assertDateFields(booking.calcMainCarriageCutoffDate(), 
					indexedBooking.getMainCarriageCutoffDateAsSubmitted(), 
					indexedBooking.getMainCarriageCutoffDateAsSubmittedFormat(), 
					indexedBooking.isMainCarriageCutoffDateAsSubmittedHasTimeComponent());			

			assertDateFields(booking.calcPlaceOfDeliveryEstimatedArrivalDate(), 
					indexedBooking.getPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmitted(), 
					indexedBooking.getPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmittedFormat(), 
					indexedBooking.isPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmittedHasTimeComponent());
			
			assertDateFields(booking.calcPlaceOfDeliveryLatestDeliveryDate(), 
					indexedBooking.getPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmitted(), 
					indexedBooking.getPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmittedFormat(), 
					indexedBooking.isPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmittedHasTimeComponent());

			assertDateFields(booking.calcVgmCutoffDate(), 
					indexedBooking.getVgmCutoffDateAsSubmitted(), 
					indexedBooking.getVgmCutoffDateAsSubmittedFormat(), 
					indexedBooking.isVgmCutoffDateAsSubmittedHasTimeComponent());

			assertDateFields(booking.calcDocumentationCutoffDate(), 
					indexedBooking.getDocumentationCutoffDateAsSubmitted(), 
					indexedBooking.getDocumentationCutoffDateAsSubmittedFormat(), 
					indexedBooking.isDocumentationCutoffDateAsSubmittedHasTimeComponent());

			assertDateFields(booking.calcFullContainerDropoffLocationCutoffDate(), 
					indexedBooking.getFullContainerDropoffLocationCutoffDateAsSubmitted(), 
					indexedBooking.getFullContainerDropoffLocationCutoffDateAsSubmittedFormat(), 
					indexedBooking.isFullContainerDropoffLocationCutoffDateAsSubmittedHasTimeComponent());
			
			assertDateFields(booking.calcPortOfDischargeEstimatedArrivalDate(), 
					indexedBooking.getPortOfDischargeEstimatedArrivalDateAsSubmitted(), 
					indexedBooking.getPortOfDischargeEstimatedArrivalDateAsSubmittedFormat(), 
					indexedBooking.isPortOfDischargeEstimatedArrivalDateAsSubmittedHasTimeComponent());
			
			assertDateFields(booking.calcPortOfDischargeLatestDeliveryDate(), 
					indexedBooking.getPortOfDischargeLatestDeliveryDateAsSubmitted(), 
					indexedBooking.getPortOfDischargeLatestDeliveryDateAsSubmittedFormat(), 
					indexedBooking.isPortOfDischargeLatestDeliveryDateAsSubmittedHasTimeComponent());
			
		}
		
	}
	
	private void assertDateFields(Date date, String asSubmitted, String asSubmittedFormat, boolean hasTimeComponent) {
		Assert.assertNotNull(date);
		Assert.assertNotNull(date.getDateValue());
		Assert.assertEquals(date.getDateValue(), asSubmitted);
		Assert.assertNotNull(date.getDateFormat());
		Assert.assertEquals(String.valueOf(date.getDateFormat()), asSubmittedFormat);
		Assert.assertEquals(date.getDateFormat().hasTimeComponent(), hasTimeComponent);
	}

	@Data
	@AllArgsConstructor
	private static final class BookingAndValidationContext {
		private Booking booking;
		private ValidationContext validationContext;
	}
	
	@Data
	@AllArgsConstructor
	private static final class FilterRecordsSpec {
		private OffsetDateTime now;
		private List<String> carrierIds;
		private List<String> carrierNames;
		private String shipperId;
		private String shipperName;
		private User createdBy;
	}

}
