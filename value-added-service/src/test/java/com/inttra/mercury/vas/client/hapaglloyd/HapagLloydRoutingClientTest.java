package com.inttra.mercury.vas.client.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapagLloydRoutingRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingResponse;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.validators.InttraRoutingRequestValidatorHapagLloyd;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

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
    private ValueAddedServiceDao valueAddedServiceDao;
    private ExternalServiceDefinition serviceDefinition;
    private  InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator;
    private MultivaluedMap<String, Object> headers;
    private MultivaluedMap<String, Object> requestParams;
    private Response response;
    private HapagLlyodRoutingResponse routingResponse;
    private RoutingsRequest routingRequest;
    private InttraToHapagLloydRoutingRequestMapper requestMapper;

    @Before
    public void setUp() {

        client = mock(ExternalClient.class);
        authClient = mock(HapaglloydAuthClient.class);
        valueAddedServiceDao = mock(ValueAddedServiceDao.class);
        hapagLloydValidator = mock(InttraRoutingRequestValidatorHapagLloyd.class);
        serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setMethod(HttpGet.METHOD_NAME);
        serviceDefinition.setUri("CONTRACT_URI");
        serviceDefinition.setRetries(2);
        Map<String, Object> headers1 = new HashMap<>();
        headers1.put("ABCD", "ABCD");
        serviceDefinition.setHeaders(headers1);
        requestMapper = new InttraToHapagLloydRoutingRequestMapper();

        routingClient = new HapagLloydRoutingClient(client,authClient,valueAddedServiceDao,hapagLloydValidator,
                requestMapper,serviceDefinition);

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
    }

    public void testEmptyRoutingRequest() {
        when(client.makeApiCall(eq(HttpPost.METHOD_NAME), eq(ROUTING_URI), eq(2), any(MultivaluedMap.class),
                any(MultivaluedMap.class), eq(SyncInvoker::get))).thenReturn(null);
        Optional<RoutingsResponse> rtResponse = routingClient.processRoutingsRequest(routingRequest,
                new InttraPrincipal());
        Assert.assertTrue(rtResponse.isEmpty());
    }


}