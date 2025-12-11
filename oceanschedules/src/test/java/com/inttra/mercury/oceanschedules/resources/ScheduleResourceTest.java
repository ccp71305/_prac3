package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.service.ScheduleSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the ScheduleResource class
 * 
 */
@ExtendWith(MockitoExtension.class)
public class ScheduleResourceTest {
    
    private ScheduleResource scheduleResource;

    @Mock
    private ScheduleSearchService scheduleSearchService;

    @Mock
    private UriInfo uriInfo;

    @Mock
    private SecurityContext securityContext;

    @BeforeEach
    public void setUp() {
        scheduleResource = new ScheduleResource(scheduleSearchService);
        // Stub uriInfo.getQueryParameters() to return empty map by default
        lenient().when(uriInfo.getQueryParameters()).thenReturn(new jakarta.ws.rs.core.MultivaluedHashMap<>());
    }
    
    /**
     * Test empty response from scheduleSearchService
     */
    @Test
    public void testGetSchedulesEmptyResponse() {
        when(scheduleSearchService.getSchedules(any(MultivaluedMap.class)))
            .thenReturn(Collections.emptyList());

        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, securityContext);
        assertEquals(200, scheduleResponse.getStatus(), "Expected 200 on successful response");
        List<InttraSchedule> schedules = (List<InttraSchedule>)scheduleResponse.getEntity();
        assertEquals(0, schedules.size(), "Expected No results");
    }

    /**
     * Test Exception from scheduleSearchService
     */
    @Test
    public void testExceptionFromGetSchedules() {
        int errorCode = 999999999;
        String errorMessage = "mocked error";
        when(scheduleSearchService.getSchedules(any(MultivaluedMap.class)))
            .thenThrow(new MercuryUuidException(errorCode, errorMessage));

        assertThrows(MercuryUuidException.class, () -> {
            scheduleResource.getSchedules(uriInfo, securityContext);
        });
    }


    /**
     * Test of valid return value from getSchedules method
     */
    @Test
    public void testGetSchedulesSuccessResponseCode() {
        when(scheduleSearchService.getSchedules(any(MultivaluedMap.class)))
            .thenReturn(Arrays.asList(new InttraSchedule(), new InttraSchedule()));

        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, securityContext);
        assertEquals(200, scheduleResponse.getStatus(), "Expected 200 on successful response");
        List<InttraSchedule> schedules = (List<InttraSchedule>)scheduleResponse.getEntity();
        assertEquals(2, schedules.size(), "Expected two results");
    }

    /**
     * Test of missing required query parameter
     */
    @Test
    public void invalidQueryParameter() {
        when(scheduleSearchService.getSchedules(any(MultivaluedMap.class)))
            .thenThrow(new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM));

        assertThrows(MercuryUuidException.class, () -> {
            scheduleResource.getSchedules(uriInfo, securityContext);
        });
    }
}
