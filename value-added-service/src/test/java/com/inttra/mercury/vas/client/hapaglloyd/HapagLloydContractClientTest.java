package com.inttra.mercury.vas.client.hapaglloyd;

import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.Event;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraPartyResponseMapper;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLloydContractPartyIdentificator;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;
import org.apache.http.client.methods.HttpGet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.SyncInvoker;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static jakarta.ws.rs.core.HttpHeaders.AUTHORIZATION;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class HapagLloydContractClientTest {

    private static final String CONTRACT_URI = "https://api-test.hlag.com/test-qa/v1/quotation-booking-engine" +
            "/contract-parties/";
    private HapagLloydContractClient contractClient;
    private ExternalClient client;
    private Response response;
    private HapagLloydContractPartyIdentificator contractPartyIdentificator;

        @BeforeEach
        public void setUp() throws ExecutionException {
        client = mock(ExternalClient.class);
        HapaglloydAuthClient authClient = mock(HapaglloydAuthClient.class);
        InttraContractPartyRequestValidatorHapagLloyd contractValidator = mock(InttraContractPartyRequestValidatorHapagLloyd.class);
        ExternalServiceDefinition serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setMethod(HttpGet.METHOD_NAME);
        serviceDefinition.setUri(CONTRACT_URI);
        serviceDefinition.setRetries(2);
        Map<String, Object> headers1 = new HashMap<>();
        headers1.put("ABCD", "ABCD");
        serviceDefinition.setHeaders(headers1);
        HapagLloydToInttraPartyResponseMapper mapper = new HapagLloydToInttraPartyResponseMapper();

        when(authClient.getToken()).thenReturn("TOKEN");
        doNothing().when(contractValidator).validate("HLCU", "1234", null);

        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.putSingle(AUTHORIZATION, "Bearer TOKEN");
        headers.putSingle("ABCD", "ABCD");

        MultivaluedMap<String, Object> requestParams = new MultivaluedHashMap<>();
        requestParams.putSingle("X_GLOBAL_TRANSACTION_ID", "Unique");


        HapagLlyodContractPartyResponse partyResponse = new HapagLlyodContractPartyResponse();
        contractPartyIdentificator = new HapagLloydContractPartyIdentificator();
        contractPartyIdentificator.setName("ABCDEF");
        contractPartyIdentificator.setSupplement("1234");
        partyResponse.setContractPartyIdentifier(contractPartyIdentificator);
        partyResponse.setValidityOfContract("2021-12-12");
        partyResponse.setContractPartyShortName("ABCD");

        response = mock(Response.class);
        when(response.getHeaders()).thenReturn(requestParams);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(any(GenericType.class))).thenReturn(partyResponse);

        EventLogger eventLogger = mock(EventLogger.class);
        doNothing().when(eventLogger).logCloseRunEvent(any(MetaData.class),
                any(Event.SubType.class),
                any(String.class),
                any(String.class),
                any(String.class),
                any(LocalDateTime.class),
                any(boolean.class),
                any(Map.class));

        contractClient = new HapagLloydContractClient(client, authClient, contractValidator,
                mapper, serviceDefinition, eventLogger);
    }


        @Test
        public void testEmptyPartyRequest() {
        when(client.makeApiCall(eq(HttpGet.METHOD_NAME), eq(CONTRACT_URI), eq(2), any(MultivaluedMap.class),
                any(MultivaluedMap.class), eq(SyncInvoker::get))).thenReturn(null);
        Optional<PartyResponse> partyResponse = contractClient.processContractPartyRequest("HLCU", "1234", null);
                assertTrue(partyResponse.isEmpty());
    }

    @Test
    public void testValidResponse() {
        when(client.makeApiCall(eq("GET"), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), any())).thenReturn(response);
        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
        assertFalse(response.isEmpty());
        assertEquals(contractPartyIdentificator.getName(),
                response.get().getContractPartyIdentificator().getName());
        assertEquals(contractPartyIdentificator.getSupplement(),
                response.get().getContractPartyIdentificator().getSupplement());
    }

        @Test
        public void testExceptionCase1() {

        ErrorResponse errorResponse = ErrorResponse.builder().statusCode(400).build();
        errorResponse.setReasonPhrase("Something went wrong");
        errorResponse.setType("Internal Error");
        when(response.readEntity(any(GenericType.class))).thenReturn(errorResponse);
        when(response.getStatusInfo()).thenReturn(Response.Status.BAD_REQUEST);
        WebApplicationException exception = new WebApplicationException(response);
        when(client.makeApiCall(eq("GET"), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), any())).thenThrow(exception);

        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
                assertFalse(response.isEmpty());
                assertEquals(errorResponse, response.get().getError());
    }

        @Test
        public void testExceptionCase2() {

        ErrorResponse errorResponse = ErrorResponse.builder().statusCode(400).build();
        errorResponse.setReasonPhrase("Something went wrong");
        errorResponse.setType("Internal Error");
        when(response.readEntity(any(GenericType.class))).thenReturn(errorResponse);
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);
        when(response.getStatus()).thenReturn(500);
        when(client.makeApiCall(eq("GET"), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), any())).thenReturn(response);

        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
                assertFalse(response.isEmpty());
                assertEquals(errorResponse, response.get().getError());
    }

        @Test
        public void testExceptionCase3() {
        when(response.readEntity(any(GenericType.class))).thenThrow(new RuntimeException());
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);
        when(response.getStatus()).thenReturn(500);
        when(client.makeApiCall(eq("GET"), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), any())).thenReturn(response);
        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
        assertFalse(response.isEmpty());
        assertEquals(Integer.valueOf(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()),
                response.get().getError().getStatusCode());
    }
}

