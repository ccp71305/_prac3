package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.BookingSummaryResponse;
import com.inttra.mercury.booking.model.Channel;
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
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.resources.FilterMode;
import com.inttra.mercury.booking.resources.SearchFilters;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.testng.AssertJUnit.assertEquals;
import static org.testng.AssertJUnit.assertNotNull;

public class SearcherTest extends AbstractIntegrationTest {
	
	@Test(groups = { "integration" })
	public void testBuildCompanyIdQueryNoChildren() {
		
		Searcher searcher = getInstance(Searcher.class);
		
		User actor = Mockito.mock(User.class);
		when(actor.getRoles()).thenReturn(CollectionSupport.set("BOOKING_RAC"));
		when(actor.getCompanyId()).thenReturn(999999);
		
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
		
		InttraPrincipal actor = TestSupport.genRandomUser(999997, "BOOKING_RAC");
		
		Optional<CompositeQuery> companyIds = searcher.buildCompanyIdQuery(actor);
		
		Assert.assertNotNull(companyIds);
		Assert.assertTrue(companyIds.isPresent());

		List<QueryComponent<?>> should = companyIds.get().getBool().getShould();
		
		Assert.assertNotNull(should);
		Assert.assertEquals(should.size(), 5);
	}

	@Test(groups = { "integration" })
	public void testBuildCompanyIdQueryChild() {
		
		Searcher searcher = getInstance(Searcher.class);
		
		InttraPrincipal actor = TestSupport.genRandomUser(999994, "BOOKING_RAC");
		
		Optional<CompositeQuery> companyIds = searcher.buildCompanyIdQuery(actor);
		
		Assert.assertNotNull(companyIds);
		Assert.assertTrue(companyIds.isPresent());

		List<QueryComponent<?>> should = companyIds.get().getBool().getShould();
		
		Assert.assertNotNull(should);
		Assert.assertEquals(should.size(), 1);
		Assert.assertEquals(should.get(0), new Term<String>("companyIds", "999994"));
	}
	
	static Set<SimpleParty> genRandomParties(PartyRole... roles) {
		
		Set<SimpleParty> parties = new HashSet<>();
		
		for (PartyRole role : roles) {
			SimpleParty party = SimpleParty.builder()
					.partyRole(role) 
					.partyId(String.format("%06d", TestSupport.genRandomInt(700000, 799999))) 
					.partyName1(TestSupport.genRandomString(String.format("PARTY-%s-", role), 5, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED))
					.build();
			parties.add(party);
		}
		
		return parties;
	}
	
	static Location genRandomLocation(LocationType locationType, String prefix) {
		Location location = new Location();
		location.setLocationType(locationType);
		location.setCity(TestSupport.genRandomString(prefix, 15, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED));
		location.setSubdivision(TestSupport.genRandomString(prefix, 22, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED));
		location.setIdentifierType(LocationIdentifierType.UNLOC);
		location.setIdentifierValue(TestSupport.genRandomString("", 5));
		Country country = new Country();
		country.setCountryCodeType(CountryCodeType.ISO);
		country.setCountryCodeValue(TestSupport.genRandomString("", 2));
		country.setCountryName(TestSupport.genRandomString(prefix, 25, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED));
		location.setCountry(country);
		return location;
	}
	
