package com.inttra.mercury.vas.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.client.cma.CmaValueAddedServiceClient;
import com.inttra.mercury.vas.config.ValueAddedServiceConfig;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBValueAddedService;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;

public class ValueAddedServiceClientServiceTest {
    private final Set<String> SCAC_SET = getScacSet();
    @Mocked
    private ValueAddedServiceDao valueAddedServiceDao;
    private ValueAddedServiceConfig valueAddedServiceConfig;

    @Before
    public void setup() {
        valueAddedServiceConfig = new ValueAddedServiceConfig();
        valueAddedServiceConfig.setValueAddedServiceEnabled("true");
    }

    @Test(expected = WebApplicationException.class)
    public void testNullRequest() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(null, null);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testNoClients() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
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
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.getValueAddedServices(valueAddedServiceRequest, actor);
        assertEquals(expectedResponse, actualResponse.get(0));
        assertEquals(1, actualResponse.size());
    }

    @Test
    public void testFindByIdNullValue(@Mocked CmaValueAddedServiceClient cmaClient,
                                      @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.findSavedValueAddedServiceById(null);
        assertEquals(0, actualResponse.size());
    }

    @Test
    public void testFindByIdWithValue(@Mocked CmaValueAddedServiceClient cmaClient,
                                      @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        List<DynamoDBValueAddedService> dynamoDBResults = new ArrayList<>();
        dynamoDBResults.add(createDynamoDBValueAddedService("1"));
        dynamoDBResults.add(createDynamoDBValueAddedService("2"));
        dynamoDBResults.add(createDynamoDBValueAddedService("3"));
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
            valueAddedServiceDao.findById(anyString);
            result = dynamoDBResults;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.findSavedValueAddedServiceById("id");
        assertEquals(3, actualResponse.size());
        assertEquals(dynamoDBResults.get(0).getInttraResponse(), actualResponse.get(0));
        assertEquals(dynamoDBResults.get(1).getInttraResponse(), actualResponse.get(1));
        assertEquals(dynamoDBResults.get(2).getInttraResponse(), actualResponse.get(2));
    }

    @Test
    public void testFindByIdWithNullDynamoDBResult(@Mocked CmaValueAddedServiceClient cmaClient,
                                                   @Mocked InttraPrincipal actor) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        List<DynamoDBValueAddedService> dynamoDBResults = new ArrayList<>();
        dynamoDBResults.add(createDynamoDBValueAddedService("1"));
        dynamoDBResults.add(createDynamoDBValueAddedService("2"));
        dynamoDBResults.get(1).setInttraResponse(null);
        dynamoDBResults.add(createDynamoDBValueAddedService("3"));
        new Expectations() {{
            cmaClient.getScacs();
            result = SCAC_SET;
            valueAddedServiceDao.findById(anyString);
            result = dynamoDBResults;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, valueAddedServiceConfig);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.findSavedValueAddedServiceById("id");
        assertEquals(2, actualResponse.size());
        assertEquals(dynamoDBResults.get(0).getInttraResponse(), actualResponse.get(0));
        assertEquals(dynamoDBResults.get(2).getInttraResponse(), actualResponse.get(1));
    }

    @Test
    public void testDisabledValueAddedServiceApi(@Mocked CmaValueAddedServiceClient cmaClient) {
        ValueAddedServiceConfig localValueAddedServiceConfig = new ValueAddedServiceConfig();
        localValueAddedServiceConfig.setValueAddedServiceEnabled("false");

        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, localValueAddedServiceConfig);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.findSavedValueAddedServiceById("id");
        assertEquals(0, actualResponse.size());
    }

    @Test
    public void testUnknownValueForValueAddedServiceEnabled(@Mocked CmaValueAddedServiceClient cmaClient) {
        ValueAddedServiceConfig localValueAddedServiceConfig = new ValueAddedServiceConfig();
        localValueAddedServiceConfig.setValueAddedServiceEnabled("blah");

        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients, valueAddedServiceDao, localValueAddedServiceConfig);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.findSavedValueAddedServiceById("id");
        assertEquals(0, actualResponse.size());
    }

    private Set<String> getScacSet() {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        return Set.of(scacCode1, scacCode2, scacCode3);
    }

    private DynamoDBValueAddedService createDynamoDBValueAddedService(String id) {
        DynamoDBValueAddedService dynamoDBValueAddedService = new DynamoDBValueAddedService();
        dynamoDBValueAddedService.setHashKey(id);
        ValueAddedServiceResponse inttraResponse = new ValueAddedServiceResponse();
        inttraResponse.setId(id);
        dynamoDBValueAddedService.setInttraResponse(inttraResponse);
        return dynamoDBValueAddedService;
    }

}