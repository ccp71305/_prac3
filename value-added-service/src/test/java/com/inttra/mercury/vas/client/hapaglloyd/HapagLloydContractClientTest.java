package com.inttra.mercury.vas.client.hapaglloyd;

import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;
import org.apache.http.client.methods.HttpGet;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.client.SyncInvoker;
import javax.ws.rs.core.MultivaluedMap;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;


public class HapagLloydContractClientTest {

    private  static final String CONTRACT_URI = "https://api-test.hlag.com/test-qa/v1/quotation-booking-engine" +
            "/contract-parties/";
    private HapagLloydContractClient contractClient;
    private ExternalClient client;
    private  HapaglloydAuthClient authClient;
    private  ValueAddedServiceDao valueAddedServiceDao;
    private  InttraContractPartyRequestValidatorHapagLloyd contractValidator;
    private  ExternalServiceDefinition serviceDefinition;

    @Before
    public void setUp(){
        client = mock(ExternalClient.class);
        authClient = mock(HapaglloydAuthClient.class);
        valueAddedServiceDao = mock(ValueAddedServiceDao.class);
        contractValidator = mock(InttraContractPartyRequestValidatorHapagLloyd.class);
        serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setMethod(HttpGet.METHOD_NAME);
        serviceDefinition.setUri(CONTRACT_URI);
        serviceDefinition.setRetries(2);
        Map<String, Object> headers = new HashMap<>();
        headers.put("ABCD","ABCD");
        serviceDefinition.setHeaders(headers);

        contractClient = new HapagLloydContractClient(client, authClient, valueAddedServiceDao, contractValidator,
                serviceDefinition);
    }

    @Test
    public void testProcessContractPartyRequest() {
        when(authClient.getToken()).thenReturn("TOKEN");
        doNothing().when(contractValidator).validate("HLCU","1234",null);
        when(client.makeApiCall(eq(HttpGet.METHOD_NAME), eq(CONTRACT_URI), eq(2),any(MultivaluedMap.class),
                any(MultivaluedMap.class), eq(SyncInvoker::get))).thenReturn(null);
        Optional<PartyResponse> partyResponse =  contractClient.processContractPartyRequest("HLCU", "1234", null);
        Assert.assertTrue(partyResponse.isEmpty());
    }

}
