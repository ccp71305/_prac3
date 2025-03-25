package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsServiceImpl;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.elasticsearch.Searcher;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.BookingSummaryResponse;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.networkservices.userservice.UserServiceImpl;
import com.inttra.mercury.booking.preferences.CargoScreenPreference;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SearchResourceTest {

	NetworkParticipantService networkParticipantService;

	JestClient jestClient;

	@InjectMocks
	CargoScreenPreference cargoScreenPreference1 ;

	SearchResource searchResource;

	Indexer indexer;

	BookingService bookingService;

	BookingConfig bookingConfig;

	UserServiceImpl userService;

	OptionalValidationsService optionalValidationsService;

	Searcher searcher;

	@BeforeClass
	public void setup() {
		networkParticipantService = mock(NetworkParticipantService.class);
		jestClient = spy(JestClient.class);
		Searcher searcher = new Searcher(networkParticipantService, jestClient);
		indexer = mock(Indexer.class);
		bookingService = mock(BookingService.class);
		bookingConfig = mock(BookingConfig.class);
		userService = mock(UserServiceImpl.class);
		optionalValidationsService = mock(OptionalValidationsServiceImpl.class);
		cargoScreenPreference1 = Mockito.spy(new CargoScreenPreference(optionalValidationsService));
		searchResource = new SearchResource(searcher,indexer,bookingService,networkParticipantService,bookingConfig,cargoScreenPreference1,userService);
	}

	@BeforeMethod
	public void reset() {
		searcher = new Searcher(networkParticipantService, jestClient);
		searchResource = new SearchResource(searcher,indexer,bookingService,networkParticipantService,bookingConfig,cargoScreenPreference1,userService);
		Mockito.reset(networkParticipantService);
	}

	private SearchResult newMockSearchResult(List<Entry> entries, Long total) {
		
		TermsAggregation termsAggregation = mock(TermsAggregation.class);
		Mockito.when(termsAggregation.getBuckets()).thenReturn(entries);
		
		MetricAggregation metricAggregation = mock(MetricAggregation.class);

		TermsAggregation emptyAggregation = mock(TermsAggregation.class);
		Mockito.when(emptyAggregation.getBuckets()).thenReturn(Collections.emptyList());
		
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.CARRIER_ID_AGGREGATION_NAME)))
				.thenReturn(termsAggregation);
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.STATE_AGGREGATION_NAME)))
			.thenReturn(emptyAggregation);
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.LAST_MODIFIED_DATE_AGGREGATION_NAME)))
		.thenReturn(emptyAggregation);
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.CREATED_BY_AGGREGATION_NAME)))
		.thenReturn(emptyAggregation);
		
		SearchResult result = mock(SearchResult.class);
		Mockito.when(result.getAggregations()).thenReturn(metricAggregation);
		Mockito.when(result.getTotal()).thenReturn(total);
		
		return result;
	}
	
	@Test
	public void testNewSearchResponseBlankCarrierNamesAreFiltered1() {
		
		Searcher searcher = mock(Searcher.class);

		NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);

		CargoScreenPreference cargoScreenPreference = mock(CargoScreenPreference.class);

		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference, userService);

		SearchResult result = getSearchResult();

		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
		SearchResultSummary searchResultSummary = searchResponse.getSummary();
		List<SearchResultSummaryEntry> carrierId = searchResultSummary.getCarrierId();
		
		Assert.assertNotNull(carrierId);
		Assert.assertEquals(carrierId.size(), 1);
		Assert.assertEquals(carrierId.get(0).getKey(), "888999");
		Assert.assertEquals(carrierId.get(0).getKeyAsString(), "Beluga Ocean Logistics");
		Assert.assertEquals(carrierId.get(0).getCount(), 2);
		
		Mockito.verifyNoMoreInteractions(networkParticipantService);
		
	}

	private SearchResult getSearchResult() {
		Entry entryWithName = mock(Entry.class);
		Mockito.when(entryWithName.getKey()).thenReturn("888999|Beluga Ocean Logistics");
		Mockito.when(entryWithName.getCount()).thenReturn(1L);
		Mockito.when(entryWithName.getName()).thenReturn("bucket");

		Entry entryWithoutName = mock(Entry.class);
		Mockito.when(entryWithoutName.getKey()).thenReturn("888999|");
		Mockito.when(entryWithoutName.getCount()).thenReturn(1L);
		Mockito.when(entryWithoutName.getName()).thenReturn("bucket");

		SearchResult result = newMockSearchResult(CollectionSupport.list(entryWithoutName, entryWithName), 2L);
		return result;
	}

	@Test
	public void testNewSearchResponseBlankCarrierNamesAreFiltered2() {
		
		Searcher searcher = mock(Searcher.class);
		
		NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId("888999")).thenReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId("888999").name("Beluga Ocean Logistics").build()));
		
		Entry entryWithoutName = mock(Entry.class);
		Mockito.when(entryWithoutName.getKey()).thenReturn("888999|");
		Mockito.when(entryWithoutName.getCount()).thenReturn(1L);
		Mockito.when(entryWithoutName.getName()).thenReturn("bucket");
		
		SearchResult result = newMockSearchResult(CollectionSupport.list(entryWithoutName), 1L);

		CargoScreenPreference cargoScreenPreference = mock(CargoScreenPreference.class);


		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference, mock(UserServiceImpl.class));
		
		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
		SearchResultSummary searchResultSummary = searchResponse.getSummary();
		List<SearchResultSummaryEntry> carrierId = searchResultSummary.getCarrierId();
		
		Assert.assertNotNull(carrierId);
		Assert.assertEquals(carrierId.size(), 1);
		Assert.assertEquals(carrierId.get(0).getKey(), "888999");
		Assert.assertEquals(carrierId.get(0).getKeyAsString(), "Beluga Ocean Logistics");
		Assert.assertEquals(carrierId.get(0).getCount(), 1);
		
		Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq("888999"));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService);

	}
	
	@Test
	public void testNewSearchResponseNullTotal() {
		
		Searcher searcher = mock(Searcher.class);

		NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId("888999")).thenReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId("888999").name("Beluga Ocean Logistics").build()));
		
		SearchResult result = newMockSearchResult(Collections.emptyList(), null);
		CargoScreenPreference cargoScreenPreference = mock(CargoScreenPreference.class);

		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference, mock(UserServiceImpl.class));

		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
	}


	@Test(expectedExceptions =  {BadRequestException.class, NotFoundException.class})
	public void testDoesUserHaveAccessOnBooking_InvalidInput() throws IOException {

		SearchResource searchResource = new SearchResource(mock(Searcher.class), mock(Indexer.class), mock(BookingService.class), mock(NetworkParticipantServiceImpl.class),
				mock(BookingConfig.class), mock(CargoScreenPreference.class), mock(UserService.class));

		boolean result = searchResource.doesUserHaveAccessOnBooking(null,null);

	}


	@Test
	public void testDoesUserHaveAccessOnBooking() throws IOException {
		UserService userService = mock(UserService.class);
		Searcher searcher = mock(Searcher.class);
		String inttraReferenceNumber = TestSupport.genRandomString("INTTAREFNUM_");
		String loginName = "devTest@inttra.com";
		String loginNameWithNoAccess = "devTest222@inttra.com";

		SearchResult resultFound = mock(SearchResult.class);
		when(resultFound.getTotal()).thenReturn(1L);

		SearchResult resultNotFound = mock(SearchResult.class);
		when(resultNotFound.getTotal()).thenReturn(0L);

		when(userService.getUserCompanyId(eq(loginName))).thenReturn("1000");
		when(userService.getUserCompanyId(eq(loginNameWithNoAccess))).thenReturn("2000");
		when(searcher.findByInttraReferenceNumberAndCompanyId(eq(inttraReferenceNumber), eq("1000"))).thenReturn(resultFound);
		when(searcher.findByInttraReferenceNumberAndCompanyId(eq(inttraReferenceNumber), eq("2000"))).thenReturn(resultNotFound);

		SearchResource searchResource = new SearchResource(searcher, mock(Indexer.class), mock(BookingService.class), mock(NetworkParticipantServiceImpl.class),
				mock(BookingConfig.class), mock(CargoScreenPreference.class), userService);

		boolean resultTrue = searchResource.doesUserHaveAccessOnBooking(inttraReferenceNumber, loginName);
		Assert.assertTrue(resultTrue);

		boolean resultFalse = searchResource.doesUserHaveAccessOnBooking(inttraReferenceNumber, loginNameWithNoAccess);
		Assert.assertFalse(resultFalse);

	}

	@Test
	public void testSimpleSearch() throws IOException {
		SearchResult searchResult = mock(SearchResult.class);
		MetricAggregation metricAggregation = mock(MetricAggregation.class);
		TermsAggregation termsAggregation = mock(TermsAggregation.class);
		Entry bucket = mock(Entry.class);
		//when(bucket.getKeyAsString()).thenReturn("");
		when(bucket.getKey()).thenReturn("key|key1").thenReturn("key|").thenReturn("last60Days").thenReturn("key|key1");
		when(termsAggregation.getBuckets()).thenReturn(Collections.singletonList(bucket));
		when(metricAggregation.getTermsAggregation(any())).thenReturn(termsAggregation);
		when(searchResult.getAggregations()).thenReturn(metricAggregation);
		when(searchResult.getTotal()).thenReturn(1L);

		when(jestClient.execute(any())).thenReturn(searchResult);
		when(networkParticipantService.getAllChildren(any())).thenReturn(Optional.ofNullable(getParticipantHeirarchies()));
		when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.of(NetworkParticipant.builder().name("test").build()));
		when(bookingConfig.isCargoScreenTrialPeriod()).thenReturn(false);

		OptionalValidation optionalValidation = OptionalValidation.builder().ruleName("cargoScreenBookingEnabled").build();
		when(optionalValidationsService.getOptionalValidations(any())).thenReturn(Collections.singletonList(optionalValidation));

		InttraPrincipal actor = new InttraPrincipal();
		actor.setCompanyId(12345);
		SecurityContext securityContext = mock(SecurityContext.class);
		when(securityContext.getUserPrincipal()).thenReturn(actor);

		ObjectMapper mapper = new ObjectMapper();
		SimpleSearchRequest simpleSearchRequest =
				mapper.readValue("{\"from\":0,\"size\":50,\"sort\":[{\"field\":\"lastModifiedDateUtc\",\"sortOrder\":\"desc\"}],\"filters\":{\"carrierId\":[\"802435\"],\"state\":[\"Amended\",\"Cancelled\",\"Confirmed\",\"Declined\",\"Pending\",\"Replaced\",\"Requested\"],\"createdBy\":[\"802442\"]}}\n",SimpleSearchRequest.class);

		searchResource.simpleSearch(securityContext,simpleSearchRequest);

		verify(networkParticipantService,times(1)).getByInttraCompanyId(any());
	}

	@Test
	public void testSimpleSearchStateMultiFilterNotIn() throws IOException {
		SearchResult searchResult = mock(SearchResult.class);
		MetricAggregation metricAggregation = mock(MetricAggregation.class);
		TermsAggregation termsAggregation = mock(TermsAggregation.class);
		Entry bucket = mock(Entry.class);
		//when(bucket.getKeyAsString()).thenReturn("");
		when(bucket.getKey()).thenReturn("key|key1").thenReturn("key|").thenReturn("last60Days").thenReturn("key|key1");
		when(termsAggregation.getBuckets()).thenReturn(Collections.singletonList(bucket));
		when(metricAggregation.getTermsAggregation(any())).thenReturn(termsAggregation);
		when(searchResult.getAggregations()).thenReturn(metricAggregation);
		when(searchResult.getTotal()).thenReturn(1L);

		when(jestClient.execute(any())).thenReturn(searchResult);
		when(networkParticipantService.getAllChildren(any())).thenReturn(Optional.ofNullable(getParticipantHeirarchies()));
		when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.of(NetworkParticipant.builder().name("test").build()));
		when(bookingConfig.isCargoScreenTrialPeriod()).thenReturn(false);

		OptionalValidation optionalValidation = OptionalValidation.builder().ruleName("cargoScreenBookingEnabled").build();
		when(optionalValidationsService.getOptionalValidations(any())).thenReturn(Collections.singletonList(optionalValidation));

		InttraPrincipal actor = new InttraPrincipal();
		actor.setCompanyId(12345);
		SecurityContext securityContext = mock(SecurityContext.class);
		when(securityContext.getUserPrincipal()).thenReturn(actor);

		ObjectMapper mapper = new ObjectMapper();
		SimpleSearchRequest simpleSearchRequest =
				mapper.readValue("{\"from\":0,\"size\":50,\"sort\":[{\"field\":\"lastModifiedDateUtc\",\"sortOrder\":\"desc\"}],\"filters\":{\"carrierId\":[\"878772\",\"878822\",\"802435\"],\"carrierIdMode\":\"NOT_IN\",\"state\":[\"Amended\",\"Cancelled\",\"Confirmed\",\"Declined\",\"Pending\",\"Replaced\"],\"stateMode\":\"NOT_IN\",\"lastModifiedDateUtc\":[\"now/d-27d\",\"now/d-4d\"],\"placeOfCarrierReceipt\":[\"AUNFR\"],\"placeOfCarrierDelivery\":[\"ARWIL\"],\"createdBy\":[\"802442\"],\"createdByMode\":\"NOT_IN\"}}",SimpleSearchRequest.class);

		searchResource.simpleSearch(securityContext,simpleSearchRequest);

		verify(networkParticipantService,times(1)).getByInttraCompanyId(any());
	}


	@Test
	public void testHasAccess() throws IOException {
		when(userService.getUserCompanyId(anyString())).thenReturn("12345");
		SearchResult searchResult = mock(SearchResult.class);
		when(searchResult.getTotal()).thenReturn(1L);

		when(jestClient.execute(any())).thenReturn(searchResult);
		when(networkParticipantService.getAllChildren(any())).thenReturn(Optional.ofNullable(getParticipantHeirarchies()));

		ObjectMapper mapper = new ObjectMapper();
		SimpleSearchRequest simpleSearchRequest =
				mapper.readValue("{\"from\":0,\"size\":50,\"sort\":[{\"field\":\"lastModifiedDateUtc\",\"sortOrder\":\"desc\"}],\"filters\":{\"carrierId\":[\"878772\",\"878822\",\"802435\"],\"carrierIdMode\":\"NOT_IN\",\"state\":[\"Amended\",\"Cancelled\",\"Confirmed\",\"Declined\",\"Pending\",\"Replaced\"],\"stateMode\":\"NOT_IN\",\"lastModifiedDateUtc\":[\"now/d-27d\",\"now/d-4d\"],\"placeOfCarrierReceipt\":[\"AUNFR\"],\"placeOfCarrierDelivery\":[\"ARWIL\"],\"createdBy\":[\"802442\"],\"createdByMode\":\"NOT_IN\"}}",SimpleSearchRequest.class);

		boolean access = searchResource.doesUserHaveAccessOnBooking("123456","test");

		Assertions.assertTrue(access);
	}


	@Test
	public void testBookingSummary() throws IOException {
		SearchResult searchResult = mock(SearchResult.class);
		MetricAggregation metricAggregation = mock(MetricAggregation.class);
		TermsAggregation termsAggregation = mock(TermsAggregation.class);
		Entry bucket = mock(Entry.class);
		//when(bucket.getKeyAsString()).thenReturn("");
		when(bucket.getKey()).thenReturn("Requested");
		when(bucket.getCount()).thenReturn(4000000000L);
		when(termsAggregation.getBuckets()).thenReturn(Collections.singletonList(bucket));
		when(metricAggregation.getTermsAggregation(any())).thenReturn(termsAggregation);
		when(searchResult.getAggregations()).thenReturn(metricAggregation);
		when(searchResult.getTotal()).thenReturn(1L);

		when(jestClient.execute(any())).thenReturn(searchResult);

		InttraPrincipal actor = new InttraPrincipal();
		actor.setCompanyId(12345);
		SecurityContext securityContext = mock(SecurityContext.class);
		when(securityContext.getUserPrincipal()).thenReturn(actor);

		BookingSummaryResponse bookingSummaryResponse = searchResource.getSummaryByCompanyId(securityContext,30);

		Assertions.assertTrue(bookingSummaryResponse.getRequestedStatusCount().longValue()==4000000000L);
	}


	@Test
	public void testFindBooking4BL() {
		SecurityContext securityContext = mock(SecurityContext.class);
		InttraPrincipal actor = new InttraPrincipal();
		actor.setCompanyId(INTTRA_COMPANY_ID_INTEGER);
		when(securityContext.getUserPrincipal()).thenReturn(actor);

		String billofladingnumber = "BL123456";
		String carrierscac = "CARR123";
		BookingState bookingState = BookingState.CONFIRM;
		String inttraReferenceNumber = "INTTRA123";
		BookingDetail requestMessage = BookingDetail.builder()
				.state(BookingState.REQUEST)
				.inttraReferenceNumber(inttraReferenceNumber)
				.carrierScac(carrierscac)
				.build();

		BookingDetail confirmMessage = BookingDetail.builder()
				.state(BookingState.CONFIRM)
				.inttraReferenceNumber(inttraReferenceNumber)
				.carrierScac(carrierscac)
				.build();

		searcher = mock(Searcher.class);
		when(searcher.findInttraReferenceNumber4BL(actor, billofladingnumber, carrierscac, bookingState.getDisplayCode()))
				.thenReturn(inttraReferenceNumber);
		when(bookingService.findLatestCarrierAndCustomerVersions(inttraReferenceNumber)).thenReturn(Arrays.asList(requestMessage, confirmMessage));
		searchResource = new SearchResource(searcher,indexer,bookingService,networkParticipantService,bookingConfig,cargoScreenPreference1,userService);
		List<BookingDetail> result = searchResource.findBookingforBL(securityContext, billofladingnumber, carrierscac, bookingState);
		Assert.assertNotNull(result);
		Assert.assertEquals(result.size(), 2);
	}

	@Test(expectedExceptions = NotFoundException.class)
	public void testFindBooking4BL_NotFound() {
		SecurityContext securityContext = mock(SecurityContext.class);
		InttraPrincipal actor = new InttraPrincipal();
		actor.setCompanyId(INTTRA_COMPANY_ID_INTEGER);
		when(securityContext.getUserPrincipal()).thenReturn(actor);

		String billofladingnumber = "BL123456";
		String carrierscac = "CARR123";
		BookingState bookingState = BookingState.CONFIRM;
		searcher = mock(Searcher.class);
		when(searcher.findInttraReferenceNumber4BL(actor, billofladingnumber, carrierscac, bookingState.getDisplayCode()))
				.thenReturn(null);
		searchResource = new SearchResource(searcher,indexer,bookingService,networkParticipantService,bookingConfig,cargoScreenPreference1,userService);
		searchResource.findBookingforBL(securityContext, billofladingnumber, carrierscac, bookingState);
	}

	@Test(expectedExceptions = WebApplicationException.class)
	public void testFindBooking4BL_Forbidden() {
		SecurityContext securityContext = mock(SecurityContext.class);
		InttraPrincipal actor = new InttraPrincipal();
		actor.setCompanyId(99999); // Some other company ID
		when(securityContext.getUserPrincipal()).thenReturn(actor);

		String billofladingnumber = "BL123456";
		String carrierscac = "CARR123";
		BookingState bookingState = BookingState.CONFIRM;
		searchResource.findBookingforBL(securityContext, billofladingnumber, carrierscac, bookingState);
	}


	public List<ParticipantHierarchy> getParticipantHeirarchies(){

		return Collections.singletonList( ParticipantHierarchy.builder().childInttraCompanyId(12345).build());
	}
	
}
