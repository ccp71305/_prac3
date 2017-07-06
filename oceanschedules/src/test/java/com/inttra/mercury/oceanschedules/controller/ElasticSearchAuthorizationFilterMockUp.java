package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.MockUpBase;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.util.Map;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Mock;
import mockit.MockUp;


/**
 * Handles the creation of mock objects used with the ElasticSearchAuthorizationFilter class
 *
 */
public class ElasticSearchAuthorizationFilterMockUp extends MockUpBase {

    public static final String ELASTIC_SEARCH_URL = "search-elasticspike-wk5vxztfobd5pn73wgeku6ptom.us-east-1.es.amazonaws.com";
    public static final String GOOGLE_SEARCH_URL = "http://www.google.com";
    public static final String SIGNED_HEADER_NAME = "signedHeaderName";
    public static final String SIGNED_HEADER_VALUE = "signedHeaderValue";
    private static final String SERVICE_NAME = "MyService";
    private static final String REGION = "MyRegion";
    
    public void initializeFilterSuccessMockUp() throws UnsupportedEncodingException, URISyntaxException {
        new MockUp<ElasticSearchAuthorizationFilter>() {
            @Mock
            String extractServiceName(String host) {
                return SERVICE_NAME;
            }
            @Mock
            String extractRegion(String region) {
                return REGION;
            }
            @Mock
            Map<String, String> getQueryParamMap(String queryParams) {
                return populateDummyQueryParams();
            }
            @Mock
            Map<String, Object> getHeaderMap(MultivaluedMap<String, Object> headers) {
                return getDummyHeaders();
            }
            @Mock
            byte[] getEntityByteArray(Object entity) {
                return "".getBytes();
            }
        };
    }
    
    public void initializeFilterNullServiceNameMockUp() throws UnsupportedEncodingException, URISyntaxException {
        new MockUp<ElasticSearchAuthorizationFilter>() {
            @Mock
            String extractServiceName(String host) {
                return null;
            }
            @Mock
            String extractRegion(String region) {
                return REGION;
            }
            @Mock
            Map<String, String> getQueryParamMap(String queryParams) {
                return populateDummyQueryParams();
            }
            @Mock
            Map<String, Object> getHeaderMap(MultivaluedMap<String, Object> headers) {
                return getDummyHeaders();
            }
            @Mock
            byte[] getEntityByteArray(Object entity) {
                return "".getBytes();
            }
        };
    }
    
    public void initializeFilterNullRegionMockUp() throws UnsupportedEncodingException, URISyntaxException {
        new MockUp<ElasticSearchAuthorizationFilter>() {
            @Mock
            String extractServiceName(String host) {
                return SERVICE_NAME;
            }
            @Mock
            String extractRegion(String region) {
                return null;
            }
            @Mock
            Map<String, String> getQueryParamMap(String queryParams) {
                return populateDummyQueryParams();
            }
            @Mock
            Map<String, Object> getHeaderMap(MultivaluedMap<String, Object> headers) {
                return getDummyHeaders();
            }
            @Mock
            byte[] getEntityByteArray(Object entity) {
                return "".getBytes();
            }
        };
    }
}
