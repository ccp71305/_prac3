package com.inttra.mercury.monitoring.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.monitoring.model.ApplicationStatus;
import com.inttra.mercury.monitoring.model.ApplicationStatusExternal;
import com.inttra.mercury.monitoring.service.StatusService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusResourceTest {

    private static final StatusService statusService = mock(StatusService.class);
    private static final SecurityContext securityContext = mock(SecurityContext.class);
    private static final InttraPrincipal principal = new InttraPrincipal();

    public static final StatusResource statusResource = new StatusResource(statusService);

    public static List<ApplicationStatus> statusList;
    public static ApplicationStatus status;

    @Before
    public void setup() {
        principal.setCompanyId(1000);
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        status = ApplicationStatus.builder().build();
        status.setId(1);
        status.setApplicationName("Booking");
        status.setStatus("RUNNING");
        status.setActive(true);
        status.setDisplay(true);
        status.setStatusDate(LocalDateTime.now());

        statusList = Collections.singletonList(status);

    }

    @Test
    public void testGetApplicationStatusById() {
        ApplicationStatus bookingUIStatus = ApplicationStatus.builder().build();
        bookingUIStatus.setId(2);
        bookingUIStatus.setApplicationName("Booking-UI");
        bookingUIStatus.setStatus("RUNNING");
        bookingUIStatus.setActive(true);
        bookingUIStatus.setDisplay(true);
        bookingUIStatus.setStatusDate(LocalDateTime.now());

        when(statusService.getApplicationStatusByID(2)).thenReturn(bookingUIStatus);

        ApplicationStatus result = statusResource.getApplicationStatus(securityContext, 2);

        assertNotNull(result);
        assertEquals("Booking-UI", result.getApplicationName());
        verify(statusService).getApplicationStatusByID(2);
    }

    @Test
    public void testAddApplicationStatus() {
        when(statusService.insertApplicationStatus(status, principal)).thenReturn(status);

        ApplicationStatus result = statusResource.addApplicationStatus(securityContext, status);

        assertNotNull(result);
        assertEquals("Booking", result.getApplicationName());
        assertEquals("RUNNING", result.getStatus());
        assertTrue(result.getActive());
        assertTrue(result.getDisplay());

        verify(statusService).insertApplicationStatus(status, principal);
    }


    @Test
    public void testGetActiveApplicationStatus() {
        ApplicationStatus status1 = ApplicationStatus.builder()
                .id(1)
                .applicationName("Booking")
                .status("UP")
                .statusDate(LocalDateTime.now())
                .active(true)
                .display(true)
                .build();

        ApplicationStatus status2 = ApplicationStatus.builder()
                .id(2)
                .applicationName("Shipment")
                .status("RUNNING")
                .statusDate(LocalDateTime.now())
                .active(true)
                .display(true)
                .build();

        List<ApplicationStatus> activeStatuses = Arrays.asList(status1, status2);

        when(statusService.getApplicationStatus(null, null, true, true)).thenReturn(activeStatuses);

        List<ApplicationStatusExternal> result = statusResource.getActiveApplicationStatus();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Booking", result.get(0).getApplicationName());
        assertEquals("UP", result.get(0).getStatus());
        assertEquals("Shipment", result.get(1).getApplicationName());
        assertEquals("RUNNING", result.get(1).getStatus());

        verify(statusService).getApplicationStatus(null, null, true, true);
    }

    

    @Test
    public void testGetApplicationStatusWithFilters() {

        when(statusService.getApplicationStatus("Booking", "RUNNING", true, true)).thenReturn(statusList);

        List<ApplicationStatus> result = statusResource.getApplicationStatus(
                securityContext, "Booking", "RUNNING", true, true);

        assertEquals(1, result.size() );
        assertEquals("Booking", result.get(0).getApplicationName() );
        assertEquals("RUNNING", result.get(0).getStatus() );
        assertEquals(true, result.get(0).getActive() );
        assertEquals(true, result.get(0).getDisplay() );

        verify(statusService).getApplicationStatus("Booking", "RUNNING", true, true);
    }


    @Test
    public void testUpdateApplicationStatusValidCompanyAndMatchingId() {
        when(statusService.updateApplicationStatus(status, principal)).thenReturn(status);

        ApplicationStatus result = statusResource.updateApplicationStatus(securityContext, 1, status);

        assertNotNull(result);
        assertEquals("Booking", result.getApplicationName());
        verify(statusService).updateApplicationStatus(status, principal);
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateApplicationStatusIdMismatchThrowsBadRequest() {
        status.setId(2); // mismatch

        statusResource.updateApplicationStatus(securityContext, 1, status);
    }

    @Test
    public void testDeleteApplicationStatusValidCompany() {
        when(statusService.getApplicationStatusByID(1)).thenReturn(status);
        doNothing().when(statusService).deleteApplicationStatus(1);

        statusResource.deleteApplicationStatus(securityContext, 1);

        verify(statusService).getApplicationStatusByID(1);
        verify(statusService).deleteApplicationStatus(1);
    }

    @Test(expected = WebApplicationException.class)
    public void testDeleteApplicationStatusInvalidCompanyThrowsUnauthorized() {
        principal.setCompanyId(999); // unauthorized
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        statusResource.deleteApplicationStatus(securityContext, 1);
    }
}