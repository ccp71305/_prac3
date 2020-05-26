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

import static org.junit.Assert.assertEquals;

public class ValueAddedServiceClientServiceTest {

    @Test
    public void testNoClients() {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices("scac", null, null);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithNullScacList(@Mocked CmaValueAddedServiceClient cmaClient) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = null;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices("scac", null, null);
        assertEquals(0, valueAddedServices.size());
    }


    @Test
    public void testClientWithEmptyScacList(@Mocked CmaValueAddedServiceClient cmaClient) {
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = new HashSet<>();
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices("scac", null, null);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithScacListNullRequestedScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                                            @Mocked ValueAddedServiceRequest valueAddedServiceRequest,
                                                            @Mocked InttraPrincipal actor) {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        Set<String> scacs = Set.of(scacCode1, scacCode2, scacCode3);
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = scacs;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices(null, valueAddedServiceRequest, actor);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithScacListEmptyRequestedScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                                            @Mocked ValueAddedServiceRequest valueAddedServiceRequest,
                                                            @Mocked InttraPrincipal actor) {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        Set<String> scacs = Set.of(scacCode1, scacCode2, scacCode3);
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = scacs;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices("", valueAddedServiceRequest, actor);
        assertEquals(0, valueAddedServices.size());
    }

    @Test
    public void testClientWithScacListInvalidRequestedScacCode(@Mocked CmaValueAddedServiceClient cmaClient,
                                                               @Mocked ValueAddedServiceRequest valueAddedServiceRequest,
                                                               @Mocked InttraPrincipal actor) {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        Set<String> scacs = Set.of(scacCode1, scacCode2, scacCode3);
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = scacs;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> valueAddedServices = valueAddedServiceClientService.getValueAddedServices("bad", valueAddedServiceRequest, actor);
        assertEquals(0, valueAddedServices.size());
    }

    @Test(expected = WebApplicationException.class)
    public void testClientWithScacListFailedProcess(@Mocked CmaValueAddedServiceClient cmaClient,
                                                    @Mocked ValueAddedServiceRequest valueAddedServiceRequest,
                                                    @Mocked InttraPrincipal actor) {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        Set<String> scacs = Set.of(scacCode1, scacCode2, scacCode3);
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        new Expectations() {{
            cmaClient.getScacs();
            result = scacs;
            cmaClient.process(valueAddedServiceRequest, actor);
            result = new WebApplicationException("mocked error");
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        valueAddedServiceClientService.getValueAddedServices(scacCode1, valueAddedServiceRequest, actor);
    }

    @Test
    public void testClientSuccess(@Mocked CmaValueAddedServiceClient cmaClient,
                                  @Mocked ValueAddedServiceRequest valueAddedServiceRequest,
                                  @Mocked InttraPrincipal actor) {
        String scacCode1 = "CMA";
        String scacCode2 = "ANY";
        String scacCode3 = "APL";
        Set<String> scacs = Set.of(scacCode1, scacCode2, scacCode3);
        Set<ExternalValueAddedServiceClient> valueAddedServiceClients = new HashSet<>();
        valueAddedServiceClients.add(cmaClient);
        ValueAddedServiceResponse expectedResponse = new ValueAddedServiceResponse();
        new Expectations() {{
            cmaClient.getScacs();
            result = scacs;
            cmaClient.process(valueAddedServiceRequest, actor);
            result = expectedResponse;
        }};
        ValueAddedServiceClientService valueAddedServiceClientService = new ValueAddedServiceClientService(valueAddedServiceClients);
        List<ValueAddedServiceResponse> actualResponse = valueAddedServiceClientService.getValueAddedServices(scacCode1, valueAddedServiceRequest, actor);
        assertEquals(expectedResponse, actualResponse.get(0));
    }

}