package com.inttra.mercury.oceanschedules.collector.persistence;

import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortPairDaoTest {

    @Mock
    private PortPairMapper portPairMapper;

    private PortPairDao portPairDao;

    @BeforeEach
    void setUp() {
        portPairDao = new PortPairDao(portPairMapper);
    }

    @Test
    void testUpdatePortPairSuccess() {
        PortPair portPair = createPortPair();
        String status = "SUCCESS";
        String errorMessage = null;
        String responseStatus = "200";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), isNull(), any(Date.class), anyString()))
                .thenReturn(1);

        int result = portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        assertEquals(1, result);
        verify(portPairMapper).updatePortPair(eq(1), eq("SUCCESS"), isNull(), any(Date.class), eq("200"));
    }

    @Test
    void testUpdatePortPairWithError() {
        PortPair portPair = createPortPair();
        String status = "ERROR";
        String errorMessage = "Connection timeout";
        String responseStatus = "408";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        int result = portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        assertEquals(1, result);
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq("Connection timeout"), any(Date.class), eq("408"));
    }

    @Test
    void testUpdatePortPairUsesCurrentDate() {
        PortPair portPair = createPortPair();
        String status = "SUCCESS";
        String errorMessage = null;
        String responseStatus = "200";

        ArgumentCaptor<Date> dateCaptor = ArgumentCaptor.forClass(Date.class);

        when(portPairMapper.updatePortPair(anyInt(), anyString(), isNull(), dateCaptor.capture(), anyString()))
                .thenReturn(1);

        portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        Date capturedDate = dateCaptor.getValue();
        assertNotNull(capturedDate);
        
        // Verify the date is today's date (allowing for timezone differences)
        LocalDate today = LocalDate.now();
        LocalDate capturedLocalDate = capturedDate.toLocalDate();
        
        // Allow for date to be today or yesterday (in case of UTC conversion)
        assertTrue(capturedLocalDate.equals(today) || capturedLocalDate.equals(today.minusDays(1)),
                "Expected date to be today or yesterday, but was: " + capturedLocalDate);
    }

    @Test
    void testUpdatePortPairWithDifferentResponseStatuses() {
        PortPair portPair = createPortPair();

        lenient().when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        // Test with 200
        portPairDao.updatePortPair(portPair, "SUCCESS", null, "200");
        verify(portPairMapper).updatePortPair(eq(1), eq("SUCCESS"), isNull(), any(Date.class), eq("200"));

        // Test with 401
        portPairDao.updatePortPair(portPair, "ERROR", "Unauthorized", "401");
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq("Unauthorized"), any(Date.class), eq("401"));

        // Test with 404
        portPairDao.updatePortPair(portPair, "ERROR", "Not found", "404");
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq("Not found"), any(Date.class), eq("404"));

        // Test with 429
        portPairDao.updatePortPair(portPair, "ERROR", "Too many requests", "429");
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq("Too many requests"), any(Date.class), eq("429"));

        // Test with 500
        portPairDao.updatePortPair(portPair, "ERROR", "Internal server error", "500");
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq("Internal server error"), any(Date.class), eq("500"));

        // Test with 503
        portPairDao.updatePortPair(portPair, "ERROR", "Service unavailable", "503");
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq("Service unavailable"), any(Date.class), eq("503"));
    }

    @Test
    void testUpdatePortPairWithLongErrorMessage() {
        PortPair portPair = createPortPair();
        String status = "ERROR";
        String errorMessage = "This is a very long error message that describes in detail what went wrong during the API call. " +
                "It includes multiple sentences and provides comprehensive information about the failure. " +
                "The error occurred during the connection phase and was caused by a timeout issue.";
        String responseStatus = "408";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        int result = portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        assertEquals(1, result);
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq(errorMessage), any(Date.class), eq("408"));
    }

    @Test
    void testUpdatePortPairReturnsZeroWhenNoRowsUpdated() {
        PortPair portPair = createPortPair();
        String status = "SUCCESS";
        String errorMessage = null;
        String responseStatus = "200";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), isNull(), any(Date.class), anyString()))
                .thenReturn(0);

        int result = portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        assertEquals(0, result);
    }

    @Test
    void testUpdatePortPairWithNullErrorMessage() {
        PortPair portPair = createPortPair();
        String status = "SUCCESS";
        String responseStatus = "200";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), isNull(), any(Date.class), anyString()))
                .thenReturn(1);

        int result = portPairDao.updatePortPair(portPair, status, null, responseStatus);

        assertEquals(1, result);
        verify(portPairMapper).updatePortPair(eq(1), eq("SUCCESS"), isNull(), any(Date.class), eq("200"));
    }

    @Test
    void testUpdatePortPairWithEmptyErrorMessage() {
        PortPair portPair = createPortPair();
        String status = "ERROR";
        String errorMessage = "";
        String responseStatus = "500";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        int result = portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        assertEquals(1, result);
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq(""), any(Date.class), eq("500"));
    }

    @Test
    void testUpdatePortPairWithDifferentPortPairIds() {
        lenient().when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        // Test with ID 1
        PortPair portPair1 = createPortPairWithId(1);
        portPairDao.updatePortPair(portPair1, "SUCCESS", null, "200");
        verify(portPairMapper).updatePortPair(eq(1), anyString(), any(), any(Date.class), anyString());

        // Test with ID 100
        PortPair portPair100 = createPortPairWithId(100);
        portPairDao.updatePortPair(portPair100, "SUCCESS", null, "200");
        verify(portPairMapper).updatePortPair(eq(100), anyString(), any(), any(Date.class), anyString());

        // Test with ID 999
        PortPair portPair999 = createPortPairWithId(999);
        portPairDao.updatePortPair(portPair999, "SUCCESS", null, "200");
        verify(portPairMapper).updatePortPair(eq(999), anyString(), any(), any(Date.class), anyString());
    }

    @Test
    void testUpdatePortPairMultipleCalls() {
        PortPair portPair = createPortPair();

        when(portPairMapper.updatePortPair(anyInt(), anyString(), any(), any(Date.class), anyString()))
                .thenReturn(1);

        portPairDao.updatePortPair(portPair, "SUCCESS", null, "200");
        portPairDao.updatePortPair(portPair, "ERROR", "Failed", "500");
        portPairDao.updatePortPair(portPair, "SUCCESS", null, "200");

        verify(portPairMapper, times(3)).updatePortPair(anyInt(), anyString(), any(), any(Date.class), anyString());
    }

    @Test
    void testUpdatePortPairVerifiesMapperParameters() {
        PortPair portPair = createPortPair();
        String status = "ERROR";
        String errorMessage = "API error occurred";
        String responseStatus = "503";

        ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<String> statusCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Date> dateCaptor = ArgumentCaptor.forClass(Date.class);
        ArgumentCaptor<String> responseStatusCaptor = ArgumentCaptor.forClass(String.class);

        when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        verify(portPairMapper).updatePortPair(
                idCaptor.capture(),
                statusCaptor.capture(),
                errorCaptor.capture(),
                dateCaptor.capture(),
                responseStatusCaptor.capture()
        );

        assertEquals(1, idCaptor.getValue());
        assertEquals("ERROR", statusCaptor.getValue());
        assertEquals("API error occurred", errorCaptor.getValue());
        assertNotNull(dateCaptor.getValue());
        assertEquals("503", responseStatusCaptor.getValue());
    }

    @Test
    void testUpdatePortPairWithSpecialCharactersInErrorMessage() {
        PortPair portPair = createPortPair();
        String status = "ERROR";
        String errorMessage = "Error with special chars: @#$%^&*()_+-=[]{}|;':\",./<>?";
        String responseStatus = "500";

        when(portPairMapper.updatePortPair(anyInt(), anyString(), anyString(), any(Date.class), anyString()))
                .thenReturn(1);

        int result = portPairDao.updatePortPair(portPair, status, errorMessage, responseStatus);

        assertEquals(1, result);
        verify(portPairMapper).updatePortPair(eq(1), eq("ERROR"), eq(errorMessage), any(Date.class), eq("500"));
    }

    private PortPair createPortPair() {
        return createPortPairWithId(1);
    }

    private PortPair createPortPairWithId(int id) {
        PortPair portPair = new PortPair();
        portPair.setId(id);
        portPair.setLoadPortUnCode("USNYC");
        portPair.setDestinationPortUnCode("GBLON");
        portPair.setScac("TEST");
        return portPair;
    }
}
