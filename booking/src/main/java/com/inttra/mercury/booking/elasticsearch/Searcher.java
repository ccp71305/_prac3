package com.inttra.mercury.booking.elasticsearch;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.service.PlatformService;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Get;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;

public class Searcher {

	private PlatformService platformService;
	
	private JestClient jestClient;
	
	@Inject
	public Searcher(PlatformService platformService, JestClient jestClient) {
		this.platformService = platformService;
		this.jestClient = jestClient;
	}
	
	public Optional<CompositeQuery> buildCompanyIdQuery(InttraPrincipal actor) {
		if (actor.getRoles().contains("BOOKING_ADMIN")) {
			return Optional.empty();
		}
		else {

			List<String> companyIds = platformService
					.getOrganizations(actor)
					.stream()
					.map(x -> x.getInttraCompanyId())
					.collect(Collectors.toList());

			return Optional.of(new CompositeQuery(new Bool(
					null, 
					companyIds
						.stream()
						.map(y -> new Term<String>("companyIds", y))
						.collect(Collectors.toList()),
					null)));
		}
	}
	
	public JestResult get(String bookingId) throws Exception {
		
		Get get = new Get.Builder(ElasticsearchSupport.INDEX_NAME, bookingId)
				.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
				.build();

		JestResult result = jestClient.execute(get);
		
		return result;
	}
	
	public SearchResult simpleSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sort, String query) throws Exception {
		
		Optional<CompositeQuery> companyIds = buildCompanyIdQuery(actor);
		
		Query q;
		if (companyIds.isPresent()) {
			q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					companyIds.get(), 
					new SimpleQueryString(query != null ? query : "", ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
		}
		else {
			q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					new SimpleQueryString(query != null ? query : "", ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
		}

		sort.ifPresent(x -> q.setSort(new Sort(x)));
		
		String request = JsonSupport.toJson(q);

		SearchResult result = jestClient.execute(new Search.Builder(request)
                .addIndex(ElasticsearchSupport.INDEX_NAME)
                .addType(ElasticsearchSupport.BOOKING_MAPPING_NAME)
                .build());
		
		return result;
		
	}



}
