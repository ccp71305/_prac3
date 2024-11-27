package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.mappers.cma.CmaToInttraValuesAddedServiceResponseMapper;
import com.inttra.mercury.vas.mappers.cma.InttraToCmaValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceRequest;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForCma;
import jakarta.ws.rs.WebApplicationException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static com.inttra.mercury.vas.TestUtil.createExternalVasDefinition;
import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class CmaValueAddedServiceClientTest {
    private static final String ERROR_MESSAGE = "Mock error";
    @Mock
    private InttraToCmaValueAddedServiceRequestMapper requestMapper;

    @Mock
    private CmaToInttraValuesAddedServiceResponseMapper responseMapper;

    @Mock
    private InttraValueAddedServiceRequestValidatorForCma inttraValueAddedServiceRequestValidator;

    @Mock
    private ExternalClient client;

    @Mock
    private CmaAuthClient cmaAuthClient;

    @Mock
    private ValueAddedServiceDao valueAddedServiceDao;

    @Before
    public void setup(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getScacs() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
        assertEquals(definition.getScacs(), cmaClient.getScacs());
    }

    @Test
    public void processValidationFailure() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
       Mockito.doThrow(new WebApplicationException(ERROR_MESSAGE)).when(inttraValueAddedServiceRequestValidator).validate(any(), any());
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processRequestMapperFailure() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
       Mockito.when(
            requestMapper.mapRequest(any(), any())).thenThrow(new WebApplicationException(ERROR_MESSAGE));
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processAuthFailure() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        Mockito.when(requestMapper.mapRequest(any(), any())).thenReturn(new CmaValueAddedServiceRequest());
            Mockito.when(cmaAuthClient.getToken()).thenThrow(new WebApplicationException(ERROR_MESSAGE));
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processFailedCmaValueAddedServiceRequest() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
       Mockito.when(requestMapper.mapRequest(inttraValueAddedServiceRequest, actor)).thenReturn(new CmaValueAddedServiceRequest());
            Mockito.when(cmaAuthClient.getToken()).thenReturn("token");
        when(client.makeApiCall(any(),
                any(),
                anyInt(),
                any(),
                any(),
                any())).thenThrow(new WebApplicationException(ERROR_MESSAGE));
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processFailedCmaResponseMapperFailure() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        CmaValueAddedServiceResponse cmaValueAddedServiceResponse = new CmaValueAddedServiceResponse();
       when(requestMapper.mapRequest(inttraValueAddedServiceRequest, actor)).thenReturn(new CmaValueAddedServiceRequest());
            when(cmaAuthClient.getToken()).thenReturn("token");
        when(client.makeApiCall(any(),
                any(),
                anyInt(),
                any(),
                any(),
                any())).thenReturn(cmaValueAddedServiceResponse);
            when(responseMapper.mapResponse(any(), anyString(), any()))
                    .thenThrow(new WebApplicationException(ERROR_MESSAGE));
        try {
            CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
            cmaClient.process(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(ERROR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void processValid() {
        ExternalServiceDefinition definition = createExternalVasDefinition();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("CMDU");
        InttraPrincipal actor = new User();
        CmaValueAddedServiceResponse cmaValueAddedServiceResponse = new CmaValueAddedServiceResponse();
        ValueAddedServiceResponse inttraValueAddedServiceResponse = new ValueAddedServiceResponse();
            when(requestMapper.mapRequest(inttraValueAddedServiceRequest, actor)).thenReturn(new CmaValueAddedServiceRequest());
            when(cmaAuthClient.getToken()).thenReturn("token");
            when(client.makeApiCall(any(),
                    any(),
                    anyInt(),
                    any(),
                    any(),
                    any())).thenReturn(cmaValueAddedServiceResponse);
            when(responseMapper.mapResponse(any(), anyString(), any()))
                    .thenReturn(inttraValueAddedServiceResponse);
        CmaValueAddedServiceClient cmaClient = new CmaValueAddedServiceClient(definition, client, requestMapper, responseMapper, inttraValueAddedServiceRequestValidator, cmaAuthClient, valueAddedServiceDao);
        ValueAddedServiceResponse actualInttraResponse = cmaClient.process(inttraValueAddedServiceRequest, actor);
        assertEquals(inttraValueAddedServiceResponse, actualInttraResponse);
    }
}
