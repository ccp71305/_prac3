package com.inttra.mercury.externalservice.eori.service;

import com.inttra.mercury.externalservice.eori.model.EORIValidation;
import com.inttra.mercury.externalservice.eori.model.EoriResponse;
import com.inttra.mercury.externalservice.eori.model.EoriValidationResult;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.persistance.EORIValidationResultDao;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.ws.soap.SOAPFaultException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.xml.namespace.QName;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

public class EORIValidationServiceTest {
    @Mock
    private EORIValidation eoriValidation;
    @Mock
    private EORIValidationResultDao eoriValidationResultDao;
    @Mock
    private ExternalServiceConfiguration config;

    private EORIValidationService service;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        when(config.getConnectTimeoutMs()).thenReturn(1000);
        when(config.getRequestTimeoutMs()).thenReturn(2000);
        when(config.getEoriCacheExpirationMinutes()).thenReturn(10);
        service = new EORIValidationService(eoriValidation, eoriValidationResultDao, config);
    }

    @Test
    public void testValidateEORIList_AllCached() {
        Set<String> eoriSet = new HashSet<>(Arrays.asList("EORI1", "EORI2"));
        Set<EORIDetails> cached = new HashSet<>(Arrays.asList(
                EORIDetails.builder().eoriNumber("EORI1").valid(true).message("ok").build(),
                EORIDetails.builder().eoriNumber("EORI2").valid(false).message("fail").build()
        ));
        when(eoriValidationResultDao.findByEoriNumbers(eoriSet)).thenReturn(cached);
        Set<EORIDetails> result = service.validateEORIList(eoriSet);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI1") && r.isValid()));
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI2") && !r.isValid()));
        verifyNoMoreInteractions(eoriValidation);
    }

    @Test
    public void testValidateEORIList_SomeCachedSomeToValidate() {
        // Arrange
        Set<String> eoriSet = new HashSet<>(Arrays.asList("EORI1", "EORI2", "EORI3"));
        EORIDetails cachedDetail = buildEoriDetails("EORI1", true, "valid");
        Set<EORIDetails> cached = new HashSet<>(Collections.singletonList(cachedDetail));
        when(eoriValidationResultDao.findByEoriNumbers(eoriSet)).thenReturn(cached);

        EoriValidationResult soapResult = new EoriValidationResult();
        EoriResponse resp2 = buildEoriResponse("EORI2", 0, "valid");
        EoriResponse resp3 = buildEoriResponse("EORI3", 1, "not valid");
        soapResult.getResult().addAll(Arrays.asList(resp3, resp2));
        when(eoriValidation.validateEORI(any())).thenReturn(soapResult);

        // Act
        Set<EORIDetails> result = service.validateEORIList(eoriSet);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI1") && r.isValid() && r.getMessage().equals("valid")));
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI2") && r.isValid() && r.getMessage().equals("valid")));
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI3") && !r.isValid() && r.getMessage().equals("not valid")));
        verify(eoriValidationResultDao, times(1)).findByEoriNumbers(eoriSet);
        verify(eoriValidation, times(1)).validateEORI(any());
    }

    @Test
    public void testValidateEORIList_SOAPFaultExceptionFallback() throws Exception {
        Set<String> eoriSet = new HashSet<>(Arrays.asList("EORI1", "EORI2"));
        when(eoriValidationResultDao.findByEoriNumbers(eoriSet)).thenReturn(Collections.emptySet());
        // Create a real SOAPFault for the exception
        SOAPFactory factory = SOAPFactory.newInstance();
        SOAPFault fault = factory.createFault("Test SOAP Fault", new QName("http://schemas.xmlsoap.org/soap/envelope/", "Server"));
        when(eoriValidation.validateEORI(any())).thenThrow(new SOAPFaultException(fault));
        Set<EORIDetails> result = service.validateEORIList(eoriSet);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.getMessage().startsWith("SOAP Fault")));
    }

    @Test
    public void testValidateEORIList_GenericException() {
        Set<String> eoriSet = new HashSet<>(Arrays.asList("EORI1", "EORI2"));
        when(eoriValidationResultDao.findByEoriNumbers(eoriSet)).thenReturn(Collections.emptySet());
        when(eoriValidation.validateEORI(any())).thenThrow(new RuntimeException("Service down"));
        Set<EORIDetails> result = service.validateEORIList(eoriSet);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.getMessage().contains("Service down")));
        assertTrue(result.stream().allMatch(r -> !r.isValid()));
    }

    @Test
    public void testValidateEORIList_SOAPFaultExceptionPartialSuccess() throws Exception {
        Set<String> eoriSet = new HashSet<>(Arrays.asList("EORI1", "EORI2"));
        when(eoriValidationResultDao.findByEoriNumbers(eoriSet)).thenReturn(Collections.emptySet());
        // Batch call throws SOAPFaultException to trigger fallback
        SOAPFactory factory = SOAPFactory.newInstance();
        SOAPFault fault = factory.createFault("Batch SOAP Fault", new QName("http://schemas.xmlsoap.org/soap/envelope/", "Server"));
        when(eoriValidation.validateEORI(any())).thenThrow(new SOAPFaultException(fault))
            // Fallback: first call for EORI1 returns valid, second call for EORI2 throws SOAPFaultException
            .thenAnswer(invocation -> {
                Object arg = invocation.getArgument(0);
                if (arg instanceof List && ((List<?>) arg).contains("EORI1")) {
                    EoriValidationResult soapResult = new EoriValidationResult();
                    EoriResponse resp = buildEoriResponse("EORI1", 0, "valid");
                    soapResult.getResult().add(resp);
                    return soapResult;
                } else {
                    throw new SOAPFaultException(factory.createFault("Individual SOAP Fault", new QName("http://schemas.xmlsoap.org/soap/envelope/", "Server")));
                }
            });
        Set<EORIDetails> result = service.validateEORIList(eoriSet);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI1") && r.isValid() && r.getMessage().equals("valid")));
        assertTrue(result.stream().anyMatch(r -> r.getEoriNumber().equals("EORI2") && !r.isValid() && r.getMessage().startsWith("SOAP Fault")));
    }

//     Helper for EORIDetails
    private EORIDetails buildEoriDetails(String eori, boolean valid, String msg) {
        return EORIDetails.builder().eoriNumber(eori).valid(valid).message(msg).build();
    }
//     Helper for EoriResponse
    private EoriResponse buildEoriResponse(String eori, int status, String statusDescr) {
        EoriResponse resp = new EoriResponse();
        resp.setEori(eori);
        resp.setStatus(status);
        resp.setStatusDescr(statusDescr);
        return resp;
    }
}
