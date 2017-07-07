package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.MockUpBase;
import java.util.Map;
import mockit.Mock;
import mockit.MockUp;


/**
 * Handles the creation of mock objects used with the ElasticSearchRequestSignerTest class
 *
 */
public class ElasticSearchRequestSignerMockUp extends MockUpBase {

    public static final String SERVICE_NAME = "MyService";
    public static final String REGION = "MyRegion";
    
    public void initializeConstructorMockUp() {
        new MockUp<ElasticSearchRequestSigner>() {
            @Mock
            void initializeEnvironment() {
            }
        };
    }
    
    public void initializeBuildCanonicalRequestSuccessMockUp() {
        new MockUp<ElasticSearchRequestSigner>() {
            @Mock
            String convertHexEncodedHash(String canonicalRequest) {
                return "abcde12345";
            }
            @Mock
            String buildQueryParamsString(Map<String, String> queryParams) {
                return "?param1=value1&param2=value2";
            }
        };
    }
}
