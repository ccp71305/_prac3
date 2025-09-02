package com.inttra.mercury.externalservice.eori.service;

import com.inttra.mercury.externalservice.eori.model.EORIValidation;
import com.inttra.mercury.externalservice.eori.model.EoriResponse;
import com.inttra.mercury.externalservice.eori.model.EoriValidationResult;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.persistance.EORIValidationResultDao;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EORIValidationServiceTest {
    @Mock
    private EORIValidation eoriValidationPort;
    @Mock
    private EORIValidationResultDao eoriValidationResultDao;
    @Mock
    private ExternalServiceConfiguration config;

    @InjectMocks
    private EORIValidationService service;

    @BeforeEach
    void setup() {
        when(config.getEoriCacheExpirationMinutes()).thenReturn(10); // Ensure cache expiration is positive
        service = new EORIValidationService(eoriValidationPort, eoriValidationResultDao, config);
    }

    @Test
    void testAllEorisCached() {
        List<String> input = Arrays.asList("EORI1", "EORI2");
        EORIDetails cached1 = EORIDetails.builder().eoriNumber("EORI1").valid(true).expirationDate(LocalDateTime.now().plusMinutes(5)).build();
        EORIDetails cached2 = EORIDetails.builder().eoriNumber("EORI2").valid(true).expirationDate(LocalDateTime.now().plusMinutes(5)).build();
        when(eoriValidationResultDao.findByEoriNumbers(anyList())).thenReturn(Arrays.asList(cached1, cached2));
        List<EORIDetails> result = service.validateEORIList(input);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(EORIDetails::isValid));
        verifyNoInteractions(eoriValidationPort);
    }

    @Test
    void testAllEorisNeedValidation_AllValid() {
        List<String> input = Arrays.asList("EORI1", "EORI2");
        when(eoriValidationResultDao.findByEoriNumbers(anyList())).thenReturn(Collections.emptyList());
        EoriResponse resp1 = new EoriResponse();
        resp1.setEori("EORI1");
        resp1.setStatus(0);
        resp1.setStatusDescr("Valid");
        EoriResponse resp2 = new EoriResponse();
        resp2.setEori("EORI2");
        resp2.setStatus(0);
        resp2.setStatusDescr("Valid");
        EoriValidationResult soapResult = new EoriValidationResult();
        soapResult.getResult().addAll(Arrays.asList(resp1, resp2));
        when(eoriValidationPort.validateEORI(anyList())).thenReturn(soapResult);
        List<EORIDetails> result = service.validateEORIList(input);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(EORIDetails::isValid));
        verify(eoriValidationResultDao, times(2)).upsert(any(EORIDetails.class));
    }

    @Test
    void testSomeEorisValidSomeInvalid() {
        List<String> input = Arrays.asList("EORI1", "EORI2");
        when(eoriValidationResultDao.findByEoriNumbers(anyList())).thenReturn(Collections.emptyList());
        EoriResponse resp1 = new EoriResponse();
        resp1.setEori("EORI1");
        resp1.setStatus(0);
        resp1.setStatusDescr("Valid");
        EoriResponse resp2 = new EoriResponse();
        resp2.setEori("EORI2");
        resp2.setStatus(1);
        resp2.setStatusDescr("Invalid");
        EoriValidationResult soapResult = new EoriValidationResult();
        soapResult.getResult().addAll(Arrays.asList(resp1, resp2));
        when(eoriValidationPort.validateEORI(anyList())).thenReturn(soapResult);
        List<EORIDetails> result = service.validateEORIList(input);
        assertEquals(2, result.size());
        EORIDetails eori1 = result.stream().filter(e -> "EORI1".equals(e.getEoriNumber())).findFirst().orElse(null);
        EORIDetails eori2 = result.stream().filter(e -> "EORI2".equals(e.getEoriNumber())).findFirst().orElse(null);
        assertNotNull(eori1);
        assertNotNull(eori2);
        assertTrue(eori1.isValid());
        assertFalse(eori2.isValid());
        verify(eoriValidationResultDao, times(2)).upsert(any(EORIDetails.class));
    }

