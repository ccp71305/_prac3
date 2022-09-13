package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dgs.DGSService;
import com.inttra.mercury.booking.dgs.DGSServiceImpl;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.elasticsearch.Searcher;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.networkservices.userservice.UserServiceImpl;
import com.inttra.mercury.booking.preferences.CargoScreenPreference;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SearchResourceTest {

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
		
		Indexer indexer = mock(Indexer.class);
		
		BookingService bookingService = mock(BookingService.class);

		BookingConfig bookingConfig = mock(BookingConfig.class);
		
		NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);

		CargoScreenPreference cargoScreenPreference = mock(CargoScreenPreference.class);

		UserServiceImpl userService = mock(UserServiceImpl.class);

		DGSService dgsService = mock(DGSServiceImpl.class);
		
		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference, userService);
		
		Entry entryWithName = mock(Entry.class);
		Mockito.when(entryWithName.getKey()).thenReturn("888999|Beluga Ocean Logistics");
		Mockito.when(entryWithName.getCount()).thenReturn(1L);
		Mockito.when(entryWithName.getName()).thenReturn("bucket");
		
		Entry entryWithoutName = mock(Entry.class);
		Mockito.when(entryWithoutName.getKey()).thenReturn("888999|");
		Mockito.when(entryWithoutName.getCount()).thenReturn(1L);
		Mockito.when(entryWithoutName.getName()).thenReturn("bucket");
		
		SearchResult result = newMockSearchResult(CollectionSupport.list(entryWithoutName, entryWithName), 2L);

		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
		SearchResultSummary searchResultSummary = searchResponse.getSummary();
		List<SearchResultSummaryEntry> carrierId = searchResultSummary.getCarrierId();
		
		Assert.assertNotNull(carrierId);
		Assert.assertEquals(carrierId.size(), 1);
		Assert.assertEquals(carrierId.get(0).getKey(), "888999");
		Assert.assertEquals(carrierId.get(0).getKeyAsString(), "Beluga Ocean Logistics");
		Assert.assertEquals(carrierId.get(0).getCount(), new Long(2));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService);
		
	}
	
	@Test
	public void testNewSearchResponseBlankCarrierNamesAreFiltered2() {
		
		Searcher searcher = mock(Searcher.class);
		
		Indexer indexer = mock(Indexer.class);
		
		BookingService bookingService = mock(BookingService.class);

		BookingConfig bookingConfig = mock(BookingConfig.class);
		
		NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId("888999")).thenReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId("888999").name("Beluga Ocean Logistics").build()));
		
		Entry entryWithoutName = mock(Entry.class);
		Mockito.when(entryWithoutName.getKey()).thenReturn("888999|");
		Mockito.when(entryWithoutName.getCount()).thenReturn(1L);
		Mockito.when(entryWithoutName.getName()).thenReturn("bucket");
		
		SearchResult result = newMockSearchResult(CollectionSupport.list(entryWithoutName), 1L);

		CargoScreenPreference cargoScreenPreference = mock(CargoScreenPreference.class);

		DGSService dgsService = mock(DGSServiceImpl.class);

		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference, mock(UserServiceImpl.class));
		
		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
		SearchResultSummary searchResultSummary = searchResponse.getSummary();
		List<SearchResultSummaryEntry> carrierId = searchResultSummary.getCarrierId();
		
		Assert.assertNotNull(carrierId);
		Assert.assertEquals(carrierId.size(), 1);
		Assert.assertEquals(carrierId.get(0).getKey(), "888999");
		Assert.assertEquals(carrierId.get(0).getKeyAsString(), "Beluga Ocean Logistics");
		Assert.assertEquals(carrierId.get(0).getCount(), new Long(1));
		
		Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq("888999"));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService);

	}
	
	@Test
	public void testNewSearchResponseNullTotal() {
		
		Searcher searcher = mock(Searcher.class);
		
		Indexer indexer = mock(Indexer.class);
		
		BookingService bookingService = mock(BookingService.class);

		BookingConfig bookingConfig = mock(BookingConfig.class);
		
		NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId("888999")).thenReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId("888999").name("Beluga Ocean Logistics").build()));
		
		SearchResult result = newMockSearchResult(Collections.emptyList(), null);

		CargoScreenPreference cargoScreenPreference = mock(CargoScreenPreference.class);

		DGSService dgsService = mock(DGSServiceImpl.class);

		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference, mock(UserServiceImpl.class));

		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
	}


	@Test(expectedExceptions =  {BadRequestException.class, NotFoundException.class})
	public void testDoesUserHaveAccessOnBooking_InvalidInput() throws IOException {

		DGSService dgsService = mock(DGSServiceImpl.class);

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
		DGSService dgsService = mock(DGSServiceImpl.class);

		SearchResource searchResource = new SearchResource(searcher, mock(Indexer.class), mock(BookingService.class), mock(NetworkParticipantServiceImpl.class),
				mock(BookingConfig.class), mock(CargoScreenPreference.class), userService);

		boolean resultTrue = searchResource.doesUserHaveAccessOnBooking(inttraReferenceNumber, loginName);
		Assert.assertTrue(resultTrue);

		boolean resultFalse = searchResource.doesUserHaveAccessOnBooking(inttraReferenceNumber, loginNameWithNoAccess);
		Assert.assertFalse(resultFalse);

	}
}