	static BookingAndValidationContext genRandomBookingAndValidationContext(String bookingId, String inttraReferenceNumber) {
		
		String carrierName = TestSupport.genRandomString("CARRIER-", 5, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED);
		String carrierId = "888999";
		String carrierScac = TestSupport.genRandomString("SCAC_");

		SimpleParty carrierParty = SimpleParty.builder()
				.partyRole(PartyRole.Carrier)
				.partyId(carrierId)
				.partyName1(carrierName)
				.partyScac(carrierScac)
				.build();
		
		String bookerName = TestSupport.genRandomString("BOOKER-", 5, TestSupport.ALPHABET_WITH_LATIN_1_ACCENTED);
		String bookerId = "999999";

		SimpleParty bookerParty = SimpleParty.builder()
				.partyRole(PartyRole.Booker)
				.partyId(bookerId)
				.partyName1(bookerName)
				.build();
		
		Set<SimpleParty> parties = genRandomParties(PartyRole.Shipper, PartyRole.Forwarder, PartyRole.Consignee, PartyRole.ContractParty);
		parties.add(bookerParty);
		parties.add(carrierParty);
		
		return genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber, parties);
		
	}
	
	static BookingAndValidationContext genRandomBookingAndValidationContext(String bookingId, String inttraReferenceNumber, Set<SimpleParty> parties) {

		InttraPrincipal carrierUser = TestSupport.genRandomUser(888999, "BOOKING_RAC");
		
		Booking booking = genRandomBooking(bookingId, inttraReferenceNumber, carrierUser, parties);
		when(booking.calcEnrichedParty(Mockito.any(PartyRole.class))).thenAnswer(new Answer<TransactionParty>() {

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
		when(validationContext.getResolvedParties()).thenReturn(parties.stream().collect(Collectors.toMap(Party::calcPartyRole, Function.identity())));
		
		return new BookingAndValidationContext(booking, validationContext);

	}

	static Booking genRandomBooking(String bookingId, String inttraReferenceNumber, InttraPrincipal actor, Set<SimpleParty> parties) {
		return genRandomBooking(bookingId, inttraReferenceNumber, actor, parties, TestSupport.genRandomString("BOOKING_"), CollectionSupport.list(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_")));
	}
	
	static Booking genRandomBooking(String bookingId, String inttraReferenceNumber, InttraPrincipal actor, Set<SimpleParty> parties, String parentBookingId, List<String> childBookingIds) {

		OffsetDateTime now = OffsetDateTime.now();

		List<String> shipperReferenceNumbers = TestSupport.genRandomStrings("SHIPPER_REFERENCE_NUMBER_", TestSupport.genRandomInt(1,3));

		Booking booking = Mockito.mock(Booking.class);
		when(booking.getExpiresOn()).thenReturn(java.util.Date.from(now.plusDays(400).toInstant()));
		when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
		when(booking.calcAllCompanyIdsWithAccess()).thenReturn(parties.stream().map(x -> x.getPartyINTTRACompanyId()).collect(Collectors.toSet()));

		when(booking.calcCreatedDateUtc()).thenReturn(now.plusDays(TestSupport.genRandomInt(-5, 5)));
		when(booking.calcLastModifiedDateUtc()).thenReturn(now.plusDays(TestSupport.genRandomInt(7, 15)));
		when(booking.calcState()).thenReturn(BookingState.CONFIRM);

		when(booking.getBookerName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Booker).findFirst().map(Party::getPartyName).orElse(null));
		when(booking.getShipperName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Shipper).findFirst().map(Party::getPartyName).orElse(null));
		when(booking.getForwarderName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Forwarder).findFirst().map(Party::getPartyName).orElse(null));
		when(booking.getConsigneeName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Consignee).findFirst().map(Party::getPartyName).orElse(null));
		when(booking.getContractPartyName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.ContractParty).findFirst().map(Party::getPartyName).orElse(null));
		when(booking.getCarrierName()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Carrier).findFirst().map(Party::getPartyName).orElse(null));
		
		when(booking.getBookingId()).thenReturn(bookingId);
		when(booking.getCarrierReferenceNumber()).thenReturn(TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_"));
		when(booking.calcContractNumber()).thenReturn(TestSupport.genRandomString("CONTRACT_NUMBER_"));
		when(booking.calcShipperReferenceNumbers()).thenReturn(shipperReferenceNumbers);
		when(booking.calcForwarderReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("FORWARDER_REFERENCE_NUMBER_", TestSupport.genRandomInt(1,3)));
		when(booking.calcPurchaseOrderNumbers()).thenReturn(TestSupport.genRandomStrings("PURCHASE_ORDER_", TestSupport.genRandomInt(1,3)));
		when(booking.calcBillOfLadingNumbers()).thenReturn(TestSupport.genRandomStrings("BILL_OF_LADING_", TestSupport.genRandomInt(1,3)));
		when(booking.calcTariffNumber()).thenReturn(TestSupport.genRandomString("TARIFF_NUMBER_"));
		when(booking.calcContractPartyReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("CONTRACT_PARTY_REFERENCE_NUMBERS_", TestSupport.genRandomInt(1,3)));
		when(booking.calcConsigneeReferenceNumbers()).thenReturn(TestSupport.genRandomStrings("CONSIGNEE_REFERENCE_NUMBERS_", TestSupport.genRandomInt(1,3)));

		when(booking.calcPlaceOfReceipt()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLACE_OF_RECEIPT-"));
		when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		
		when(booking.calcFirstLegCutoffDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));

		when(booking.calcPortOfLoad()).thenReturn(genRandomLocation(LocationType.PlaceOfLoad, "PORT_OF_LOAD-"));
		when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		
		when(booking.calcMainCarriageCutoffDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcMainCarriageVesselName()).thenReturn(TestSupport.genRandomString("MAIN_CARRIAGE_VESSEL_NAME_"));
		when(booking.calcMainCarriageConveyanceNumber()).thenReturn(TestSupport.genRandomString("MAIN_CARRIAGE_CONVEYANCE_NUMBER_"));
		when(booking.calcFirstLegVesselName()).thenReturn(TestSupport.genRandomString("FIRST_LEG_VESSEL_NAME_"));
		when(booking.calcFirstLegConveyanceNumber()).thenReturn(TestSupport.genRandomString("FIRST_LEG_CONVEYANCE_NUMBER_"));

		when(booking.calcPlaceOfDelivery()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLACE_OF_DELIVERY-"));
		when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));

		when(booking.getShipmentId()).thenReturn(TestSupport.genRandomString("SHIPMENT_ID_"));

		when(booking.calcParentInttraReferenceNumber()).thenReturn(TestSupport.genRandomString(parentBookingId));
		when(booking.calcChildInttraReferenceNumbers()).thenReturn(childBookingIds);

		when(booking.calcLastModifiedBy()).thenReturn(TestSupport.genRandomString("LAST_MODIFIED_BY_"));

		when(booking.calcVgmCutoffDate()).thenReturn(new Date("20180123", DateFormat.CCYYMMDD));
		when(booking.calcDocumentationCutoffDate()).thenReturn(new Date(now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcFullContainerDropoffLocation()).thenReturn(TestSupport.genRandomString("FULL_CONTAINER_DROPOFF_LOCATION_"));
		when(booking.calcNumContainers()).thenReturn(TestSupport.genRandomInt(1, 5));
		when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(new Date(now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcContainerTypes()).thenReturn(CollectionSupport.list(TestSupport.genRandomString("22G0_")));
		when(booking.getCarrierId()).thenReturn(parties.stream().filter(x -> x.calcPartyRole() == PartyRole.Carrier).findFirst().map(Party::getPartyId).orElse(null));
		Channel channels[] = new Channel[] { Channel.WEB, Channel.EDI, Channel.DESKTOP, Channel.API };
		when(booking.getChannel()).thenReturn(channels[TestSupport.genRandomInt(0, channels.length - 1)]);
		
		when(booking.calcCreatedBy()).thenReturn(actor.getName());
		when(booking.calcCreatedByFullName()).thenReturn(actor instanceof User ? ((User)actor).calcFullName() : actor.getName());
		
		when(booking.calcPortOfDischarge()).thenReturn(genRandomLocation(LocationType.PlaceOfDischarge, "PORT_OF_Discharge-"));
		when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(10, 20)).toLocalDateTime()));
		when(booking.isNonInttraBooking()).thenReturn(false);
		when(booking.calcLatestShipperReferenceNumber()).thenReturn(shipperReferenceNumbers.get(0));
		
		return booking;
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
	
	private void assertSimpleSearchFinds(InttraPrincipal actor, Collection<String> queries, IndexedBooking indexedBooking0) throws Exception {
		for (String query : queries) {
			assertSimpleSearchFinds(actor, query, indexedBooking0);
		}
	}
	
	private void assertSimpleSearchDoesNotFind(InttraPrincipal actor, IndexedBooking indexedBooking0) throws Exception {
		
		Searcher searcher = getInstance(Searcher.class);

		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				Optional.empty(),
				new ArrayList<>(),
				Collections.emptyList());

		Assert.assertNotNull(searchResult0);
		Assert.assertTrue(searchResult0.isSucceeded(), searchResult0.getErrorMessage());
		Assert.assertEquals(searchResult0.getTotal(), new Long(0));

	}
	
	private void assertSimpleSearchFinds(InttraPrincipal actor, IndexedBooking indexedBooking0) throws Exception {
		
		Searcher searcher = getInstance(Searcher.class);

		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				Optional.empty(),
				new ArrayList<>(),
				Collections.emptyList());

		Assert.assertNotNull(searchResult0);
		Assert.assertTrue(searchResult0.isSucceeded(), searchResult0.getErrorMessage());
		Assert.assertTrue(searchResult0.getTotal() > 0);

		Optional<IndexedBooking> indexedBooking1 = extractBooking(searchResult0, indexedBooking0);
		
		Assert.assertTrue(indexedBooking1.isPresent(),
				String.format("Searched for booking %s using default query, no results found",
						indexedBooking0.getInttraReferenceNumber()));

	}
	
	private void assertSimpleSearchFinds(InttraPrincipal actor, String query, IndexedBooking indexedBooking0) throws Exception {

		Searcher searcher = getInstance(Searcher.class);

		// search for the term as given
		
		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				Optional.ofNullable(query),
				new ArrayList<>(),
				Collections.emptyList());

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
				Optional.ofNullable(x),
				new ArrayList<>(),
				Collections.emptyList());
		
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
					when(booking.calcAllCompanyIdsWithAccess()).thenReturn(
							CollectionSupport.set(carrierId, shipperId));
					when(booking.getBookingId()).thenReturn(bookingId);
					when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
					when(booking.getCarrierId()).thenReturn(carrierId);
					when(booking.getCarrierName()).thenReturn(carrierName);
					when(booking.calcState()).thenReturn(state);
					when(booking.calcLastModifiedDateUtc()).thenReturn(lastModifiedDateUtc);
					when(booking.getShipperName()).thenReturn(shipperName);
					when(booking.calcCreatedBy()).thenReturn(spec.getCreatedBy().getName());
					when(booking.calcCreatedByFullName()).thenReturn(spec.getCreatedBy().calcFullName());
					when(booking.calcPlaceOfReceipt()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLOR-"));
					when(booking.calcPlaceOfDelivery()).thenReturn(genRandomLocation(LocationType.PlaceOfDelivery, "PLOD-"));
					when(booking.calcPortOfLoad()).thenReturn(genRandomLocation(LocationType.PlaceOfLoad, "POL-"));
					when(booking.calcPortOfDischarge()).thenReturn(genRandomLocation(LocationType.PlaceOfDischarge, "POD-"));
					when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcFirstLegCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcMainCarriageCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcVgmCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcDocumentationCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
					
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
				Optional.ofNullable(spec.getShipperName()),
				new ArrayList<>(),
				Collections.emptyList());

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
		
		InttraPrincipal unrelatedActor = TestSupport.genRandomUser(999996, "BOOKING_USER");
	
		SearchResult result3 = searcher.findByInttraReferenceNumber(unrelatedActor, inttraReferenceNumber);
		Optional<IndexedBooking> indexedBooking3 = extractBooking(result3, indexedBooking0);
		Assert.assertFalse(indexedBooking3.isPresent());

	}

	@Test(groups = { "integration"} )
	public void testFindByInttraReferenceNumber_CompanyId() throws Exception {

		String bookingId = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

		SimpleParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyINTTRACompanyId("802441").build();
        SimpleParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyINTTRACompanyId("800000").build();


		BookingAndValidationContext bookingAndValidationContext = genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber, Stream.of(booker, carrier).collect(Collectors.toSet()));

		Indexer indexer = getInstance(Indexer.class);

		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext.getBooking());

		Thread.sleep(3000);

		Searcher searcher = getInstance(Searcher.class);

		SearchResult result1 = searcher.findByInttraReferenceNumberAndCompanyId(inttraReferenceNumber, "802441");
		Assert.assertTrue(result1.getTotal() > 0);

		SearchResult result2 = searcher.findByInttraReferenceNumberAndCompanyId(inttraReferenceNumber, TestSupport.genRandomString("COMPANYID_"));
		Assert.assertFalse(result2.getTotal() >  0);

	}
	
	private void assertSimpleSearchWithFiltersFinds(Searcher searcher, InttraPrincipal actor, String query, SearchFilters searchFilters, Long expectedCount) throws Exception {
		
		SearchResult searchResult0 = searcher.simpleSearch(actor, 
				ElasticsearchSupport.DEFAULT_FROM, 
				ElasticsearchSupport.MAX_RESULT_SET_SIZE, 
				Optional.empty(), 
				Optional.ofNullable(query),
				Searcher.calcQueryComponents(searchFilters),
				Collections.emptyList());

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
		
		List<String> carrierReferenceNumber = CollectionSupport.list("NONINTTRA_BN06022022_A2", "NONINTTRA_BN06022022_A4");

		return new FilterRecordsSpec(now, carrierIds, carrierNames, shipperId, shipperName, createdBy, carrierReferenceNumber);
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
				.lastModifiedDateUtc(Arrays.asList(Searcher.LAST_15_DAYS_EXPRESSION, null))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters0, new Long(21));

		// expect 42 with this value (2 records * 7 states * 3 carriers)
		
		SearchFilters searchFilters1 = SearchFilters.builder()
				.lastModifiedDateUtc(Arrays.asList(Searcher.LAST_30_DAYS_EXPRESSION, null))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(42));

		// expect 63 with this value (3 records * 7 states * 3 carriers)
		
		SearchFilters searchFilters2 = SearchFilters.builder()
				.lastModifiedDateUtc(Arrays.asList(Searcher.LAST_60_DAYS_EXPRESSION, null))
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
				.lastModifiedDateUtc(Arrays.asList(Searcher.LAST_15_DAYS_EXPRESSION, null))
				.build();
		
		assertSimpleSearchWithFiltersFinds(searcher, actor, spec.getShipperName(), searchFilters1, new Long(4));
		
		// expect 14 with this value (2 records * 7 states * 1 carrier)
		
		SearchFilters searchFilters2 = SearchFilters.builder()
				.carrierId(CollectionSupport.list(spec.getCarrierIds().get(1)))
				.lastModifiedDateUtc(Arrays.asList(Searcher.LAST_30_DAYS_EXPRESSION, null))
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
				Optional.ofNullable(spec.getShipperId()),
				new ArrayList<>(),
				Collections.emptyList());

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

		SimpleParty shipper = SimpleParty.builder().partyName1(shipperName).partyId("888999").partyRole(PartyRole.Shipper).build();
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

		SimpleParty shipper = SimpleParty.builder().partyName1(shipperName).partyId("888999").partyRole(PartyRole.Shipper).build();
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

		SimpleParty shipper = SimpleParty.builder().partyName1(shipperName).partyId("888999").partyRole(PartyRole.Shipper).build();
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
			when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(locDate);
			when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(locDate);
			when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(locDate);
			when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(locDate);
			when(booking.calcFirstLegCutoffDate()).thenReturn(locDate);
			when(booking.calcMainCarriageCutoffDate()).thenReturn(locDate);
			when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(locDate);
			when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(locDate);
			when(booking.calcVgmCutoffDate()).thenReturn(locDate);
			when(booking.calcDocumentationCutoffDate()).thenReturn(locDate);
			when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(locDate);
			when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(locDate);
			when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(locDate);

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

	@Test(groups={"integration"})
	public void testSimpleSearchWithDefaultBehavior() throws Exception {


		SimpleParty shipper = genRandomParties(PartyRole.Shipper).stream().findAny().get();

		Set<SimpleParty> parties0 = genRandomParties(PartyRole.Carrier, PartyRole.Booker);
		parties0.add(shipper);
		
		Set<SimpleParty> parties1 = genRandomParties(PartyRole.Carrier, PartyRole.Booker);
		parties1.add(shipper);
		
		SimpleParty other = genRandomParties(PartyRole.Shipper).stream().findAny().get();

		Indexer indexer = getInstance(Indexer.class);

		String bookingId0 = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber0 = TestSupport.genRandomString("INTTRA_");
		BookingAndValidationContext bookingAndValidationContext0 = genRandomBookingAndValidationContext(bookingId0, inttraReferenceNumber0, parties0);
		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext0.getBooking());
		
		String bookingId1 = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber1 = TestSupport.genRandomString("INTTRA_");
		BookingAndValidationContext bookingAndValidationContext1 = genRandomBookingAndValidationContext(bookingId1, inttraReferenceNumber1, parties1);
		IndexedBooking indexedBooking1 = indexer.index(bookingAndValidationContext1.getBooking());
		
		Thread.sleep(3000);
		
		for (SimpleParty party : parties0) {
			InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(party.getPartyId()), "BOOKING_USER");
			assertSimpleSearchFinds(actor, indexedBooking0);
		}

		for (SimpleParty party : parties1) {
			InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(party.getPartyId()), "BOOKING_USER");
			assertSimpleSearchFinds(actor, indexedBooking1);
		}
		
		InttraPrincipal shipperActor = TestSupport.genRandomUser(Integer.parseInt(shipper.getPartyId()), "BOOKING_USER");
		assertSimpleSearchFinds(shipperActor, indexedBooking0);
		assertSimpleSearchFinds(shipperActor, indexedBooking1);
		
		InttraPrincipal otherActor = TestSupport.genRandomUser(Integer.parseInt(other.getPartyId()), "BOOKING_USER");
		assertSimpleSearchDoesNotFind(otherActor, indexedBooking0);
		assertSimpleSearchDoesNotFind(otherActor, indexedBooking1);
		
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
	static final class BookingAndValidationContext {
		private Booking booking;
		private ValidationContext validationContext;
	}
	
	@Data
	@AllArgsConstructor
	static final class FilterRecordsSpec {
		private OffsetDateTime now;
		private List<String> carrierIds;
		private List<String> carrierNames;
		private String shipperId;
		private String shipperName;
		private User createdBy;
		private List<String> carrierReferenceNumber;
	}

	@Test(groups={"integration"})
	public void testBookingSummaryValidStatus() throws Exception {

		Set<SimpleParty> parties = genRandomParties(PartyRole.Carrier, PartyRole.Booker, PartyRole.Shipper);
		BookingAndValidationContext bookingAndValidationContext0 = genRandomBookingAndValidationContext(TestSupport.genRandomString("BOOKING_"),
				TestSupport.genRandomString("INTTRA_"), parties);
		BookingAndValidationContext bookingAndValidationContext1 = genRandomBookingAndValidationContext(TestSupport.genRandomString("BOOKING_"),
				TestSupport.genRandomString("INTTRA_"), parties);
		BookingAndValidationContext bookingAndValidationContext2 = genRandomBookingAndValidationContext(TestSupport.genRandomString("BOOKING_"),
				TestSupport.genRandomString("INTTRA_"), parties);

		Indexer indexer = getInstance(Indexer.class);
		indexer.index(bookingAndValidationContext0.getBooking());
		indexer.index(bookingAndValidationContext1.getBooking());
		indexer.index(bookingAndValidationContext2.getBooking());

		Thread.sleep(3000);

		Searcher searcher = getInstance(Searcher.class);
		BookingSummaryResponse bookingSummaryResponse = searcher.getBookingSummary(Integer.parseInt(parties.stream().findFirst().get().getPartyId()), 10);

		assertNotNull(bookingSummaryResponse);
		assertEquals(Long.valueOf(3), bookingSummaryResponse.getConfirmedStatusCount());
	}
	
	@Test(groups={"integration"})
	public void testESSearchWithCarrierIdAndCBN() throws Exception {
		Searcher searcher = getInstance(Searcher.class);
		Indexer indexer = getInstance(Indexer.class);

		FilterRecordsSpec spec = genDefaultFilterRecordsSpec();

		List<IndexedBooking> indexedBooking = genFilterRecordsForCarrierIdAndCBNSearch(indexer, spec);
		assertThat(indexedBooking).isNotNull().isNotEmpty().size().isEqualTo(1);

		InttraPrincipal actor = TestSupport.genRandomUser(Integer.parseInt(spec.getCarrierIds().get(0)), "BOOKING_USER");

		SearchFilters filters = SearchFilters.builder()
				.carrierId(Arrays.asList(spec.getCarrierIds().get(0)))
				.build();

		SearchResult searchResult0 = searcher.simpleSearch(actor,
				ElasticsearchSupport.DEFAULT_FROM,
				ElasticsearchSupport.DEFAULT_SIZE,
				Optional.empty(),
				Optional.of(spec.getCarrierReferenceNumber().get(0)),
				Searcher.calcQueryComponents(filters),
				Collections.emptyList());

		assertThat(searchResult0).isNotNull();
		assertThat(searchResult0.getTotal()).isEqualTo(1);

		Optional<IndexedBooking> searchResult = extractBooking(searchResult0, indexedBooking.get(0));
		assertThat(searchResult.isPresent()).isTrue();
		assertThat(searchResult.get().getCarrierReferenceNumber()).isEqualTo(spec.getCarrierReferenceNumber().get(0));
		assertThat(searchResult.get().getCarrierId()).isEqualTo(spec.getCarrierIds().get(0));
		
		
	}

	private List<IndexedBooking> genFilterRecordsForCarrierIdAndCBNSearch(Indexer indexer, FilterRecordsSpec spec) throws Exception {

		List<IndexedBooking> records = new ArrayList<IndexedBooking>();

		// create 1 IndexedBooking with carrier id and carrier reference number and search elastic to confirm hit

		List<String> carrierIds = spec.getCarrierIds();
		List<String> carrierNames = spec.getCarrierNames();
		String shipperId = spec.getShipperId();
		String shipperName = spec.getShipperName();

		OffsetDateTime now = spec.getNow();
		
		for (OffsetDateTime lastModifiedDateUtc : CollectionSupport.list(now)) {
			String bookingId = TestSupport.genRandomString("BOOKING_");
			String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
			String carrierId = carrierIds.get(0);
			String carrierName = carrierNames.get(0);
			Booking booking = Mockito.mock(Booking.class);
			when(booking.calcAllCompanyIdsWithAccess()).thenReturn(
					CollectionSupport.set(carrierId, shipperId));
			when(booking.getBookingId()).thenReturn(bookingId);
			when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
			when(booking.getCarrierId()).thenReturn(carrierId);
			when(booking.getCarrierReferenceNumber()).thenReturn(spec.getCarrierReferenceNumber().get(0));
			when(booking.getCarrierName()).thenReturn(carrierName);
			when(booking.calcState()).thenReturn(BookingState.CONFIRM);
			when(booking.calcLastModifiedDateUtc()).thenReturn(lastModifiedDateUtc);
			when(booking.getShipperName()).thenReturn(shipperName);
			when(booking.getShipperName()).thenReturn(shipperName);
			when(booking.calcCreatedBy()).thenReturn(spec.getCreatedBy().getName());
			when(booking.calcCreatedByFullName()).thenReturn(spec.getCreatedBy().calcFullName());
			when(booking.calcPlaceOfReceipt()).thenReturn(genRandomLocation(LocationType.PlaceOfReceipt, "PLOR-"));
			when(booking.calcPlaceOfDelivery()).thenReturn(genRandomLocation(LocationType.PlaceOfDelivery, "PLOD-"));
			when(booking.calcPortOfLoad()).thenReturn(genRandomLocation(LocationType.PlaceOfLoad, "POL-"));
			when(booking.calcPortOfDischarge()).thenReturn(genRandomLocation(LocationType.PlaceOfDischarge, "POD-"));
			when(booking.calcPlaceOfReceiptEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPlaceOfReceiptEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPortOfLoadEstimatedDepartureDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPortOfLoadEarliestDepartureDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcFirstLegCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcMainCarriageCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPlaceOfDeliveryEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPlaceOfDeliveryLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcVgmCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcDocumentationCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcFullContainerDropoffLocationCutoffDate()).thenReturn(new LocationDate(LocationDateType.ClosingDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPortOfDischargeEstimatedArrivalDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));
			when(booking.calcPortOfDischargeLatestDeliveryDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(TestSupport.genRandomInt(-5, 30)).toLocalDateTime()));

			records.add(indexer.index(booking));
		}
		Thread.sleep(3000);
		return records;
	}

	@Test(groups = { "integration" })
	public void testFindInttraReferenceNumber4BL_Success() throws Exception {
		Random random = new Random();
		String carrierScac = "CARR" + random.nextInt(1000);
		String billOfLadingNumber = "BillOfLading" + random.nextInt(1000);
		BookingState bookingState = BookingState.CONFIRM;
		String expectedInttraReferenceNumber = "INTTRA123" + random.nextInt(1000);
		Searcher searcher = getInstance(Searcher.class);
		Indexer indexer = getInstance(Indexer.class);

		Booking testBooking = genRandomBookingAndValidationContext(UUID.randomUUID().toString(), expectedInttraReferenceNumber).getBooking();
		when(testBooking.getInttraReferenceNumber()).thenReturn(expectedInttraReferenceNumber);
		when(testBooking.calcEnrichedParty(PartyRole.Carrier)).thenReturn(TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyScac(carrierScac).build());
		when(testBooking.calcBillOfLadingNumbers()).thenReturn(Collections.singletonList(billOfLadingNumber));
		when(testBooking.calcState()).thenReturn(bookingState);
		when(testBooking.calcAllCompanyIdsWithAccess()).thenReturn(Collections.singleton("1000"));
		indexer.index(testBooking);
		Thread.sleep(3000);

		InttraPrincipal actor = TestSupport.genRandomUser(1000, "BOOKING_USER");
		String result = searcher.findInttraReferenceNumber(actor, billOfLadingNumber, carrierScac, bookingState.getDisplayCode());
		Assert.assertEquals(result, expectedInttraReferenceNumber);
	}

	@Test(groups = { "integration" })
	public void testFindInttraReferenceNumber4BL_NoResult() throws Exception {
		Searcher searcher = getInstance(Searcher.class);
		String billOfLadingNumber = "BL1234561212";
		String carrierScac = "CARR123121";
		BookingState bookingState = BookingState.CONFIRM;
		InttraPrincipal actor = TestSupport.genRandomUser(1000, "BOOKING_USER");
		String result = searcher.findInttraReferenceNumber(actor, billOfLadingNumber, carrierScac, bookingState.getDisplayCode());
		Assert.assertNull(result);
	}
}
