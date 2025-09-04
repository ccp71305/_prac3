package com.inttra.mercury.externalservice.eori.resource;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.service.EORIValidationService;
import jakarta.ws.rs.BadRequestException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class EORIServiceResourceTest {

    @Mock
    private EORIValidationService eoriValidationService;

    @InjectMocks
    private EORIServiceResource eoriServiceResource;

    @Test
    public void testValidateEORIList_Success() {
        Set<String> eoriSet = new HashSet<>(Arrays.asList("EORI1", "EORI2"));
        Set<EORIDetails> mockResults = new HashSet<>(Arrays.asList(
                EORIDetails.builder().eoriNumber("EORI1").valid(true).message("Valid").build(),
                EORIDetails.builder().eoriNumber("EORI2").valid(false).message("Invalid").build()
        ));
        when(eoriValidationService.validateEORIList(anySet())).thenReturn(mockResults);
        Set<EORIDetails> resultSet = eoriServiceResource.validateEORIList(eoriSet);
        assertEquals(2, resultSet.size());
        assertTrue(resultSet.stream().anyMatch(r -> r.getEoriNumber().equals("EORI1") && r.isValid()));
        assertTrue(resultSet.stream().anyMatch(r -> r.getEoriNumber().equals("EORI2") && !r.isValid()));
    }

    @Test(expected = BadRequestException.class)
    public void testValidateEORIList_EmptyInput() {
        Set<String> eoriSet = new HashSet<>();
        eoriServiceResource.validateEORIList(eoriSet);
    }

    @Test(expected = BadRequestException.class)
    public void testValidateEORIList_NullInput() {
        eoriServiceResource.validateEORIList(null);
    }

    @Test
    public void testValidateEORIList_MaxSizeAllowed() {
        Set<String> eoriSet = new HashSet<>();
        for (int i = 1; i <= 95; i++) {
            eoriSet.add("EORI" + i);
        }
        Set<EORIDetails> mockResults = new HashSet<>();
        for (int i = 1; i <= 95; i++) {
            mockResults.add(EORIDetails.builder().eoriNumber("EORI" + i).valid(true).message("Valid").build());
        }
        when(eoriValidationService.validateEORIList(anySet())).thenReturn(mockResults);
        Set<EORIDetails> resultSet = eoriServiceResource.validateEORIList(eoriSet);
        assertEquals(95, resultSet.size());
    }

    @Test(expected = BadRequestException.class)
    public void testValidateEORIList_ExceedsMaxSize() {
        Set<String> eoriSet = new HashSet<>();
        for (int i = 1; i <= 96; i++) {
            eoriSet.add("EORI" + i);
        }
        eoriServiceResource.validateEORIList(eoriSet);
    }
}
