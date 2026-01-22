package com.inttra.mercury.monitoring.persistence;

import com.inttra.mercury.monitoring.model.ApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatusDaoUnitTest {

    @Mock
    private StatusMapper statusMapper;

    private StatusDao uut;

    @BeforeEach
    void setUp() {
        uut = new StatusDao(statusMapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_createsInstanceSuccessfully() {
        assertDoesNotThrow(() -> {
            StatusDao dao = new StatusDao(statusMapper);
            assertNotNull(dao);
        });
    }

    @Test
    void insertApplicationStatus_insertsSuccessfully() {
        ApplicationStatus status = new ApplicationStatus();
        status.setId(1);
        status.setApplicationName("test-app");
        
        when(statusMapper.insertApplicationStatus(any(ApplicationStatus.class))).thenReturn(1);
        
        int result = uut.insertApplicationStatus(status);
        
        assertEquals(1, result);
        verify(statusMapper).insertApplicationStatus(status);
    }

    @Test
    void insertApplicationStatus_returnsZeroWhenNoRowsAffected() {
        ApplicationStatus status = new ApplicationStatus();
        status.setId(1);
        
        when(statusMapper.insertApplicationStatus(any(ApplicationStatus.class))).thenReturn(0);
        
        int result = uut.insertApplicationStatus(status);
        
        assertEquals(0, result);
        verify(statusMapper).insertApplicationStatus(status);
    }

    @Test
    void insertApplicationStatus_handlesNullStatus() {
        // The actual code accesses applicationStatus.getId(), so null will throw NPE
        assertThrows(NullPointerException.class, () -> {
            uut.insertApplicationStatus(null);
        });
    }

    @Test
    void getApplicationStatus_returnsAllStatuses() {
        List<ApplicationStatus> expectedList = new ArrayList<>();
        ApplicationStatus status1 = new ApplicationStatus();
        status1.setId(1);
        ApplicationStatus status2 = new ApplicationStatus();
        status2.setId(2);
        expectedList.add(status1);
        expectedList.add(status2);
        
        when(statusMapper.selectAllApplicationStatus()).thenReturn(expectedList);
        
        List<ApplicationStatus> result = uut.getApplicationStatus();
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedList, result);
        verify(statusMapper).selectAllApplicationStatus();
    }

    @Test
    void getApplicationStatus_returnsEmptyList() {
        when(statusMapper.selectAllApplicationStatus()).thenReturn(Collections.emptyList());
        
        List<ApplicationStatus> result = uut.getApplicationStatus();
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(statusMapper).selectAllApplicationStatus();
    }

    @Test
    void getApplicationStatus_handlesNullReturn() {
        when(statusMapper.selectAllApplicationStatus()).thenReturn(null);
        
        List<ApplicationStatus> result = uut.getApplicationStatus();
        
        assertNull(result);
        verify(statusMapper).selectAllApplicationStatus();
    }

    @Test
    void getApplicationStatusByID_returnsStatusForValidId() {
        ApplicationStatus expectedStatus = new ApplicationStatus();
        expectedStatus.setId(1);
        expectedStatus.setApplicationName("test-app");
        
        when(statusMapper.getApplicationStatusByID(1)).thenReturn(expectedStatus);
        
        ApplicationStatus result = uut.getApplicationStatusByID(1);
        
        assertNotNull(result);
        assertEquals(expectedStatus, result);
        assertEquals(1, result.getId());
        verify(statusMapper).getApplicationStatusByID(1);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100 })
    void getApplicationStatusByID_intBranch(int val) {
        ApplicationStatus status = new ApplicationStatus();
        status.setId(val);
        
        when(statusMapper.getApplicationStatusByID(val)).thenReturn(status);
        
        assertDoesNotThrow(() -> {
            ApplicationStatus result = uut.getApplicationStatusByID(val);
        });
        
        verify(statusMapper).getApplicationStatusByID(val);
    }

    @Test
    void getApplicationStatusByID_returnsNullWhenNotFound() {
        when(statusMapper.getApplicationStatusByID(999)).thenReturn(null);
        
        ApplicationStatus result = uut.getApplicationStatusByID(999);
        
        assertNull(result);
        verify(statusMapper).getApplicationStatusByID(999);
    }

    @Test
    void getApplicationStatusWithFilters_returnsFilteredStatuses() {
        List<ApplicationStatus> expectedList = new ArrayList<>();
        ApplicationStatus status = new ApplicationStatus();
        status.setId(1);
        status.setApplicationName("test-app");
        status.setStatus("ACTIVE");
        expectedList.add(status);
        
        when(statusMapper.getApplicationStatus("test-app", "ACTIVE", true, true)).thenReturn(expectedList);
        
        List<ApplicationStatus> result = uut.getApplicationStatus("test-app", "ACTIVE", true, true);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedList, result);
        verify(statusMapper).getApplicationStatus("test-app", "ACTIVE", true, true);
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null", "app-name" })
    void getApplicationStatusWithFilters_stringBranch(String val) {
        List<ApplicationStatus> emptyList = Collections.emptyList();
        
        when(statusMapper.getApplicationStatus(anyString(), anyString(), anyBoolean(), anyBoolean())).thenReturn(emptyList);
        
        assertDoesNotThrow(() -> {
            List<ApplicationStatus> result = uut.getApplicationStatus(val, "ACTIVE", true, true);
        });
        
        verify(statusMapper).getApplicationStatus(eq(val), anyString(), anyBoolean(), anyBoolean());
    }

    @Test
    void getApplicationStatusWithFilters_handlesNullParameters() {
        List<ApplicationStatus> expectedList = new ArrayList<>();
        
        when(statusMapper.getApplicationStatus(null, null, null, null)).thenReturn(expectedList);
        
        List<ApplicationStatus> result = uut.getApplicationStatus(null, null, null, null);
        
        assertNotNull(result);
        verify(statusMapper).getApplicationStatus(null, null, null, null);
    }

    @Test
    void getApplicationStatusWithFilters_returnsEmptyListWhenNoMatch() {
        when(statusMapper.getApplicationStatus("non-existent", "INACTIVE", false, false)).thenReturn(Collections.emptyList());
        
        List<ApplicationStatus> result = uut.getApplicationStatus("non-existent", "INACTIVE", false, false);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(statusMapper).getApplicationStatus("non-existent", "INACTIVE", false, false);
    }

    @Test
    void updateApplicationStatus_updatesSuccessfully() {
        ApplicationStatus status = new ApplicationStatus();
        status.setId(1);
        status.setApplicationName("updated-app");
        
        when(statusMapper.updateApplicationStatus(any(ApplicationStatus.class))).thenReturn(1);
        
        int result = uut.updateApplicationStatus(status);
        
        assertEquals(1, result);
        verify(statusMapper).updateApplicationStatus(status);
    }

    @Test
    void updateApplicationStatus_returnsZeroWhenNotFound() {
        ApplicationStatus status = new ApplicationStatus();
        status.setId(999);
        
        when(statusMapper.updateApplicationStatus(any(ApplicationStatus.class))).thenReturn(0);
        
        int result = uut.updateApplicationStatus(status);
        
        assertEquals(0, result);
        verify(statusMapper).updateApplicationStatus(status);
    }

    @Test
    void updateApplicationStatus_handlesNullStatus() {
        when(statusMapper.updateApplicationStatus(null)).thenReturn(0);
        
        assertDoesNotThrow(() -> {
            int result = uut.updateApplicationStatus(null);
            assertEquals(0, result);
        });
        
        verify(statusMapper).updateApplicationStatus(null);
    }

    @Test
    void deleteApplicationStatus_deletesSuccessfully() {
        when(statusMapper.deleteApplicationStatus(1)).thenReturn(1);
        
        int result = uut.deleteApplicationStatus(1);
        
        assertEquals(1, result);
        verify(statusMapper).deleteApplicationStatus(1);
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100 })
    void deleteApplicationStatus_intBranch(int val) {
        when(statusMapper.deleteApplicationStatus(val)).thenReturn(1);
        
        assertDoesNotThrow(() -> {
            int result = uut.deleteApplicationStatus(val);
        });
        
        verify(statusMapper).deleteApplicationStatus(val);
    }

    @Test
    void deleteApplicationStatus_returnsZeroWhenNotFound() {
        when(statusMapper.deleteApplicationStatus(999)).thenReturn(0);
        
        int result = uut.deleteApplicationStatus(999);
        
        assertEquals(0, result);
        verify(statusMapper).deleteApplicationStatus(999);
    }

    @Test
    void deleteApplicationStatus_handlesNullId() {
        when(statusMapper.deleteApplicationStatus(null)).thenReturn(0);
        
        assertDoesNotThrow(() -> {
            int result = uut.deleteApplicationStatus(null);
            assertEquals(0, result);
        });
        
        verify(statusMapper).deleteApplicationStatus(null);
    }

    @Test
    void insertApplicationStatus_handlesMultipleInserts() {
        ApplicationStatus status1 = new ApplicationStatus();
        status1.setId(1);
        ApplicationStatus status2 = new ApplicationStatus();
        status2.setId(2);
        
        when(statusMapper.insertApplicationStatus(status1)).thenReturn(1);
        when(statusMapper.insertApplicationStatus(status2)).thenReturn(1);
        
        int result1 = uut.insertApplicationStatus(status1);
        int result2 = uut.insertApplicationStatus(status2);
        
        assertEquals(1, result1);
        assertEquals(1, result2);
        verify(statusMapper, times(2)).insertApplicationStatus(any(ApplicationStatus.class));
    }

    @Test
    void getApplicationStatusWithFilters_handlesBooleanVariations() {
        List<ApplicationStatus> expectedList = new ArrayList<>();
        
        when(statusMapper.getApplicationStatus(anyString(), anyString(), anyBoolean(), anyBoolean())).thenReturn(expectedList);
        
        // Test all combinations of boolean values
        assertDoesNotThrow(() -> {
            uut.getApplicationStatus("app", "status", true, true);
            uut.getApplicationStatus("app", "status", true, false);
            uut.getApplicationStatus("app", "status", false, true);
            uut.getApplicationStatus("app", "status", false, false);
        });
        
        verify(statusMapper, times(4)).getApplicationStatus(anyString(), anyString(), anyBoolean(), anyBoolean());
    }
}
