package com.inttra.mercury.shippinginstruction.elasticsearch;

public class ElasticsearchSupport {
    public static final String SERVICE_NAME = "es";
    public static final String INDEX_NAME = "si";
    public static final String TYPE_NAME = "si";
    public static final int MAX_RESULT_SET_SIZE = 1000;
    public static String STATE_FIELD = "state";
    public static String SI_FIELD = "siId";
    public static String REQUESTOR_FIELD = "requestorId";
    public static String LAST_MODIFIED_DATE_FIELD = "lastModifiedDateUtc";
    public static String DATE_FORMAT = "yyyy/MM/dd HH:mm:ss";
}
