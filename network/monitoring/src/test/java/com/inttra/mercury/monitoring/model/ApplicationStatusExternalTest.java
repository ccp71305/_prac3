package com.inttra.mercury.monitoring.model;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ApplicationStatusExternalTest {

    @Test
    public void testFromApplicationStatus_withValidList() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        ApplicationStatus status1 = ApplicationStatus.builder()
                .id(1)
                .applicationName("Service1")
                .status("UP")
                .statusDate(now)
                .active(true)
                .display(true)
                .createdBy("admin")
                .build();

        ApplicationStatus status2 = ApplicationStatus.builder()
                .id(2)
                .applicationName("Service2")
                .status("DOWN")
                .statusDate(now.minusHours(1))
                .active(true)
                .display(true)
                .createdBy("admin")
                .build();

        List<ApplicationStatus> applicationStatusList = Arrays.asList(status1, status2);

        // When
        List<ApplicationStatusExternal> result = ApplicationStatusExternal.fromApplicationStatus(applicationStatusList);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        ApplicationStatusExternal external1 = result.get(0);
        assertEquals("Service1", external1.getApplicationName());
        assertEquals("UP", external1.getStatus());
        assertEquals(now, external1.getStatusDate());

        ApplicationStatusExternal external2 = result.get(1);
        assertEquals("Service2", external2.getApplicationName());
        assertEquals("DOWN", external2.getStatus());
        assertEquals(now.minusHours(1), external2.getStatusDate());
    }

    @Test
    public void testFromApplicationStatus_withEmptyList() {
        // Given
        List<ApplicationStatus> applicationStatusList = Collections.emptyList();

        // When
        List<ApplicationStatusExternal> result = ApplicationStatusExternal.fromApplicationStatus(applicationStatusList);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFromApplicationStatus_withNullList() {
        // Given
        List<ApplicationStatus> applicationStatusList = null;

        // When
        List<ApplicationStatusExternal> result = ApplicationStatusExternal.fromApplicationStatus(applicationStatusList);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testBuilder() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        ApplicationStatusExternal external = ApplicationStatusExternal.builder()
                .applicationName("TestService")
                .status("RUNNING")
                .statusDate(now)
                .build();

        // Then
        assertNotNull(external);
        assertEquals("TestService", external.getApplicationName());
        assertEquals("RUNNING", external.getStatus());
        assertEquals(now, external.getStatusDate());
    }

    @Test
    public void testNoArgsConstructor() {
        // When
        ApplicationStatusExternal external = new ApplicationStatusExternal();

        // Then
        assertNotNull(external);
        assertNull(external.getApplicationName());
        assertNull(external.getStatus());
        assertNull(external.getStatusDate());
    }

    @Test
    public void testAllArgsConstructor() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        ApplicationStatusExternal external = new ApplicationStatusExternal("TestService", "UP", now);

        // Then
        assertNotNull(external);
        assertEquals("TestService", external.getApplicationName());
        assertEquals("UP", external.getStatus());
        assertEquals(now, external.getStatusDate());
    }

    @Test
    public void testGettersAndSetters() {
        // Given
        ApplicationStatusExternal external = new ApplicationStatusExternal();
        LocalDateTime now = LocalDateTime.now();

        // When
        external.setApplicationName("MyService");
        external.setStatus("HEALTHY");
        external.setStatusDate(now);

        // Then
        assertEquals("MyService", external.getApplicationName());
        assertEquals("HEALTHY", external.getStatus());
        assertEquals(now, external.getStatusDate());
    }
}