//    @Test
//    void testBatchExceptionFallbackToSingle() {
//        List<String> input = Arrays.asList("EORI1", "EORI2");
//        when(eoriValidationResultDao.findByEoriNumbers(anyList())).thenReturn(Collections.emptyList());
//        when(eoriValidationPort.validateEORI(anyList())).thenThrow(new RuntimeException("Batch error"));
//        // EORI1: valid, EORI2: invalid
//        EoriResponse resp1 = new EoriResponse();
//        resp1.setEori("EORI1");
//        resp1.setStatus(0);
//        resp1.setStatusDescr("Valid");
//        EoriValidationResult singleResult1 = new EoriValidationResult();
//        singleResult1.getResult().add(resp1);
//        EoriResponse resp2 = new EoriResponse();
//        resp2.setEori("EORI2");
//        resp2.setStatus(1);
//        resp2.setStatusDescr("Invalid");
//        EoriValidationResult singleResult2 = new EoriValidationResult();
//        singleResult2.getResult().add(resp2);
//        when(eoriValidationPort.validateEORI(Collections.singletonList("EORI1"))).thenReturn(singleResult1);
//        when(eoriValidationPort.validateEORI(Collections.singletonList("EORI2"))).thenReturn(singleResult2);
//        List<EORIDetails> result = service.validateEORIList(input);
//        assertEquals(2, result.size());
//        EORIDetails eori1 = result.stream().filter(e -> "EORI1".equals(e.getEoriNumber())).findFirst().orElse(null);
//        EORIDetails eori2 = result.stream().filter(e -> "EORI2".equals(e.getEoriNumber())).findFirst().orElse(null);
//        assertNotNull(eori1);
//        assertNotNull(eori2);
//        assertTrue(eori1.isValid());
//        assertFalse(eori2.isValid());
//        verify(eoriValidationResultDao, times(2)).upsert(any(EORIDetails.class));
//    }
//
//    @Test
//    void testBatchAndSingleException() {
//        List<String> input = Arrays.asList("EORI1", "EORI2");
//        when(eoriValidationResultDao.findByEoriNumbers(anyList())).thenReturn(Collections.emptyList());
//        // Batch call throws generic exception
//        when(eoriValidationPort.validateEORI(anyList())).thenThrow(new RuntimeException("Batch error"));
//        // Single call: EORI1 fails, EORI2 succeeds
//        when(eoriValidationPort.validateEORI(Collections.singletonList("EORI1")))
//                .thenThrow(new RuntimeException("Single error for EORI1"));
//        EoriResponse resp2 = new EoriResponse();
//        resp2.setEori("EORI2");
//        resp2.setStatus(0);
//        resp2.setStatusDescr("Valid");
//        EoriValidationResult singleResult2 = new EoriValidationResult();
//        singleResult2.getResult().add(resp2);
//        when(eoriValidationPort.validateEORI(Collections.singletonList("EORI2")))
//                .thenReturn(singleResult2);
//
//        List<EORIDetails> result = service.validateEORIList(input);
//        assertEquals(2, result.size());
//        EORIDetails eori1 = result.stream().filter(e -> "EORI1".equals(e.getEoriNumber())).findFirst().orElse(null);
//        EORIDetails eori2 = result.stream().filter(e -> "EORI2".equals(e.getEoriNumber())).findFirst().orElse(null);
//        assertNotNull(eori1);
//        assertNotNull(eori2);
//        assertFalse(eori1.isValid());
//        assertTrue(eori1.getErrorMessage().contains("Single error for EORI1"));
//        assertFalse(eori1.isSourceAvailable());
//        assertTrue(eori2.isValid());
//        assertTrue(eori2.isSourceAvailable());
//    }

    @Test
    void testEmptyInputList() {
        List<EORIDetails> result = service.validateEORIList(Collections.emptyList());
        assertTrue(result.isEmpty());
        verifyNoInteractions(eoriValidationPort);
        verifyNoInteractions(eoriValidationResultDao);
    }

    @Test
    void testNullInputList() {
        List<EORIDetails> result = service.validateEORIList(null);
        assertTrue(result.isEmpty());
        verifyNoInteractions(eoriValidationPort);
        verifyNoInteractions(eoriValidationResultDao);
    }
}
