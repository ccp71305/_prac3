package com.inttra.mercury.vas.client.hapaglloyd;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ContractDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraPartyResponseMapper;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBContract;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.ContractPartyIdentificator;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;
import org.apache.http.client.methods.HttpGet;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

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


public class HapagLloydContractClientTest {

    private static final String CONTRACT_URI = "https://api-test.hlag.com/test-qa/v1/quotation-booking-engine" +
            "/contract-parties/";
    private HapagLloydContractClient contractClient;
    private ExternalClient client;
    private HapaglloydAuthClient authClient;
    private ContractDao contractDao;
    private InttraContractPartyRequestValidatorHapagLloyd contractValidator;
    private HapagLloydToInttraPartyResponseMapper mapper;
    private ExternalServiceDefinition serviceDefinition;
    private MultivaluedMap<String, Object> headers;
    private MultivaluedMap<String, Object> requestParams;
    private Response response;
    private HapagLlyodContractPartyResponse partyResponse;
    private ContractPartyIdentificator contractPartyIdentificator;

    @Before
    public void setUp() {
        client = mock(ExternalClient.class);
        authClient = mock(HapaglloydAuthClient.class);
        contractDao = mock(ContractDao.class);
        contractValidator = mock(InttraContractPartyRequestValidatorHapagLloyd.class);
        serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setMethod(HttpGet.METHOD_NAME);
        serviceDefinition.setUri(CONTRACT_URI);
        serviceDefinition.setRetries(2);
        Map<String, Object> headers1 = new HashMap<>();
        headers1.put("ABCD", "ABCD");
        serviceDefinition.setHeaders(headers1);
        mapper = new HapagLloydToInttraPartyResponseMapper();

        contractClient = new HapagLloydContractClient(client, authClient, contractDao, contractValidator,
                mapper, serviceDefinition);

        when(authClient.getToken()).thenReturn("TOKEN");
        doNothing().when(contractValidator).validate("HLCU", "1234", null);

        headers = new MultivaluedHashMap<>();
        headers.putSingle(AUTHORIZATION, "Bearer TOKEN");
        headers.putSingle("ABCD", "ABCD");

        requestParams = new MultivaluedHashMap<>();
        requestParams.putSingle("X_GLOBAL_TRANSACTION_ID", "Unique");


        partyResponse = new HapagLlyodContractPartyResponse();
        contractPartyIdentificator = new ContractPartyIdentificator();
        contractPartyIdentificator.setName("ABCDEF");
        contractPartyIdentificator.setSupplement("1234");
        partyResponse.setContractPartyIdentificator(contractPartyIdentificator);
        partyResponse.setValidityOfContract("2021-12-12");
        partyResponse.setId("123");
        partyResponse.setContractPartyShortName("ABCD");
        partyResponse.setCarrierUniqueResponseId("Unique");

        response = mock(Response.class);
        when(response.getHeaders()).thenReturn(requestParams);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(any(GenericType.class))).thenReturn(partyResponse);
        doNothing().when(contractDao).save(any(InttraPrincipal.class), any(String.class),
                any(HapagLlyodContractPartyResponse.class),
                any(PartyResponse.class));
    }


    @Test
    public void testEmptyPartyRequest() {
        when(client.makeApiCall(eq(HttpGet.METHOD_NAME), eq(CONTRACT_URI), eq(2), any(MultivaluedMap.class),
                any(MultivaluedMap.class), eq(SyncInvoker::get))).thenReturn(null);
        Optional<PartyResponse> partyResponse = contractClient.processContractPartyRequest("HLCU", "1234", null);
        Assert.assertTrue(partyResponse.isEmpty());
    }

    @Test
    public void testValidResponse() {
        when(client.makeApiCall(eq("GET"), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), anyObject())).thenReturn(response);
        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
        Assert.assertFalse(response.isEmpty());
        Assert.assertEquals(contractPartyIdentificator.getContractPartyIdentificatorString(), response.get().getContractPartyIdentificator());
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
                any(MultivaluedHashMap.class), anyObject())).thenThrow(exception);

        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
        Assert.assertFalse(response.isEmpty());
        Assert.assertEquals(errorResponse, response.get().getError());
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
                any(MultivaluedHashMap.class), anyObject())).thenReturn(response);

        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
        Assert.assertFalse(response.isEmpty());
        Assert.assertEquals(errorResponse, response.get().getError());
    }

    @Test
    public void testExceptionCase3() {
        when(response.readEntity(any(GenericType.class))).thenThrow(new RuntimeException());
        when(response.getStatusInfo()).thenReturn(Response.Status.INTERNAL_SERVER_ERROR);
        when(response.getStatus()).thenReturn(500);
        when(client.makeApiCall(eq("GET"), any(String.class), eq(2), any(MultivaluedHashMap.class),
                any(MultivaluedHashMap.class), anyObject())).thenReturn(response);
        Optional<PartyResponse> response = contractClient.processContractPartyRequest("HLCU", "1234", null);
        Assert.assertFalse(response.isEmpty());
        Assert.assertEquals(new Integer(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()),
                response.get().getError().getStatusCode());
    }
}

