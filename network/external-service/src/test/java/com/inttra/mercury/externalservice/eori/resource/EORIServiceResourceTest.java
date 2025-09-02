package com.inttra.mercury.externalservice.eori.resource;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.service.EORIValidationService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EORIServiceResourceTest {

    @Mock
    private EORIValidationService eoriValidationService;

    @InjectMocks
    private EORIServiceResource resource;

    private EORIDetails validDetail;
    private EORIDetails invalidDetail;

    @BeforeEach
    void setUp() {
        validDetail = EORIDetails.builder()
                .eoriNumber("FR123456789")
                .valid(true)
                .errorMessage(null)
                .build();
        invalidDetail = EORIDetails.builder()
                .eoriNumber("HG1234SAD0")
                .valid(false)
                .errorMessage("Invalid EORI")
                .build();
    }

    @Test
    void testValidateEORIList_AllValid() {
        List<String> input = Arrays.asList("FR123456789");
        when(eoriValidationService.validateEORIList(input)).thenReturn(Collections.singletonList(validDetail));
        Response response = resource.validateEORIList(input);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        List<?> result = (List<?>) response.getEntity();
        assertEquals(1, result.size());
    }

    @Test
    void testValidateEORIList_EmptyList() {
        List<String> input = Collections.emptyList();
        when(eoriValidationService.validateEORIList(input)).thenReturn(Collections.emptyList());
        Response response = resource.validateEORIList(input);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        List<?> result = (List<?>) response.getEntity();
        assertTrue(result.isEmpty());
    }

    @Test
    void testValidateEORIList_PartialFailure() {
        List<String> input = Arrays.asList("FR123456789", "XX000000000");
        when(eoriValidationService.validateEORIList(input)).thenReturn(Arrays.asList(validDetail, invalidDetail));
        Response response = resource.validateEORIList(input);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        List<?> result = (List<?>) response.getEntity();
        assertEquals(2, result.size());
    }

}

