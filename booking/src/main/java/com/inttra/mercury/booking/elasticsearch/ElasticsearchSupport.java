package com.inttra.mercury.booking.elasticsearch;

import java.util.Arrays;
import java.util.List;

import com.inttra.mercury.util.CollectionSupport;

public class ElasticsearchSupport {

	public static final String AWS_SERVICE_NAME = "es";
	
	public static final String INDEX_NAME = "booking";
	
	public static final String BOOKING_MAPPING_NAME = "Booking";

	public static final int MAX_RESULT_SET_SIZE = 10000;
	
	public static final int DEFAULT_FROM = 0;
	
	public static final int DEFAULT_SIZE = 10;
	
	public static final List<String> SIMPLE_SEARCH_FIELDS = CollectionSupport.list("simple");

	public static final Query booleanQuery(long from, long size, QueryComponent<?>... must) {
		Bool b = new Bool();
		b.setMust(Arrays.asList(must));
		return new Query(from, size, b);	
	}
	
}
