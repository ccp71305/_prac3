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
            Response handleGetRequest(WebTarget webTarget, Map<String, String> headers) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return Response.status(Response.Status.CREATED).entity(map).build();
            }
            @Mock
            Response handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response handleDeleteRequest(WebTarget webTarget, Map<String, String> headers) {
                return Response.status(Response.Status.ACCEPTED).entity(map).build();
            }
        };
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> resolveGetResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolvePostResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolvePutResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolveDeleteResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
        };
    }
    
    public void initializeHandleRestRequestHandleNullMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            Response handleGetRequest(WebTarget webTarget, Map<String, String> headers) {
                return null;
            }
            @Mock
            Response handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return null;
            }
            @Mock
            Response handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return null;
            }
            @Mock
            Response handleDeleteRequest(WebTarget webTarget, Map<String, String> headers) {
                return null;
            }
        };
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> resolveGetResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolvePostResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolvePutResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolveDeleteResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
        };
    }
    
    public void initializeHandleRestRequestResolveNullMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            Response handleGetRequest(WebTarget webTarget, Map<String, String> headers) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return Response.status(Response.Status.CREATED).entity(map).build();
            }
            @Mock
            Response handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response handleDeleteRequest(WebTarget webTarget, Map<String, String> headers) {
                return Response.status(Response.Status.ACCEPTED).entity(map).build();
            }
        };
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> resolveGetResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                return null;
            }
            @Mock
            <T> List<T> resolvePostResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                return null;
            }
            @Mock
            <T> List<T> resolvePutResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                return null;
            }
            @Mock
            <T> List<T> resolveDeleteResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                return null;
            }
        };
    }
    
    public void initializeHandleRestRequestHandleExceptionMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            Response handleGetRequest(WebTarget webTarget, Map<String, String> headers) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            @Mock
            Response handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            @Mock
            Response handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
            @Mock
            Response handleDeleteRequest(WebTarget webTarget, Map<String, String> headers) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
        };
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> resolveGetResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolvePostResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolvePutResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
            @Mock
            <T> List<T> resolveDeleteResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                List<T> list = new ArrayList<>();
                list.add((T) map);
                return list;
            }
        };
    }
    
    public void initializeHandleRestRequestResolveExceptionMockup() {
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            Response handleGetRequest(WebTarget webTarget, Map<String, String> headers) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response handlePostRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return Response.status(Response.Status.CREATED).entity(map).build();
            }
            @Mock
            Response handlePutRequest(WebTarget webTarget, Map<String, String> headers, Object payload) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response handleDeleteRequest(WebTarget webTarget, Map<String, String> headers) {
                return Response.status(Response.Status.ACCEPTED).entity(map).build();
            }
        };
        new MockUp<RestClientResponseResolver>() {
            @Mock
            <T> List<T> resolveGetResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE);
            }
            @Mock
            <T> List<T> resolvePostResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
            }
            @Mock
            <T> List<T> resolvePutResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
            }
            @Mock
            <T> List<T> resolveDeleteResponse(ObjectMapper objectMapper, Response responseEntity, Class<T> responseClass) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE);
            }
        };
    }
    
    public void initializeHandleHttpRequestSuccessMockUp() {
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
            
            @Mock
            Response performGetRequest(Invocation.Builder request) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response performPostRequest(Invocation.Builder request, Object payload) {
                return Response.status(Response.Status.CREATED).entity(map).build();
            }
            @Mock
            Response performPutRequest(Invocation.Builder request, Object payload) {
                return Response.status(Response.Status.OK).entity(map).build();
            }
            @Mock
            Response performDeleteRequest(Invocation.Builder request) {
                return Response.status(Response.Status.ACCEPTED).entity(map).build();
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
            
            @Mock
            Response performGetRequest(Invocation.Builder request) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE);
            }
            @Mock
            Response performPostRequest(Invocation.Builder request, Object payload) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
            }
            @Mock
            Response performPutRequest(Invocation.Builder request, Object payload) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
            }
            @Mock
            Response performDeleteRequest(Invocation.Builder request) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE);
            }
        };
    }
    
}
