package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.mappers.cma.CmaToInttraValuesAddedServiceResponseMapper;
import com.inttra.mercury.vas.mappers.cma.InttraToCmaValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceRequest;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForCma;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MultivaluedMap;
import java.util.function.Function;

import static com.inttra.mercury.vas.TestUtil.createExternalVasDefinition;
import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;

public class CmaValueAddedServiceClientTest {
    private static final String ERROR_MESSAGE = "mocked error";
    @Mocked
    private InttraToCmaValueAddedServiceRequestMapper requestMapper;

    @Mocked
    private CmaToInttraValuesAddedServiceResponseMapper responseMapper;

    @Mocked
    private InttraValueAddedServiceRequestValidatorForCma inttraValueAddedServiceRequestValidator;

    @Mocked
    private ExternalClient client;

    @Mocked
    private CmaAuthClient cmaAuthClient;

    @Mocked
    private ValueAddedServiceDao valueAddedServiceDao;

    @Test
    public void getScacs() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
        assertEquals(definition.getScacs(), cmaClient.getScacs());
    }

    @Test
    public void processValidationFailure() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        new Expectations() {{
            inttraValueAddedServiceRequestValidator.validate(inttraValueAddedServiceRequest, actor);
            result = new WebApplicationException(ERROR_MESSAGE);
        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processRequestMapperFailure() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new WebApplicationException(ERROR_MESSAGE);
        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processAuthFailure() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new CmaValueAddedServiceRequest();
            cmaAuthClient.sendRequest();
            result = new WebApplicationException(ERROR_MESSAGE);
        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processNullAuth() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new CmaValueAddedServiceRequest();
            cmaAuthClient.sendRequest();
            result = null;
        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals("Could not retrieve CMA Auth token", e.getMessage());
        }
    }

    @Test
    public void processEmptyAuth() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccess_token("");
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new CmaValueAddedServiceRequest();
            cmaAuthClient.sendRequest();
            result = authResponse;
        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals("Could not retrieve CMA Auth token", e.getMessage());
        }
    }

    @Test
    public void processFailedCmaValueAddedServiceRequest() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccess_token("token");
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new CmaValueAddedServiceRequest();
            cmaAuthClient.sendRequest();
            result = authResponse;
            client.makeApiCall(definition.getMethod(),
                    definition.getUri(),
                    definition.getRetries(),
                    (MultivaluedMap<String, Object>)any,
                    null,
                    (Function)any);
            result = new WebApplicationException(ERROR_MESSAGE);
        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processFailedCmaResponseMapperFailure() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccess_token("token");
        CmaValueAddedServiceResponse cmaValueAddedServiceResponse = new CmaValueAddedServiceResponse();
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new CmaValueAddedServiceRequest();
            cmaAuthClient.sendRequest();
            result = authResponse;
            client.makeApiCall(definition.getMethod(),
                    definition.getUri(),
                    definition.getRetries(),
                    (MultivaluedMap<String, Object>)any,
                    null,
                    (Function)any);
            result = cmaValueAddedServiceResponse;
            responseMapper.mapResponse(inttraValueAddedServiceRequest.getScacCode(), anyString, cmaValueAddedServiceResponse);
            result = new WebApplicationException(ERROR_MESSAGE);

        }};
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processValid() {
        ExternalValueAddedServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccess_token("token");
        CmaValueAddedServiceResponse cmaValueAddedServiceResponse = new CmaValueAddedServiceResponse();
        ValueAddedServiceResponse inttraValueAddedServiceResponse = new ValueAddedServiceResponse();
        new Expectations() {{
            requestMapper.mapRequest(inttraValueAddedServiceRequest);
            result = new CmaValueAddedServiceRequest();
            cmaAuthClient.sendRequest();
            result = authResponse;
            client.makeApiCall(definition.getMethod(),
                    definition.getUri(),
                    definition.getRetries(),
                    (MultivaluedMap<String, Object>)any,
                    null,
                    (Function)any);
            result = cmaValueAddedServiceResponse;
            responseMapper.mapResponse(inttraValueAddedServiceRequest.getScacCode(), anyString, cmaValueAddedServiceResponse);
            result = inttraValueAddedServiceResponse;

        }};
        CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
        ValueAddedServiceResponse actualInttraResponse = cmaClient.process(inttraValueAddedServiceRequest, actor);
        assertEquals(inttraValueAddedServiceResponse, actualInttraResponse);
    }
}