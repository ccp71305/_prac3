package com.inttra.mercury.vas.service;

import com.inttra.mercury.vas.client.ExternalContractPartyClient;
import com.inttra.mercury.vas.client.ExternalRoutingClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapagLloydContractClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapagLloydRoutingClient;
import com.inttra.mercury.vas.config.ValueAddedServiceConfig;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import org.apache.http.HttpStatus;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.WebApplicationException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.*;

public class VesslVisibilityClientServiceTest {

    private ValueAddedServiceDao valueAddedServiceDao;
    private ValueAddedServiceConfig valueAddedServiceConfig;
    private HapagLloydContractClient contractClient;
    private HapagLloydRoutingClient routingClient;


    @Before
    public void setup() {
        valueAddedServiceConfig = new ValueAddedServiceConfig();
        valueAddedServiceDao = Mockito.mock(ValueAddedServiceDao.class);
        contractClient = Mockito.mock(HapagLloydContractClient.class);
        routingClient = Mockito.mock(HapagLloydRoutingClient.class);
    }

    @Test
    public void testClients(){

        Set<ExternalContractPartyClient> contractPartyClients = new HashSet<>();
        Set<ExternalRoutingClient> routingClients = new HashSet<>();
        RoutingsRequest request = RoutingsRequest.builder().scacCode("HLCU").build();
        VesslVisibilityClientService service = new VesslVisibilityClientService(contractPartyClients,routingClients,null,null);
        Assert.assertEquals(Integer.valueOf(500),
         Integer.valueOf(service.getContractParties("HLCU", "123",null).getError().getStatusCode()));
        Assert.assertEquals(Integer.valueOf(500),
                Integer.valueOf(service.getRoutings(request,null).getError().getStatusCode()));

        Optional<PartyResponse> partyResponse = Optional.ofNullable(PartyResponse.builder().validityOfContract("2021" +
                "-12-12").contractPartyIdentificator("Identificator").build());
        contractPartyClients.add(contractClient);
        routingClients.add(routingClient);
        Set<String> scacCodes = new HashSet<>();
        scacCodes.add("HLCU");
        when(routingClient.getScacs()).thenReturn(scacCodes);
        when(contractClient.getScacs()).thenReturn(scacCodes);
        when(contractClient.processContractPartyRequest("HLCU", "123",null)).thenReturn(partyResponse);
        service = new VesslVisibilityClientService(contractPartyClients,routingClients,null,null);

        PartyResponse partyResponse1 = service.getContractParties("HLCU", "123", null);
        Assert.assertEquals(partyResponse.get(), partyResponse1);
        verify(contractClient, times(2)).getScacs();
        verify(contractClient, times(1)).processContractPartyRequest("HLCU","123",null);

        when(contractClient.processContractPartyRequest("HLCU","123",null)).thenThrow(new WebApplicationException());
        partyResponse1 = service.getContractParties("HLCU", "123", null);
        Assert.assertEquals("Internal Processing Error",partyResponse1.getError().getDetail());

        RoutingsRequest routingsRequest = RoutingsRequest.builder().scacCode("HLCU").build();
        RoutingsResponse response = RoutingsResponse.builder().build();
        when(routingClient.processRoutingsRequest(routingsRequest,null)).thenReturn(Optional.ofNullable(response));
        RoutingsResponse response1 = service.getRoutings(routingsRequest,null);
        Assert.assertEquals(response, response1);
        verify(routingClient, times(2)).getScacs();
        verify(routingClient, times(1)).processRoutingsRequest(routingsRequest,null);

        when(routingClient.processRoutingsRequest(routingsRequest,null)).thenThrow(new WebApplicationException());
        response1 = service.getRoutings(routingsRequest,null);
        Assert.assertEquals("Internal Processing Error",response1.getError().getDetail());

        routingsRequest.setScacCode(null);
        response1 = service.getRoutings(routingsRequest,null);
        Assert.assertEquals("Invalid Input",response1.getError().getDetail());
        Assert.assertEquals(HttpStatus.SC_BAD_REQUEST,response1.getError().getStatusCode().intValue());
    }
}
