package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.test.MockUpBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.core.Response;
import mockit.Mock;
import mockit.MockUp;
import org.glassfish.jersey.message.internal.OutboundJaxrsResponse;

/**
 * Handles the creation of mock objects used with the RestClientResponseResolverTest class
 * 
 */
public class RestClientResponseResolverMockup extends MockUpBase {
    
    private final Map<String, Object> scheduleResponseMap;
    
    public RestClientResponseResolverMockup() {
        scheduleResponseMap = new HashMap<>();
        scheduleResponseMap.put("scac", "scac1001");
    }
    
    public void initializeResponseResolverNullMapResponseMockUp() {
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> mapResponseEntity(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
                return null;
            }
        };
    }
    
    public void initializeResponseResolverExceptionMapResponseMockUp() {
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> mapResponseEntity(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR);
            }
        };
    }
    
    public void initializeResponseResolverSuccessMapResponseMockUp() {
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> mapResponseEntity(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
                List<T> maps = new ArrayList<>();
                maps.add((T) scheduleResponseMap);
                return maps;
            }
        };
    }
    
    public void initializeMapResponseEntitySuccessMockUp() {
        new MockUp<OutboundJaxrsResponse>() {
            @Mock
            <T> T readEntity(Class<T> type) {
                return (T) "{ \"scac\": \"scac1001\" }";
            }
        };
    }
    
    public void initializeMapResponseEntityExceptionMockUp() {
        new MockUp<OutboundJaxrsResponse>() {
            @Mock
            <T> T readEntity(Class<T> type) {
                return (T) "{ \"scac\": \"scac1001\":\"scac\": \"scac1001\":\"scac\": \"scac1001\" }";
            }
        };
    }

    public Map<String, Object> getScheduleResponseMap() {
        return scheduleResponseMap;
    }
    
}
