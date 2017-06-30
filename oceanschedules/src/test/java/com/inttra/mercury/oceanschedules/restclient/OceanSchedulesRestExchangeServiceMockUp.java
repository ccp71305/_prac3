package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.MockUpBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles the creation of mock objects used with the AbstractOSRestExchangeServiceTest class
 * 
 */
public class OceanSchedulesRestExchangeServiceMockUp extends MockUpBase {
    
    private final Map<String, Object> map;
    private final Client client;
    
    public OceanSchedulesRestExchangeServiceMockUp(Client client) {
        map = new HashMap<>();
        map.put("scac", "scac1001");
        this.client = client;
    }
    
    public void initializeDoPerformRestRequestSuccessMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
                return client.target("http://somehost.com:9990/inntra/mercury/api");
            }
            
            @Mock
            <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                List<T> listOfMaps = new ArrayList<>();
                listOfMaps.add((T) map);
                return listOfMaps;
            }
            
        };
    }
    
    public void initializeDoPerformRestRequestNullWebTargetMockUp() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
                return null;
            }
            
            @Mock
            <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                List<T> listOfMaps = new ArrayList<>();
                listOfMaps.add((T) map);
                return listOfMaps;
            }
            
        };
    }
    
    public void initializeDoPerformRestRequestExceptionWebTargetMockUp() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            
            @Mock
            <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                List<T> listOfMaps = new ArrayList<>();
                listOfMaps.add((T) map);
                return listOfMaps;
            }
            
        };
    }
    
    public void initializeDoPerformRestRequestNullHandleMockUp() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
                return client.target("http://somehost.com:9990/inntra/mercury/api");
            }
            
            @Mock
            <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                return null;
            }
            
        };
    }
    
    public void initializeDoPerformRestRequestExceptionHandleMockUp() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
                return client.target("http://somehost.com:9990/inntra/mercury/api");
            }
            
            @Mock
            <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            
        };
    }
    
    public void initializeHandleRestRequestSuccessMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            <T> List<T> handleGetRequest(WebTarget webTarget, Map<String, String> headers, Class<T> responseClass) {
                return (List<T>) getDummyElasticScheduleList();
            }
            @Mock
            <T> List<T> handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                return (List<T>) getDummyElasticScheduleList();
            }
            @Mock
            <T> List<T> handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                return (List<T>) getDummyElasticScheduleList();
            }
            @Mock
            <T> List<T> handleDeleteRequest(WebTarget webTarget, Map<String, String> headers, Class<T> responseClass) {
                return null;
            }
        };
    }
    
    public void initializeHandleRestRequestHandleNullMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            <T> List<T> handleGetRequest(WebTarget webTarget, Map<String, String> headers, Class<T> responseClass) {
                return null;
            }
            @Mock
            <T> List<T> handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                return null;
            }
            @Mock
            <T> List<T> handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                return null;
            }
            @Mock
            <T> List<T> handleDeleteRequest(WebTarget webTarget, Map<String, String> headers, Class<T> responseClass) {
                return null;
            }
        };
    }
    
    public void initializeHandleRestRequestHandleExceptionMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            <T> List<T> handleGetRequest(WebTarget webTarget, Map<String, String> headers, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            @Mock
            <T> List<T> handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            @Mock
            <T> List<T> handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            @Mock
            <T> List<T> handleDeleteRequest(WebTarget webTarget, Map<String, String> headers, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
        };
    }
    
    public void initializeBuildHttpRequestSuccessMockUp() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            Invocation.Builder applyDefaultGetHeaders(Invocation.Builder request) {
                return request;
            }
            @Mock
            Invocation.Builder applyDefaultPostHeaders(Invocation.Builder request) {
                return request;
            }
            @Mock
            Invocation.Builder applyDefaultPutHeaders(Invocation.Builder request) {
                return request;
            }
            @Mock
            Invocation.Builder applyDefaultDeleteHeaders(Invocation.Builder request) {
                return request;
            }
        };
    }
    
    public void initializeHandleHttpRequestPerformExceptionMockUp() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            
            @Mock
            Invocation.Builder applyDefaultGetHeaders(Invocation.Builder request) {
                return request;
            }
            @Mock
            Invocation.Builder applyDefaultPostHeaders(Invocation.Builder request) {
                return request;
            }
            @Mock
            Invocation.Builder applyDefaultPutHeaders(Invocation.Builder request) {
                return request;
            }
            @Mock
            Invocation.Builder applyDefaultDeleteHeaders(Invocation.Builder request) {
                return request;
            }
        };
    }
    
}
