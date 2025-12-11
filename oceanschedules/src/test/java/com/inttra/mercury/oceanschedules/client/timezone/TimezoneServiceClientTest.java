package com.inttra.mercury.oceanschedules.client.timezone;

import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.timezone.auth.TimezoneAuthClient;
import com.inttra.mercury.oceanschedules.client.timezone.auth.model.Token;
import com.inttra.mercury.oceanschedules.client.timezone.model.Result;
import com.inttra.mercury.oceanschedules.client.timezone.model.TimezoneResponseModel;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.TimezoneServiceDefinition;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimezoneServiceClientTest {

    @Mock
    private Client client;

    @Mock
    private TimezoneAuthClient timezoneAuthClient;

    @Mock
    private OceanSchedulesConfig osConfig;

    @Mock
    private NetworkServiceClient networkServiceClient;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder invocationBuilder;

    @Mock
    private Response response;

    private TimezoneServiceClient timezoneServiceClient;
    private TimezoneServiceDefinition timezoneServiceDefinition;

    @BeforeEach
    void setUp() {
        timezoneServiceDefinition = new TimezoneServiceDefinition();
        timezoneServiceDefinition.setUri("http://timezone-service.com/api");
        timezoneServiceDefinition.setTid("test-tid");
        timezoneServiceDefinition.setClientId("test-client-id");
        timezoneServiceDefinition.setClientSecret("test-secret");

        when(osConfig.getTimezoneServiceDefinitions()).thenReturn(timezoneServiceDefinition);
        
        timezoneServiceClient = new TimezoneServiceClient(client, timezoneAuthClient, osConfig, networkServiceClient);
    }

    private void setupSuccessfulMockChain(Token token, TimezoneResponseModel responseModel) {
        when(timezoneAuthClient.getToken()).thenReturn(token);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("tId"), any())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("place"), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.headers(any())).thenReturn(invocationBuilder);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(TimezoneResponseModel.class)).thenReturn(responseModel);
        when(webTarget.getUri()).thenReturn(URI.create("http://timezone-service.com/api"));
        when(response.toString()).thenReturn("HTTP 200 OK");
    }

    @Test
    void testGetTimezoneByUnLocode_Success() {
        String unLocationCode = "USNYC";
        Token token = createToken();
        Result expectedResult = createResult(unLocationCode);
        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        List<Result> results = new ArrayList<>();
        results.add(expectedResult);
        responseModel.setResult(results);

        setupSuccessfulMockChain(token, responseModel);

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertTrue(result.isPresent());
        assertEquals("USNYC", result.get().getPlace());
        assertEquals("America/New_York", result.get().getTimezoneName());
        verify(timezoneAuthClient).getToken();
    }

    @Test
    void testGetTimezoneByUnLocode_EmptyResult() {
        String unLocationCode = "INVALID";
        Token token = createToken();
        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        responseModel.setResult(Collections.emptyList());

        setupSuccessfulMockChain(token, responseModel);

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertFalse(result.isPresent());
        verify(timezoneAuthClient).getToken();
    }

    @Test
    void testGetTimezoneByUnLocode_NullResponse() {
        String unLocationCode = "USNYC";
        Token token = createToken();

        setupSuccessfulMockChain(token, null);

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetTimezoneByUnLocode_NonSuccessStatus() {
        String unLocationCode = "USNYC";
        Token token = createToken();

        when(timezoneAuthClient.getToken()).thenReturn(token);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("tId"), any())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("place"), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.headers(any())).thenReturn(invocationBuilder);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(500);
        when(webTarget.getUri()).thenReturn(URI.create("http://timezone-service.com/api"));
        when(response.toString()).thenReturn("HTTP 500 Internal Server Error");

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertFalse(result.isPresent());
        verify(timezoneAuthClient, times(2)).getToken(); // Should retry
    }

    @Test
    void testGetTimezoneByUnLocode_ExceptionThrown() {
        String unLocationCode = "USNYC";
        Token token = createToken();

        when(timezoneAuthClient.getToken()).thenReturn(token);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("tId"), any())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("place"), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.headers(any())).thenReturn(invocationBuilder);
        when(invocationBuilder.get()).thenThrow(new RuntimeException("Connection error"));

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetTimezoneByUnLocode_CachedResult() {
        String unLocationCode = "USLAX";
        Token token = createToken();
        Result expectedResult = createResult(unLocationCode);
        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        List<Result> results = new ArrayList<>();
        results.add(expectedResult);
        responseModel.setResult(results);

        setupSuccessfulMockChain(token, responseModel);

        // First call
        Optional<Result> result1 = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);
        // Second call should use cache
        Optional<Result> result2 = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(result1.get().getPlace(), result2.get().getPlace());
        // Verify token is only called once due to caching
        verify(timezoneAuthClient, times(1)).getToken();
    }

    @Test
    void testGetTimezoneByUnLocode_WithCompleteResult() {
        String unLocationCode = "GBLON";
        Token token = createToken();
        Result expectedResult = new Result();
        expectedResult.setCountryCode("GB");
        expectedResult.setStateCode("ENG");
        expectedResult.setPlace(unLocationCode);
        expectedResult.setTimezoneName("Europe/London");
        expectedResult.setJavaTimezoneID("Europe/London");
        expectedResult.setLatitudeAndLongitude("51.5074,-0.1278");
        expectedResult.setStatusDescription("Success");
        expectedResult.setStatus("200");
        expectedResult.setPlaceType("City");
        expectedResult.setTimeZoneOffset("+00:00");
        expectedResult.setDaylightSavingOffset("+01:00");

        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        List<Result> results = new ArrayList<>();
        results.add(expectedResult);
        responseModel.setResult(results);

        setupSuccessfulMockChain(token, responseModel);

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertTrue(result.isPresent());
        assertEquals("GB", result.get().getCountryCode());
        assertEquals("ENG", result.get().getStateCode());
        assertEquals("Europe/London", result.get().getTimezoneName());
        assertEquals("Europe/London", result.get().getJavaTimezoneID());
        assertEquals("+00:00", result.get().getTimeZoneOffset());
        assertEquals("+01:00", result.get().getDaylightSavingOffset());
    }

    @Test
    void testGetTimezoneByUnLocode_MultipleResults() {
        String unLocationCode = "USNYC";
        Token token = createToken();
        Result result1 = createResult(unLocationCode);
        Result result2 = createResult("USNYK");

        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        List<Result> results = new ArrayList<>();
        results.add(result1);
        results.add(result2);
        responseModel.setResult(results);

        setupSuccessfulMockChain(token, responseModel);

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertTrue(result.isPresent());
        // Should return first result
        assertEquals("USNYC", result.get().getPlace());
    }

    @Test
    void testGetTimezoneByUnLocode_NullResultInList() {
        String unLocationCode = "USNYC";
        Token token = createToken();

        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        List<Result> results = new ArrayList<>();
        results.add(null);
        responseModel.setResult(results);

        setupSuccessfulMockChain(token, responseModel);

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetTimezoneByUnLocode_RetryOnFailure() {
        String unLocationCode = "USNYC";
        Token token = createToken();
        Result expectedResult = createResult(unLocationCode);
        TimezoneResponseModel responseModel = new TimezoneResponseModel();
        List<Result> results = new ArrayList<>();
        results.add(expectedResult);
        responseModel.setResult(results);

        when(timezoneAuthClient.getToken()).thenReturn(token);
        when(client.target(anyString())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("tId"), any())).thenReturn(webTarget);
        when(webTarget.queryParam(eq("place"), any())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.headers(any())).thenReturn(invocationBuilder);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus())
                .thenReturn(500) // First attempt fails
                .thenReturn(200); // Second attempt succeeds
        when(response.readEntity(TimezoneResponseModel.class)).thenReturn(responseModel);
        when(webTarget.getUri()).thenReturn(URI.create("http://timezone-service.com/api"));
        when(response.toString()).thenReturn("HTTP 200 OK");

        Optional<Result> result = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);

        assertTrue(result.isPresent());
        assertEquals("USNYC", result.get().getPlace());
        verify(timezoneAuthClient, times(2)).getToken();
    }

    private Token createToken() {
        Token token = new Token();
        token.setAccessToken("test-access-token");
        token.setTokenType("Bearer");
        token.setExpiresIn(3600);
        return token;
    }

    private Result createResult(String unLocationCode) {
        Result result = new Result();
        result.setCountryCode("US");
        result.setStateCode("NY");
        result.setPlace(unLocationCode);
        result.setTimezoneName("America/New_York");
        result.setJavaTimezoneID("America/New_York");
        result.setLatitudeAndLongitude("40.7128,-74.0060");
        result.setStatusDescription("Success");
        result.setStatus("200");
        result.setPlaceType("City");
        result.setTimeZoneOffset("-05:00");
        result.setDaylightSavingOffset("-04:00");
        return result;
    }
}
