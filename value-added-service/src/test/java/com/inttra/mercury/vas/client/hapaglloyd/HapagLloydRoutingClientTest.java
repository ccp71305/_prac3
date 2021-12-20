package com.inttra.mercury.vas.client.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.RoutingDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraRoutingResponseMapper;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapagLloydRoutingRequestMapper;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBRouting;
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

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.SyncInvoker;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;
import static org.mockito.Mockito.*;

public class HapagLloydRoutingClientTest {

    private static final String ROUTING_URI = "https://api-test.hlag.com/test-qa/v1/quotation-booking-engine/base-routings/routings";
    private HapagLloydRoutingClient routingClient;
    private ExternalClient client;
    private HapaglloydAuthClient authClient;
    private ExternalServiceDefinition serviceDefinition;
    private InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator;
    private RoutingDao routingDao;
    private MultivaluedMap<String, Object> headers;
    private MultivaluedMap<String, Object> requestParams;
    private Response response;
    private HapagLloydRoutingResponse routingResponse;
    private RoutingsRequest routingRequest;
    private InttraToHapagLloydRoutingRequestMapper requestMapper;
    private HapagLloydToInttraRoutingResponseMapper responseMapper;

    @Before
    public void setUp() {

        client = mock(ExternalClient.class);
        authClient = mock(HapaglloydAuthClient.class);
        routingDao = mock(RoutingDao.class);
        hapagLloydValidator = mock(InttraRoutingRequestValidatorHapagLloyd.class);
        serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setMethod(HttpPost.METHOD_NAME);
        serviceDefinition.setUri(ROUTING_URI);
        serviceDefinition.setRetries(2);
        Map<String, Object> headers1 = new HashMap<>();
        headers1.put("ABCD", "ABCD");
        serviceDefinition.setHeaders(headers1);
        requestMapper = new InttraToHapagLloydRoutingRequestMapper();
        responseMapper = new HapagLloydToInttraRoutingResponseMapper();
        routingClient = new HapagLloydRoutingClient(client, authClient, routingDao, hapagLloydValidator,
                requestMapper, responseMapper, serviceDefinition);

        routingResponse = TestUtil.getJsonResource("RoutingResponse.json",
                new TypeReference<>() {
                });
        routingRequest = TestUtil.getJsonResource("RoutingRequest.json",
                new TypeReference<>() {
                });

        headers = new MultivaluedHashMap<>();
        headers.putSingle(AUTHORIZATION, "Bearer TOKEN");
        headers.putSingle("ABCD", "ABCD");

        requestParams = new MultivaluedHashMap<>();
        requestParams.putSingle("X_GLOBAL_TRANSACTION_ID", "Unique");
        response = mock(Response.class);

        when(authClient.getToken()).thenReturn("TOKEN");
        doNothing().when(hapagLloydValidator).validate(any(RoutingsRequest.class), any(InttraPrincipal.class));
        when(response.getHeaders()).thenReturn(requestParams);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(any(GenericType.class))).thenReturn(routingResponse);
        doNothing().when(routingDao).save(any(InttraPrincipal.class), any(String.class),
                any(HapagLloydRoutingResponse.class),
                any(RoutingsResponse.class));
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
        Assert.assertTrue(new ReflectionEquals(responseMapper.mapResponse(routingResponse, response),
                "id").matches(rtResponse.get()));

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
        Assert.assertEquals(new Integer(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()),
                new Integer(rtResponse.get().getError().getStatusCode()));
    }
}