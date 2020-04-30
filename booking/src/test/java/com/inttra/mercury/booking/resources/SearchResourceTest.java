package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.elasticsearch.Searcher;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.preferences.CargoScreenPreference;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation.Entry;

public class SearchResourceTest {

	private SearchResult newMockSearchResult(List<Entry> entries, Long total) {
		
		TermsAggregation termsAggregation = Mockito.mock(TermsAggregation.class);
		Mockito.when(termsAggregation.getBuckets()).thenReturn(entries);
		
		MetricAggregation metricAggregation = Mockito.mock(MetricAggregation.class);

		TermsAggregation emptyAggregation = Mockito.mock(TermsAggregation.class);
		Mockito.when(emptyAggregation.getBuckets()).thenReturn(Collections.emptyList());
		
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.CARRIER_ID_AGGREGATION_NAME)))
				.thenReturn(termsAggregation);
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.STATE_AGGREGATION_NAME)))
			.thenReturn(emptyAggregation);
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.LAST_MODIFIED_DATE_AGGREGATION_NAME)))
		.thenReturn(emptyAggregation);
		Mockito.when(metricAggregation.getTermsAggregation(Mockito.eq(Searcher.CREATED_BY_AGGREGATION_NAME)))
		.thenReturn(emptyAggregation);
		
		SearchResult result = Mockito.mock(SearchResult.class);
		Mockito.when(result.getAggregations()).thenReturn(metricAggregation);
		Mockito.when(result.getTotal()).thenReturn(total);
		
		return result;
	}
	
	@Test
	public void testNewSearchResponseBlankCarrierNamesAreFiltered1() {
		
		Searcher searcher = Mockito.mock(Searcher.class);
		
		Indexer indexer = Mockito.mock(Indexer.class);
		
		BookingService bookingService = Mockito.mock(BookingService.class);

		BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		CargoScreenPreference cargoScreenPreference = Mockito.mock(CargoScreenPreference.class);
		
		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference);
		
		Entry entryWithName = Mockito.mock(Entry.class);
		Mockito.when(entryWithName.getKey()).thenReturn("888999|Beluga Ocean Logistics");
		Mockito.when(entryWithName.getCount()).thenReturn(1L);
		Mockito.when(entryWithName.getName()).thenReturn("bucket");
		
		Entry entryWithoutName = Mockito.mock(Entry.class);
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
		
		Searcher searcher = Mockito.mock(Searcher.class);
		
		Indexer indexer = Mockito.mock(Indexer.class);
		
		BookingService bookingService = Mockito.mock(BookingService.class);

		BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId("888999")).thenReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId("888999").name("Beluga Ocean Logistics").build()));
		
		Entry entryWithoutName = Mockito.mock(Entry.class);
		Mockito.when(entryWithoutName.getKey()).thenReturn("888999|");
		Mockito.when(entryWithoutName.getCount()).thenReturn(1L);
		Mockito.when(entryWithoutName.getName()).thenReturn("bucket");
		
		SearchResult result = newMockSearchResult(CollectionSupport.list(entryWithoutName), 1L);

		CargoScreenPreference cargoScreenPreference = Mockito.mock(CargoScreenPreference.class);

		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference);
		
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
		
		Searcher searcher = Mockito.mock(Searcher.class);
		
		Indexer indexer = Mockito.mock(Indexer.class);
		
		BookingService bookingService = Mockito.mock(BookingService.class);

		BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId("888999")).thenReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId("888999").name("Beluga Ocean Logistics").build()));
		
		SearchResult result = newMockSearchResult(Collections.emptyList(), null);

		CargoScreenPreference cargoScreenPreference = Mockito.mock(CargoScreenPreference.class);

		SearchResource searchResource = new SearchResource(searcher, indexer, bookingService, networkParticipantService, bookingConfig, cargoScreenPreference);

		SearchResponse searchResponse = searchResource.newSearchResponse(result, 0);
		
		Assert.assertNotNull(searchResponse);
		
	}

	
}
