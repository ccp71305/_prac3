package com.inttra.mercury.vas.client;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.cma.CmaValueAddedServiceClient;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.service.ValueAddedServiceClientService;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;

public class ValueAddedServiceClientServiceTest {
    private final Set<String> SCAC_SET = getScacSet();

    @Test(expected = WebApplicationException.class)
    public void testNullRequest() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices((ValueAddedServiceRequest)null, null);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testNoClients() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest("scac");
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, null);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithNullScacList(@Mocked CmaValueAddedServiceClient cmaClient) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest("scac");
        new Expectations() {{
            cmaClient.getScacs();
            result = null;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, null);
        assertEquals(0, valueAddedServices.size());
    }


    @Test
    public void testClientWithEmptyScacList(@Mocked CmaValueAddedServiceClient cmaClient) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest("scac");
        new Expectations() {{
            cmaClient.getScacs();
            result = new HashSet<>();
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, null);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithScacListNullRequestedScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                                            @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest(null);
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithScacListEmptyRequestedScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                                            @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest("");
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithScacListInvalidRequestedScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                                               @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest("invalidScac");
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(0, valueAddedServices.size());
    }

    @Test(expected = WebApplicationException.class)
    public void testClientWithScacListFailedProcess(@Mocked CmaValueAddedServiceClient cmaClient,
                                                    @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest(SCAC_SET.iterator().next());
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
            cmaClient.process(valueAddedServiceRequest, actor);
            result = new WebApplicationException("mocked error");
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
    }

    @Test
    public void testClientLowerCaseScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                            @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceResponse expectedResponse = new ValueAddedServiceResponse();
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest(SCAC_SET.iterator().next().toLowerCase());
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
            cmaClient.process(valueAddedServiceRequest, actor);
            result = expectedResponse;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(expectedResponse, actualResponse.get(0));
        assertEquals(1, actualResponse.size());
    }

    @Test
    public void testClientSuccess(@Mocked CmaValueAddedServiceClient cmaClient,
                                  @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceResponse expectedResponse = new ValueAddedServiceResponse();
        ValueAddedServiceRequest valueAddedServiceRequest = createInttraVasRequest(SCAC_SET.iterator().next());
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
            cmaClient.process(valueAddedServiceRequest, actor);
            result = expectedResponse;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(expectedResponse, actualResponse.get(0));
        assertEquals(1, actualResponse.size());
    }

    @Test(expected = WebApplicationException.class)
    public void testNullStringRequest() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        valueAddedServiceClientService.getValueAddedServices((String)null, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testInvalidStringRequest() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        valueAddedServiceClientService.getValueAddedServices("bad json", null);
    }

    @Test
    public void testValidStringRequest(@Mocked CmaValueAddedServiceClient cmaClient,
                                       @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceResponse expectedResponse = new ValueAddedServiceResponse();
        String valueAddedServiceRequest = "{\n" +
                "\t\"scacCode\": \"CMA\",\n" +
                "\t\"portOfLoad\": \"USNYC\",\n" +
                "\t\"portOfDischarge\": \"DEHAM\",\n" +
                "\t\"movementType\": \"PORT_PORT\",\n" +
                "\t\"haulage\": \"CARRIER_CARRIER\",\n" +
                "\t\"containers\": [{\n" +
                "\t\t\"isoCode\": \"20AS\",\n" +
                "\t\t\"quantity\": 1,\n" +
                "\t\t\"hsCode\": \"050800\",\n" +
                "\t\t\"totalNetWeight\": 6500,\n" +
                "\t\t\"totalNetWeightUom\": \"KG\",\n" +
                "\t\t\"hazardous\": false,\n" +
                "\t\t\"overSized\": false,\n" +
                "\t\t\"refrigerated\": false,\n" +
                "\t\t\"shipperOwned\": false\n" +
                "\t}],\n" +
                "\t\"departureDate\":\"2020-03-27\"\n" +
                "}";
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
            cmaClient.process((ValueAddedServiceRequest) any, actor);
            result = expectedResponse;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(expectedResponse, actualResponse.get(0));
        assertEquals(1, actualResponse.size());
    }

    private Set<String> getScacSet() {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        return Set.of(scacCode1, scacCode2, scacCode3);
    }
}