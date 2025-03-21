package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.util.CollectionSupport;

import java.util.Arrays;
import java.util.List;

public class ElasticsearchSupport {

	public static final String AWS_SERVICE_NAME = "es";
	public static String STATE_FIELD = "state";
	
	public static final String INDEX_NAME = "booking";
	public static final int MAX_RESULT_SET_SIZE = 10000;
	public static final int MIN_RESULT_SET_SIZE = 0;

	public static final String AGGREGATION_NAME = "summary";
	
	public static final String BOOKING_MAPPING_NAME = "Booking";
	public static String INTTRA_REFERENCE_FIELD = "inttraReferenceNumber";

	public static String COMPANYIDS = "companyIds";


	
	public static final int DEFAULT_FROM = 0;
	
	public static final int DEFAULT_SIZE = 10;

	public static String BOOKING_TRANSACTION_COMPANYIDS = "companyIds";
	public static String LAST_MODIFIED_DATE_FIELD = "lastModifiedDateUtc";
	public static String DATE_FORMAT = "yyyy/MM/dd HH:mm:ss";
	public static String BOOKING_TRANSACTION_BILL_OF_LADING_NUMBERS = "billOfLadingNumbers";
	public static String BOOKING_TRANSACTION_CARRIER_SCAC = "carrierScac";
	public static String BOOKING_TRANSACTION_STATE = "state";


	
	public static final List<String> SIMPLE_SEARCH_FIELDS = CollectionSupport.list("simple");

	public static final Query booleanQuery(long from, long size, QueryComponent<?>... must) {
		Bool b = new Bool();
		b.setMust(Arrays.asList(must));
		return new Query(from, size, b);	
	}
	
}
