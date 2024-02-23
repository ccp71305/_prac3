package com.inttra.mercury.vas.client.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraRoutingResponseMapper;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapagLloydRoutingRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingResponse;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.validators.InttraRoutingRequestValidatorHapagLloyd;
import org.apache.http.client.methods.HttpPost;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.internal.matchers.apachecommons.ReflectionEquals;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.SyncInvoker;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static jakarta.ws.rs.core.HttpHeaders.AUTHORIZATION;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyObject;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class HapagLloydRoutingClientTest {

    private static final String ROUTING_URI = "https://api-test.hlag.com/test-qa/v1/quotation-booking-engine/base-routings/routings";
    private HapagLloydRoutingClient routingClient;
    private ExternalClient client;
    private Response response;
    private HapagLloydRoutingResponse routingResponse;
    private RoutingsRequest routingRequest;
    private HapagLloydToInttraRoutingResponseMapper responseMapper;

    @Before
    public void setUp() throws ExecutionException {

        client = mock(ExternalClient.class);
        HapaglloydAuthClient authClient = mock(HapaglloydAuthClient.class);
        InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator = mock(InttraRoutingRequestValidatorHapagLloyd.class);
        ExternalServiceDefinition serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setMethod(HttpPost.METHOD_NAME);
        serviceDefinition.setUri(ROUTING_URI);
        serviceDefinition.setRetries(2);
        Map<String, Object> headers1 = new HashMap<>();
        headers1.put("ABCD", "ABCD");
        serviceDefinition.setHeaders(headers1);
        InttraToHapagLloydRoutingRequestMapper requestMapper = new InttraToHapagLloydRoutingRequestMapper();
        responseMapper = new HapagLloydToInttraRoutingResponseMapper();
        routingResponse = TestUtil.getJsonResource("RoutingResponse.json",
                new TypeReference<>() {
                });
        routingRequest = TestUtil.getJsonResource("RoutingRequest.json",
                new TypeReference<>() {
                });

        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.putSingle(AUTHORIZATION, "Bearer TOKEN");
        headers.putSingle("ABCD", "ABCD");

        MultivaluedMap<String, Object> requestParams = new MultivaluedHashMap<>();
        requestParams.putSingle("X_GLOBAL_TRANSACTION_ID", "Unique");
        response = mock(Response.class);

        when(authClient.getToken()).thenReturn("TOKEN");
        doNothing().when(hapagLloydValidator).validate(any(RoutingsRequest.class), any(InttraPrincipal.class));
        when(response.getHeaders()).thenReturn(requestParams);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(any(GenericType.class))).thenReturn(routingResponse);

        EventLogger eventLogger = mock(EventLogger.class);
        doNothing().when(eventLogger).logCloseRunEvent(any(MetaData.class),
                any(Event.SubType.class),
                any(String.class),
                any(String.class),
                any(String.class),
                any(LocalDateTime.class),
                any(boolean.class),
                any(Map.class));

        routingClient = new HapagLloydRoutingClient(client, authClient, hapagLloydValidator,
                requestMapper, responseMapper, serviceDefinition, eventLogger);
    }

    @Test
    public void testEmptyRoutingRequest() {
        when(client.makeApiCall(eq(HttpPost.METHOD_NAME), eq(ROUTING_URI), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedMap.class), eq(SyncInvoker::get))).thenReturn(null);
        Optional<RoutingsResponse> rtResponse = routingClient.processRoutingsRequest(routingRequest,
                new InttraPrincipal());
        Assert.assertTrue(rtResponse.isEmpty());
    }

    @Test
    public void testSuccessResponse() {
        when(client.makeApiCall(eq(HttpPost.METHOD_NAME), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), anyObject())).thenReturn(response);
        Optional<RoutingsResponse> rtResponse = routingClient.processRoutingsRequest(routingRequest,
                new InttraPrincipal());
        Assert.assertFalse(rtResponse.isEmpty());
        RoutingsResponse routingsResponse = responseMapper.mapResponse(routingResponse, response);
        Collections.sort(routingsResponse.getRoutings());
        Assert.assertTrue(new ReflectionEquals(routingsResponse, "id").matches(rtResponse.get()));

        routingResponse.setRoutings(new ArrayList<>());
        when(response.readEntity(any(GenericType.class))).thenReturn(routingResponse);
        routingsResponse = responseMapper.mapResponse(routingResponse, response);
        Assert.assertTrue(routingsResponse.getRoutings().isEmpty());
    }

    @Test
    public void testPopulateErrorResponse() {
        ErrorResponse errorResponse = ErrorResponse.builder().statusCode(400).build();
        errorResponse.setReasonPhrase("Something went wrong");
        errorResponse.setType("Internal Error");
        when(response.readEntity(any(GenericType.class))).thenReturn(errorResponse);
        when(response.getStatusInfo()).thenReturn(Response.Status.BAD_REQUEST);
        WebApplicationException exception = new WebApplicationException(response);

        when(client.makeApiCall(eq(HttpPost.METHOD_NAME), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), anyObject())).thenThrow(exception);
        Optional<RoutingsResponse> rtResponse = routingClient.processRoutingsRequest(routingRequest,
                new InttraPrincipal());
        Assert.assertFalse(rtResponse.isEmpty());
        Assert.assertEquals(errorResponse, rtResponse.get().getError());
    }

    @Test
    public void testPopulateErrorResponse2() {
        ErrorResponse errorResponse = ErrorResponse.builder().statusCode(500).build();
        errorResponse.setReasonPhrase("Something went wrong");
        errorResponse.setType("Internal Error");
        when(response.readEntity(any(GenericType.class))).thenThrow(new RuntimeException());
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);
        when(response.getStatus()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
        WebApplicationException exception = new WebApplicationException(response);

        when(client.makeApiCall(eq(HttpPost.METHOD_NAME), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), anyObject())).thenThrow(exception);
        Optional<RoutingsResponse> rtResponse = routingClient.processRoutingsRequest(routingRequest,
                new InttraPrincipal());
        verify(client, times(1)).makeApiCall(eq(HttpPost.METHOD_NAME), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), anyObject());
        Assert.assertFalse(rtResponse.isEmpty());
        Assert.assertEquals(Integer.valueOf(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()),
                rtResponse.get().getError().getStatusCode());
    }
}