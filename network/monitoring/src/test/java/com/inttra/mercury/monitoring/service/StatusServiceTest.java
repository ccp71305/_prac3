package com.inttra.mercury.monitoring.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.monitoring.model.ApplicationStatus;
import com.inttra.mercury.monitoring.persistence.StatusDao;
import jakarta.ws.rs.WebApplicationException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusServiceTest {

    @Mock
    private StatusDao statusDao;

    @InjectMocks
    private StatusService statusService;

    private InttraPrincipal principal;
    private ApplicationStatus status;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        principal = new InttraPrincipal();
        principal.setCompanyName("Inttra Dev");
        principal.setCompanyId(1000);

        status = ApplicationStatus.builder().build();
        status.setId(1);
        status.setApplicationName("Booking");
        status.setStatus("RUNNING");
        status.setActive(true);
        status.setDisplay(true);
    }

    @Test
    public void testInsertApplicationStatus() {
        when(statusDao.insertApplicationStatus(any())).thenReturn(1);

        ApplicationStatus result = statusService.insertApplicationStatus(status, principal);

        assertNotNull(result.getCreatedDate());
        assertNotNull(result.getLastModifiedDate());
        assertEquals("Booking", result.getApplicationName());
        assertEquals("RUNNING", result.getStatus());
        assertEquals(true, result.getActive());
        assertEquals(true, result.getDisplay());
        assertNotNull(result.getStatusDate());

        verify(statusDao).insertApplicationStatus(result);
    }

    @Test
    public void testGetApplicationStatusWithFilter() {
        ApplicationStatus other = ApplicationStatus.builder().build();
        other.setApplicationName("OtherApp");
        other.setStatus("STOPPED");
        other.setActive(false);
        other.setDisplay(false);

        when(statusDao.getApplicationStatus()).thenReturn(Arrays.asList(status, other));

        List<ApplicationStatus> result = statusService.getApplicationStatus("Booking", "RUNNING", true, true);

        assertEquals(1, result.size());
        assertEquals("Booking", result.get(0).getApplicationName());
        assertEquals("RUNNING", result.get(0).getStatus());
        assertEquals(true, result.get(0).getActive());
        assertEquals(true, result.get(0).getDisplay());
    }

    @Test
    public void testGetApplicationStatusByIDFound() {
        when(statusDao.getApplicationStatusByID(1)).thenReturn(status);

        ApplicationStatus result = statusService.getApplicationStatusByID(1);

        assertEquals("Booking", result.getApplicationName());
    }

    @Test(expected = WebApplicationException.class)
    public void testGetApplicationStatusByIDNotFound() {
        when(statusDao.getApplicationStatusByID(99)).thenReturn(null);

        statusService.getApplicationStatusByID(99);
    }

    @Test
    public void testUpdateApplicationStatusUpdates() {
        ApplicationStatus update = ApplicationStatus.builder().build();
        update.setId(1);
        update.setApplicationName("UpdatedApp");
        update.setStatus("STOPPED");
        update.setActive(false);
        update.setDisplay(false);

        when(statusDao.getApplicationStatusByID(1)).thenReturn(status);

        ApplicationStatus result = statusService.updateApplicationStatus(update, principal);

        assertEquals("UpdatedApp", result.getApplicationName());
        assertEquals("STOPPED", result.getStatus());
        assertFalse(result.getActive());
        assertFalse(result.getDisplay());

        verify(statusDao).updateApplicationStatus(result);
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateApplicationStatusNotFound() {
        ApplicationStatus update = ApplicationStatus.builder().build();
        update.setId(99);

        when(statusDao.getApplicationStatusByID(99)).thenReturn(null);

        statusService.updateApplicationStatus(update, principal);
    }

    @Test
    public void testDeleteApplicationStatus() {
        when(statusDao.deleteApplicationStatus(1)).thenReturn(1);

        statusService.deleteApplicationStatus(1);

        verify(statusDao).deleteApplicationStatus(1);
    }
}